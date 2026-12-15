package com.dentalcloud.api.repository;

import com.dentalcloud.api.exception.ApiException;
import io.minio.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import org.springframework.core.env.Environment;
import org.springframework.core.io.InputStreamResource;
import org.springframework.transaction.support.*;
import org.springframework.web.multipart.MultipartFile;

@org.springframework.stereotype.Repository
public class StorageRepository {
  private final Path root;
  private final MinioClient client;
  private final String bucket;

  public StorageRepository(Environment env) {
    root = Path.of(env.getProperty("FILE_DIR", "./private")).toAbsolutePath().normalize();
    bucket = env.getProperty("S3_BUCKET", "dental");
    client = "s3".equals(env.getProperty("STORAGE")) ? s3(env) : null;
  }

  // MinIO 8 exige un origen sin ruta. Supabase incluye el prefijo en la firma S3.
  private static MinioClient s3(Environment env) {
    String endpoint = env.getRequiredProperty("S3_ENDPOINT").strip();
    String region = env.getProperty("S3_REGION", "us-east-1").strip();
    String access = env.getRequiredProperty("S3_ACCESS_KEY").strip();
    String secret = env.getRequiredProperty("S3_SECRET_KEY").strip();
    var uri = java.net.URI.create(endpoint);
    String prefix = uri.getPath().replaceFirst("/+$", "");
    if (uri.getHost() == null
            || uri.getUserInfo() != null
            || uri.getQuery() != null
            || uri.getFragment() != null
            || (!prefix.isEmpty() && !"/storage/v1/s3".equals(prefix)))
      throw new IllegalArgumentException("Revisa S3_ENDPOINT");
    var builder = MinioClient.builder().region(region).credentials(access, secret);
    if (prefix.isEmpty()) return builder.endpoint(endpoint).build();
    if (!"https".equals(uri.getScheme()))
      throw new IllegalArgumentException("Supabase Storage requiere HTTPS");
    var http =
            new okhttp3.OkHttpClient.Builder()
                    .followRedirects(false)
                    .followSslRedirects(false)
                    .callTimeout(java.time.Duration.ofSeconds(100))
                    .addInterceptor(
                            chain -> {
                              var original = chain.request();
                              var url =
                                      original
                                              .url()
                                              .newBuilder()
                                              .encodedPath(prefix + original.url().encodedPath())
                                              .build();
                              var request =
                                      original.newBuilder().removeHeader("Authorization").url(url).build();
                              try {
                                var signed =
                                        io.minio.Signer.signV4S3(
                                                request,
                                                region,
                                                access,
                                                secret,
                                                request.header("x-amz-content-sha256"));
                                return chain.proceed(signed);
                              } catch (GeneralSecurityException e) {
                                throw new java.io.IOException("No se pudo firmar la solicitud a Storage", e);
                              }
                            })
                    .build();
    return builder.endpoint("https://" + uri.getRawAuthority()).httpClient(http).build();
  }

  private static String mime(MultipartFile file) {
    String type = Objects.toString(file.getContentType(), "");
    return Set.of("application/pdf", "image/jpeg", "image/png", "image/webp").contains(type)
            ? type
            : "application/octet-stream";
  }

  private Path path(String key) {
    return root.resolve(UUID.fromString(key).toString());
  }

  public String store(String key, MultipartFile file) {
    TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
              public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) remove(key);
              }
            });
    try {
      var hash = MessageDigest.getInstance("SHA-256");
      try (var in = new DigestInputStream(file.getInputStream(), hash)) {
        if (client == null) {
          Files.createDirectories(root);
          Files.copy(in, path(key));
        } else
          client.putObject(
                  PutObjectArgs.builder().bucket(bucket).object(key).stream(in, file.getSize(), -1)
                          .contentType(mime(file))
                          .build());
      }
      return HexFormat.of().formatHex(hash.digest());
    } catch (Exception e) {
      String code =
              e instanceof io.minio.errors.ErrorResponseException ex
                      ? ex.errorResponse().code()
                      : e.getClass().getSimpleName();
      System.err.println("Storage upload: " + code.replaceAll("[^A-Za-z0-9_]", ""));
      throw new ApiException(
              502, "No se pudo almacenar el archivo. Revisa el almacenamiento del servidor.");
    }
  }

  public InputStreamResource open(String key) {
    return new InputStreamResource(
            () -> {
              try {
                return client == null
                        ? Files.newInputStream(path(key))
                        : client.getObject(GetObjectArgs.builder().bucket(bucket).object(key).build());
              } catch (Exception e) {
                throw new java.io.IOException("Adjunto no disponible", e);
              }
            });
  }

  public void deleteOnCommit(String key) {
    TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
              public void afterCommit() {
                remove(key);
              }
            });
  }

  private void remove(String key) {
    try {
      if (client == null) Files.deleteIfExists(path(key));
      else client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(key).build());
    } catch (Exception e) {
      System.err.println("Objeto pendiente de limpieza " + key);
    }
  }
}
