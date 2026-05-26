# Assignment 2 Report: ADD 3.0 Design of the Hotel Pricing System

## Group Selection

- Way of completing the assignment: Single-agent
- LLM used: Qwen3-Max
- Implementation framework: Spring AI Alibaba with DashScope
- Case study: Hotel Pricing System

## I. Output Results of ADD

### ADD Step 1: Review Inputs

#### Design Purpose

The Hotel Pricing System is a greenfield development project. It replaces an existing system and requires initial architectural decisions that support construction from scratch.

#### Primary Functionality

| Use Case | Architectural Meaning |
| --- | --- |
| HPS-1: Log In | Users log in through the front end and are authorized only for permitted hotels and functions. |
| HPS-2: Change Prices | Authorized users simulate and apply base or fixed rate changes, calculate derived prices, publish them for queries, and send them to the Channel Management System. |
| HPS-3: Query Prices | Users and external systems query hotel prices through the UI or query API. |
| HPS-4: Manage Hotels | Administrators manage hotel tax rates, rates, and room types. |
| HPS-5: Manage Rates | Administrators manage rate definitions and calculation rules. |
| HPS-6: Manage Users | Administrators manage user permissions. |

#### Quality Attribute Drivers

The main architectural drivers are QA-1 Performance, QA-2 Reliability, QA-3 Availability, QA-4 Scalability, QA-5 Security, QA-6 Modifiability, QA-7 Deployability, QA-8 Monitorability, and QA-9 Testability. The high-priority and high-difficulty drivers are especially important for the initial architecture: price publication performance, reliable delivery of price changes, pricing query availability, and query scalability.

#### Architectural Concerns

The design must establish an initial system structure, leverage the team's knowledge of Java technologies, Angular, and Kafka, allocate work to team members, avoid technical debt, and set up continuous deployment infrastructure.

#### Constraints

The system must support browser-based access across platforms, use a cloud provider identity service, host resources in the cloud, use the company's proprietary Git-based platform, deliver an MVP in at most two months and the full initial release in six months, initially interact with existing systems through REST APIs, support future protocol changes, and favor a cloud-native approach.

#### Fixed Iteration Plan

1. Iteration 1: Establishing an Overall System Structure
2. Iteration 2: Identifying Structures to Support Primary Functionality
3. Iteration 3: Addressing Reliability and Availability Quality Attributes
4. Iteration 4: Addressing Development and Operations

### Iteration 1: Establishing an Overall System Structure

#### ADD Step 2:

Selected drivers:

- CRN-1: Establish an overall initial system structure.
- CON-6: Favor a cloud-native approach.
- CRN-2: Leverage the team's knowledge of Java technologies, Angular, and Kafka.
- CON-5: Interact initially through REST APIs and allow future protocol support.

The goal of this iteration is to define a coarse-grained initial structure for the greenfield system.

#### ADD Step 3:

The refined element is the system as a whole. Because this is greenfield development, the system is decomposed into top-level elements that separate user access, request routing, authentication, pricing, and configuration responsibilities.

#### ADD Step 4:

The selected design concept is a cloud-native modular architecture with service decomposition. This concept supports CON-6, allows Java-based backend elements and an Angular frontend per CRN-2, and leaves room for REST-based and future protocol-based integration per CON-5.

Rejected alternatives:

- A single monolithic structure would make future protocol evolution and separate team allocation harder.
- A structure centered only on browser UI and one backend component would not provide enough separation for the pricing, configuration, and authentication responsibilities.

#### ADD Step 5:

| Element | Responsibility | Interface or Interaction |
| --- | --- | --- |
| Web Frontend | Provide browser-based access for users across supported platforms. | Interacts with the API Gateway. |
| API Gateway | Provide a unified entry point for UI and external requests. | Routes requests to internal elements. |
| User and Authentication Service | Support login and permission checks using the cloud provider identity service. | Interacts with the identity service and provides authorization results. |
| Pricing Service | Support price changes, simulations, calculations, publication, and price queries. | Uses configuration data and publishes price changes. |
| Configuration Service | Manage hotel information, room types, tax rates, rates, and calculation rules. | Provides hotel and rate configuration to pricing logic. |

