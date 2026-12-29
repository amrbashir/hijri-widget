#!/usr/bin/env bash
set -euo pipefail

version=${1:-}
if [[ $# -ne 1 || ! $version =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
	printf 'Usage: %s <major.minor.patch>\n' "$0" >&2
	exit 1
fi

tag="v$version"
if git show-ref --verify --quiet "refs/tags/$tag"; then
	printf 'Tag %s already exists.\n' "$tag" >&2
	exit 1
fi

build_file=app/build.gradle.kts
heading="## [$version] - $(date +%Y-%m-%d)"
tmp_dir=$(mktemp -d)
trap 'rm -rf "$tmp_dir"' EXIT

awk -v version="$version" '
	$1 == "versionCode" { sub(/[0-9]+/, $3 + 1) }
	$1 == "versionName" { sub(/"[^"]*"/, "\"" version "\"") }
	{ print }
' "$build_file" > "$tmp_dir/build.gradle.kts"

awk -v heading="$heading" '
	{ print }
	$0 == "## [Unreleased]" { print "\n" heading }
' CHANGELOG.md > "$tmp_dir/CHANGELOG.md"

cat "$tmp_dir/build.gradle.kts" > "$build_file"
cat "$tmp_dir/CHANGELOG.md" > CHANGELOG.md

git add .
git commit -m "release: $tag"
git push
git tag "$tag"
git push --tags
