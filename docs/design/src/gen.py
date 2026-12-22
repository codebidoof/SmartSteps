"""화면 부분 파일 생성기. 실행: python src/gen.py → src/pages/*.html
반복되는 부품(번호표, 다이얼로그, 드로어)을 한 곳에서 관리한다. pages/*.html은 직접 고치지 않는다."""
import pathlib, itertools
OUT = pathlib.Path(__file__).parent / "pages"
_uid = itertools.count(1)
def uid(p="x"): return f"{p}{next(_uid)}"
def ic(n): return f'<i data-icon="{n}"></i>'
def f(n): return f"{n:,}"

MARK = '<svg class="mark" width="{0}" height="{0}" viewBox="0 0 96 96" aria-hidden="true"><path fill-rule="evenodd" d="M14 12h68a6 6 0 0 1 6 6v60a6 6 0 0 1-6 6H14a6 6 0 0 1-6-6V18a6 6 0 0 1 6-6Zm5 6.5a3.5 3.5 0 1 0 0 7a3.5 3.5 0 0 0 0-7Zm58 0a3.5 3.5 0 1 0 0 7a3.5 3.5 0 0 0 0-7ZM24.5 58h11l-4 16h-11ZM42.5 46h11l-7 28h-11ZM60.5 34h11l-10 40h-11Z"/></svg>'

# ---------- 공통 조각 ----------
MTAG = f'<span class="tag solid">{ic("flag")}목표 달성</span>'
SBAR = f'<div class="sbar" aria-hidden="true"><span>9:41</span><span>{ic("signal_cellular_alt")}{ic("wifi")}{ic("battery_full")}</span></div>'
def topbar(title, back=None, right=""):
    b = f'<button class="icon-btn" aria-label="뒤로" data-goto="{back}">{ic("arrow_back")}</button>' if back else ""
    return f'<header class="topbar">{b}<h1 class="title">{title}</h1>{right}</header>'
def hometop(menu="#drawer"):
    return f'<div class="fieldzone fieldtop">{SBAR}<header class="topbar center"><button class="icon-btn" aria-label="메뉴 열기" data-open="{menu}">{ic("menu")}</button><h1 class="title">Smart Step</h1><span class="gap"></span></header></div>'
def callout(kind, icon, title, body, btn=""):
    return f'<div class="callout {kind}" role="status">{ic(icon)}<div class="body"><strong>{title}</strong>{body}</div>{btn}</div>'
def snack(msg, shown=True, id_="snack"):
    return f'<div class="snackbar-host"><div class="snackbar" id="{id_}" role="status"{"" if shown else " hidden"}><span class="msg">{msg}</span></div></div>'
def overlay(inner, id_="", static=True, cls="", dismiss=True, style=""):
    a = "data-static" if static else "hidden"
    return f'<div class="overlay {cls}" {f"id={id_}" if id_ else ""} data-overlay {a} {"" if dismiss else "data-dismissible=false"} {style}>{inner}</div>'
def seg(opts, on, gotos=None):
    return '<div class="segmented" role="group" aria-label="단위">' + "".join(
        f'<button aria-pressed="{"true" if o==on else "false"}"{f" data-goto={gotos[o]}" if gotos and o!=on else ""}>{o}</button>' for o in opts) + "</div>"
def wheel(vals, on, unit="", label="", off=()):
    i = vals.index(on); s = ""
    for k, v in enumerate(vals):
        c = "on" if k == i else ("far" if abs(k-i) > 1 else "")
        if v in off: c += " off"
        t = f"{v}<small>{unit}</small>" if unit else v
        s += f'<span class="{c}" role="option" aria-selected="{"true" if k==i else "false"}"{" aria-disabled=true" if v in off else ""}>{t}</span>'
    return f'<div class="wheel" role="listbox" aria-label="{label}" tabindex="0">{s}</div>'

def bar(pct, cls=""):
    return f'<div class="bar {cls}" style="--p:{pct}%" role="progressbar" aria-valuenow="{pct}" aria-valuemin="0" aria-valuemax="100" aria-label="목표 진행률"><b></b></div>'

GOAL = 6000
WEEK = [("수",6240),("목",3120),("금",5480),("토",7343),("일",2980),("월",6000)]
def ring(p):
    return f'<span class="ring full">{ic("check")}</span>' if p >= 100 else f'<span class="ring" style="--d:{p}%"></span>'

def bib(steps=4712, goal=GOAL, m=2, tag="", cls="", km=None, kcal=None, mins=None, paused=False, report=False, pause=True, flow=None):
    p = steps*100//goal
    day = '<p class="bib-day">오늘, 12월 22일 화요일' + tag + '</p>'
    edit = f'<button class="icon-btn" aria-label="걸음 수 편집" data-goto="m2/edit/default">{ic("edit")}</button>' if m >= 2 else ""
    link = f'<a class="report-link" href="#" data-goto="m4/report/steps">리포트{ic("chevron_right")}</a>' if report else ""
    top = f'<div class="bib-top">{day}<div class="steps{" long" if steps>=10000 else ""}"><span class="n">{f(steps)}</span>{edit}</div><div class="goal"><span class="of">/ {f(goal)}걸음</span><strong>{p}%</strong>{link}</div>{bar(p)}</div>'
    met = ""
    if m >= 2:
        km = km or f"{steps*0.0007:.1f}"; kcal = kcal or f(round(steps*0.04)); mins = mins if mins is not None else steps//100
        tm = f'{mins}<small>분</small>' if mins < 100 else f'{mins//60}:{mins%60:02d}<small>시간</small>'
        if pause:
            go = flow or ("m2/home/default" if paused else "m2/home/paused")
            pb = f'<button class="pause" aria-label="{"측정 재개" if paused else "측정 일시정지"}" data-goto="{go}">{ic("play_arrow" if paused else "pause")}</button>'
        else: pb = "<span></span>"
        met = (f'<div class="metrics{"" if pause else " no-pause"}"><div class="metric"><span>{ic("route")}</span><span class="nums">{km}<small>km</small></span></div>'
               f'<div class="metric"><span>{ic("local_fire_department")}</span><span class="nums">{kcal}<small>kcal</small></span></div>'
               f'<div class="metric" role="group" aria-label="활동 시간 {f"{mins//60}시간 " if mins>=60 else ""}{mins%60}분"><span>{ic("timer")}</span><span class="nums">{tm}</span></div>{pb}</div>')
    return f'<section class="bib {cls}" aria-label="오늘 걸음 수">{top}{met}</section>'

