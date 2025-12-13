PERDS — Predictive Emergency Response Dispatch System
git status
git add <files>
git commit -m "<short message>"
git push
How I build and run it (Maven Wrapper)

I use the Maven Wrapper, so no local Maven install needed.

Prereqs

JDK 21+ (Java 24 EA works; target is Java 21)

Commands (Windows CMD)

mvnw.cmd clean test
mvnw.cmd package
java -jar target\perds-0.1.0.jar

The runnable JAR ends up at: target/perds-0.1.0.jar.

Switching Java release

I use Maven profiles to change the --release without editing the POM:

mvnw.cmd clean test -P java22
mvnw.cmd clean test -P java23

Project structure

src/main/java — application code. Entrypoint: io.github.surj1010101.perds.Application.

src/test/java — JUnit 5 tests, named like SomethingTest.java.

Coordinates

Group ID: io.github.surj1010101
Artifact ID: perds
Version: 0.1.0

Distribution / Sending to another computer

To share this project so it builds anywhere (Windows and other os):
1. Ensure the Maven Wrapper files are included:
   - mvnw (Unix shell script)
   - mvnw.cmd (Windows batch script)
   - .mvn/wrapper/maven-wrapper.jar
   - .mvn/wrapper/maven-wrapper.properties
2. Zip up the project directory, including:
   - pom.xml
   - mvnw, mvnw.cmd
   - .mvn/ wrapper contents
   - src/ directory
   - README.md
3. On the other machine (with JDK 21+ installed and java on PATH):
   - Windows:  mvnw.cmd clean package
   - Unix/macOS: ./mvnw clean package
4. Run the app:
   - java -jar target/perds-0.1.0.jar
