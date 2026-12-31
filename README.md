# Course Whisperer

A web app that helps university students plan their studies and learn together.

## What it does

- **Subjects:** search all subjects by name, school, lecturer, semester or credits. "Choose" lists the subjects a student can take next: not passed yet, and with all prerequisites passed.
- **Grades:** students enter their scores and get the letter grade for each subject.
- **GPA calculator:** calculates a GPA weighted by the credits of each subject.
- **Student forum:** posts, comments, and upvotes or downvotes, with a filter by subject and type.
- **Leaderboard:** votes on a student's posts change their score.
- **Study groups:** create a group for a subject, join it, or leave it. A group has a limited number of places.
- **Accounts:** sign up, log in, change the password, and see personal information.

## How it works

| Part | Technology |
| --- | --- |
| Backend | Java 17, Spring Boot 3.5, Spring Security, Spring Data JPA, MapStruct |
| Database | PostgreSQL 16, Flyway migrations |
| Frontend | React 18, React Router, Axios |
| Tests | JUnit 5, MockMvc, Testcontainers |

- Login returns a signed token (JWT) that is valid for 2 hours. The server takes the user from the token, so students can only change their own posts, comments, grades and groups.
- Passwords are stored as BCrypt hashes.
- Each vote is a row with a unique constraint, so one student has at most one vote per post. The vote, the counters and the author's score change in one transaction.
- Joining a study group locks its row, so two students can't take the last place at the same time.

## Run it

You need Java 17 or newer, Node.js and Docker.

Start the database and the backend:

```bash
cd backend
docker compose up -d
./mvnw spring-boot:run
```

Start the frontend in a second terminal:

```bash
cd frontend
npm install
npm start
```

Open http://localhost:3000 and sign up, or log in with the demo user `johndoe` and the password `Password1!`.

The API documentation is at http://localhost:8081/swagger-ui.html.

### Settings

The defaults work for local development. These environment variables change them:

| Variable | Meaning |
| --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Database connection |
| `JWT_SECRET` | Key for signing tokens, at least 32 bytes. Without it, a random key is used and everyone has to log in again after a restart. |
| `FRONTEND_URL` | Address of the frontend that may call the API |
| `REACT_APP_API_URL` | Address of the API, used by the frontend |

Only admins can change subjects and lecturers. To make a user an admin, run this and log in again:

```sql
UPDATE "user" SET role = 'ADMIN' WHERE username = 'johndoe';
```

## Tests

```bash
cd backend && ./mvnw test
cd frontend && npm test
```

The backend tests start their own PostgreSQL in Docker.
