"""仅用于独立教学库。每次创建独立的模拟用户、讲座和场地，保留真实操作记录。
报告只保存请求路径、状态和断言结果，不写入凭证、请求体或响应内容。
"""
import argparse, json, time, uuid, urllib.request, urllib.error
from pathlib import Path
from datetime import datetime, timedelta, timezone

p=argparse.ArgumentParser()
p.add_argument('--base',default='http://127.0.0.1:8080')
p.add_argument('--output',default='docs/api-test/http-smoke-results.json')
p.add_argument('--full-flow',action='store_true',help='按真实时钟额外执行报名、签到、开讲、反馈和关闭，约需 50 秒')
a=p.parse_args();rows=[];tokens={}
password='T29Demo!2026'  # 仅用于模拟数据的公开教学口令。
def request(name,method,path,expected,body=None,who=None,verify=None):
    headers={'Content-Type':'application/json'}
    if who:headers['Authorization']='Bearer '+tokens[who]
    req=urllib.request.Request(a.base+path,data=None if body is None else json.dumps(body).encode(),headers=headers,method=method)
    try:
        with urllib.request.urlopen(req,timeout=15) as response:status=response.status;data=json.load(response)
    except urllib.error.HTTPError as e:status=e.code;data=json.loads(e.read())
    passed=status==expected and data.get('code')==(0 if expected==200 else expected*100)
    if passed and verify:
        try:
            passed=bool(verify(data))
        except (KeyError, IndexError, TypeError):
            passed=False
    rows.append({'name':name,'method':method,'path':path,'expectedStatus':expected,'actualStatus':status,'businessCode':data.get('code'),'passed':bool(passed)})
    if not passed:raise AssertionError(name+' returned '+str(status))
    return data.get('data')
def login(user,key=None,pwd=password):
    data=request('登录 '+user,'POST','/api/auth/login',200,{'username':user,'password':pwd})
    tokens[key or user]=data['token'];return data['user']
def iso(dt):return dt.replace(microsecond=0).isoformat()

def beijing_now():
    return datetime.now(timezone(timedelta(hours=8))).replace(tzinfo=None)

