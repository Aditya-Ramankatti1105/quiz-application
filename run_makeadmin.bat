@echo off
setlocal enabledelayedexpansion
set JAVA_HOME=C:\Users\Dell\.jdk\jdk-21.0.8
set PATH=%JAVA_HOME%\bin;%PATH%
cd /d "d:\quiz application"
call "C:\Users\Dell\.maven\maven-3.9.12\bin\mvn.cmd" exec:java -Dexec.mainClass=com.quizapp.util.MakeAdminUtil -Dexec.args="%~1"
