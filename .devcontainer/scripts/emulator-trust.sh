#!/usr/bin/env bash
# Waits for AWS Emulator, then builds a JDK trust store that contains the
# default CAs *plus* the emulator's per-run CA (the emulator's own
# truststore.p12 would replace the defaults and break Maven/Gradle/etc.).
set -euo pipefail

PORT=9297
DIR="$HOME/.aws/emulator/$PORT"
OUT="$HOME/.aws/emulator-trust/truststore.p12"

for _ in $(seq 60); do
  curl -sf --cacert "$DIR/ca.pem" "https://127.0.0.1:$PORT/__admin/health" >/dev/null && break
  sleep 1
done
curl -sf --cacert "$DIR/ca.pem" "https://127.0.0.1:$PORT/__admin/health" >/dev/null \
  || { echo "AWS Emulator did not become healthy on :$PORT" >&2; exit 1; }

# Java comes from mise; postStartCommand runs without mise activated.
if command -v mise >/dev/null; then
  JAVA_BIN="$(dirname "$(readlink -f "$(mise which java 2>/dev/null || true)")")"
  [ -x "$JAVA_BIN/keytool" ] && export PATH="$JAVA_BIN:$PATH"
fi

if command -v keytool >/dev/null; then
  JAVA_BIN="$(dirname "$(readlink -f "$(command -v java)")")"
  CACERTS="$JAVA_BIN/../lib/security/cacerts"
  mkdir -p "$(dirname "$OUT")"; rm -f "$OUT"
  # Run keytool without the JAVA_TOOL_OPTIONS that points at the (not yet built) store.
  env -u JAVA_TOOL_OPTIONS keytool -importkeystore -noprompt -srckeystore "$CACERTS" -srcstorepass changeit \
    -destkeystore "$OUT" -deststoretype PKCS12 -deststorepass changeit >/dev/null
  env -u JAVA_TOOL_OPTIONS keytool -importcert -noprompt -alias aws-emulator -file "$DIR/ca.pem" \
    -keystore "$OUT" -storetype PKCS12 -storepass changeit >/dev/null
  # Corporate TLS-inspection CAs baked into the image (see .devcontainer/certs).
  # keytool imports only the first cert of a PEM file, so split bundles first.
  SPLIT="$(mktemp -d)"
  for f in /usr/local/share/ca-certificates/corp/*.crt; do
    [ -s "$f" ] || continue
    awk -v d="$SPLIT" -v b="$(basename "$f")" '/BEGIN CERT/{n++} {print > (d "/" b "." n ".pem")}' "$f"
  done
  for c in "$SPLIT"/*.pem; do
    [ -e "$c" ] || continue
    env -u JAVA_TOOL_OPTIONS keytool -importcert -noprompt -alias "corp-$(basename "$c")" -file "$c" \
      -keystore "$OUT" -storetype PKCS12 -storepass changeit >/dev/null
  done
  rm -rf "$SPLIT"
fi
echo "AWS Emulator ready at https://127.0.0.1:$PORT (trust store: $OUT)"
