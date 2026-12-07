"""Update the rolling SideStore source from the packaged device app."""

import argparse
import json
import plistlib
from pathlib import Path
from zipfile import ZipFile


def update_source(ipa, output, repository, sha, date, display):
    with ZipFile(ipa) as archive:
        info = plistlib.loads(archive.read("Payload/Nodyssey.app/Info.plist"))
    bundle = info["CFBundleIdentifier"]
    if bundle != "io.github.nodyssey":
        raise ValueError(f"Unexpected bundle identifier: {bundle}")

    version = info["CFBundleShortVersionString"]
    build = info["CFBundleVersion"]
    raw = f"https://raw.githubusercontent.com/{repository}"
    entry = {
        "version": version,
        "buildVersion": build,
        "marketingVersion": f"{display} ({build})",
        "date": date,
        "localizedDescription": f"Build {build} from commit {sha[:12]}.",
        "downloadURL": f"https://github.com/{repository}/releases/download/ios-latest/{ipa.name}",
        "size": ipa.stat().st_size,
        "minOSVersion": info["MinimumOSVersion"],
    }

    previous = []
    if output.exists():
        previous = json.loads(output.read_text())["apps"][0]["versions"]
        # An older dispatch may finish after a newer build on a different ref.
        if int(previous[0]["buildVersion"]) >= int(build):
            return
        if tuple(map(int, version.split("."))) <= tuple(map(int, previous[0]["version"].split("."))):
            raise ValueError(f"Device version {version} would not advance the published feed")

    owner = repository.split("/")[0]
    app = {
        "name": "Nodyssey",
        "bundleIdentifier": bundle,
        "developerName": f"Nodyssey contributors · {owner} build",
        "localizedDescription": "A NodeSeek forum client for iPhone.",
        "iconURL": f"{raw}/{sha}/app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp",
        "tintColor": "#40658A",
        "versions": [entry, *previous[:9]],
        "appPermissions": {
            "entitlements": [],
            "privacy": {k: v for k, v in info.items() if k.endswith("UsageDescription")},
        },
    }
    source = {
        "name": f"Nodyssey ({owner})",
        "subtitle": "Personal iOS builds",
        "description": f"Unsigned Nodyssey builds from {repository} for SideStore and AltStore.",
        "identifier": f"io.github.{owner}.nodyssey.source",
        "sourceURL": f"{raw}/sidestore/source.json",
        "apps": [app],
    }
    output.write_text(json.dumps(source, ensure_ascii=False, indent=2) + "\n")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("ipa", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--repository", required=True)
    parser.add_argument("--sha", required=True)
    parser.add_argument("--date", required=True)
    parser.add_argument("--display", required=True)
    args = parser.parse_args()
    update_source(**vars(args))
