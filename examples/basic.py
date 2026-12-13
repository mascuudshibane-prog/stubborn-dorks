from stubborn_dorks import Client

with Client() as client:
    print("API route candidates:", len(client.route_candidates()))
    # Configure operations only after verifying their exact HTTP contract.
