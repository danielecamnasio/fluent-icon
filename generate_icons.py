from pathlib import Path
import re, shutil, xml.etree.ElementTree as E
base=Path('app/src/main')
d=base/'res/drawable-nodpi'; d.mkdir(parents=True,exist_ok=True)
x=base/'res/xml'; x.mkdir(parents=True,exist_ok=True)
v=base/'res/values'; v.mkdir(parents=True,exist_ok=True)
a=base/'assets'; a.mkdir(parents=True,exist_ok=True)
names={}
for p in sorted(Path('.').glob('*.png')):
 n=re.sub('[^a-z0-9_]','_',p.stem.lower())
 names[p.stem]=n
 shutil.copyfile(p,d/(n+'.png'))
mapping={
'com.android.calculator2':['com.sec.android.app.popupcalculator/.Calculator'],
'com.android.calendar':['com.samsung.android.calendar/com.samsung.android.app.calendar.activity.MainActivity','com.samsung.android.calendar/.MainActivity'],
'com.android.contacts':['com.samsung.android.app.contacts/com.samsung.android.contacts.contactslist.PeopleActivity','com.samsung.android.app.contacts/.activities.PeopleActivity'],
'com.android.contacts.activities.DialtactsActivity':['com.samsung.android.dialer/.DialtactsActivity','com.samsung.android.dialer/com.samsung.android.dialer.DialtactsActivity'],
'com.android.deskclock':['com.sec.android.app.clockpackage/.ClockPackage'],
'com.android.email':['com.samsung.android.email.provider/com.samsung.android.email.ui.activity.MessageListXL'],
'com.android.gallery3d':['com.sec.android.gallery3d/.app.GalleryActivity'],
'com.android.mms':['com.samsung.android.messaging/.ui.view.main.WithActivity','com.samsung.android.messaging/.ui.view.main.MainActivity','com.samsung.android.messaging/.ui.view.main.MessageListActivity','com.samsung.android.messaging/.ui.view.main.ConversationListActivity','com.samsung.android.messaging/.ui.view.main.WithActivityAlias','com.samsung.android.messaging/.ui.view.main.MainActivityAlias','com.samsung.android.messaging/.ui.view.main.LauncherActivity','com.samsung.android.messaging/.ui.view.main.WithActivityForLauncher','com.google.android.apps.messaging/.ui.ConversationListActivity'],
'com.google.android.apps.messages':['com.google.android.apps.messaging/.ui.ConversationListActivity'],
'com.android.settings':['com.android.settings/.Settings'],
'com.android.soundrecorder':['com.sec.android.app.voicenote/.main.VNMainActivity'],
'com.example.android.notepad':['com.samsung.android.app.notes/.memolist.MemoListActivity'],
'com.huawei.camera':['com.sec.android.app.camera/.Camera'],
'com.huawei.filemanager':['com.sec.android.app.myfiles/.external.ui.MainActivity'],
'com.huawei.android.totemweather':['com.sec.android.daemonapp/com.sec.android.daemonapp.app.MainActivity'],
'com.huawei.android.thememanager':['com.samsung.android.themestore/.activity.MainActivity'],
'com.huawei.wallet':['com.samsung.android.spay/.ui.SpayMainActivity'],
'com.huawei.smarthome':['com.samsung.android.oneconnect/.ui.main.MainActivity'],
'com.huawei.systemmanager':['com.samsung.android.lool/.MainActivity'],
'com.hicloud.android.clone':['com.sec.android.easyMover/.SmartSwitchActivity'],
'com.huawei.phoneservice':['com.samsung.android.voc/.MainActivity'],
'com.huawei.tips':['com.samsung.android.app.tips/.TipsActivity'],
'com.android.mediacenter':['com.sec.android.app.music/.common.activity.MusicMainActivity'],
}
root=E.Element('resources')
E.SubElement(root,'iconback',img1='fallback_white')
E.SubElement(root,'scale',factor='0.70')
seen=set()
for src,components in mapping.items():
 if src not in names: continue
 for c in components:
  p,cl=c.split('/')
  if cl.startswith('.'): cl=p+cl
  c=p+'/'+cl
  if c in seen: continue
  seen.add(c)
  E.SubElement(root,'item',component='ComponentInfo{'+c+'}',drawable=names[src])
for path in [x/'appfilter.xml',a/'appfilter.xml']: E.ElementTree(root).write(path,encoding='utf-8',xml_declaration=True)
root=E.Element('resources')
for n in names.values(): E.SubElement(root,'item',drawable=n)
E.ElementTree(root).write(x/'drawable.xml',encoding='utf-8',xml_declaration=True)
E.ElementTree(root).write(a/'drawable.xml',encoding='utf-8',xml_declaration=True)
root=E.Element('resources'); arr=E.SubElement(root,'string-array',name='icons')
for n in names.values(): E.SubElement(arr,'item').text=n
E.ElementTree(root).write(v/'icons.xml',encoding='utf-8',xml_declaration=True)
