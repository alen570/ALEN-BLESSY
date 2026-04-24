# ALEN-BLESSY
## Project Overview
[cite_start]This project is a Java-based backend application designed to consume API responses from an external validator system[cite: 4]. [cite_start]The application simulates a real-world distributed systems problem where the same data may be delivered multiple times across different API calls[cite: 57]. 

[cite_start]The primary objective is to accurately compute the total score of all participants and generate a correct leaderboard by handling duplicate response data correctly[cite: 8, 9].

## Technical Requirements
To comply with the assignment guidelines, the following constraints were implemented:
* [cite_start]**Polling Logic:** The application polls the validator API exactly 10 times using poll indices 0 through 9[cite: 11, 23].
* [cite_start]**Mandatory Delay:** A thread sleep of **5 seconds** is maintained between each poll request to follow system constraints[cite: 23].
* [cite_start]**Deduplication:** API data is filtered using a unique key composed of `roundId + participant` to ensure each score is only counted once[cite: 13, 58].
* [cite_start]**Aggregation:** Scores are summed per participant and sorted to generate a final leaderboard[cite: 14, 15].
* [cite_start]**Single Submission:** The final result is submitted via a single POST request[cite: 17, 72].

## Logic Implementation
[cite_start]The core challenge of this task is the **Deduplication Logic**[cite: 9]. 
* [cite_start]I utilized a `HashMap` where the key is a string concatenation of the `roundId` and the `participant` name (e.g., `"R1|Alice"`)[cite: 13].
* Before adding a score to the total, the application checks if that specific key has already been processed.
* [cite_start]This prevents the "Double Counting" error where a participant might receive the same score multiple times across different polls[cite: 58, 65].