def week(today=4712, first=False, goal=GOAL, hint_="하루가 지나면 평균을 보여드려요."):
    if first:
        li = "".join(f'<li><span class="ring" style="--d:0%"></span>{d}<span class="val muted">기록 없음</span></li>' for d,_ in WEEK)
        h = '<h2>일일 평균</h2>'; hint = f'<p class="hint" style="margin-top:var(--space-3)">{hint_}</p>'
    else:
        vals = [v for _,v in WEEK]+[today]; avg = round(sum(vals)/7)
        li = "".join(f'<li>{ring(v*100//goal)}{d}<span class="val num">{f(v)}걸음</span></li>' for d,v in WEEK)
        h = f'<h2>일일 평균: <span class="nums">{f(avg)}</span> 걸음</h2>'; hint = ""
    li += f'<li class="today">{ring(today*100//goal)}오늘<span class="val num">{f(today)}걸음</span></li>'
    return f'<section class="week">{h}<ol>{li}</ol>{hint}</section>'

def insight(kind="default"):
    more = f'<button class="icon-btn" aria-label="AI 코치 열기" data-goto="m3/coach/chat">{ic("chevron_right")}</button>'
    more0 = f'<button class="icon-btn" aria-label="AI 코치 열기" data-goto="m3/coach/first">{ic("chevron_right")}</button>'
    off = f'<button class="icon-btn" aria-label="AI 코치 열기" data-goto="m3/coach/offline">{ic("chevron_right")}</button>'
    return {
     "default": f'<section class="insight" aria-label="오늘의 인사이트">{ic("auto_awesome")}<p>목표까지 1,288걸음 남았어요. 13분쯤 걸으면 돼요.</p>{more0}</section>',
     "met": f'<section class="insight" aria-label="오늘의 인사이트">{ic("auto_awesome")}<p>목표보다 1,104걸음 더 걸었어요. 이번 주 두 번째 달성이에요.</p>{more}</section>',
     "big": f'<section class="insight" aria-label="오늘의 인사이트">{ic("auto_awesome")}<p>평소의 여덟 배쯤 걸었어요. 오늘은 충분히 쉬어요.</p>{more}</section>',
     "loading": f'<section class="insight quiet" aria-label="오늘의 인사이트" aria-busy="true">{ic("auto_awesome")}<div class="lines"><div class="skeleton line" style="width:90%"></div><div class="skeleton line" style="width:60%"></div></div>{more0}</section>',
     "few": f'<section class="insight quiet" aria-label="오늘의 인사이트">{ic("auto_awesome")}<p>하루만 더 기록하면 걸음 습관을 분석해 드려요.</p>{more0}</section>',
     "offline": f'<section class="insight quiet" aria-label="오늘의 인사이트">{ic("wifi_off")}<p>인터넷에 연결되면 오늘 걸음을 분석해 드려요. 걸음 수는 계속 기록돼요.</p>{off}</section>',
    }[kind]

def drawer(m=2, static=False):
    s = "m1" if m == 1 else "m2"
    it = [("flag","걸음 목표","m1/goal/default","6,000걸음"),("person","개인 설정","m1/settings/default","")]
    if m >= 2: it += [("edit","걸음 수 편집","m2/edit/default",""),("restart_alt","오늘 걸음 수 초기화","m2/reset/confirm","")]
    li = "".join(f'<button data-goto="{g}">{ic(i)}{t}{f"<em>{e}</em>" if e else ""}</button>' for i,t,g,e in it)
    li += f'<hr class="divider"><button data-goto="m1/exit/confirm">{ic("power_settings_new")}종료</button>'
    d = f'<aside class="drawer" aria-label="메뉴"><div class="brand">{MARK.format(44)}<span class="wordmark">Smart Step</span></div><nav>{li}</nav></aside>'
    return overlay(d, "" if static else "drawer", static, "drawer-overlay")

def home(m=2, notice="", over="", ins=None, wk=None, extra="", drawer_=True, **kw):
    dr = drawer(m) if drawer_ else ""
    if m == 1:
        return f'<div class="app m1">{hometop()}<div class="fieldzone">{bib(m=1, **kw)}</div>{extra}{dr}{over}</div>'
    below = (wk or week()) + (insight(ins) if ins else "")
    return f'<div class="app home2">{hometop()}<div class="scroll"><div class="fieldzone main">{notice}{bib(m=m, **kw)}</div><div class="below">{below}</div></div>{extra}{dr}{over}</div>'

KBN = '<div class="kbd" aria-hidden="true">' + "".join("<div>"+"".join(f"<span>{c}</span>" for c in r)+"</div>" for r in ("123","456","789")) + f'<div><span class="fn">{ic("backspace")}</span><span>0</span><span class="go">{ic("check")}</span></div></div>'
KBK = '<div class="kbd" aria-hidden="true">' + "".join("<div>"+"".join(f"<span>{c}</span>" for c in r)+"</div>" for r in ("1234567890","ㅂㅈㄷㄱㅅㅛㅕㅑㅐㅔ","ㅁㄴㅇㄹㅎㅗㅓㅏㅣ","ㅋㅌㅊㅍㅠㅜㅡ")) + f'<div><span class="fn">!#1</span><span class="wide">한국어</span><span class="fn">.</span><span class="go">{ic("keyboard_return")}</span></div></div>'

# ---------- 페이지 뼈대 ----------
def state(id_, label, html, trig="", note=""):
    return f'<div class="v-state" data-state="{id_}" data-label="{label}" data-trigger="{trig}" data-note="{note}">\n{html}\n</div>'
def screen(id_, title, purpose, states):
    return f'<article class="v-screen" data-screen="{id_}" data-title="{title}" data-purpose="{purpose}">\n' + "\n".join(states) + "\n</article>"
def page(id_, title, group, lead, body):
    (OUT/f"{id_}.html").write_text(f'<section class="v-page" data-page="{id_}" data-title="{title}" data-group="{group}">\n<h1>{title}</h1><p class="v-lead">{lead}</p>\n{body}\n</section>\n', encoding="utf-8")

# ---------- 마일스톤 1 ----------
def pick(label, val, unit, goto="", open_=False, menu=""):
    g = f'data-goto="{goto}"' if goto else ""
    return f'<div class="pick"><span>{label}</span><button {g} class="{"is-open" if open_ else ""}" aria-haspopup="{"listbox" if menu or label=="성별" else "dialog"}" aria-label="{label} {val}{unit}"><span>{val}<small>{unit}</small></span>{ic("arrow_drop_down")}</button>{menu}</div>'
def profile(h=("170","cm"), w=("60","kg"), open_=False, over=""):
    menu = f'<div class="menu" role="listbox"><button role="option" aria-selected="true" data-goto="m1/profile/default">여성{ic("check")}</button><button role="option" aria-selected="false" data-goto="m1/profile/default">남성</button></div>' if open_ else ""
    sk = '<button class="btn text {}" data-goto="m1/permission/sheet1" {}>건너뛰기</button>'
    return f'''<div class="app"><div class="onb onb-wide"><div class="onb-side">{SBAR}<header class="topbar"><span class="title"></span>{sk.format("skip","")}</header><div class="onb-copy"><h1>내 프로필</h1><p>입력한 정보로 거리와 칼로리를 더 정확하게 계산해요.</p></div></div>
<div class="onb-main onb"><div class="skip-wide">{sk.format("","")}</div><div class="onb-form">{pick("성별","여성","", "m1/profile/gender", open_, menu)}{pick("키",h[0],h[1],"m1/height/cm")}{pick("몸무게",w[0],w[1],"m1/weight/kg")}<button class="btn block" data-goto="m1/permission/sheet1">시작</button></div></div></div>{over}</div>'''

