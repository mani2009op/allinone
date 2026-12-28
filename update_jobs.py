import json,urllib.request,xml.etree.ElementTree as ET
from email.utils import parsedate_to_datetime
from datetime import timezone,timedelta
IST=timezone(timedelta(hours=5,minutes=30))
jobs={j['link']:j for j in json.load(open('jobs.json'))}
for url in open('feeds.txt').read().split():
    try:
        req=urllib.request.Request(url,headers={'User-Agent':'Mozilla/5.0'})
        for i in ET.fromstring(urllib.request.urlopen(req,timeout=30).read().strip()).iter('item'):
            link=i.findtext('link','').strip()
            date=parsedate_to_datetime(i.findtext('pubDate')).astimezone(IST).date().isoformat()
            if link.startswith('https://'):
                jobs[link]={'date':date,'title':i.findtext('title','').strip(),'link':link}
    except Exception as e:
        print(url,e)
json.dump(sorted(jobs.values(),key=lambda j:j['date'],reverse=True)[:2000],open('jobs.json','w'),ensure_ascii=False)
