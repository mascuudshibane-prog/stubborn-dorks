# PyPI Publishing

The project publishes tagged stable releases through GitHub Actions and PyPI Trusted Publishing. This uses GitHub's OIDC identity provider and does not require a stored PyPI API token.

## Trusted Publisher Setup

Before the first release, register a publisher in [PyPI publishing settings](https://pypi.org/manage/account/publishing/):

| Field | Value |
|---|---|
| PyPI project name | `stubborn-dorks` |
| Owner | `mascuudshibane-prog` |
| Repository name | `stubborn-dorks` |
| Workflow filename | `publish-to-pypi.yml` |
| Environment name | `pypi` |

The PyPI project does not currently exist. Register a **pending publisher** from the PyPI account's publishing settings, including the project name above; PyPI creates the project on the first successful trusted publish and converts that pending publisher to a regular one. A pending publisher does not reserve the project name until it is used, so register it before releasing. PyPI account authentication and publisher registration require the account owner's interaction.

The GitHub repository environment `pypi` is configured. The workflow's publishing job uses this environment and grants `id-token: write` only to that job.

## Release Requirements

- The package version in `pyproject.toml` is a stable `major.minor.patch` version.
- The release tag must be exactly `v` followed by that version (for example, version `1.0.1` uses tag `v1.0.1`).
- The tag must point to a commit containing the matching `pyproject.toml`.
- The version must not already have been published; PyPI releases cannot be overwritten.

The workflow rejects prerelease/development tag forms and version mismatches. It runs package compilation, the test suite, and Ruff against Python 3.10, 3.11, 3.12, and 3.13. It then builds the wheel and source archive and checks them with Twine. PyPI publication runs in a separate job only if all preceding jobs succeed.

## Release Procedure

1. Check that the intended version is not already available on [PyPI](https://pypi.org/project/stubborn-dorks/).
2. Update `project.version` in `pyproject.toml`.
3. Commit the release change and push it to `main`.
4. Create and push the matching tag:

   ```bash
   git tag v1.0.1
   git push origin v1.0.1
   ```

5. Review the `Publish to PyPI` workflow run. No publishing occurs on ordinary branch pushes.

Alternatively, manually dispatch the workflow and supply an existing version tag. Manual runs use the same tag, metadata, test, build, and Twine validation.

## Local Validation

```bash
python -m pip install --upgrade pip
python -m pip install -e ".[dev]"
python -m compileall stubborn_dorks
python -m pytest -q
python -m ruff check .
python -m build --sdist --wheel
python -m twine check --strict dist/*
```

The publishing workflow consumes only the distributions that passed the build job's metadata validation. It does not rebuild files during publishing.

## References

- [PyPI: Trusted Publishers](https://docs.pypi.org/trusted-publishers/)
- [PyPI: Publishing with a Trusted Publisher](https://docs.pypi.org/trusted-publishers/using-a-publisher/)
- [PyPI: Manage account publishing](https://pypi.org/manage/account/publishing/)
