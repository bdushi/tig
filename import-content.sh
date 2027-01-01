#!/bin/sh
# Creates the content types in Contentful and uploads the texts and photos.
# Overwrites entries with the same ids, so run it only to set up a space.
set -eu
cd "$(dirname "$0")"

value() {
  sed -n "s/^$1=//p" .env | tr -d '\r' | head -n 1
}

space=$(value CONTENTFUL_SPACE_ID)
token=$(value CONTENTFUL_MANAGEMENT_TOKEN)
if [ -z "$space" ] || [ -z "$token" ]; then
  echo "Fill in CONTENTFUL_SPACE_ID and CONTENTFUL_MANAGEMENT_TOKEN in .env first" >&2
  exit 1
fi

npx --yes contentful-import@10.6.6 \
  --space-id "$space" \
  --management-token "$token" \
  --content-file src/main/resources/content.json \
  --upload-assets \
  --assets-directory src/main/resources/META-INF/resources
