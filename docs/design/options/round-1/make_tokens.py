"""라운드 1 방향 토큰 생성기. 실행: python make_tokens.py"""
import json, pathlib
HERE = pathlib.Path(__file__).parent
def ramp(s): return dict(p.split(":") for p in s.split())
SEM = {
 "amber": ramp("100:#fdf0d0 300:#f2c46b 800:#6b4a07 900:#3d2a04"),
 "green": ramp("100:#d6f5e0 300:#86d19c 800:#1d5631 900:#10331c"),
 "sky": ramp("100:#dcebfb 300:#93b8ef 800:#1b3f73 900:#0f2645"),
}
RED = ramp("100:#fde3e1 300:#f4a29b 600:#b42318 800:#7a1810 900:#4d0f0a")
CRIMSON = ramp("100:#ffe0e6 300:#ff9db0 600:#b3123f 800:#7a0c2b 900:#4d071b")

def roles(theme, red):
    L = theme == "light"
    g = lambda a, b: a if L else b
    r = {
     "background": g("{neutral.50}","{neutral.950}"), "on-background": g("{neutral.900}","{neutral.100}"),
     "surface": g("{neutral.0}","{neutral.900}"), "on-surface": g("{neutral.900}","{neutral.100}"),
     "on-surface-variant": g("{neutral.600}","{neutral.300}"),
     "surface-container": g("{neutral.100}","{neutral.850}"), "surface-container-high": g("{neutral.0}","{neutral.800}"),
     "outline": g("{neutral.500}","{neutral.400}"), "outline-variant": g("{neutral.200}","{neutral.700}"),
     "error": g("{%s.600}","{%s.300}") % red, "on-error": g("{neutral.0}","{%s.900}" % red),
     "error-container": g("{%s.100}","{%s.800}") % red, "on-error-container": g("{%s.900}","{%s.100}") % red,
     "inverse-surface": g("{neutral.800}","{neutral.100}"), "on-inverse-surface": g("{neutral.50}","{neutral.900}"),
     "scrim": "{neutral.950}",
    }
    for n, h in (("warning","amber"),("success","green"),("info","sky")):
        r[n+"-container"] = g("{%s.100}","{%s.800}") % h
        r["on-"+n+"-container"] = g("{%s.900}","{%s.100}") % h
    return r

def types(display, metric, body_h):
    return {"display": display, "metric": metric,
     "headline": {"font":"body","size":24,"line":32,"weight":body_h,"tracking":-0.4},
     "title": {"font":"body","size":18,"line":26,"weight":body_h,"tracking":-0.2},
     "title-sm": {"font":"body","size":16,"line":24,"weight":body_h,"tracking":-0.2},
     "body": {"font":"body","size":16,"line":25,"weight":400,"tracking":-0.1},
     "body-sm": {"font":"body","size":14,"line":21,"weight":400,"tracking":-0.1},
     "label": {"font":"body","size":14,"line":20,"weight":600,"tracking":0},
     "caption": {"font":"body","size":12,"line":17,"weight":500,"tracking":0}}
SPACE = {"1":4,"2":8,"3":12,"4":16,"5":20,"6":24,"8":32,"10":40,"12":48}
def elev(c): return {
  "light": {"1":f"0 1px 2px rgba({c},.08)","2":f"0 4px 14px rgba({c},.10)","3":f"0 12px 32px rgba({c},.18)"},
  "dark": {"1":"0 1px 2px rgba(0,0,0,.5)","2":"0 4px 14px rgba(0,0,0,.5)","3":"0 12px 32px rgba(0,0,0,.6)"}}

def write(k, name, why, prim, red, light, dark, contrast, font, type_, radius, control, shadow, icons):
    col = {}
    for t, extra in (("light",light),("dark",dark)):
        col[t] = {**roles(t, red), **extra}
    d = {"meta":{"name":name,"rationale":why,"themes":["light","dark"]},
      "primitives":{"color":{**prim, red: RED if red=="red" else CRIMSON, **SEM}},
      "color":col, "contrast":contrast+[{"fg":"on-surface-variant","bg":"surface-container-high","use":"text"}],
      "font":font,"type":type_,"space":SPACE,"radius":radius,"size":{"control":control,"touch":48},
      "elevation":elev(shadow),"icons":{"set":icons}}
    (HERE/f"option-{k}.tokens.json").write_text(json.dumps(d,ensure_ascii=False,indent=2),encoding="utf-8")

write("a","아침 공원","매일 여러 번 흘끗 보는 앱이라 여백을 넓게 두고, 채도 높은 초록으로 활기를 준다.",
 {"neutral":ramp("0:#ffffff 50:#f3f8f5 100:#e6f0ea 200:#d0dfd7 300:#b5c7bd 400:#8ba297 500:#62776d 600:#485b52 700:#36463f 800:#22302a 850:#1a2621 900:#131d19 950:#0c1411"),
  "leaf":ramp("100:#cdf5dd 200:#9ceabd 300:#5fd998 500:#0f9a5c 600:#087a49 700:#05603a 800:#0a4a30 900:#03301e")},"red",
 {"primary":"{leaf.600}","on-primary":"{neutral.0}","primary-container":"{leaf.100}","on-primary-container":"{leaf.900}","inverse-primary":"{leaf.300}","focus-ring":"{leaf.700}","progress":"{leaf.500}","progress-track":"{neutral.100}"},
 {"primary":"{leaf.300}","on-primary":"{leaf.900}","primary-container":"{leaf.800}","on-primary-container":"{leaf.100}","inverse-primary":"{leaf.600}","focus-ring":"{leaf.200}","progress":"{leaf.300}","progress-track":"{neutral.800}"},
 [{"fg":"progress","bg":["progress-track","background","surface-container","surface"],"use":"ui"}],
 {"display":{"family":"Lexend","fallback":"'Noto Sans KR', sans-serif","google":"Lexend:wght@500;600;700"},
  "body":{"family":"Noto Sans KR","fallback":"system-ui, sans-serif","google":"Noto Sans KR:wght@400;500;600;700"}},
 types({"font":"display","size":84,"line":88,"weight":600,"tracking":-3.5},{"font":"display","size":24,"line":30,"weight":600,"tracking":-0.6},700),
 {"sm":12,"md":16,"lg":24,"xl":32,"full":9999},56,"12,48,30","material-symbols-rounded")

