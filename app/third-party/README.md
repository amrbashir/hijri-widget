# Third-party attribution

The AboutLibraries Android plugin collects library names, versions, project links,
and full license texts during each build. `libraries/markwon.json` supplies missing
metadata for the pinned Markwon fork; its Apache-2.0 license was checked at:
https://github.com/jeziellago/Markwon/blob/58aa5aba6a/LICENSE

`generateThirdPartyNotices` also bundles LICENSE, NOTICE, and COPYING files from
release runtime JARs/AARs (including nested JARs). `notices/` retains upstream
copyright notices not present in the published artifacts, plus the MPL-2.0 terms
for the Public Suffix List included in OkHttp. Source URLs are in each file.
When updating these libraries, verify their upstream notices at the new version.

The generated inventory follows each Android build variant. The release inventory
excludes debug tooling and build plugins. The notice collector uses the release
runtime classpath for the distributed app.

To inspect the inventory:

```powershell
./gradlew.bat :app:exportLibraryDefinitionsRelease :app:generateThirdPartyNotices
```

The output is `app/build/generated/aboutLibraries/aboutlibraries.json` and
`app/build/generated/resources/raw/third_party_notices.txt`. Generation requires
network access on a fresh cache to resolve Maven metadata and standard SPDX texts;
the installed app reads the bundled files offline. Libraries without license
metadata fail generation rather than silently omitting their license.

Dataset attribution and the original license statements are bundled in
`app/src/main/res/raw/`: `geonames_attribution.txt`, `geonames_license.txt`,
`iana_attribution.txt`, and `iana_license.txt`. English and Arabic descriptions appear in the app; original
license texts and copyright notices remain in their original language.
