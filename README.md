MonitorMe – Basic Vital Signs Services
======================================

This project captures a reference implementation for the **Monitor Basic Vital Signs** capability within StayHealthy's MonitorMe platform.

Key decisions
-------------
- **Separate microservices**: heart-rate, blood-pressure, and temperature run independently to keep the two critical streams (heart-rate and blood-pressure) online even if temperature fails, and to scale heterogeneous ingestion rates (1 Hz vs 0.003 Hz).
- **Shared library over shared service**: the common alerting policy code is packaged as `shared/basic-alerting-lib`. Reusing compiled code avoids the network hop, extra deployment surface, and cascading failures that a shared service would introduce, while still ensuring a single source of truth.
- **Choreography**: services emit domain events (e.g., `VitalSignBreached`) onto the messaging fabric; subscribers such as notification adapters react without a central orchestrator. This keeps each vital-sign service autonomous and prevents the alert bus from becoming a single point of failure.

Structure
---------
- `services/<vital-sign>-service`: lightweight microservice entry points with in-memory five-minute buffers and JSON persistence adapters.
- `shared/basic-alerting-lib`: shared alert policy enforcement + notification utilities.
- `docs/monitor_basic_vital_signs.md`: architecture notes, trade-offs, and message choreography.

Running locally
---------------
Each microservice exposes a `main` method for local simulation. Use your IDE to run, for example, `HeartRateServiceApp`. The services publish events to the in-memory `EventBus` (a stand-in for Kafka/RabbitMQ). Replace the event bus with your production messaging technology during deployment.