def full_flow(template, owner, student, admin):
    other = 'student_02'
    login(other)
    request('查看个人信息', 'GET', '/api/auth/me', 200, who=student)
    request('场地列表', 'GET', '/api/venues', 200, who=owner)
    base = beijing_now().replace(microsecond=0)
    checkin, start, end, close = [base + timedelta(seconds=n) for n in (14, 28, 34, 50)]
    payload = dict(template, title='全流程验收' + uuid.uuid4().hex[:8], capacity=2,
                   registrationDeadline=iso(checkin), checkinOpenAt=iso(checkin),
                   startAt=iso(start), endAt=iso(end), feedbackDeadline=iso(close))
    lecture = request('新建两人讲座', 'POST', '/api/lectures', 200, payload, owner)
    lid = lecture['id']
    path = f'/api/lectures/{lid}'

    def move(action, target, at=None):
        nonlocal lecture
        if at:
            time.sleep(max(0, (at - beijing_now()).total_seconds() + 0.3))
        change = {'action': action, 'version': lecture['version'], 'remark': '全流程验证'}
        lecture = request('流转到' + target, 'POST', path + '/transitions', 200, change, owner,
                          lambda r: r['data']['status'] == target)

    move('PUBLISH', 'REG_OPEN')
    register = path + '/registrations'
    rid = request('本人报名', 'POST', register, 200, who=student)['id']
    detail = f'/api/registrations/{rid}'
    request('重复报名', 'POST', register, 409, who=student)
    request('他人不可查报名', 'GET', detail, 403, who=other)
    request('他人不可取消报名', 'POST', detail + '/cancellations', 403, who=other)
    request('本人取消', 'POST', f'/api/registrations/my/{rid}/cancel', 200, who=student)
    request('重新报名复用编号', 'POST', register, 200, who=student,
            verify=lambda r: r['data']['id'] == rid)
    request('第二位学生报名', 'POST', register, 200, who=other)
    request('第三位学生满员拒绝', 'POST', register, 409, who='temp')
    request('个人报名分页', 'GET', f'/api/me/registrations?lectureId={lid}', 200, who=student,
            verify=lambda r: r['data']['total'] == 1)
    request('个人报名概览', 'GET', '/api/me/registrations/overview', 200, who=student)
    request('他人不可查名单', 'GET', register, 403, who='organizer_b')
    request('本人讲座名单', 'GET', register, 200, who=owner, verify=lambda r: r['data']['total'] == 2)
    request('提前签到', 'POST', path + '/checkins', 409, who=student)
    move('OPEN_CHECKIN', 'CHECKIN_OPEN', checkin)
    request('凭报名编号签到', 'POST', detail + '/checkins', 200, who=student)
    request('换入口重复签到', 'POST', path + '/checkins', 409, who=student)
    move('START', 'IN_PROGRESS', start)
    request('本人到场状态', 'GET', detail, 200, who=student,
            verify=lambda r: r['data']['status'] == 'ATTENDED')
    request('五条参与记录', 'GET', detail + '/process-records', 200, who=student,
            verify=lambda r: [x['action'] for x in r['data']] ==
            ['REGISTER', 'CANCEL', 'RE_REGISTER', 'CHECK_IN', 'ATTEND'])
    for roster in ('checkins', 'absences'):
        request('核对名单 ' + roster, 'GET', path + '/' + roster, 200, who=owner,
                verify=lambda r: r['data']['total'] == 1)
    move('FINISH', 'FEEDBACK_OPEN', end)
    request('可提交评价', 'GET', '/api/feedbacks/pending', 200, who=student,
            verify=lambda r: any(x['lectureId'] == lid for x in r['data']))
    rating = {'lectureId': lid, 'rating': 5, 'content': '模拟评价，案例清晰'}
    request('缺席不能评价', 'POST', '/api/feedbacks', 403, rating, other)
    fid = request('到场后评价', 'POST', '/api/feedbacks', 200, rating, student)['feedbackId']
    request('拒绝重复评价', 'POST', '/api/feedbacks', 409, rating, student)
    feedback = f'/api/feedbacks/{fid}'
    request('他人不可查看评价', 'GET', feedback, 403, who=other)
    request('主办方回复', 'POST', feedback + '/reply', 200, {'content': '模拟回复'}, owner)
    request('本人读取回复', 'GET', feedback, 200, who=student,
            verify=lambda r: r['data']['replyContent'] == '模拟回复')
    request('我的反馈', 'GET', '/api/feedbacks/my', 200, who=student)
    request('讲座反馈汇总', 'GET', path + '/feedbacks', 200, who=owner,
            verify=lambda r: r['data']['summary']['repliedCount'] == 1)
    request('可管理讲座', 'GET', '/api/lectures/manageable', 200, who=owner)
    request('到场率和反馈率', 'GET', f'/api/statistics/lectures/{lid}', 200, who=owner,
            verify=lambda r: r['data']['attendanceRate'] == 50 and r['data']['feedbackRate'] == 100
            and r['data']['avgRating'] == 5 and r['data']['absentCount'] == 1)
    request('主办方场次统计', 'GET', '/api/statistics/my-lectures', 200, who=owner)
    request('全平台统计', 'GET', '/api/statistics/overview', 200, who=admin)
    dates = f'?startDate={base.date()}&endDate={close.date()}'
    request('管理员每日趋势', 'GET', '/api/statistics/trend' + dates, 200, who=admin,
            verify=lambda r: sum(x['checkinCount'] for x in r['data']) >= 1)
    move('CLOSE', 'CLOSED', close)
    request('关闭后核对日志', 'GET', path + '/status-logs', 200, who=owner,
            verify=lambda r: sum(x['businessType'] == 'LECTURE' for x in r['data']) == 6
            and sum(x['registrationId'] == rid for x in r['data']) == 5)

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
    start=beijing_now()+timedelta(days=60)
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
    if a.full_flow:
        full_flow(body,owner,student,admin)
finally:
    output=Path(a.output);output.parent.mkdir(parents=True,exist_ok=True)
    report={'timestamp':datetime.now().astimezone().isoformat(),'baseUrl':a.base,'total':len(rows),'passed':sum(r['passed'] for r in rows),'cases':rows}
    output.write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf8')
    print(f"HTTP checks: {report['passed']}/{report['total']}; sanitized report: {output}")
