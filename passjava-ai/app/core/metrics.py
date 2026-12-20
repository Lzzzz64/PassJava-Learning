from prometheus_client import Counter, Histogram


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