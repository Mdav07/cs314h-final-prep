@echo off
rem Windows:  test   ^|   test IntList   ^|   test IntList --solutions
cd /d "%~dp0"
java Run.java %*
