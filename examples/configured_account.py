from stubborn_dorks import Client, ClientConfig

config = ClientConfig(
    session_header="<verified-session-header>", session_prefix="<verified-prefix>"
)
with Client(config=config) as client:
    client.configure_endpoint("account.get", method="GET", path="/account")
    client.set_session("<your-own-session-id>")
    print(client.account.get())
