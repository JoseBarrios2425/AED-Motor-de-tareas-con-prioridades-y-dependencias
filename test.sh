#!/usr/bin/env bash
set -euo pipefail

rm -rf out/main out/test
mkdir -p out/main out/test

CP_SEP=":"
case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) CP_SEP=";" ;;
esac

javac --release 17 -d out/main $(find src -name "*.java")
javac --release 17 -cp "out/main" -d out/test $(find tests -name "*.java")

java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S01Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S02Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S03Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S04Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S05Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S06Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S07Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S08Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S09Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S10Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S11Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S12Test
java -Xmx512m -cp "out/main${CP_SEP}out/test" g04.tests.S13Test