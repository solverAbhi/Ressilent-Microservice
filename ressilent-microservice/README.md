# Resilient Microservices Gateway (Spring Boot)

Java/Spring Cloud Gateway implementation with resilience, security, rate-limiting, observability, local Docker stack, and Kubernetes-ready manifests.

## Run locally

1. Build jar:
   - `./mvnw clean package` or `mvn clean package`
2. Start stack:
   - `docker compose up --build`
3. Gateway URL:
   - `http://localhost:8080`

## Key endpoints

- Health: `GET /actuator/health`
- Prometheus metrics: `GET /actuator/prometheus`
- Circuit breaker fallbacks:
  - `GET /fallback/payment`
  - `GET /fallback/user`
  - `GET /fallback/order`

## Included capabilities

- Spring Cloud Gateway route predicates/filters
- Correlation ID propagation and access logs
- Resilience4j circuit breaker/retry/timeout/bulkhead configuration
- JWT resource server based route protection
- Redis-backed global rate limiting filter
- OpenTelemetry tracing + Prometheus metrics

## Load test

Use Locust script at `scripts/locust/locustfile.py`:

`locust -f scripts/locust/locustfile.py --host=http://localhost:8080`

## Kubernetes

Apply manifests in `k8s/` after creating the `gateway` namespace:

`kubectl create namespace gateway`

`kubectl apply -f k8s/`
