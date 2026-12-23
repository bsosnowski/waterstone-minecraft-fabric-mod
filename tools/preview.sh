#!/bin/sh
# Renders top-down / side-view maps of both dimensions plus a statistics report into build/preview.
# Usage: tools/preview.sh [radius=192] [centerX,centerZ=0,0]
cd "$(dirname "$0")/.." || exit 1
rm -rf build/run/gameTest/world build/preview && mkdir -p build
WATERSTONE_PREVIEW="$PWD/build/preview" WATERSTONE_PREVIEW_RADIUS="${1:-192}" WATERSTONE_PREVIEW_CENTER="${2:-0,0}" \
	./gradlew runGameTest > build/preview.log 2>&1
status=$?
grep -E "ERROR|Exception|island col|water at|surface (biomes|blocks)|required tests" build/preview.log | head -30
echo "Images and *_report.txt: build/preview (log: build/preview.log)"
exit $status
