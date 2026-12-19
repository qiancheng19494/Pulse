from pathlib import Path
from html.parser import HTMLParser
from urllib.parse import urljoin
import json,hashlib,subprocess,sys
base=Path(__file__).resolve().parents[1]
online='--online' in sys.argv
def fetch(path):
 return subprocess.check_output(['curl','-fsSL','--max-time','20','https://wuyolo.com'+path])
class Page(HTMLParser):
 def handle_starttag(self,tag,attrs):
  a=dict(attrs)
  if tag=='a' and 'download' in a:self.links.append(urljoin(self.url,a['href']))
  if self.url=='/pulse/':assert tag not in ('iframe','script','object','embed')
release=json.loads((base/'web/release.json').read_bytes())
apk='/pulse/'+release['file']
for path,filename in [('/','home/index.html'),('/pulse/','web/index.html'),('/pulse/index.html','web/index.html'),('/pulse/sw.js','web/sw.js'),('/pulse/release.json','web/release.json')]:
 if path=='/' and not (base/filename).exists():
  if not online: continue
  b=fetch(path)
 else: b=(base/filename).read_bytes()
 if online and (base/filename).exists():assert b==fetch(path),path
 if filename.endswith('.html'):
  page=Page();page.url=path;page.links=[];page.feed(b.decode())
  assert page.links==[apk],page.links
 print('PASS',path)
if online:
 assert hashlib.sha256(fetch(apk)).hexdigest()==release['sha256']
 assert json.loads(fetch('/pulse/api/health'))['ok']
 print('PASS APK and API')
