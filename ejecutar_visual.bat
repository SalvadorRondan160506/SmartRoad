@echo off
chcp 65001 > nul
if not exist out mkdir out
javac -encoding UTF-8 -d out src\smartroad\app\*.java src\smartroad\model\*.java src\smartroad\structures\*.java src\smartroad\services\*.java src\smartroad\persistence\*.java src\smartroad\ui\*.java
java -cp out smartroad.app.MainVisual
pause
