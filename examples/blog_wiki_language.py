"""Blog/wiki/language examples: replace every placeholder with an observed contract."""
from stubborn_dorks import Client, ClientConfig, LanguageAPI

with Client(config=ClientConfig()) as api:
    # Blog: route strings were observed in the APK, but method/payload must be traced.
    api.configure_endpoint("blog.create", method="POST", path="<verified-blog-create-path>")
    # created = api.blog.create({"<verified-title-field>": "Hello"})

    # Wiki: no confirmed wiki HTTP path was found in this APK scan.
    api.configure_endpoint("wiki.create", method="POST", path="<verified-wiki-create-path>")
    # wiki = api.wiki.create({"<verified-field>": "value"})

    # Translation uses your own provider, not an invented Stubborn API endpoint.
    translated = LanguageAPI.translate(
        "Salaan bulshada!", "en",
        lambda text, *, target, source=None: f"[{target}] {text}",
        source="so",
    )
    print(translated)
