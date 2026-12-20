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
beta=json.loads((base/'beta94.json').read_bytes())
assert beta['code']>release['code'] and '-beta' in beta['version']
beta_files={
 '/pulse/'+beta['file']:beta['sha256'],
 '/pulse/Pulse-galaxy-8.0.0.apk':'3a34a551f2797e208be5e11446c2cbfe81be29fa9d6b5d1de93571819cebebf8',
 '/pulse/Pulse-oppo-8.0.0.apk':'70eede8c8bb9d684e98dc8a08f48ff03abedc7c6b86a541f6b0c22b009108f1e'
}
for path,filename in [('/','home/index.html'),('/pulse/','web/index.html'),('/pulse/index.html','web/index.html'),('/pulse/sw.js','web/sw.js'),('/pulse/release.json','web/release.json')]:
 if path=='/' and not (base/filename).exists():
  if not online: continue
  b=fetch(path)
 else: b=(base/filename).read_bytes()
 if online and (base/filename).exists():assert b==fetch(path),path
 if filename.endswith('.html'):
  page=Page();page.url=path;page.links=[];page.feed(b.decode())
  if path=='/':
   assert b'9.4' in b and page.links==[apk] and b'href="/pulse/#beta"' in b
  else:
   assert b'9.4' in b and page.links==[apk,*beta_files],page.links
   assert b'id="beta"' in b and b'href="#beta"' in b
   assert all(h.encode() in b for h in beta_files.values())
 print('PASS',path)
if online:
 for name,digest in beta_files.items():
  assert hashlib.sha256(fetch(name)).hexdigest()==digest,name
  print('PASS',name)
 assert hashlib.sha256(fetch(apk)).hexdigest()==release['sha256']
 assert json.loads(fetch('/pulse/api/health'))['ok']
 print('PASS APK and API')
