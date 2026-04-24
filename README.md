# Quiz Leaderboard

A simple quiz leaderboard application built with Maven and Java.

## Project Structure

```
quiz-leaderboard/
├── pom.xml
├── README.md
└── src/main/java/com/quiz/
    └── Main.java
```

## Building

To build the project, run:

```bash
mvn clean package
```

## Running

To run the application, execute:

```bash
mvn exec:java -Dexec.mainClass="com.quiz.Main"
```

Or if you've built a JAR:

```bash
java -jar target/quiz-leaderboard-1.0.0.jar
```

## Requirements

- Java 11 or higher
- Maven 3.6.0 or higher
