from locust import HttpUser, between, task


class GatewayUser(HttpUser):
    wait_time = between(0.1, 0.5)

    @task(5)
    def user_route(self):
        self.client.get(
            "/api/user/profile",
            headers={"Authorization": "Bearer invalid-token", "X-Client-Id": "load-tester"},
            name="/api/user/profile",
        )

    @task(2)
    def payment_route(self):
        self.client.get(
            "/api/payment/health",
            headers={"Authorization": "Bearer invalid-token", "X-Client-Id": "load-tester"},
            name="/api/payment/health",
        )

    @task(1)
    def fallback(self):
        self.client.get("/fallback/payment", name="/fallback/payment")
