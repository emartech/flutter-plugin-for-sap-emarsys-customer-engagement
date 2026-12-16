#!/bin/bash
set -euo pipefail

PODSPEC_DIRECTORY="$(cd "$(dirname "$0")/../../ios" && pwd)"
PODSPEC_FILE="emarsys_sdk.podspec"

cd "$PODSPEC_DIRECTORY"

source_patterns=$(pod ipc spec "$PODSPEC_FILE" | ruby -rjson -e 'puts Array(JSON.parse(STDIN.read).fetch("source_files"))')

while IFS= read -r pattern; do
  matched_file_count=$(ruby -e 'puts Dir.glob(ARGV[0]).size' "$pattern")
  if [ "$matched_file_count" -eq 0 ]; then
    echo "error: source_files pattern '$pattern' in $PODSPEC_FILE matches no files"
    exit 1
  fi
  echo "source_files pattern '$pattern' matches $matched_file_count files"
done <<< "$source_patterns"
