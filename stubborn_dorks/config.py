from __future__ import annotations

from collections.abc import Mapping
from dataclasses import dataclass, field

DEFAULT_API_URL = "https://service.stubbornn.app"
DEFAULT_WS_URL = "wss://ws.stubbornn.app/"


@dataclass(slots=True)
class ClientConfig:
    """Transport and authentication configuration.

    Authentication header format is deliberately opt-in: the APK strings do not
    establish the Stubborn service's exact session header or token scheme.
    """

    api_url: str = DEFAULT_API_URL
    timeout: float = 30.0
    verify_ssl: bool = True
    max_get_retries: int = 1
    default_headers: Mapping[str, str] = field(default_factory=dict)
    session_header: str | None = None
    session_prefix: str = ""
    session_field: str = "sid"
    user_agent: str = "Stubborn-Dorks/1.0.0"

    def __post_init__(self) -> None:
        self.api_url = self.api_url.rstrip("/")
        if not self.api_url.startswith("https://"):
            raise ValueError("api_url must use HTTPS")
        if self.timeout <= 0:
            raise ValueError("timeout must be positive")
        if self.max_get_retries < 0:
            raise ValueError("max_get_retries cannot be negative")
