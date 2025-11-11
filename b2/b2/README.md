# Webhook SQL Runner (Spring Boot)

This app:
- Generates a webhook and access token on startup
- Picks a SQL query based on `regNo` parity (odd → Question 1, even → Question 2)
- Submits the `finalQuery` to the webhook with the JWT token in `Authorization`

No controllers trigger this flow; it runs automatically at startup via an `ApplicationRunner`.

## Configure
Edit `src/main/resources/application.properties`:
```
app.name=John Doe
app.regNo=REG12347
app.email=john@example.com
```
The app extracts the last two digits from `regNo` and decides which SQL to send:
- odd → `src/main/resources/queries/odd.sql`
- even → `src/main/resources/queries/even.sql`

Put your final SQL for the assigned question inside the appropriate file.

## Build
```
mvn clean package -DskipTests
```
The executable JAR will be at:
```
target/webhook-sql-runner-1.0.0.jar
``>

## Run
```
java -jar target/webhook-sql-runner-1.0.0.jar
```

## Endpoints used
- POST `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
- POST to the returned `webhook` URL (falls back to `https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA`)

Authorization header is set to the returned `accessToken`.

## Submission
Upload your public GitHub repo containing:
- Code
- Final JAR (put under `releases/` or attach build artifact)
- A RAW downloadable GitHub link to the JAR

Submit link per the hiring form instructions.


