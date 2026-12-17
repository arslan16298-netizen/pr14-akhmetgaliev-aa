#!/usr/bin/env bash
# Быстрая проверка без Maven: компилирует только main и запускает SelfCheck.
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src/main -name '*.java')
java -Dstdout.encoding=UTF-8 -cp out ru.edu.pr11.SelfCheck "$@"
