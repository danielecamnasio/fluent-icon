from pathlib import Path
from zipfile import ZipFile
import xml.etree.ElementTree as E
base=Path('app/src/main')
old='fluent_microsoft_power_automate__2020_'
with ZipFile('FluentIcons-1.1.0-Android.zip') as z:
 for name in z.namelist():
  if name.startswith('app/src/main/') and not name.endswith('/') and old not in name:
   p=Path(name)
   assert '..' not in p.parts
   p.parent.mkdir(parents=True,exist_ok=True)
   p.write_bytes(z.read(name))
d=base/'res/drawable-nodpi'
for filename in ('fluent_clock.png','fluent_phone.png','fluent_voice_recorder.png'):
 p=Path(filename)
 (d/p.name).write_bytes(p.read_bytes())
names={p.stem for p in d.glob('*.png')}
assert len(names)==33, names
root=E.parse(base/'assets/appfilter.xml').getroot()
for item in list(root):
 c=item.get('component','')
 n=item.get('drawable','')
 if n not in names or c.startswith(('ComponentInfo{com.samsung.android.email.provider/','ComponentInfo{com.sec.android.app.samsungapps/','ComponentInfo{com.sec.android.daemonapp/','ComponentInfo{com.google.android.apps.photos/','ComponentInfo{com.sec.android.app.music/')):
  root.remove(item)
def add(component,drawable):
 assert drawable in names
 c='ComponentInfo{'+component+'}'
 if not any(i.get('component')==c for i in root):
  E.SubElement(root,'item',component=c,drawable=drawable)
add('com.android.vending/com.android.vending.AssetBrowserActivity','fluent_microsoft_store_2021_light')
add('com.microsoft.amp.apps.bingweather/com.microsoft.amp.apps.bingweather.MainActivity','fluent_weathericon')
add('com.microsoft.amp.apps.bingweather/com.microsoft.amp.apps.bingweather.WeatherActivity','fluent_weathericon')
add('com.sec.android.app.clockpackage/com.sec.android.app.clockpackage.ClockPackage','fluent_clock')
add('com.samsung.android.dialer/com.samsung.android.dialer.DialtactsActivity','fluent_phone')
add('com.sec.android.app.dialertab/com.sec.android.app.dialertab.DialerTabActivity','fluent_phone')
add('com.sec.android.app.voicenote/com.sec.android.app.voicenote.main.VNMainActivity','fluent_voice_recorder')
for p in [base/'assets/appfilter.xml',base/'res/xml/appfilter.xml']:
 E.ElementTree(root).write(p,encoding='utf-8',xml_declaration=True)
root=E.Element('resources')
for n in sorted(names): E.SubElement(root,'item',drawable=n)
for p in [base/'assets/drawable.xml',base/'res/xml/drawable.xml']:
 E.ElementTree(root).write(p,encoding='utf-8',xml_declaration=True)
root=E.Element('resources')
arr=E.SubElement(root,'string-array',name='icons')
for n in sorted(names): E.SubElement(arr,'item').text=n
E.ElementTree(root).write(base/'res/values/icons.xml',encoding='utf-8',xml_declaration=True)
print('Prepared',len(names),'icons')