#### ADD Step 6:

```mermaid
graph TD
    A[Web Browser] --> B[API Gateway]
    B --> C[User and Authentication Service]
    B --> D[Pricing Service]
    B --> E[Configuration Service]
    C --> F[Cloud Provider Identity Service]
    D --> G[Channel Management System]
```

Key decisions:

- The Web Frontend satisfies CON-1.
- The API Gateway supports CON-5 by separating external access from internal elements.
- The User and Authentication Service satisfies HPS-1, HPS-6, QA-5, and CON-2.
- The Pricing Service is separated from the Configuration Service to isolate price-changing and price-querying behavior from hotel and rate metadata.

#### ADD Step 7:

The iteration goal is achieved. The design establishes an overall structure aligned with CRN-1, CON-6, CRN-2, and CON-5. More detailed reliability, availability, development, and operations concerns are intentionally deferred to later iterations.

### Iteration 2: Identifying Structures to Support Primary Functionality

#### ADD Step 2:

Selected drivers:

- HPS-1 through HPS-6 as the primary functionality drivers.
- CRN-2, because the structure should use team knowledge of Java, Angular, and Kafka.
- CON-5, because existing systems are initially reached through REST APIs and future protocol support may be needed.
- CON-6, because the system should favor a cloud-native approach.

The goal is to map all primary use cases to architectural elements and responsibilities.

#### ADD Step 3:

The refined element is the system structure from Iteration 1. The focus is on assigning use cases to architectural elements and identifying the main interactions needed to realize the primary functionality.

#### ADD Step 4:

The selected design concept remains modular service decomposition. It is refined by aligning each service boundary with a set of use cases:

- Authentication and user permissions are grouped together.
- Price changes, simulations, calculations, publication, and queries are assigned to pricing.
- Hotel and rate management are assigned to configuration.

This concept supports use-case coverage while maintaining separation of concerns.

#### ADD Step 5:

| Element | Responsibilities | Covered Use Cases |
| --- | --- | --- |
| Web Frontend | Login UI, price change UI, query UI, hotel/rate/user management UI. | HPS-1 to HPS-6 |
| API Gateway | Route UI and external API requests to the correct internal element. | HPS-1 to HPS-6 |
| User and Authentication Service | Validate user credentials with the cloud identity service and manage permissions. | HPS-1, HPS-6 |
| Pricing Service | Simulate price changes, apply base or fixed rate changes, calculate derived prices, publish prices, and answer price queries. | HPS-2, HPS-3 |
| Configuration Service | Manage hotel information, tax rates, room types, rate definitions, and calculation rules. | HPS-4, HPS-5 |

#### ADD Step 6:

```mermaid
graph TD
    A[Web Frontend] --> B[API Gateway]
    X[External System] --> B
    B --> C[User and Authentication Service]
    B --> D[Pricing Service]
    B --> E[Configuration Service]
    C --> F[Cloud Provider Identity Service]
    D --> E
    D --> G[Channel Management System]
```

Key decisions:

- HPS-1 and HPS-6 are allocated to the User and Authentication Service because both concern credentials, authorization, and permissions.
- HPS-2 and HPS-3 are allocated to the Pricing Service because both depend on current and changed price data.
- HPS-4 and HPS-5 are allocated to the Configuration Service because both manage hotel and rate definitions used by pricing.
- The API Gateway keeps the external interface separate from internal implementation choices, supporting CON-5.

#### ADD Step 7:

The iteration goal is achieved. Every primary use case is mapped to at least one architectural element, and the resulting structure remains consistent with the overall system structure from Iteration 1.

### Iteration 3: Addressing Reliability and Availability Quality Attributes

#### ADD Step 2:

Selected drivers:

- QA-2: 100 percent of price changes must be published successfully, available for query, and received by the Channel Management System.
- QA-3: Pricing query uptime SLA must be 99.9 percent outside maintenance windows.
- CRN-2: Kafka is part of the team's known technology set.
- CON-6: A cloud-native approach should be favored.

