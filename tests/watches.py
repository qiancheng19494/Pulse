"""Inspect both signed standalone packages against the mobile certificate."""
from pathlib import Path
import os
import re
import subprocess
import zipfile

os.environ.setdefault('JAVA_HOME','/Applications/Android Studio.app/Contents/jbr/Contents/Home')
bt = Path(os.environ.get('ANDROID_HOME',Path.home()/'Library/Android/sdk'))/'build-tools'/os.environ.get('BUILD_TOOLS','36.0.0')

def certificate(file):
    info = subprocess.check_output([bt/'apksigner','verify','--print-certs',file],text=True)
    return re.findall(r'certificate SHA-256 digest: (\w+)',info)

root = Path(__file__).resolve().parents[1]/'build'
expected = certificate(root/'Pulse.apk')
assert len(expected)==1
for brand in ('galaxy','oppo'):
    apk = root/f'Pulse-{brand}-10.0.0.apk'
    assert certificate(apk)==expected
    info = subprocess.check_output([bt/'aapt2','dump','badging',apk],text=True)
    assert f"package: name='fit.pulse.wrist.{brand}'" in info
    assert "versionCode='4'" in info
    assert "versionName='10.0.0-beta1'" in info and "fit.pulse.wrist.Watch" in info
    assert "android.hardware.type.watch" in info
    permissions = set(re.findall(r"uses-permission: name='([^']+)'",info))
    assert permissions=={'android.permission.VIBRATE','android.permission.BODY_SENSORS','android.permission.BLUETOOTH','android.permission.BLUETOOTH_CONNECT'},permissions
    with zipfile.ZipFile(apk) as z:
        assert z.testzip() is None and b'fit/pulse/wrist/Watch;' in z.read('classes.dex')
        for cls in (b"fit/pulse/wrist/RestWake;",b"fit/pulse/SetLink;"):
            assert cls in z.read("classes.dex")
    print('PASS',brand,'APK, entry point, permissions, offline and signature')