def height_dlg(u):
    w = wheel(["168","169","170","171","172"],"170","cm","키, cm") if u=="cm" else wheel(["3","4","5","6","7"],"5","ft","피트")+wheel(["5","6","7","8","9"],"7","in","인치")
    return overlay(f'<div class="dialog" role="dialog" aria-label="키"><h2>키</h2><p>거리를 계산하는 데 써요.</p>{seg(["cm","ft/in"],u,{"cm":"m1/height/cm","ft/in":"m1/height/ftin"})}<div class="wheels">{w}</div><div class="actions"><button class="btn text" data-goto="m1/profile/default">취소</button><button class="btn" data-goto="m1/profile/{"default" if u=="cm" else "imperial"}">확인</button></div></div>')
def weight_dlg(u):
    w = wheel(["58","59","60","61","62"],"60","kg","몸무게, kg") if u=="kg" else wheel(["130","131","132","133","134"],"132","lbs","몸무게, lbs")
    return overlay(f'<div class="dialog" role="dialog" aria-label="몸무게"><h2>몸무게</h2><p>칼로리를 계산하는 데 써요.</p>{seg(["kg","lbs"],u,{"kg":"m1/weight/kg","lbs":"m1/weight/lbs"})}<div class="wheels">{w}</div><div class="actions"><button class="btn text" data-goto="m1/profile/default">취소</button><button class="btn" data-goto="m1/profile/{"default" if u=="kg" else "imperial"}">확인</button></div></div>')

def sheet(inner, locked=False, id_="", static=True):
    return overlay(f'<div class="sheet {"locked" if locked else ""}" role="dialog" aria-modal="true">{inner}</div>', id_, static, "sheet-overlay", not locked)
S1 = sheet(f'<div class="bubble-icon">{ic("directions_walk")}</div><div class="head"><h2>걸음을 세려면 신체 활동 권한이 필요해요</h2><p>휴대폰의 움직임 센서로 걸음을 세요. 권한이 없으면 걸음 수를 기록할 수 없어요.</p></div><button class="btn block" data-goto="m1/permission/sheet2">접근 허용</button>', True)
S2 = sheet(f'<div class="bubble-icon">{ic("settings")}</div><div class="head"><h2>설정에서 권한을 켜 주세요</h2><p>권한 창을 더 띄울 수 없어요. 아래 순서대로 직접 켜 주세요.</p></div><ol class="howto"><li><span class="nums">1</span>권한</li><li><span class="nums">2</span>신체 활동</li><li><span class="nums">3</span>허용</li></ol><button class="btn block" data-goto="m1/permission/sheet3">설정 열기</button>', True)
S3 = sheet(f'<div class="bubble-icon">{ic("battery_saver")}</div><div class="head"><h2>화면을 꺼도 계속 세도록 해 주세요</h2><p>일부 휴대폰은 배터리를 아끼려고 앱을 멈춰요. 백그라운드 실행을 허용하면 걸음을 빠짐없이 기록해요.</p></div><button class="btn block" data-goto="m1/home/zero">계속</button>')

def goal_sheet(static=True):
    return sheet('<div class="head"><h2>하루 목표</h2><p>매일 걷고 싶은 걸음 수를 골라 주세요.</p></div><div class="wheels">'+wheel(["4,000","5,000","6,000","7,000","8,000"],"6,000","","하루 목표 걸음 수")+'</div><div class="btns"><button class="btn block" data-goto="m1/goal/saved">저장</button><button class="btn text block" data-goto="m1/home/default">취소</button></div>')

def settings(h="170cm", snackb="", over="", back="m1/home/default"):
    def row(t,d,v,g): return f'<button class="set" data-goto="{g}"><span class="text"><strong>{t}</strong><span>{d}</span></span><span class="v">{v}{ic("arrow_drop_down")}</span></button>'
    return f'<div class="app">{SBAR}{topbar("개인 설정", back)}<div class="scroll"><div class="set-wrap"><div class="set-list">{row("성별","칼로리 계산에 써요","여성","m1/settings/default")}{row("키","거리 계산에 써요",h,"m1/settings/unsaved")}{row("몸무게","칼로리 계산에 써요","60kg","m1/settings/default")}</div></div><div class="footer"><button class="btn block" data-goto="m1/settings/saved">저장</button></div></div>{snackb}{over}</div>'

EXIT = overlay(f'<div class="dialog center" role="alertdialog" aria-label="종료 확인"><div class="bubble-icon">{ic("power_settings_new")}</div><h2>Smart Step을 끌까요?</h2><p>앱이 완전히 꺼지고, 백그라운드에서도 걸음을 세지 않아요.</p><button class="btn block" data-goto="m1/splash/default">종료하기</button></div>')

