#!/usr/bin/env bash
day=${1:-01}
./gradlew -q aoc -Pday="$day" --args="src/day$day/${2:-sample}"