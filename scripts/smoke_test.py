"""Real HTTP smoke tests. Run only on a seeded teaching database, not production.
The run creates uniquely named mock users/lectures/venues and keeps their audit trail.
No tokens, credentials or password hashes are written into the result file.
"""
import argparse, json, uuid, urllib.request, urllib.error
from pathlib import Path
from datetime import datetime, timedelta

p=argparse.ArgumentParser()
p.add_argument('--base',default='http://127.0.0.1:8080')
p.add_argument('--output',default='docs/api-test/http-smoke-results.json')
a=p.parse_args();rows=[];tokens={}
password='T29Demo!2026'  # Public synthetic teaching credential, never a real password.
def request(name,method,path,expected,body=None,who=None,verify=None):
    headers={'Content-Type':'application/json'}
    if who:headers['Authorization']='Bearer '+tokens[who]
    req=urllib.request.Request(a.base+path,data=None if body is None else json.dumps(body).encode(),headers=headers,method=method)
    try:
        with urllib.request.urlopen(req,timeout=15) as response:status=response.status;data=json.load(response)
    except urllib.error.HTTPError as e:status=e.code;data=json.loads(e.read())
    passed=status==expected and (verify(data) if verify else True)
    rows.append({'name':name,'method':method,'path':path,'expectedStatus':expected,'actualStatus':status,'businessCode':data.get('code'),'passed':bool(passed)})
    if not passed:raise AssertionError(name+' returned '+str(status))
    return data.get('data')
def login(user,key=None,pwd=password):
    data=request('登录 '+user,'POST','/api/auth/login',200,{'username':user,'password':pwd})
    tokens[key or user]=data['token'];return data['user']