The goal is to refine the pricing-related structure to support reliable price publication and available price querying.

#### ADD Step 3:

Refined elements:

- Pricing Service, because it handles price changes and price queries.
- Price publication responsibility, because HPS-2 requires changed prices to be pushed to the Channel Management System and become available for query.
- API Gateway, because it is the external entry point for user and external-system requests.

#### ADD Step 4:

Selected design concepts:

- Durable price-change event publication using Kafka, supported by CRN-2.
- A dedicated price publication responsibility that delivers accepted price changes to the Channel Management System and records delivery status.
- Restartable and replicated deployment units, aligned with CON-6, to support availability.
- Health status reporting for deployed elements so unavailable instances can be detected and traffic can avoid them.

Rejected alternatives:

- Directly relying only on synchronous calls to the Channel Management System risks losing publication intent when the external system is unavailable.
- Keeping all pricing and publication responsibilities in a single non-restartable unit weakens availability and recovery.

#### ADD Step 5:

| Element | Responsibility | Interface or Interaction |
| --- | --- | --- |
| Pricing Service | Validate price-change requests, calculate changed prices, make changed prices queryable, and create a durable publication event. | Receives price-change and price-query requests through the API Gateway. |
| Price Publisher | Consume durable price-change events and deliver them to the Channel Management System until delivery succeeds. | Reads Kafka events and calls the Channel Management System through its existing integration interface. |
| API Gateway | Route requests only to available internal elements and provide a stable external entry point. | Receives UI and API requests. |
| Kafka-based Event Channel | Preserve accepted price-change publication intent. | Connects Pricing Service and Price Publisher. |

#### ADD Step 6:

```mermaid
graph LR
    A[Web Frontend or External System] --> B[API Gateway]
    B --> C[Pricing Service]
    C --> D[Kafka Event Channel]
    D --> E[Price Publisher]
    E --> F[Channel Management System]
    C --> G[Queryable Price Data]
    B --> G
```

Key decisions:

- Kafka is used because CRN-2 explicitly identifies Kafka as part of the team's knowledge.
- A separate Price Publisher is introduced to isolate publication reliability from request handling and to support QA-2.
- Query access remains behind the API Gateway to support a stable external entry point and QA-3.
- Deployment units should be restartable and replicable to support cloud-native availability under CON-6.

#### ADD Step 7:

The iteration goal is achieved. QA-2 is addressed by preserving price-change publication intent in a durable Kafka event channel and assigning delivery responsibility to the Price Publisher. QA-3 is addressed by keeping query access behind a stable entry point and supporting restartable, replicated deployment units. Detailed performance and scalability refinements remain outside this iteration's stated goal.

### Iteration 4: Addressing Development and Operations

#### ADD Step 2:

Selected drivers:

- QA-7: The application can move between nonproduction environments without code changes.
- QA-8: Operators can collect measures for price publication performance and reliability.
- QA-9: The system and its elements support integration testing independently of external systems.
- CRN-3: Allocate work to development team members.
- CRN-5: Set up continuous deployment infrastructure.
- CON-3: Code is hosted on the company's proprietary Git-based platform.
- CON-4: MVP in at most two months and full initial release in six months.
- CON-6: Favor a cloud-native approach.

The goal is to refine the architecture with development, deployment, monitoring, and testing support.

#### ADD Step 3:

Refined elements:

- The system as a whole, because deployability, monitorability, and testability are cross-cutting.
- All functional modules, because each module must be deployable, observable, and independently testable.
- Development and deployment infrastructure, because CRN-5 and CON-3 directly require repository-based delivery support.

#### ADD Step 4:

Selected design concepts:

- Externalized configuration, so environment-specific settings are supplied outside code.
- Embedded observability, so modules emit data needed to measure publication performance and reliability.
- Configurable test doubles, so external systems can be replaced during integration testing.
- Repository-driven CI/CD, so code and delivery definitions are managed through the required Git-based platform.
- Module ownership, so team members can work on bounded parts of the system in parallel.

Rejected alternatives:

