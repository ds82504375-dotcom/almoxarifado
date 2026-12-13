#!/bin/sh
cd "$(dirname "$0")" || exit 1
javac -encoding UTF-8 -d out src/almoxarifado/*.java src/almoxarifado/*/*.java && java -cp out almoxarifado.Main
