#!/usr/bin/env sh
set -eu
rm -rf build
mkdir -p build
javac -d build $(find src/main/java src/test/java -name '*.java')
java -cp build edtech.queue.CourseDeadlinePolicyTest
