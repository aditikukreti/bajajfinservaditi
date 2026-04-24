# Quiz Leaderboard System

Polls a quiz validator API 10 times, deduplicates events by (roundId + participant), aggregates scores, and submits the final leaderboard.

## How to Run
1. Set your `REG_NO` in `Main.java`
2. `mvn clean package`
3. `java -jar target/quiz-leaderboard.jar`

## Key Logic
- Deduplication: Uses a HashSet with key `roundId::participant`
- Aggregation: HashMap of participant → totalScore
- Submission: Single POST after all 10 polls
