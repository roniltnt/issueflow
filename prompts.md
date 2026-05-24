# AI & Agents Usage Documentation

**AI Model Used:** Google Gemini 3.1 Pro

## Usage Overview
Throughout the development of the IssueFlow backend, Gemini was utilized as a technical consultant and pair-programmer. The AI assisted in architecting robust business logic, debugging complex Spring Boot configurations, and ensuring comprehensive test coverage, while I maintained full control over the system architecture and implementation decisions.

## Key Interactions & Prompts

1. **Security & Architecture:**
    * *Prompt:* "I need to set up a stateless JWT authentication system in Spring Boot without causing circular dependencies between SecurityConfig and UserDetailsService."
    * *Outcome:* Guided the separation of authentication beans into an isolated `ApplicationConfig` class, adhering to Spring Security best practices.

2. **Data Integrity & Concurrency:**
    * *Prompt:* "How can I strictly prevent simultaneous updates on a Ticket entity by two different users?"
    * *Outcome:* Implemented JPA `@Version` for Optimistic Locking. This ensures data integrity by throwing an `ObjectOptimisticLockingFailureException` during concurrent updates, which is safely handled by the `GlobalExceptionHandler`.

3. **Complex Business Logic (Auto-Assignment):**
    * *Prompt:* "Write a query to calculate developer workload based on the count of non-DONE tickets in a specific project, ensuring ties are broken by the oldest registration ID."
    * *Outcome:* Designed a highly efficient `@Query` in `UserRepository` to calculate workloads directly at the database layer (via `WorkloadResponse` DTO), avoiding heavy in-memory processing.

4. **Testing Strategies:**
    * *Prompt:* "Help me configure an integration test for the AuthController using an isolated H2 in-memory database and a dedicated application-test.yaml profile."
    * *Outcome:* Established a clean testing environment using `@ActiveProfiles("test")`, preventing test data from polluting the main PostgreSQL development database.

## Accountability Statement
While AI was strategically used to accelerate development, troubleshoot errors, and brainstorm architectural solutions, all generated code was rigorously reviewed, tested, and integrated manually. I maintain full understanding and accountability for the system's constraints, logic, and overall behavior.