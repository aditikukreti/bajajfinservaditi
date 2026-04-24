# Quiz Leaderboard System
### SRM Internship Assignment — Bajaj Finserv Health Java Qualifier

---

## What This Does

This is a Java application that connects to an external quiz validator API, collects participant scores across 10 polls, and submits a final leaderboard.

The tricky part is that the API intentionally sends duplicate data across polls. The application handles that by ignoring any event that has already been seen, using a combination of `roundId` and `participant` as a unique identifier.

---

## How It Works

1. Calls the API 10 times (poll 0 through 9)
2. Waits 5 seconds between each poll — as required by the API
3. Tracks every `roundId + participant` combination to avoid counting duplicates
4. Adds up scores per participant
5. Sorts the leaderboard by total score (highest first)
6. Submits the result once via POST

---

## Project Structure

```
quiz-leaderboard/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── com/quiz/
                └── Main.java
```

---

## Prerequisites

- Java 11 or above
- Maven 3.x

---

## Running the Project

```bash
# Clone the repo
git clone https://github.com/aditikukreti/bajajfinservaditi.git
cd bajajfinservaditi

# Build
mvn clean package

# Run
java -jar target/quiz-leaderboard.jar
```

---

## Dependencies

| Library | Purpose |
|---|---|
| OkHttp 4.12 | Making HTTP GET and POST requests |
| org.json | Parsing and building JSON |

---

## Sample Output

```
Polling index: 0
  ✔ Added: George +300
  ✔ Added: Hannah +250
Waiting 5 seconds...

Polling index: 4
  ⚠ Duplicate skipped: R1::George

=== LEADERBOARD ===
George: 795
Hannah: 750
Ivan: 745
Combined Total Score: 2290

=== SUBMISSION RESULT ===
{"submittedTotal":2290,"attemptCount":1,"totalPollsMade":10}
```

---

## Key Design Decision

Duplicates are detected using a `HashSet` of strings in the format `roundId::participant`. If an event with the same key appears again in a later poll, it is skipped entirely. This ensures the final score reflects each round entry only once.
