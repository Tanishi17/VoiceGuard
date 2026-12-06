# AI Assistance Log – VoiceGuard

AI assistance was used as a development aid during the implementation and verification of VoiceGuard.

## Areas Where AI Assistance Was Used

1. **Project setup:** Guidance on Spring Boot project structure, Maven dependencies, PostgreSQL configuration, and Docker Compose setup.

2. **Implementation support:** Assistance with reviewing and refining Java code for call-record management, safety detection rules, REST controllers, repositories, DTOs, and dashboard metrics.

3. **Debugging:** Help diagnosing compilation issues, application startup problems, database connectivity, Docker configuration, and API errors.

4. **Testing:** Suggestions for safety-detection test cases, edge cases, input validation, and duplicate-violation checks.

5. **Documentation:** Assistance preparing the README, technical submission, setup instructions, and performance benchmark description.

## Human Verification and Responsibility

The developer reviewed and integrated the suggested changes, executed the application locally and through Docker Compose, tested REST API endpoints, and ran the automated test suite.

The reported test results and benchmark figures are based on actual executions during development.

## Scope and Limitations

AI assistance was used for guidance, code review, debugging, and documentation. The final implementation remains a prototype using keyword-based safety detection. AI assistance does not imply that the system has been independently audited or certified for production safety.

## AI Engine, Tools, and Flawed AI Suggestion

**AI engine used:** OpenAI ChatGPT (GPT-6).

**Development tools:** Visual Studio Code, Maven, Java, Spring Boot, PostgreSQL, and Docker Desktop.

**Example of an AI-generated issue:** During test setup, an AI suggestion used an outdated `@DataJpaTest` import path that was incompatible with the Spring Boot 4 project configuration.

**Diagnosis and correction:** The compilation/import error exposed the mismatch. The import was corrected to `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest`, and the test suite was executed again to verify the correction.

The developer validated the resulting implementation through compilation, automated tests, Docker execution, and API checks.