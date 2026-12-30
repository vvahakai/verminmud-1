#!/bin/sh
set -eu
exec ./gradlew run --args="${1:-config}"
