# Pulse EWM Task Optimizer

## 1) What this project is

Pulse EWM Task Optimizer is a Java Spring Boot application that optimizes warehouse task execution order for SAP Extended Warehouse Management (EWM) scenarios.

It takes warehouse tasks as input, computes a priority score for each task, and returns an optimized queue so higher-impact tasks are executed earlier.

This project is currently built as:
- Backend API (Spring Boot)
- SAP Cloud SDK based connectivity configuration for OData destination/auth handling
- Local demo web page (for presentation) served by Spring Boot at /

---

## 2) EWM focus: how it maps to SAP EWM

The data model is aligned to SAP EWM Warehouse Task concepts and the OData service:
- SAP Service Name: /SCWM/R_WAREHOUSE_TASK_SRV
- Local model: WarehouseTask
- Key mapped task attributes:
  - WarehouseTask (task id)
  - WarehouseNumber
  - SourceStorageBin
  - DestinationStorageBin

Additional optimization attributes are included for planning logic:
- distanceToBin
- urgency
- computed priorityScore

### Why this is EWM-focused

In EWM operations, task sequencing directly affects:
- picker travel time
- response time for urgent handling units/orders
- throughput under workload peaks

This project specifically addresses those operational sequencing decisions by producing an optimized task queue rather than a raw list.

---

## 3) Problem it solves

### Operational problem

Typical warehouse queues are often processed in FIFO or manually reprioritized, which can cause:
- long travel paths
- delayed urgent picks/putaways
- lower labor productivity
- inconsistent task prioritization across shifts

### Solution provided here

The service applies a deterministic, explainable scoring formula:

Priority Score = (1 / Distance to Bin) * Urgency

Interpretation:
- lower distance increases score (faster task execution potential)
- higher urgency increases score (business criticality)
- final sorting pushes highest combined impact tasks to the top

This helps planners and operators execute tasks in a sequence that improves near-term operational efficiency.

---

## 4) How it works (end-to-end flow)

1. Input tasks are sent to POST /api/v1/optimized-queue.
2. For each task, the backend computes priorityScore.
3. Tasks are sorted in descending score order.
4. Optimized queue is returned as JSON.
5. Demo UI at / calls this API and displays sorted results.

---

## 5) Key components

- Model: src/main/java/com/pulse/ewm/model/WarehouseTask.java
- Optimization logic: src/main/java/com/pulse/ewm/service/OptimizationService.java
- REST API: src/main/java/com/pulse/ewm/controller/OptimizationController.java
- SAP Cloud SDK config: src/main/java/com/pulse/ewm/config/SapCloudSdkConfig.java
- Demo UI: src/main/resources/static/index.html
- Mock optimization test: src/test/java/com/pulse/ewm/service/OptimizationServiceMockTest.java

---

## 6) SAP Cloud SDK role in this project

The SAP Cloud SDK configuration provides destination-driven connectivity setup for SAP OData integration:
- destination lookup by configured name
- HTTP destination bean creation
- reusable OData client holder bean for service path/service name

For local execution, destination metadata can be supplied through the destinations environment variable.

---

## 7) API contract

### Endpoint
POST /api/v1/optimized-queue

### Request body (array)
[
  {
    "WarehouseTask": "WT-001",
    "WarehouseNumber": "1710",
    "SourceStorageBin": "SRC-001",
    "DestinationStorageBin": "DST-010",
    "distanceToBin": 8.5,
    "urgency": 7.0
  }
]

### Response body
Returns the same tasks ordered by optimization priority and includes priorityScore.

---

## 8) Demo and run steps

### Run tests
PowerShell:
& ".\\mvnw.cmd" test

### Run application
PowerShell:
$env:destinations='[{"name":"EWM_ODATA_DEST","url":"https://example.org","authentication":"NoAuthentication"}]'
& ".\\mvnw.cmd" spring-boot:run

### Open demo UI
http://localhost:8080/

### Frontend app
The UI is implemented in `frontend/` with React and Vite, and Maven builds it automatically into Spring Boot's static resources.

If you want to work on the UI directly:
PowerShell:
cd frontend
npm install
npm run dev

---

## 9) Business impact and expected benefit

This pattern helps warehouses by:
- improving task dispatch quality
- reducing avoidable travel in high-volume windows
- prioritizing urgent tasks consistently
- enabling explainable automation for supervisors

In larger implementations, this can feed RF flows, dashboarding, or orchestration layers that dispatch tasks to operators in real-time.

---

## 10) Current scope and next evolution

Current scope:
- score-based sorting service
- API + demo UI
- local mock validation

Recommended next steps for production:
- real-time fetch from SAP EWM OData service
- dynamic distance computation from bin graph/map
- configurable score weights by process type
- role-based UI (SAPUI5/Fiori) if required by enterprise UX standards
- monitoring and KPI tracking (travel distance, SLA adherence, throughput)
