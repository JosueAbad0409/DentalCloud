#!/bin/sh
set -eu
cd "$(dirname "$0")"
umask 077
if [ ! -e .env ]; then
  secret=$(openssl rand -hex 64)
  sed "s/^JWT_SECRET=$/JWT_SECRET=$secret/" .env.example > .env
fi
