### Quick Cheat Sheet: How to Visualize What


* **Entry / Exit points** (HTTP request arrives, response sent, cron triggers) $\rightarrow$ Pill shape: `([Start])`
* **Actions / Logic steps** (Validate, transform, calculate) $\rightarrow$ Rectangle: `[Process Data]`
* **Branching / Checks** (`if/else`, auth checks, cache hit/miss) $\rightarrow$ Diamond: `{Is Valid?}`
* **Storage / Queues** (SQL, Redis, S3, Kafka/RabbitMQ) $\rightarrow$ Cylinder: `[(Database)]`
* **External Systems** (Stripe, Auth0, 3rd-party APIs) $\rightarrow$ Hexagon: `{{Stripe API}}`
* **Synchronous / Blocking flow** (Step B waits for Step A) $\rightarrow$ Solid arrow: `-->`
* **Asynchronous / Background flow** (Events, webhooks, queues) $\rightarrow$ Dotted arrow: `-.->`
* **Critical / Main "Happy Path"** $\rightarrow$ Thick arrow: `==>`
* **System Boundaries / Layers** (Frontend vs. Backend vs. Worker) $\rightarrow$ `subgraph` boxes

#### Example 1
```mermaid
flowchart TD
    Start([Incoming Request]) --> Validate{Valid Payload?}

    %% Branching paths
    Validate -->|No| Err400([Return 400 Bad Request])
    Validate -->|Yes| Cache[(Redis Cache)]

    Cache -->|Hit| FastReturn([Return Cached Data])
    Cache -->|Miss| Logic[Run Business Logic]

    Logic --> SaveDB[(Primary Database)]
    
    %% Async side-effect vs. main return
    SaveDB -.->|Async Event| Webhook{{Notify External Webhook}}
    SaveDB ==> Success([Return 200 OK])

    %% Color-coding makes flows scannable at a glance
    classDef error fill:#ffebee,stroke:#c62828,color:#b71c1c
    classDef storage fill:#e3f2fd,stroke:#1565c0,color:#0d47a1
    classDef external fill:#fff3e0,stroke:#ef6c00,color:#e65100

    class Err400 error
    class Cache,SaveDB storage
    class Webhook external
```

#### Example 2
```mermaid
stateDiagram-v2
    [*] --> Booting : App Start

    Booting --> Ready : Config & DB Connected
    Booting --> Crashed : Fatal Startup Error

    %% Nested states group everything that happens while "Ready"
    state Ready {
        [*] --> Idle
        Idle --> Processing : Job Received
        Processing --> Idle : Success
        Processing --> Retrying : Transient Error
        Retrying --> Processing : Backoff Timer Elapsed
        Retrying --> Idle : Max Retries (Log & Drop)
    }

    Ready --> ShuttingDown : SIGTERM / Stop Signal
    ShuttingDown --> [*] : Connections Closed
    Crashed --> [*]

    note right of Ready
        App stays in this loop
        until shutdown or crash
    end note
```
#### Example 3

```mermaid
flowchart LR
    subgraph Frontend ["Client / UI"]
        UI([User Clicks Checkout])
    end

    subgraph API ["Backend API"]
        Auth[Auth Middleware] --> Controller[Order Controller]
        Controller --> DB[(Orders DB)]
        Controller -.->|Publish Event| Queue[(Message Queue)]
    end

    subgraph Worker ["Background Worker"]
        Consumer[Email Worker] --> Mailer{{SendGrid API}}
    end

    %% Connections across boundaries
    UI -->|HTTPS POST| Auth
    Queue -.->|Pull Job| Consumer
```