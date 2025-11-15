Monitor Basic Vital Signs Architecture
======================================

Context
-------
MonitorMe must track the three “basic” vital signs (heart rate, blood pressure, temperature). Heart rate and blood pressure are mission-critical, while temperature is important but less time-sensitive. All three share alerting logic, emit data every five minutes of history, and store JSON data in the same document database cluster.

Granularity decision
--------------------
### Granularity disintegrators
- **Criticality isolation**: because heart rate and blood pressure must survive temperature outages, they cannot depend on a single monolith. Splitting the services removes temperature as a failure amplifier.
- **Ingestion heterogeneity**: 1 Hz (heart rate) vs 0.003 Hz (others) would force divergent scaling profiles. Independent services can resize resources and queues per workload.
- **Independent deployability**: threshold tweaks happen frequently for heart rate/blood pressure; releasing them without touching temperature reduces risk.

### Granularity integrators
- **Shared alert policy**: all three use identical alert rules and notifications.
- **Shared five-minute retention logic**: the circular buffer/rolling window logic is the same.
- **Shared persistence adapter**: the document database contract is uniform.

### Decision
Despite those integrators, disintegrators dominate because availability and scaling of the critical vital signs outweigh the benefits of a single deployment. Therefore we build **three separate microservices** that reuse a shared library for common code.

Shared library vs shared service
--------------------------------
Common alert code lives in `shared/basic-alerting-lib` rather than an additional microservice because:
1. **Latency** – Alert evaluation must happen inline with sensor ingestion. Local method calls avoid extra network hops and jitter.
2. **Blast radius** – A shared alert service would become another dependency that can fail and bring down all basic vital signs. A library keeps each service self-contained.
3. **Deployment agility** – Publishing a versioned library lets each service upgrade on its own schedule without having to coordinate runtime compatibility.

Choreography over orchestration
-------------------------------
Each service publishes events (`VitalSignReadingRecorded`, `VitalSignThresholdBreached`) onto a message bus. Notification adapters, audit services, or dashboards subscribe independently. We avoid a central orchestrator because:
- **Autonomy**: services make decisions locally and emit intents; no coordinator dictates the whole flow, keeping coupling low.
- **Resilience**: losing a single orchestrator instance would halt alerting. A distributed event bus can be clustered and monitored separately.
- **Scalability**: fan-out to new consumers (analytics, ML) happens by adding subscribers without modifying the producers.

Choreography is implemented in this sample via the `EventBus` interface (in-memory for local development). In production replace it with your streaming platform of choice.

Data retention
--------------
Each microservice keeps a rolling five-minute buffer implemented as a deque. On every reading:
1. Append new reading.
2. Remove readings older than five minutes.
3. Persist buffer to the document database as a JSON blob, keyed by patient id and vital sign.

Notification flow
-----------------
```
Sensor -> Vital-sign service -> AlertEvaluator -> EventBus(VitalSignThresholdBreached)
                                                              |
                                            NotificationAdapter subscribers
```
Subscribers are responsible for routing to cell phones or the nurse station, as configured per patient.

