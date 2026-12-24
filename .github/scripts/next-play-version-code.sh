#!/usr/bin/env bash
# Google Play にある AAB の一番大きい versionCode に 1 を足した値を、標準出力に 1 行で出す。
# 手で Play Console から上げた AAB も一覧に入るので、手で上げた後でも続きの番号になる。
#
# 使い方: PLAY_SERVICE_ACCOUNT_JSON='<サービスアカウントの鍵>' next-play-version-code.sh <パッケージ名>
# アクセストークンは出力しない。標準出力には番号だけを出す
#
# 1. サービスアカウントの鍵で JWT に署名し、アクセストークンに替える
#    （https://developers.google.com/identity/protocols/oauth2/service-account の HTTP/REST の手順）
# 2. 編集（edit）を作り、AAB の一覧（edits.bundles.list）から versionCode を読み、編集を消す
#    （https://developers.google.com/android-publisher/api-ref/rest/v3/edits.bundles/list）
set -euo pipefail

readonly TOKEN_URL="https://oauth2.googleapis.com/token"
readonly SCOPE="https://www.googleapis.com/auth/androidpublisher"

base64url() {
  openssl base64 -A | tr '+/' '-_' | tr -d '='
}

# 標準入力の JSON オブジェクトから、引数の名前の項目を読む
json_field() {
  python3 -c 'import json, sys; print(json.load(sys.stdin)[sys.argv[1]])' "$1"
}

# 鍵の JSON（標準入力）から、署名した JWT を作る
signed_jwt() {
  local key_json key_file client_email issued_at header claims signature
  key_json="$(cat)"
  key_file="$(mktemp)"
  # 秘密鍵のファイルは、関数を抜けたら消す
  trap 'rm -f "$key_file"' RETURN
  printf '%s' "$key_json" | json_field private_key > "$key_file"
  client_email="$(printf '%s' "$key_json" | json_field client_email)"
  issued_at="$(date +%s)"

  header="$(printf '%s' '{"alg":"RS256","typ":"JWT"}' | base64url)"
  claims="$(printf '{"iss":"%s","scope":"%s","aud":"%s","iat":%s,"exp":%s}' \
    "$client_email" "$SCOPE" "$TOKEN_URL" "$issued_at" "$((issued_at + 600))" | base64url)"
  signature="$(printf '%s.%s' "$header" "$claims" | openssl dgst -sha256 -sign "$key_file" | base64url)"
  printf '%s.%s.%s' "$header" "$claims" "$signature"
}

# edits.bundles.list の応答（標準入力）から、一番大きい versionCode を出す。AAB が無ければ 0
max_version_code() {
  python3 -c 'import json, sys; print(max((bundle["versionCode"] for bundle in json.load(sys.stdin).get("bundles", [])), default=0))'
}

main() {
  local package_name="$1"
  local api="https://androidpublisher.googleapis.com/androidpublisher/v3/applications/$package_name"
  local assertion access_token edit_id max_code

  assertion="$(printf '%s' "${PLAY_SERVICE_ACCOUNT_JSON:?}" | signed_jwt)"
  access_token="$(curl --silent --show-error --fail-with-body --request POST "$TOKEN_URL" \
    --data-urlencode "grant_type=urn:ietf:params:oauth:grant-type:jwt-bearer" \
    --data-urlencode "assertion=$assertion" | json_field access_token)"

  local auth_header="Authorization: Bearer $access_token"
  edit_id="$(curl --silent --show-error --fail-with-body --request POST --header "$auth_header" \
    --header "Content-Type: application/json" --data '{}' "$api/edits" | json_field id)"
  max_code="$(curl --silent --show-error --fail-with-body --header "$auth_header" \
    "$api/edits/$edit_id/bundles" | max_version_code)"
  # 読むだけの編集なので消す。消せなくても編集は期限で消えるので、番号を出すのは止めない。
  # 標準出力は番号だけにするので、知らせは標準エラーに出す
  curl --silent --show-error --fail-with-body --request DELETE --header "$auth_header" \
    "$api/edits/$edit_id" > /dev/null || echo "読むために作った編集を消せませんでした: $edit_id" >&2

  echo "$((max_code + 1))"
}

# テストから関数だけを読み込めるよう、直接実行されたときだけ動かす
if [[ "${BASH_SOURCE[0]}" == "$0" ]]; then
  main "$@"
fi
