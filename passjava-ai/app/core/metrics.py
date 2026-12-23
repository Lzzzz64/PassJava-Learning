from prometheus_client import (
    Counter,
    Gauge,
    Histogram
)

AI_REQUEST_COUNT = Counter(
    "passjava_ai_http_requests_total",
    "AI服务HTTP请求总数",
    ["endpoint", "status"]
)


AI_REQUEST_DURATION = Histogram(
    "passjava_ai_http_request_duration_seconds",
    "AI服务HTTP请求耗时",
    ["endpoint"],
    buckets=(
        0.1, 0.5, 1, 2, 5,
        10, 20, 30, 60, 120, 180, 300
    )
)


# ==========================================
# 1. 正在执行的AI请求数量
# ==========================================

AI_ACTIVE_REQUESTS = Gauge(
    "passjava_ai_active_requests",
    "当前正在执行的AI请求数量",
    ["action"]
)


# ==========================================
# 2. 正在等待的AI请求数量
# ==========================================

AI_WAITING_REQUESTS = Gauge(
    "passjava_ai_waiting_requests",
    "当前正在等待并发许可的AI请求数量",
    ["action"]
)


# ==========================================
# 3. 因并发限制被拒绝的请求数量
# ==========================================

AI_CONCURRENCY_REJECTED = Counter(
    "passjava_ai_concurrency_rejected_total",
    "AI并发控制拒绝请求总数",
    ["action", "reason"]
)


# ==========================================
# 4. 并发许可等待时间
# ==========================================

AI_QUEUE_DURATION = Histogram(
    "passjava_ai_queue_duration_seconds",
    "AI请求获取并发许可的等待时间",
    ["action"],
    buckets=[
        0.01,
        0.05,
        0.1,
        0.2,
        0.5,
        1,
        2,
        5
    ]
)