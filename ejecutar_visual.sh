#!/usr/bin/env bash
set -e
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out smartroad.app.MainVisual