def iso(dt):return dt.replace(microsecond=0).isoformat()
try:
    request('匿名健康检查','GET','/api/health',200)
    request('未登录拒绝','GET','/api/lectures',401)
    request('错误密码拒绝','POST','/api/auth/login',401,{'username':'organizer_demo','password':'WrongDemo!2026'})
    for username in ['admin_demo','organizer_demo','organizer_b','student_01']:login(username)
    admin='admin_demo';owner='organizer_demo';student='student_01'
    request('学生不能列出用户','GET','/api/users',403,who=student)
    request('主办方不能维护场地','POST','/api/venues',403,{'name':'禁止创建','location':'模拟','capacity':20,'enabled':1},owner)
    request('联合查询与条件分页','GET','/api/lectures?status=REG_OPEN&size=1',200,who=owner,verify=lambda r:len(r['data']['records'])==1 and bool(r['data']['records'][0]['venueName']))
    request('分页边界','GET','/api/lectures?size=101',400,who=owner)
    request('未知状态校验','GET','/api/lectures?status=UNKNOWN',400,who=owner)
    request('用户响应无密码散列','GET','/api/users',200,who=admin,verify=lambda r:'password' not in json.dumps(r).lower())
    request('统计分组','GET','/api/lectures/overview',200,who=owner,verify=lambda r:sum(x['count'] for x in r['data'])>0)
    suffix=uuid.uuid4().hex[:8]
    newname='qa_'+suffix
    newuser=request('注册默认学生','POST','/api/auth/register',200,{'username':newname,'password':password,'displayName':'自动化模拟账号'},verify=lambda r:r['data']['role']=='STUDENT')
    request('重复注册','POST','/api/auth/register',409,{'username':newname,'password':password,'displayName':'模拟重复'})
    request('拒绝注册提权字段','POST','/api/auth/register',400,{'username':'up_'+suffix,'password':password,'displayName':'模拟','role':'ADMIN'})
    request('多字节密码超BCrypt上限','POST','/api/auth/register',400,{'username':'pw_'+suffix,'password':'中'*30,'displayName':'模拟'})
    login(newname,'temp')
    request('管理员禁用账号','PATCH','/api/users/'+str(newuser['id']),200,{'role':'STUDENT','enabled':0},admin)
    request('禁用后旧Token失效','GET','/api/auth/me',401,who='temp')
    request('禁用账号不能登录','POST','/api/auth/login',403,{'username':newname,'password':password})
    request('恢复模拟账号','PATCH','/api/users/'+str(newuser['id']),200,{'role':'STUDENT','enabled':1},admin)
    login(newname,'temp')
    request('修改模拟密码','PUT','/api/auth/password',200,{'oldPassword':password,'newPassword':'T29Changed!2026'},'temp')
    request('改密后旧Token失效','GET','/api/auth/me',401,who='temp')
    login(newname,'temp','T29Changed!2026')
    request('学生不能读取草稿','GET','/api/lectures/3',404,who=student)
    venue=request('新增模拟场地','POST','/api/venues',200,{'name':'测试场地'+suffix,'location':'教学测试区','capacity':40,'enabled':1},admin)
    start=datetime.now()+timedelta(days=60)
    body={'title':'接口验收讲座'+suffix,'summary':'真实HTTP测试产生的模拟讲座','speaker':'模拟讲者','category':'科技前沿','venueId':venue['id'],'capacity':20,'registrationDeadline':iso(start-timedelta(days=1)),'checkinOpenAt':iso(start-timedelta(minutes=30)),'startAt':iso(start),'endAt':iso(start+timedelta(hours=2)),'feedbackDeadline':iso(start+timedelta(days=1))}
    request('学生创建讲座被拒绝','POST','/api/lectures',403,body,student)
    request('超出场地容量','POST','/api/lectures',400,{**body,'capacity':41},owner)
    request('错误时间顺序','POST','/api/lectures',400,{**body,'endAt':body['startAt']},owner)
    lecture=request('创建草稿','POST','/api/lectures',200,body,owner)
    path='/api/lectures/'+str(lecture['id'])
    request('其他主办方越权','GET',path,403,who='organizer_b')
    request('不允许跳过状态','POST',path+'/transitions',409,{'action':'FINISH','version':0,'remark':'非法跳转测试'},owner)
    lecture=request('保存草稿','PUT',path,200,{**body,'version':0},owner)
    lecture=request('发布讲座','POST',path+'/transitions',200,{'action':'PUBLISH','version':lecture['version'],'remark':'HTTP验收发布'},owner)
    request('旧版本重复发布','POST',path+'/transitions',409,{'action':'PUBLISH','version':0,'remark':'重复提交'},owner)
    request('学生能查看已发布讲座','GET',path,200,who=student)
    request('学生不能读取内部日志','GET',path+'/status-logs',403,who=student)
    request('提前开放签到拒绝','POST',path+'/transitions',409,{'action':'OPEN_CHECKIN','version':lecture['version'],'remark':'提前签到测试'},owner)
    request('占用场地不能缩容','PUT','/api/venues/'+str(venue['id']),409,{'name':'测试场地'+suffix,'location':'教学测试区','capacity':10,'enabled':1},admin)
    request('取消讲座','POST',path+'/transitions',200,{'action':'CANCEL','version':lecture['version'],'remark':'HTTP测试完成，关闭模拟场次'},owner)
    request('取消后学生不可见','GET',path,404,who=student)
    request('状态日志完整','GET',path+'/status-logs',200,who=owner,verify=lambda r:len(r['data'])==3 and all(x['actorId']==2 and x['remark'] for x in r['data']))
    request('未知资源404','GET','/api/no-such-resource',404,who=owner)
    tokens['bad']='invalid.token.value'
    request('伪造Token拒绝','GET','/api/auth/me',401,who='bad')
finally:
    output=Path(a.output);output.parent.mkdir(parents=True,exist_ok=True)
    report={'timestamp':datetime.now().astimezone().isoformat(),'baseUrl':a.base,'total':len(rows),'passed':sum(r['passed'] for r in rows),'cases':rows}
    output.write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf8')
    print(f"HTTP checks: {report['passed']}/{report['total']}; sanitized report: {output}")
