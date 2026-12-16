class LocalScorer:
    """Length of the payload from this call. Not a production anomaly threshold."""

    def score(self, payload: bytes) -> int:
        return len(payload)