- Hardcoded environment values violate QA-7.
- Manual-only deployment conflicts with CRN-5 and the delivery schedule in CON-4.
- Integration tests that depend directly on external systems conflict with QA-9.

#### ADD Step 5:

| Concern | Responsibility Allocation | Interface or Interaction |
| --- | --- | --- |
| Deployability | Each module reads environment-specific configuration from outside the code. | Deployment supplies configuration values. |
| Monitorability | Pricing and publication elements emit measurements for publication latency, success, and failure. | Operators collect the emitted measures. |
| Testability | Each module can run integration tests with configurable substitutes for external dependencies. | Test configuration replaces the cloud identity service and Channel Management System. |
| Continuous deployment | The repository contains build, test, and deployment definitions. | Repository changes trigger the delivery process. |
| Team allocation | Module boundaries map to work packages for team members. | Team members own modules and interfaces. |

#### ADD Step 6:

```mermaid
graph LR
    A[Git Repository] --> B[CI/CD Pipeline]
    B --> C[Deployed System]
    C --> D[Functional Modules]
    D --> E[External Configuration]
    D --> F[Observability Data]
    G[Test Environment] --> H[Mock External Dependencies]
    H --> D
    F --> I[Operational Measurement]
```

Key decisions:

- Externalized configuration satisfies QA-7 and supports movement between nonproduction environments.
- Observability data satisfies QA-8 by allowing publication performance and reliability measures to be collected.
- Mock external dependencies satisfy QA-9 by supporting integration tests independent of external systems.
- Repository-driven CI/CD satisfies CRN-5 and CON-3, and supports the delivery timeline in CON-4.
- Module ownership supports CRN-3.

#### ADD Step 7:

The iteration goal is achieved. The design provides deployability, monitorability, testability, continuous delivery support, and team allocation while staying consistent with the previous iterations.

## II. Interaction Cost Analysis

| Item | Value |
| --- | --- |
| The way of completing the assignment | Single-agent: sequential reasoning plus self-reflection |
| The LLM used | Qwen3-Max |
| Framework used in source code | Spring AI Alibaba with DashScope |
| Number of Human Interactions (turns) | 1 human setup/run interaction; 13 recorded agent-to-LLM turns in the complete conversation log |
| Token Consumption (K tokens) | Estimated 41.12 K tokens |
| Estimated input tokens | 25.97 K tokens |
| Estimated output tokens | 15.15 K tokens |
| Time Cost (min) | Approximately 7.20 minutes |

The token values are estimated by the source code from the stored prompts and responses. For exact accounting, the final submission can use the DashScope or Bailian usage record for the same run.

## III. Individual Reflection

### 1. Problems Encountered and Solutions Adopted

1. The assignment required a single-agent approach rather than direct LLM interaction. The solution was to implement a Spring Boot command-line application that executes a fixed sequence of ADD tasks and records every LLM interaction.
2. The project had to use Spring AI Alibaba. The solution was to use the Spring AI Alibaba DashScope integration and configure Qwen3-Max as the chat model.
3. To avoid polluting the local development environment, Docker was used. The project provides a Dockerfile and Docker Compose services for development, testing, and running the agent.
4. A dependency coordinate issue appeared during the first Maven run. The Spring AI Alibaba BOM was corrected to `spring-ai-alibaba-extensions-bom` version `1.1.2.2`.
5. Spring Boot initially attempted to start as a reactive web application. Since the agent is a command-line workflow, `spring.main.web-application-type=none` was added.
6. Some generated architectural descriptions were too implementation-specific. The report version keeps the decisions aligned with the provided drivers and uses only details supported by the assignment input.

### 2. Personal Contributions to the Group Work

| Name (Chinese) | Contributions |
| --- | --- |
| [Student 1 Chinese Name] | Implemented the Spring AI Alibaba single-agent source code, Docker development environment, and logging workflow. |
| [Student 2 Chinese Name] | Reviewed the ADD 3.0 outputs, checked consistency with the assignment constraints, and refined the report wording. |
| [Student 3 Chinese Name] | Organized the final deliverables, verified the conversation log and interaction cost analysis, and prepared the submission package. |
