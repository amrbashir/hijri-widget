#!/usr/bin/env bash
set -euo pipefail

notes=$(mktemp)
trap 'rm -f "$notes"' EXIT

awk '
	{ sub(/\r$/, "") }
	/^##[[:blank:]]+\[Unreleased\]/ { next }
	/^##[[:blank:]]+\[/ {
		if (release) exit
		release = 1
		next
	}
	release { print }
' CHANGELOG.md > "$notes"

cat "$notes" > "${1:-RELEASE_NOTES.md}"
