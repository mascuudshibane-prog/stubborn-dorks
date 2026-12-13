# Tooling and limitations

- Archive extraction and direct DEX string-table parsing were completed.
- JADX, apktool, aapt, apkanalyzer, dex2jar, baksmali and Androguard were not installed in the execution environment.
- Binary AndroidManifest.xml was not fully decoded; package/version metadata came from the supplied APK+ bundle metadata.
- No live calls were made to the Stubborn API and no test account was used.
- The AminoFix.fix source itself was not among the uploaded files. Public documentation and package metadata were consulted; no source was copied.
- The APK contains 12 DEX files. Strings are evidence of embedded references, not proof that every path is used in the current runtime.
