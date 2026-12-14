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
    client =
        "s3".equals(env.getProperty("STORAGE"))
            ? MinioClient.builder()
                .endpoint(env.getRequiredProperty("S3_ENDPOINT"))
                .region(env.getProperty("S3_REGION", "us-east-1"))
                .credentials(
                    env.getRequiredProperty("S3_ACCESS_KEY"),
                    env.getRequiredProperty("S3_SECRET_KEY"))
                .build()
            : null;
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
                  .contentType("application/octet-stream")
                  .build());
      }
      return HexFormat.of().formatHex(hash.digest());
    } catch (Exception e) {
      throw new ApiException(502, "No se pudo almacenar el archivo");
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