page("m1","1. 시작과 홈","마일스톤","스플래시, 프로필, 권한, 기본 홈. 이 페이지의 질문: 오늘 얼마나 걸었나?", "\n".join([
 screen("splash","스플래시","앱을 알아보게 한다. 단색 배경, 잠깐 보였다가 다음 화면으로 넘어간다.",[
  state("default","기본",f'<div class="app splash" data-goto="m1/profile/default">{SBAR}{MARK.format(120)}<span class="wordmark">Smart Step</span></div>',"앱 실행","누르면 프로필로 이어진다(시안용). 두 번째 실행부터는 홈으로 간다.")]),
 screen("profile","프로필 설정","주요 액션: 시작. 기본값이 채워져 있어 바로 넘어갈 수 있다.",[
  state("default","기본",profile(),"첫 실행","기본값: 여성, 170cm, 60kg"),
  state("gender","성별 고르는 중",profile(open_=True),"성별 누름"),
  state("imperial","ft/in, lbs로 바꿈",profile(("5ft 7in",""),("132","lbs")),"단위를 바꾸고 확인","거리 단위도 mi로 바뀐다.")]),
 screen("height","키 선택","주요 액션: 확인. 단위에 따라 열 개수가 달라진다.",[
  state("cm","cm, 열 1개",profile(over=height_dlg("cm")),"키 누름"),
  state("ftin","ft/in, 열 2개",profile(over=height_dlg("ft/in")),"ft/in으로 전환","170cm에 가장 가까운 5ft 7in에서 시작한다.")]),
 screen("weight","몸무게 선택","주요 액션: 확인.",[
  state("kg","kg",profile(over=weight_dlg("kg")),"몸무게 누름"),
  state("lbs","lbs",profile(over=weight_dlg("lbs")),"lbs로 전환")]),
 screen("permission","권한 요청","걸음을 세는 데 필요한 권한을 받는다. 시트마다 버튼은 하나다.",[
  state("sheet1","시트 1: 이유 설명",home(1,steps=0,over=S1,drawer_=False),"시스템 권한 창에서 처음 거부","닫을 수 없다. 버튼을 누르면 시스템 권한 창을 다시 띄운다."),
  state("sheet2","시트 2: 설정 안내",home(1,steps=0,over=S2,drawer_=False),"다시 거부","닫을 수 없다. 설정에서 돌아왔을 때 권한이 켜져 있으면 사라진다."),
  state("sheet3","시트 3: 백그라운드 실행",home(1,steps=0,over=S3,drawer_=False),"권한 허용 뒤, 백그라운드를 제한하는 기기","밀거나 바깥을 눌러 닫을 수 있다.")]),
 screen("home","홈","오늘 걸음 수를 한눈에 본다. 지표가 없는 단계라 번호표가 화면을 채운다.",[
  state("default","진행 중",home(1),"걸음 측정 중"),
  state("zero","0걸음",home(1,steps=0),"하루의 시작"),
  state("met","목표 달성",home(1,steps=6204,cls="is-met",tag=MTAG),"걸음 수가 목표 이상","막대는 100%에서 멈추고 퍼센트는 계속 오른다."),
  state("drawer","드로어, 항목 3개",home(1,over=drawer(1,True),drawer_=False),"왼쪽 위 메뉴 누름","바깥을 누르거나 뒤로 가면 닫힌다. 종료는 항상 마지막이다.")]),
 screen("goal","걸음 목표","주요 액션: 저장. 1,000에서 40,000까지 1,000 단위로 고른다.",[
  state("default","고르는 중",home(1,over=goal_sheet()),"드로어에서 걸음 목표 누름"),
  state("saved","저장됨",home(1,goal=7000,extra=snack("하루 목표를 7,000걸음으로 바꿨어요.")),"저장 누름","T3 스낵바. 진행률도 새 목표로 바로 다시 계산한다.")]),
 screen("settings","개인 설정","주요 액션: 저장. 프로필 설정과 같은 정보를 설정 화면 형태로 보여 준다.",[
  state("default","기본",settings(),"드로어에서 개인 설정 누름"),
  state("saved","저장됨",settings(snackb=snack("개인 설정을 저장했어요.")),"저장 누름","T3 스낵바"),
  state("unsaved","저장하지 않고 나가기",settings("172cm",over=overlay('<div class="dialog" role="alertdialog" aria-label="저장하지 않은 변경"><h2>바꾼 내용을 버릴까요?</h2><p>키를 172cm로 바꾼 내용이 아직 저장되지 않았어요.</p><div class="actions"><button class="btn text" data-goto="m1/home/default">버리기</button><button class="btn" data-goto="m1/settings/default">계속 수정</button></div></div>',dismiss=False)),"값을 바꾼 뒤 뒤로 가기","T6. 입력한 내용을 잃을 수 있어 결정이 필요하다.")]),
 screen("exit","종료","앱과 백그라운드 측정을 완전히 끈다.",[
  state("confirm","종료 확인",home(1,over=EXIT),"드로어에서 종료 누름","T6. 바깥을 누르면 닫힌다.")]),
]))

# ---------- 마일스톤 2 ----------
def edit_dlg(val="4,712", err="", focus=False, kb=False, date="2026년 12월 22일"):
    i = uid("steps"); e = uid("err")
    help_ = f'<div class="help" id="{e}">{ic("error")}{err}</div>' if err else ""
    cls = "is-error" if err else ("is-focus" if focus else "")
    d = f'''<div class="dialog" role="dialog" aria-label="걸음 수 편집"><h2>걸음 수 편집</h2><p>거리, 칼로리, 시간도 함께 다시 계산해요.</p>
<div class="pick"><span>날짜</span><button data-goto="m2/date/default" aria-label="날짜 {date}"><span>{date}</span>{ic("calendar_month")}</button></div>
<div class="field {cls}" style="outline:none"><label for="{i}">걸음 수</label><div class="control"><input id="{i}" inputmode="numeric" value="{val}" placeholder="예: 6,000" {f'aria-invalid="true" aria-describedby="{e}"' if err else ""}><span class="muted">걸음</span></div>{help_}</div>
<div class="actions"><button class="btn text" data-goto="m2/home/default">취소</button><button class="btn" data-goto="m2/edit/saved">저장</button></div></div>'''
    return overlay(d, cls="kb" if kb else "") + (KBN if kb else "")
DATE = overlay('<div class="dialog" role="dialog" aria-label="날짜 선택"><h2>날짜</h2><p>오늘까지의 기록만 고칠 수 있어요.</p><div class="wheels">'
  + wheel(["2024","2025","2026","2027","2028"],"2026","년","연도",("2027","2028")) + wheel(["10","11","12","1","2"],"12","월","월",("1","2")) + wheel(["20","21","22","23","24"],"22","일","일",("23","24"))
  + '</div><div class="actions"><button class="btn text" data-goto="m2/edit/default">취소</button><button class="btn" data-goto="m2/edit/default">확인</button></div></div>')
RESET = overlay('<div class="dialog" role="alertdialog" aria-label="초기화 확인"><h2>오늘 걸음 수를 초기화할까요?</h2><p>오늘 기록한 4,712걸음과 거리, 칼로리, 시간이 0이 돼요. 되돌릴 수 없어요.</p><div class="actions"><button class="btn text" data-goto="m2/home/default">취소</button><button class="btn danger" data-goto="m2/reset/done">초기화</button></div></div>')
PTAG = f'<span class="tag warn">{ic("pause")}일시정지됨</span>'
PAUSED = callout("warning","pause_circle","측정이 일시정지됐어요","지금 걷는 걸음은 기록되지 않아요.")

