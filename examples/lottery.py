from stubborn_dorks import Client

with Client() as client:
    # No Stubborn lottery endpoint/payload was verified from the supplied APK.
    # Configure only after collecting an authorized request trace.
    # client.configure_endpoint("lottery.get_status", method="GET", path="<verified-path>")
    print("Lottery adapter ready; configure a verified contract before use.")
