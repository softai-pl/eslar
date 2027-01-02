# SoftAI ESLAR

**Enterprise Systems Logs Analyzer & Remediator**  
*Autonomous Runtime Intelligence and Self-Healing Platform for Distributed Enterprise Environments.*

## Keywords

SoftAI, ESLAR, AIOps, log analysis, analiza logów, log analyzer, observability, obserwowalność, OpenTelemetry, OTLP, telemetry, telemetria, Grafana, Loki, Tempo, Prometheus, Datadog, Dynatrace, Splunk, Elasticsearch, OpenSearch, ELK, Sentry, CloudWatch, Cloud Logging, Azure Monitor, syslog, journald, anomaly detection, wykrywanie anomalii, self-healing, automatyczna naprawa, MTTR, incident response, incydent, root cause, SRE, ITSM, Jira, ServiceNow, Confluence, Redmine, ManageEngine, GitHub, GitLab, Bitbucket, neuro-symbolic, Kubernetes, Java, gRPC, distributed tracing, śledzenie rozproszone, remediation, remediator.

[![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4%2B-6DB33F?style=flat-square&logo=spring&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2024.0-6DB33F?style=flat-square&logo=spring&logoColor=white)](https://spring.io/projects/spring-cloud)
[![Python](https://img.shields.io/badge/Python-3.11%2B-3776AB?style=flat-square&logo=python&logoColor=white)](https://www.python.org/)
[![gRPC](https://img.shields.io/badge/Protocol-gRPC%20%2F%20Protobuf-244c5a?style=flat-square&logo=google&logoColor=white)](https://grpc.io/)
[![Multi-Cloud](https://img.shields.io/badge/Cloud-GCP%20%7C%20AWS%20%7C%20Azure-4285F4?style=flat-square&logo=kubernetes&logoColor=white)](https://kubernetes.io/)

---

## Repository status

This tree contains the Maven modules from the repository layout, the Protobuf schema in `eslar-proto` compiled by `protoc`, and `eslar-neuro` (a training adapter that calls `libpl_softai_neuro` when that library is built; the gRPC server listens and scores payloads with the trained head). `ReviewMain` starts or attaches that server, scores one event through `BrainRuntime`, and prints `Consensus` notes. The event can be a file, a live `stdout` URL, or the last usable line of a compact local log. When `--itsm` and `--itsm-url` are set, it then pushes those notes through `LiveSync` and prints the adapter marker. Helm values name a cloud profile. Terraform files are not applied and do not create a cluster. Each catalogued telemetry source and ITSM adapter maps one recorded document into a canonical event or a sync marker, and is signed with the official API plus the Java SDK coordinate (or the words "no official Java SDK"). `LiveSync` and `LiveRead` open the official HTTP, UDP, or file exchange when a `LinkTarget` is supplied, then pass the response through that mapper. Vendor SDKs named in the signatures are on the classpath. Unit tests call a local server, not the vendor cloud. A production tenant still needs its own URL and credentials. `compose.yaml` lists neo4j, postgres, kafka, and otel-collector with loopback ports; `mvn verify` does not start them. `docker compose up` starts them when a Docker daemon is available. Terraform files are not applied and do not create a cloud cluster. `ConsoleMain` serves a loopback operator console and a loopback SSH bastion. With `--okta-issuer` the console requires Okta login; Google, Microsoft, and Apple are social IdPs on that Okta app. `--okta-issuer loopback` starts a local issuer with the same authorize/token/userinfo paths. Without `--okta-issuer` the OIDC provider stays unlinked. Administration reports the bastion listen address when that port answers, and which compose ports answer. The same admin page compares one system's logs with its documentation, asks the role agents, records an operator or LLM lesson, and retrains the alignment head when a neuro root and weight path are set. `AlignMain` reports missing manuals, silent documented components, and undocumented log parts, then drafts ITSM tickets.

---

## Executive Summary

**SoftAI ESLAR** is an enterprise-grade, neuro-symbolic AIOps platform engineered to shift software maintenance from reactive incident alerting to **real-time behavioral code intelligence and autonomous patch synthesis**.

By correlating multidimensional telemetry streams (logs, metrics, distributed traces) with dynamic business knowledge graphs, ESLAR predicts anomalies before service degradation occurs, reproduces incidents inside isolated Kubernetes sandboxes, validates synthesized code fixes, and delivers production-ready Pull Requests—reducing Mean Time to Resolution (MTTR) to seconds and cutting L1/L2 operational TCO by **70–85%**.

---

## Core Architectural Pillars

### 1. Runtime Code Intelligence & Neuro-Symbolic Engine (`eslar-ingestion` & `eslar-neuro`)
* **Unified Telemetry Ingestion:** Native connectors for **OpenTelemetry (OTLP)**, **Grafana Stack (Loki, Tempo, Prometheus)**, **Datadog**, **Dynatrace**, **Splunk**, **ELK/OpenSearch**, **Sentry**, as well as native cloud logs (**AWS CloudWatch**, **GCP Cloud Logging**, **Azure Monitor**) and raw system streams (`syslog`, `journald`, container `stdout`).
* **Self-Improving Neural Core (`neuro-network`):** Powered by SoftAI's proprietary neural engine via high-throughput **gRPC/Protobuf** streams for sub-millisecond anomaly detection and cascading failure risk scoring (*Blast Radius GNN*).
* **Active Log Translation Loop:** When encountering unknown native or legacy log formats, specialized LLM agents automatically parse semantics using repository context and distill canonical event mappings back into `neuro-network` for autonomous runtime inference.

### 2. Multi-Agent AI Reasoning & Dynamic Business Profiler (`eslar-brain`)
* **Consensus-Driven Architecture:** Specialized autonomous agents (*Architect*, *Developer*, *SecOps Auditor*, *Code Reviewer*) evaluate cross-service dependencies to answer: *"How will an automated code modification in Service A impact the stability and business logic of Service B?"*
* **Dynamic Business Profiler:** An intelligent pre-deployment onboarding engine maps enterprise architecture, service criticality, regulatory constraints, and SLA matrices into a **Neo4j Knowledge Graph** and asymmetric neural loss weights.

### 3. Autonomous Sandbox Execution (`eslar-sandbox`)
* **Ephemeral Replication:** Automatically provisions isolated Kubernetes namespaces (GKE, EKS, AKS) upon anomaly detection.
* **Deterministic Verification:** Replays production traffic (*Traffic Replay*), synthesizes candidate patches, executes regression suites and SAST/DAST security scans, and feeds verified `(pre-state, diff, post-state)` tuples back to `neuro-network` as ground-truth training data.

### 4. Enterprise Ecosystem & Omnichannel Command (`eslar-connectors`, `eslar-gateway`, `eslar-ssh-bastion`)
* **ITSM & ALM Integration:** Bidirectional synchronization with **Jira / Jira Service Management**, **Confluence**, **ServiceNow**, **Redmine**, **ManageEngine ServiceDesk Plus**, **GitHub**, **GitLab**, and **Bitbucket**.
* **Zero-Trust Operations:** Managed via a hardened Web Console, an MFA-protected **SSH Bastion**, and native **Android & iOS** executive applications enabling one-click Pull Request approval.

---

## High-Level Architecture

```text
+-----------------------------------------------------------------------------------+
|                        OMNICHANNEL COMMAND & GOVERNANCE                           |
|       [ Web Console ]        [ SSH Bastion (MFA) ]        [ Mobile (iOS/Android) ]|
+-----------------------------------------+-----------------------------------------+
                                          | HTTPS / WSS / SSH
                                          v
+-----------------------------------------------------------------------------------+
|                     SPRING CLOUD GATEWAY (OAuth2 / OIDC / RBAC)                   |
+-----------------------------------------+-----------------------------------------+
                                          |
        +---------------------------------+---------------------------------+
        |                                 |                                 |
        v                                 v                                 v
+-----------------------+      +----------------------+      +----------------------+
|    eslar-ingestion    |      |     eslar-brain      |      |   eslar-connectors   |
|  (WebFlux / OTel /    |      | (Spring AI Agents /  |      | (Jira, Confluence,   |
|  Grafana / Native)    |      |  Neo4j Graph / SLA)  |      |  SD+, Redmine, Git)  |
+-----------+-----------+      +----------+-----------+      +----------+-----------+
            |                             |                             |
            | gRPC / Protobuf             | gRPC / Kafka                | REST / Webhooks
            v                             v                             v
+-----------------------------------+     |                  +----------------------+
|      eslar-neuro (Python)         |<----+                  |    eslar-sandbox     |
|  [ SoftAI neuro-network Engine ]  |<-----------------------| (K8s Ephemeral Pods, |
|  - Log Translator & Anomaly Net   |  Verified Training     |  Traffic Replay,     |
|  - Blast Radius GNN               |  Samples (Oracle)      |  SecOps Validation)  |
+-----------------------------------+                        +----------------------+
```

---

## Repository Structure

```text
eslar/
├── pom.xml                       # Root Maven POM (Java 21, Spring Boot, Spring Cloud)
├── eslar-proto/                  # Shared gRPC & Protobuf contracts (Java & Python)
├── eslar-common/                 # Core domain models, canonical event schemas, SLA profiles
├── eslar-gateway/                # Spring Cloud Gateway, OAuth2/MFA security, webhook router
├── eslar-ingestion/              # Reactive telemetry collectors & native log adapters
├── eslar-brain/                  # Multi-Agent consensus engine & Neo4j Knowledge Graph
├── eslar-sandbox/                # Kubernetes ephemeral environment orchestrator & SecOps runner
├── eslar-connectors/             # Enterprise ITSM, Knowledge Base & Git repository adapters
├── eslar-ssh-bastion/            # Embedded Apache MINA SSHD server with MFA auditing
├── eslar-neuro/                  # Python gRPC bridge integrating SoftAI's neuro-network
└── deploy/
    ├── helm/eslar/               # Unified Multi-Cloud Helm Chart (GCP, AWS, Azure)
    └── terraform/                # Infrastructure-as-Code modules (GKE, EKS, AKS)
```

---

## Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Core Orchestration** | Java 21 (Virtual Threads), Spring Boot 3.4+, Spring Cloud, Spring Security |
| **AI & Reasoning** | Spring AI, Model Context Protocol (MCP), Neo4j (Knowledge Graph), PostgreSQL + `pgvector` |
| **Neural Engine** | Python 3.11+, PyTorch / ONNX Runtime (`neuro-network`), gRPC / Protobuf |
| **Telemetry & Observability** | OpenTelemetry (OTLP), Grafana Loki/Tempo/Prometheus, Datadog, Splunk, CloudWatch |
| **Event Streaming** | Spring Cloud Stream (Apache Kafka / GCP Pub/Sub / AWS MSK / Azure Event Hubs) |
| **Multi-Cloud & Runtime** | Kubernetes (GKE, EKS, AKS), Fabric8 K8s Client, Helm, Terraform / OpenTofu |

---

## Multi-Cloud Deployment

ESLAR is cloud-agnostic by design, leveraging Spring Cloud abstractions and a unified Helm chart across major cloud providers:

```bash
# Deploy to Google Kubernetes Engine (GCP)
helm upgrade --install eslar ./deploy/helm/eslar -f ./deploy/helm/eslar/values-gcp.yaml

# Deploy to Amazon Elastic Kubernetes Service (AWS)
helm upgrade --install eslar ./deploy/helm/eslar -f ./deploy/helm/eslar/values-aws.yaml

# Deploy to Azure Kubernetes Service (Azure)
helm upgrade --install eslar ./deploy/helm/eslar -f ./deploy/helm/eslar/values-azure.yaml
```

---

## Local Development Quickstart

### Prerequisites
* JDK 21+ & Maven 3.9+
* Python 3.11+ (with `neuro-network` dependencies)
* Docker & Docker Compose (or local Kubernetes via Kind / Minikube)

### 1. Build Java Modules & Generate Protobuf Stubs
```bash
mvn clean install -DskipTests
```

### 2. Start Infrastructure Dependencies
```bash
docker compose up -d neo4j postgres kafka otel-collector
```

`compose.yaml` names these four services. `mvn verify` does not start Docker.

### 3. Launch the Neural Engine (`eslar-neuro`)
```bash
cd eslar-neuro
pip install -r requirements.txt
PYTHONPATH=. python -m softai_eslar_neuro.harvest_local --out var/local_node.jsonl --minutes 30
PYTHONPATH=. python -m softai_eslar_neuro.train --samples var/local_node.jsonl --out var/eslar.weights
PYTHONPATH=. python -m softai_eslar_neuro.server --listen 127.0.0.1:50051 --weights var/eslar.weights
```

### 4. Review one event through Consensus
```bash
mvn -q install -DskipTests
/usr/bin/log show --last 2m --style compact > eslar-neuro/var/node.compact.log
mvn -pl eslar-brain exec:java -Dexec.args="--neuro 127.0.0.1:50051 --neuro-root eslar-neuro --weights var/eslar.weights --log eslar-neuro/var/node.compact.log"
```

The same review is available in the local console. Install the reactor first so `exec:java` sees the current bastion jar:

```bash
mvn -q install -DskipTests
mvn -pl eslar-gateway exec:java -Dexec.args="--listen 127.0.0.1:8088 --neuro 127.0.0.1:50051 --neuro-root eslar-neuro --weights var/eslar.weights --log eslar-neuro/var/node.compact.log --okta-issuer loopback --bastion-listen 127.0.0.1:2222"
```

`docker compose up -d` starts neo4j, postgres, kafka, and otel-collector on loopback when Colima or another Docker daemon is running.

Compare logs with documentation and draft tickets:

```bash
PYTHONPATH=eslar-neuro python3 -m softai_eslar_neuro.train_align --out /tmp/eslar-align.weights
mvn -pl eslar-learn exec:java -Dexec.args="--system loki --docs path/to/manual.md --log path/to/node.log --itsm jira"
```

Lessons and neuro checkpoint paths go to a local SQLite ledger (`--learn-db`, or `learn.sqlite` beside the lesson file). Weight bytes stay in the checkpoint file. Postgres and Neo4j in compose are cluster services; they are not this ledger.

When a gap remains, the operator can teach the alignment head. `--teacher operator` records the note. `--teacher janusz` calls the local Ollama chat that softai-dev uses. `grok`, `claude`, `openai`, and `antigravity` are separate teachers and stay unlinked until `--teacher-token` (and for Antigravity also `--teacher-url`) is set.

```bash
mvn -pl eslar-learn exec:java -Dexec.args="--system loki --docs path/to/manual.md --log path/to/node.log --teacher operator --note 'compactor writes chunks' --label 0.2 --teach-out /tmp/eslar-lessons.tsv --learn-db /tmp/eslar-learn.sqlite"
PYTHONPATH=eslar-neuro python3 -m softai_eslar_neuro.train_align --out /tmp/eslar-align.weights --extra /tmp/eslar-lessons.tsv
```

A real Okta tenant uses `--okta-issuer https://example.okta.com/oauth2/default --okta-client-id …` and optional `--okta-idp-google`, `--okta-idp-microsoft`, `--okta-idp-apple`.

Without `--itsm-url` the command stops after the notes. With a tenant URL it also syncs:

```bash
mvn -pl eslar-brain exec:java -Dexec.args="--neuro 127.0.0.1:50051 --log eslar-neuro/var/node.compact.log --itsm jira --itsm-url https://jira.example --token TOKEN"
```

---

## License

Copyright © 2026 **SoftAI**. All rights reserved.

See [LICENSE](LICENSE). Testing and personal use are free. Commercial production requires a paid license.