def noti(steps=4712, big=False, status="", paused=False):
    p = min(steps*100//GOAL,100)
    st = f'<p class="status">{status}</p>' if status else ""
    who = '<p class="who">Smart Step, 2분</p>' if big else ""
    right = f'<button class="icon-btn" aria-label="{"접기" if big else "펼치기"}" data-state-to="{"collapsed" if big else "expanded"}">{ic("expand_less" if big else "expand_more")}</button>'
    openb = f'<button class="open" aria-label="앱 열기" data-goto="m2/home/default">{ic("chevron_right")}</button>' if big else ""
    stats = f'<div class="stats"><span class="nums"><span class="ic">{ic("directions_walk")}</span>{f(steps)}</span><span class="nums"><span class="ic">{ic("local_fire_department")}</span>{f(round(steps*.04))}</span></div>'
    mid = f'<div class="mid">{stats}{bar(p)}{st}</div>'
    body = (f'<span class="app-ic">{MARK.format(24)}</span>{who}{right}<span></span>{mid}{openb}' if big else f'<span class="app-ic">{MARK.format(24)}</span>{mid}{right}')
    return f'<div class="app shade">{SBAR}<div class="clock"><b>9:41</b>12월 22일 화요일</div><section class="noti {"is-paused" if paused else ""}" aria-label="Smart Step 알림">{body}</section></div>'

page("m2","2. 측정과 기록","마일스톤","지표, 일시정지, 기록 수정, 상시 알림. 이 페이지의 질문: 측정이 잘 되고 있나, 기록은 맞나?", "\n".join([
 screen("home","홈: 지표와 일일 평균","오늘 걸음 수가 먼저, 지표와 지난 7일이 그다음이다.",[
  state("default","진행 중",home(),"걸음 측정 중","일시정지 버튼을 눌러 보세요."),
  state("paused","일시정지",home(cls="is-paused",paused=True,tag=PTAG,notice=PAUSED),"일시정지 누름","T4. 측정이 멈춘 동안 계속 보인다. 숫자와 막대도 힘을 뺀다."),
  state("met","목표 달성",home(steps=7104,cls="is-met",tag=MTAG,wk=week(7104)),"걸음 수가 목표 이상","화면 안에서만 강조하고 흐름을 끊지 않는다."),
  state("big","큰 숫자",home(steps=42318,goal=40000,cls="is-met",tag=MTAG,wk=week(42318,goal=40000)),"하루 42,318걸음, 최대 목표","100분이 넘으면 7:03시간처럼 시:분으로 줄여 쓴다. 스크린 리더는 7시간 3분으로 읽는다."),
  state("first","첫날",home(steps=312,wk=week(312,first=True)),"설치 당일, 지난 기록 없음"),
  state("noperm","권한이 꺼짐",home(cls="is-paused",pause=False,notice=callout("warning","warning","신체 활동 권한이 꺼져 있어요","다시 켜야 걸음을 셀 수 있어요.",'<button class="btn text">설정 열기</button>')),"쓰던 중 시스템 설정에서 권한을 끔","T4. 이미 쌓은 기록은 그대로 보여 준다."),
  state("nosensor","걸음 센서 없음",home(steps=0,wk=week(0,first=True,hint_="걸음 수를 입력하면 평균을 보여드려요."),cls="is-paused",pause=False,notice=callout("info","info","이 기기에는 걸음 센서가 없어요","걸음 수를 직접 입력할 수 있어요.",'<button class="btn text" data-goto="m2/edit/default">직접 입력</button>')),"센서가 없는 기기","T4. 할 수 있는 일(직접 입력)을 바로 제안한다."),
  state("drawer","드로어, 항목 5개",home(over=drawer(2,True),drawer_=False),"왼쪽 위 메뉴 누름","종료는 항상 마지막이다.")]),
 screen("edit","걸음 수 편집","주요 액션: 저장. 고른 날짜의 걸음 수를 고친다.",[
  state("default","기본",home(over=edit_dlg()),"편집 아이콘 또는 드로어"),
  state("keyboard","키보드가 올라옴",home(over=edit_dlg("47",focus=True,kb=True)),"걸음 수 입력란 누름","다이얼로그가 키보드 위로 올라가 저장 버튼이 가려지지 않는다."),
  state("empty","빈 값",home(over=edit_dlg("","걸음 수를 입력해 주세요.")),"비운 채 저장","T1. 저장 버튼은 막지 않고, 누르면 이유를 알려 준다."),
  state("range","범위 초과",home(over=edit_dlg("250,000","100,000걸음까지 입력할 수 있어요.")),"100,000 초과 입력","T1"),
  state("saved","저장됨",home(steps=5200,wk=week(5200),extra=snack("12월 22일 걸음 수를 5,200걸음으로 바꿨어요.")),"저장 누름","T3 스낵바")]),
 screen("date","날짜 선택","편집할 날짜를 고르고 이전 창으로 돌아간다.",[
  state("default","연, 월, 일",home(over=DATE),"편집 창에서 날짜 누름","오늘 이후는 흐리게 보이고 멈추지 않는다.")]),
 screen("reset","오늘 걸음 수 초기화","되돌릴 수 없는 액션이라 한 번 확인한다.",[
  state("confirm","확인",home(over=RESET),"드로어에서 초기화 누름","T6. 무엇이 사라지는지 숫자로 알려 준다."),
  state("done","초기화됨",home(steps=0,wk=week(0),extra=snack("오늘 걸음 수를 초기화했어요.")),"초기화 누름","T3 스낵바. 실행 취소는 없다.")]),
 screen("noti","상시 알림","앱을 열지 않고 걸음 수를 확인한다. Android 기본 알림 배치를 따른다.",[
  state("collapsed","접힘",noti(),"측정 중"),
  state("expanded","펼침",noti(big=True),"화살표 누름","오른쪽 원형 버튼은 앱을 연다."),
  state("paused","일시정지됨",noti(big=True,status="일시정지됨. 걸음을 세지 않아요.",paused=True),"앱에서 일시정지"),
  state("met","목표 달성",noti(7104,big=True,status="오늘 목표를 달성했어요."),"걸음 수가 목표 이상","새 알림을 울리지 않고 문구만 바뀐다.")]),
]))

# ---------- 마일스톤 3 ----------
SUG = ["운동 추천","오늘 추세 설명","오늘 목표 달성 방법"]
def coach(log, notice="", val="", kb=False, off=False, busy=False, summary=None):
    dis = "disabled" if off or busy else ""
    ch = "".join(f'<button class="chip" {dis} data-goto="m3/coach/thinking">{s}</button>' for s in SUG)
    s = summary or '<strong>평소보다 8% 덜 걸었어요</strong>오늘 4,712걸음, 일일 평균 5,125걸음'
    i = uid("q")
    return f'''<div class="app {"with-kb" if kb else ""}">{SBAR}{topbar("AI 코치","m3/home/default")}<div class="coach"><div class="coach-side"><div class="coach-sum">{s}</div><div class="sugs">{ch}</div></div>
<div class="talk">{notice}<div class="log" role="log" aria-label="대화">{log}</div><div class="composer"><div class="in"><div class="field {"is-focus" if kb else ""}" style="outline:none"><div class="control"><input id="{i}" aria-label="질문" placeholder="걷기에 대해 물어보세요" value="{val}"></div></div><button class="btn send" aria-label="보내기" {dis} data-goto="m3/coach/thinking">{ic("send")}</button></div><div class="sugs">{ch}</div></div></div></div>{KBK if kb else ""}</div>'''
def me(t): return f'<div class="msg-me">{t}</div>'
def ai(t, cls=""): return f'<div class="msg-ai {cls}">{t}</div>'
FINE = '<p class="fine">AI 답변은 정확하지 않을 수 있어요.</p>'
HELLO = '<div class="hello">'+f'<div class="bubble-icon">{ic("auto_awesome")}</div>'+'<h2>오늘 걸음, 같이 살펴볼까요?</h2><p>기록한 걸음을 바탕으로 답해요. 제안을 누르거나 직접 물어보세요.</p></div>'
Q1 = me("오늘 목표 달성 방법")
A1 = ai("<p>1,288걸음 남았어요. 보통 걸음으로 13분쯤이에요.</p><ul><li>점심 먹고 건물 한 바퀴: 약 600걸음</li><li>퇴근길에 한 정거장 먼저 내리기: 약 800걸음</li></ul>"+FINE)
LONG = ai("<p>지난 7일은 날마다 차이가 컸어요. 토요일에 7,343걸음으로 가장 많이 걸었고, 다음 날인 일요일은 2,980걸음으로 가장 적었어요.</p><p>목표를 채운 날은 수요일, 토요일, 월요일로 세 번이에요. 목요일과 일요일은 목표의 절반쯤에서 멈췄어요.</p><ul><li>적게 걷는 날에는 점심 뒤 10분만 걸어도 약 1,000걸음이 늘어요.</li><li>토요일처럼 오래 걷는 날 다음에는 가볍게 3,000걸음만 채워도 괜찮아요.</li><li>목표를 매일 채우기 어렵다면 5,000걸음으로 잠시 낮춰 보세요. 드로어의 걸음 목표에서 바꿀 수 있어요.</li></ul>"+FINE)
FAIL = ai(f'<p class="t">{ic("error")}답변을 받지 못했어요</p><p>질문은 그대로 남아 있어요. 잠시 뒤 다시 시도해 주세요.</p><button class="btn text" data-goto="m3/coach/thinking">다시 시도</button>',"fail")

page("m3","3. AI 코치","마일스톤","홈의 한 줄 인사이트와 대화형 코치. 이 페이지의 질문: 지금 속도면 괜찮나, 무엇을 하면 되나?", "\n".join([
 screen("home","홈: 오늘의 인사이트","분석 한 줄을 읽고, 궁금하면 코치를 연다.",[
  state("default","인사이트",home(ins="default"),"분석 완료"),
  state("met","목표 달성",home(steps=7104,cls="is-met",tag=MTAG,wk=week(7104),ins="met"),"걸음 수가 목표 이상"),
  state("loading","분석 중",home(ins="loading"),"앱을 열고 분석을 기다림","카드만 스켈레톤. 나머지는 바로 보인다."),
  state("few","데이터 부족",home(steps=312,wk=week(312,first=True),ins="few"),"기록이 하루 미만"),
  state("offline","오프라인",home(ins="offline"),"인터넷 연결 없음","걸음 측정에는 영향이 없다는 점을 함께 알린다.")]),
 screen("coach","AI 코치","주요 액션: 질문 보내기.",[
  state("first","첫 진입",coach(HELLO),"더보기 누름, 대화 없음","제안 버튼을 누르면 바로 답변을 만든다."),
  state("chat","대화",coach(Q1+A1),"답변 도착"),
  state("thinking","답변 만드는 중",coach(Q1+ai('<span class="t" data-goto="m3/coach/chat"><span class="dots" aria-hidden="true"><i></i><i></i><i></i></span>기록을 살펴보고 있어요</span>'),busy=True),"질문 전송","답변이 끝날 때까지 새 질문은 보낼 수 없다. 말풍선을 누르면 답변으로 넘어간다(시안용)."),
  state("long","긴 답변",coach(me("오늘 추세 설명")+LONG),"긴 답변 도착","대화 영역만 스크롤되고 입력창은 고정된다."),
  state("keyboard","키보드가 올라옴",coach(Q1+A1,val="비 오는 날에는 어떻게 걸어요?",kb=True),"입력란 누름","입력창과 제안이 키보드 위로 올라간다."),
  state("fail","답변 실패",coach(Q1+FAIL),"서버 오류나 시간 초과","T4. 실패한 질문 바로 아래에 다시 시도를 둔다."),
  state("offline","오프라인",coach(Q1+A1,off=True,notice=callout("warning","wifi_off","인터넷에 연결되어 있지 않아요","연결되면 다시 질문할 수 있어요. 지난 대화는 볼 수 있어요.")),"인터넷 연결 없음","T4. 보내기와 제안만 막는다.")]),
]))

# ---------- 마일스톤 4 ----------
THIS = [("일",20,2980),("월",21,6000),("화",22,4712),("수",23,None),("목",24,None),("금",25,None),("토",26,None)]
LAST = [("일",13,4105),("월",14,5870),("화",15,6412),("수",16,6240),("목",17,3120),("금",18,5480),("토",19,7343)]
HUGE = [("일",13,38204),("월",14,41870),("화",15,40112),("수",16,42240),("목",17,39120),("금",18,42318),("토",19,100000)]
MET = {"steps":("걸음 수",lambda s:s,"걸음",lambda v:f(v)),"kcal":("칼로리",lambda s:round(s*.04),"kcal",lambda v:f(v)),
       "time":("시간",lambda s:s//100,"분",lambda v:f(v)),"dist":("거리",lambda s:round(s*.0007,1),"km",lambda v:f"{v:,.1f}")}
def report(metric="steps", data=THIS, rng="12월 20일~26일", now=True, empty=False, goal=GOAL):
    name, fn, unit, fm = MET[metric]
    vals = [fn(s) for _,_,s in data if s is not None]
    tot = sum(vals); avg = tot/len(vals) if vals else 0
    avg = round(avg,1) if metric=="dist" else round(avg)
    if empty: tot = avg = 0
    mx = max(vals+[1]); li = ""
    for d,n,s in data:
        if s is None:
            li += f'<li class="day future"><div class="d"><strong>{d}</strong><span>{n}일</span></div><span class="fine">아직 오지 않은 날이에요</span><span></span></li>'; continue
        v = fn(s); p = s*100//goal if metric=="steps" else round(v*100/mx)
        pct = f'<span class="pct">목표의 {p}%</span>' if metric=="steps" else ""
        t = " today" if now and n == 22 else ""
        li += f'<li class="day{t}"><div class="d"><strong>{"오늘" if t else d}</strong><span>{n}일</span></div>{bar(min(p,100),"mini")}<div class="r"><span class="nums{" six" if len(fm(v))>6 else ""}">{fm(v)}<small>{unit}</small></span>{pct}</div></li>'
    tabs = "".join(f'<button class="chip {"is-selected" if k==metric else ""}" aria-pressed="{"true" if k==metric else "false"}" data-goto="m4/report/{k}">{m[0]}</button>' for k,m in MET.items())
    prev = "m4/report/empty" if not now else "m4/report/last"
    nx = "disabled" if now else 'data-goto="m4/report/steps"'
    lst = f'<div class="nodata"><h2>이 주에는 기록이 없어요</h2><p>Smart Step을 쓰기 전이거나 측정을 멈춘 주예요.</p><button class="btn outline" data-goto="m4/report/steps">이번 주로 가기</button></div>' if empty else f'<ol class="days">{li}</ol>'
    return f'''<div class="app">{SBAR}{topbar("리포트","m4/home/default")}<div class="report"><div class="report-left"><section class="sumcard" aria-label="주간 요약"><div class="big">{fm(tot)}<small>{unit}</small></div><p>일일 평균 {fm(avg)}{unit}</p></section>
<div class="weeknav"><button class="icon-btn" aria-label="이전 주" data-goto="{prev}">{ic("chevron_left")}</button><span>{rng}</span><button class="icon-btn" aria-label="다음 주" {nx}>{ic("chevron_right")}</button></div><div class="tabs" role="group" aria-label="지표">{tabs}</div></div>{lst}</div></div>'''

page("m4","4. 리포트","마일스톤","주간 리포트와 완성된 홈. 이 페이지의 질문: 이번 주는 어땠나?", "\n".join([
 screen("home","홈: 완성본","모든 기능이 들어간 최종 홈. 리포트 링크는 목표 줄 오른쪽에 둔다.",[
  state("default","진행 중",home(ins="default",report=True,flow="m4/home/paused"),"걸음 측정 중"),
  state("paused","일시정지",home(cls="is-paused",paused=True,tag=PTAG,notice=PAUSED,ins="default",report=True,flow="m4/home/default"),"일시정지 누름"),
  state("met","목표 달성",home(steps=7104,cls="is-met",tag=MTAG,wk=week(7104),ins="met",report=True,flow="m4/home/paused"),"걸음 수가 목표 이상"),
  state("big","큰 숫자",home(steps=42318,goal=40000,cls="is-met",tag=MTAG,wk=week(42318,goal=40000),ins="big",report=True,flow="m4/home/paused"),"하루 42,318걸음, 최대 목표")]),
 screen("report","리포트","이번 주 추세를 확인한다. 카드의 막대로 요일을 바로 비교한다.",[
  state("steps","걸음 수, 이번 주",report(),"홈에서 리포트 누름","막대는 하루 목표 대비. 아직 오지 않은 날은 테두리만 남긴다. 다음 주로는 갈 수 없다."),
  state("kcal","칼로리",report("kcal"),"칼로리 누름","목표가 없는 지표의 막대는 그 주 최고치 대비다."),
  state("time","시간",report("time"),"시간 누름"),
  state("dist","거리",report("dist"),"거리 누름"),
  state("last","지난주",report(data=LAST,rng="12월 13일~19일",now=False),"왼쪽 화살표 누름"),
  state("empty","기록 없는 주",report(data=[],rng="12월 6일~12일",now=False,empty=True),"설치 전 주로 이동"),
  state("huge","큰 숫자",report(data=HUGE,rng="12월 13일~19일",now=False,goal=40000),"하루 최대 100,000걸음")]),
]))

# ---------- 디자인 시스템 ----------
def fig(html, cap, w=False): return f'<figure{" class=w" if w else ""}>{html}<figcaption>{cap}</figcaption></figure>'
def sec(id_, t, d, body, note=""):
    return f'<div class="v-section" id="c-{id_}"><h2>{t}</h2><p>{d}</p><div class="v-specimen app">{body}</div>{f"<p class=v-note>{note}</p>" if note else ""}</div>'
def btns(cls, t): return "".join(fig(f'<button class="btn {cls} {s}" {"disabled" if s=="is-disabled" else ""}>{t}</button>', c) for s,c in (("",f"{cls or 'primary'}"),("is-hover","hover"),("is-focus","focus"),("is-pressed","pressed"),("is-loading","loading"),("is-disabled","disabled")))
def fld(v,cls="",h="",dis=""):
    i=uid("f"); return f'<div class="field {cls}" style="outline:none"><label for="{i}">걸음 수</label><div class="control"><input id="{i}" value="{v}" placeholder="예: 6,000" {dis}><span class="muted">걸음</span></div>{h}</div>'
ICONS = "menu,arrow_back,edit,pause,play_arrow,chevron_left,chevron_right,arrow_drop_down,expand_more,expand_less,check,flag,person,restart_alt,power_settings_new,route,local_fire_department,timer,directions_walk,calendar_month,auto_awesome,send,settings,battery_saver,pause_circle,warning,info,error,wifi_off"
def rend(t, d, r, extra=""): return f'<div class="v-section"><h2>{t}</h2><p>{d}</p><div data-render="{r}" {extra}></div></div>'
use = [("색상","field, primary, surface, 중립색, error, info","+ warning, progress","+ primary-container(대화)","변화 없음"),
 ("글꼴","display-lg, wordmark, headline, title, body, label, metric(휠)","+ display, caption","변화 없음","+ display-sm"),
 ("컴포넌트","버튼, 선택 필드, 메뉴, 휠, 단위 전환, 다이얼로그, 시트, 상단 바, 드로어, 번호표, 막대, 스낵바","+ 지표, 일시정지, 요일 원, 입력, 콜아웃, 태그, 알림, 숫자 키보드","+ 인사이트 카드, 말풍선, 입력창, 제안 칩, 스켈레톤","+ 요약 카드, 주 이동, 지표 탭, 요일 카드")]
usage = '<div class="v-stage"><table class="v-table"><thead><tr><th></th><th>마일스톤 1</th><th>마일스톤 2</th><th>마일스톤 3</th><th>마일스톤 4</th></tr></thead><tbody>'+"".join("<tr>"+"".join(f"<td>{c}</td>" for c in r)+"</tr>" for r in use)+"</tbody></table></div>"
DAY = lambda c,d,n,v,p: f'<div class="day {c}"><div class="d"><strong>{d}</strong><span>{n}일</span></div>{bar(p,"mini") if v else "<span class=fine>아직 오지 않은 날이에요</span>"}<div class="r">{f"<span class=nums>{v}<small>걸음</small></span><span class=pct>목표의 {p}%</span>" if v else ""}</div></div>'
page("ds","디자인 시스템","기초","마라톤 번호표에서 출발했다. 코발트 면 위에 번호표가 붙고, 숫자와 진행률 막대가 같은 각도로 기울어 앞으로 나간다. 원칙: 숫자가 먼저, 파랑은 한 가지, 기울기는 숫자와 막대에만.", "\n".join([
 f'<div class="v-section"><h2>마일스톤별 사용 현황</h2><p>각 단계에서 처음 등장하는 것. .pen 파일의 페이지별 정리 기준이다.</p>{usage}</div>',
 rend("원색","화면은 이 값을 직접 쓰지 않고 아래 역할을 거친다.","primitives"),
 rend("역할 색상","field는 번호표 뒤의 면, progress는 진행률 전용이다.","roles"),
 '<div class="v-section"><h2>대비 (WCAG 2.2 AA)</h2><p>빌드가 계산한 값이다. 텍스트 4.5:1, UI 3:1.</p><details><summary>전체 표 보기</summary><div data-render="contrast"></div></details></div>',
 '<div class="v-section"><h2>글꼴</h2><p>Barlow Condensed(숫자, 워드마크)는 항상 기울이고, 한글은 IBM Plex Sans KR로 곧게 쓴다. 둘 다 Google Fonts에서 무료다.</p><div class="v-card" data-render="type" data-sample="오늘 4,712걸음을 걸었어요"></div></div>',
 rend("간격","4px 격자","space"), rend("모서리","번호표 8, 버튼 6. 둥근 원은 요일 원과 알림에만.","radius"), rend("높이","다크에서는 표면 밝기로 구분한다.","elevation"),
 rend("아이콘","Material Symbols Sharp. 재생과 일시정지만 채운다.","icons",f'data-names="{ICONS}"'),
 sec("logo","로고","번호표 안의 막대 세 개가 한 걸음씩 올라간다. SVG는 docs/design/assets에 있다.", fig(f'<span style="color:var(--color-field)">{MARK.format(96)}</span>',"logo-mark-cobalt.svg")+fig(f'<div style="background:var(--color-field);color:var(--color-on-field);padding:var(--space-4);border-radius:var(--radius-lg)">{MARK.format(96)}</div>',"logo-mark-white.svg")+fig('<span class="wordmark">Smart Step</span>',"워드마크")),
 sec("btn","버튼","한 화면에 주요 버튼은 하나. 문구는 동작으로 쓴다.", btns("","저장")+fig('<button class="btn outline">이번 주로 가기</button>',"outline")+fig('<button class="btn text">취소</button>',"text")+fig('<button class="btn danger">초기화</button>',"danger, 확인 창에서만"),"높이 52dp. 로딩 중에도 너비를 유지한다."),
 sec("field","입력","기본, 포커스, 오류, 비활성", fig(fld("4,712"),"default",1)+fig(fld("47","is-focus"),"focus",1)+fig(fld("","is-error",f'<div class="help">{ic("error")}걸음 수를 입력해 주세요.</div>'),"error, T1",1)+fig(fld("4,712","is-disabled","","disabled"),"disabled",1)),
 sec("pick","선택 필드와 메뉴","값을 직접 쓰지 않고 고를 때 쓴다.", fig(pick("키","170","cm"),"default",1)+fig(pick("성별","여성","",open_=True),"open",1)+fig('<div class="menu" style="position:static"><button aria-selected="true">여성'+ic("check")+'</button><button aria-selected="false">남성</button></div>',"메뉴",1),"높이 64dp, 메뉴 항목 52dp."),
 sec("wheel","휠과 단위 전환","가운데 값이 선택값이다. 위아래로 밀거나 값을 눌러 고른다.", fig('<div class="wheels">'+wheel(["58","59","60","61","62"],"60","kg","예시")+'</div>',"1열",1)+fig('<div class="wheels">'+wheel(["3","4","5","6","7"],"5","ft","예시")+wheel(["5","6","7","8","9"],"7","in","예시")+'</div>',"2열",1)+fig(seg(["cm","ft/in"],"cm"),"단위 전환"),"스크린 리더에서는 조절 가능한 값으로 읽고, 위아래 스와이프로 한 칸씩 바꾼다."),
 sec("bib","번호표","홈의 중심. 필드 위에서만 쓴다.", fig(f'<div class="fieldzone">{bib()}</div>',"측정 중",1)+fig(f'<div class="fieldzone">{bib(cls="is-paused",paused=True,tag=PTAG)}</div>',"일시정지",1)+fig(f'<div class="fieldzone">{bib(7104,cls="is-met",tag=MTAG,report=True)}</div>',"목표 달성",1),"일시정지 버튼 56dp, 편집 아이콘 48dp."),
 sec("bar","진행률 막대와 요일 원","102도로 기운 조각이 채워진다. 값은 항상 글자로도 보여 준다.", fig(bar(0),"0%",1)+fig(bar(78),"78%",1)+fig(bar(100),"100% 이상",1)+fig(f'<div class="row">{ring(0)}{ring(52)}{ring(91)}{ring(100)}</div>',"0, 52, 91, 달성")),
 sec("chip","칩","지표 전환과 AI 제안", fig('<div class="tabs" style="width:340px"><button class="chip is-selected">걸음 수</button><button class="chip">칼로리</button><button class="chip">시간</button><button class="chip">거리</button></div>',"지표 탭")+fig('<div class="sugs"><button class="chip">운동 추천</button><button class="chip is-focus">오늘 추세 설명</button><button class="chip" disabled>오늘 목표 달성 방법</button></div>',"제안: default, focus, disabled"),"보이는 높이 40dp, 누르는 영역 48dp."),
 sec("cards","카드","", fig(DAY("","월",21,"6,000",100),"요일 카드",1)+fig(DAY("today","오늘",22,"4,712",78),"오늘",1)+fig(DAY("future","수",23,"",0),"아직 오지 않은 날",1)+fig(insight(),"인사이트",1)+fig(insight("loading"),"분석 중",1)+fig(insight("offline"),"오프라인",1)),
 sec("msg","말풍선","한쪽 모서리만 각지게 해서 말하는 쪽을 알린다.", fig(f'<div class="stack">{Q1}{ai("<p>1,288걸음 남았어요.</p>"+FINE)}</div>',"질문과 답변",1)+fig(FAIL,"실패",1)),
 '<div class="v-section" id="errors"><h2>오류와 안내</h2><p>고르는 순서: 먼저 결정해야 하면 T6, 입력 하나의 문제면 T1, 계속되는 상태면 T4, 나머지 일시적인 일은 T3. 이 앱에는 긴 폼(T2)과 화면 전체를 대신하는 오류(T5)가 없다. 걸음 기록은 기기에 있어 항상 보여 줄 수 있기 때문이다.</p><div class="v-specimen app">'
  + fig(fld("250,000","is-error",f'<div class="help">{ic("error")}100,000걸음까지 입력할 수 있어요.</div>'),"T1 필드 오류",1)+fig(f'<div class="snackbar"><span class="msg">개인 설정을 저장했어요.</span></div>',"T3 스낵바, 4초",1)
  + fig(PAUSED,"T4 콜아웃: 경고",1)+fig(callout("info","info","이 기기에는 걸음 센서가 없어요","걸음 수를 직접 입력할 수 있어요."),"T4 콜아웃: 정보",1)
  + fig('<div class="dialog"><h2>오늘 걸음 수를 초기화할까요?</h2><p>오늘 기록한 4,712걸음이 0이 돼요. 되돌릴 수 없어요.</p><div class="actions"><button class="btn text">취소</button><button class="btn danger">초기화</button></div></div>',"T6 확인 창",1)+'</div></div>',
]))
print("pages:", ", ".join(p.name for p in sorted(OUT.glob("*.html"))))
