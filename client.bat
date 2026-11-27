@echo off

javac -cp ./bin/ -d ./bin/ src/sifr/*.java

java -cp ./bin/ sifr.Client %1 %2