write("b","레이스 빕","마라톤 번호표처럼 숫자가 먼저 달려 나온다. 기울어진 좁은 숫자와 코발트로 속도감을 준다.",
 {"neutral":ramp("0:#ffffff 50:#f3f5fb 100:#e6eaf5 200:#d0d7e8 300:#b3bdd3 400:#8792ad 500:#5f6a86 600:#465069 700:#343d54 800:#212940 850:#192034 900:#121828 950:#0b0f1b"),
  "cobalt":ramp("100:#dbe6ff 200:#b5caff 300:#86a8ff 400:#5b85ff 600:#1f4fe0 700:#153bb3 800:#143294 900:#0c1f5c")},"red",
 {"primary":"{cobalt.600}","on-primary":"{neutral.0}","primary-container":"{cobalt.100}","on-primary-container":"{cobalt.900}","inverse-primary":"{cobalt.300}","focus-ring":"{cobalt.700}","progress":"{cobalt.600}","progress-track":"{neutral.200}","field":"{cobalt.600}","on-field":"{neutral.0}"},
 {"primary":"{cobalt.300}","on-primary":"{cobalt.900}","primary-container":"{cobalt.800}","on-primary-container":"{cobalt.100}","inverse-primary":"{cobalt.600}","focus-ring":"{cobalt.200}","progress":"{cobalt.300}","progress-track":"{neutral.700}","field":"{cobalt.800}","on-field":"{neutral.0}"},
 [{"fg":"progress","bg":["progress-track","surface","surface-container"],"use":"ui"}],
 {"display":{"family":"Barlow Condensed","fallback":"'IBM Plex Sans KR', sans-serif","google":"Barlow Condensed:ital,wght@0,600;0,700;1,700;1,800"},
  "body":{"family":"IBM Plex Sans KR","fallback":"system-ui, sans-serif","google":"IBM Plex Sans KR:wght@400;500;600;700"}},
 types({"font":"display","size":106,"line":96,"weight":800,"tracking":-3},{"font":"display","size":32,"line":34,"weight":700,"tracking":-0.4},700),
 {"sm":4,"md":6,"lg":8,"xl":12,"full":9999},52,"12,24,72","material-symbols-sharp")

write("c","육상 트랙","무채색 위에 육상 트랙의 주황 하나만 쓴다. 홈 상단 블록 전체가 트랙이 되어 걸은 만큼 채워진다.",
 {"neutral":ramp("0:#ffffff 50:#f8f6f3 100:#eeeae4 200:#dcd5cc 300:#c4bcb1 400:#978e82 500:#6f665b 600:#544d44 700:#413b34 800:#2b2722 850:#221f1b 900:#1a1714 950:#12100e"),
  "tartan":ramp("100:#ffe3d6 200:#ffc9b1 300:#ff9d75 500:#ff6f38 550:#c9673f 600:#b83a0b 700:#9c300a 800:#6b2409 900:#421403")},"crimson",
 {"primary":"{neutral.900}","on-primary":"{neutral.50}","primary-container":"{tartan.100}","on-primary-container":"{tartan.900}","inverse-primary":"{tartan.300}","focus-ring":"{tartan.600}","progress":"{tartan.600}","progress-track":"{neutral.200}","hero-fill":"{tartan.500}","hero-rest":"{tartan.200}","on-hero":"{neutral.950}"},
 {"primary":"{neutral.100}","on-primary":"{neutral.900}","primary-container":"{tartan.800}","on-primary-container":"{tartan.100}","inverse-primary":"{tartan.600}","focus-ring":"{tartan.300}","progress":"{tartan.500}","progress-track":"{neutral.700}","hero-fill":"{tartan.500}","hero-rest":"{tartan.550}","on-hero":"{neutral.950}"},
 [{"fg":"on-hero","bg":["hero-fill","hero-rest"],"use":"text"},{"fg":"progress","bg":["progress-track","surface","surface-container"],"use":"ui"}],
 {"display":{"family":"Archivo","fallback":"'Gothic A1', sans-serif","google":"Archivo:wdth,wght@100..125,500..900"},
  "body":{"family":"Gothic A1","fallback":"system-ui, sans-serif","google":"Gothic A1:wght@400;500;600;700;800"}},
 types({"font":"display","size":72,"line":72,"weight":800,"tracking":-3.5},{"font":"display","size":22,"line":28,"weight":700,"tracking":-0.6},800),
 {"sm":8,"md":12,"lg":20,"xl":28,"full":9999},48,"60,40,20","material-symbols-outlined")
