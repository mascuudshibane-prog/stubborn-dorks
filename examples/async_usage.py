import asyncio

from stubborn_dorks import AsyncClient


async def main():
    async with AsyncClient() as client:
        print("Candidate routes:", len(client.route_candidates()))


asyncio.run(main())
