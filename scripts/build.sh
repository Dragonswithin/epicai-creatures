#!/usr/bin/env bash
# Build Creatures against a sibling public Core checkout. Read Core's Paper pin
# and build its API unless the caller supplies a jar. Forward Gradle arguments
# to Creatures, stopping before compilation if a required input is missing.
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
core="${EPIC_AI_CORE_ROOT:-../epicai_core}"
paper="$(awk -F= '$1 == "paperApiVersion" {print $2; exit}' "$core/gradle.properties")"
[[ -n "$paper" ]] || { echo "Missing Core paperApiVersion" >&2; exit 1; }
api="${EPIC_AI_CORE_API_JAR:-}"
if [[ -z "$api" ]]; then
    (cd "$core" && ./gradlew apiJar)
    version="$(sed -nE 's/.*CURRENT = new ApiVersion\(([0-9]+), ([0-9]+)\).*/\1.\2.0/p' \
        "$core/src/main/java/ai/epic/core/api/ApiVersion.java")"
    [[ -n "$version" ]] || { echo "Cannot determine Core API version" >&2; exit 1; }
    api="$core/build/libs/epicai-core-api-$version.jar"
fi
if (( $# == 0 )); then set -- build; fi
exec ./gradlew "$@" "-PpaperApiVersion=$paper" "-PepicAiCoreApiJar=$api"
