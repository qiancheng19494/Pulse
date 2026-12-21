"""Run after build and before publishing: python3 tests/release.py APK PREVIOUS_APK."""
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
from zipfile import ZipFile

root = Path(__file__).resolve().parents[1]
sdk = Path(os.environ.get("ANDROID_HOME", Path.home()/"Library/Android/sdk"))
tools = sdk/"build-tools"/os.environ.get("BUILD_TOOLS", "36.0.0")
os.environ.setdefault("JAVA_HOME", "/Applications/Android Studio.app/Contents/jbr/Contents/Home")
manifest = json.loads((root/"web/release.json").read_bytes())

def verify(path):
    cert = subprocess.check_output([tools/"apksigner", "verify", "--print-certs", path], text=True)
    digest = re.findall(r"certificate SHA-256 digest: ([a-fA-F0-9]+)", cert)
    assert len(digest)==1, "expected a single signing certificate"
    badging = subprocess.check_output([tools/"aapt2", "dump", "badging", path], text=True)
    fields = re.search(r"package: name='fit\.pulse' versionCode='(\d+)' versionName='([^']+)'", badging)
    assert fields and "minSdkVersion:'26'" in badging, "package or minimum SDK mismatch"
    return digest[0], int(fields[1]), fields[2], badging

if __name__=="__main__":
    if len(sys.argv)!=3 or not __debug__:
        sys.exit(__doc__)
    apk, previous = map(Path, sys.argv[1:])
    old, last, _, _ = verify(previous)
    current, code, version, info = verify(apk)
    assert current=="54f1f6d55a82d39d1742d1b9766a7b57f669608c833f3f35d7161207e1d18d77"
    assert current==old and code>last, "incompatible upgrade"
    beta="-beta" in version
    if beta:
        manifest=json.loads((root/("beta100.json" if code==33 else "beta96.json" if code==32 else "beta95.json" if code==31 else "beta94.json" if code==30 else "beta93.json" if code==29 else "beta92.json" if code==28 else "beta91.json" if code==27 else "beta9.json" if code==26 else "beta.json")).read_bytes())
        assert version==manifest["version"]
    assert code==manifest["code"] and apk.name==manifest["file"]=="Pulse-"+version.split("-")[0]+"."+str(code)+".apk"
    assert hashlib.sha256(apk.read_bytes()).hexdigest()==manifest["sha256"]
    if not beta:
        assert apk.name in (root/"web/index.html").read_text()
    else:
        assert json.loads((root/"web/release.json").read_bytes())["code"]<code
    with ZipFile(apk) as z:
        assert z.testzip() is None
        assert z.read("assets/index.html")== (root/"app/src/main/assets/index.html").read_bytes()
        assert not any(n.endswith((".jks",".pem",".keystore",".db")) for n in z.namelist())
        dex=z.read("classes.dex")
        if beta:
            for component in (b"TrainingBoard",b"WatchBridge",b"RestCommand",b"Diagnostics"):
                assert b"fit/pulse/"+component+b";" in dex
        for symbol in (b"setScreen60", b"fit/pulse/SetScreen;", b"fit/pulse/RestScreen;", b"prevKg", b"manage"):
            assert symbol in dex, symbol
    print("PASS",version,"upgrade",last,"to",code,"signature, manifest, download, assets and native classes")
