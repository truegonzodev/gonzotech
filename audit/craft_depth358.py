"""Read-only crafting-depth audit; writes only the explicitly selected report file.
Usage: python craft358_audit.py REPO VANILLA_CLIENT_JAR REPORT_JSON
No gameplay patch. Non-crafting production is a boundary, not an extra depth.
"""
from pathlib import Path
import sys,json,zipfile,re,collections,hashlib
root=Path(sys.argv[1]); jar=Path(sys.argv[2]); dest=Path(sys.argv[3])
recipes={};tags={}
def load(path,data):
 m=re.fullmatch(r'data/([^/]+)/recipe/(.+)\.json',path)
 if m: recipes[m[1]+':'+m[2]]=data
 m=re.fullmatch(r'data/([^/]+)/tags/item/(.+)\.json',path)
 if m:
  k=m[1]+':'+m[2]
  if data.get('replace'): tags[k]=[]
  tags.setdefault(k,[]).extend(data.get('values',[]))
with zipfile.ZipFile(jar) as z:
 for n in z.namelist():
  if re.fullmatch(r'data/[^/]+/(recipe|tags/item)/.+\.json',n):load(n,json.loads(z.read(n)))
for p in sorted((root/'src/main/resources/data').rglob('*.json')):
 load(p.relative_to(root/'src/main/resources').as_posix(),json.loads(p.read_text(encoding='utf-8')))
unknown_tags=set()
def expand(v,seen=frozenset()):
 if isinstance(v,list):return set().union(*(expand(x,seen) for x in v))
 if isinstance(v,dict):v=v.get('item') or ('#'+v['tag'] if 'tag' in v else v.get('id','?unsupported'))
 if not v.startswith('#'):return {v}
 k=v[1:]
 if k in seen:return set()
 if k not in tags:unknown_tags.add(k);return {'?tag:'+k}
 return set().union(*(expand(x,seen|{k}) for x in tags[k])) if tags[k] else {'?empty-tag:'+k}
craft={};noncraft=set();custom=[]
for rid,d in recipes.items():
 result=d.get('result',{});out=result.get('id') if isinstance(result,dict) else result
 if d['type'] in ['minecraft:crafting_shaped','minecraft:crafting_shapeless']:
  values=list(d.get('key',{}).values()) if 'pattern' in d else d.get('ingredients',[])
  craft[rid]={'out':out,'ins':[sorted(expand(x)) for x in values]}
 elif out:noncraft.add(out)
 if rid.startswith('gonzotech:') and d['type'].startswith('gonzotech:'):custom.append(rid)
# Only these GT processing machines are consumed by current ordinary crafting recipes.
# Pipes/nodes, rotors, casings and pistons are components, never machine boundaries.
stations={'gonzotech:first_electric_furnace','gonzotech:second_grinder'}
stations|={'minecraft:'+x for x in ['crafting_table','furnace','blast_furnace','smoker','stonecutter','brewing_stand','anvil','chipped_anvil','damaged_anvil','smithing_table','loom','grindstone','cartography_table','enchanting_table']}
# Explicitly verified processing boundaries with possible crafting alternatives.
production={'gonzotech:'+x for x in ['rubber','celluloid','polyvinyl_chloride','polyethylene','graphite','resin','edta','sodium_cyanate','cysteamine','pentacin','dtpa','chip_1','chip_2','chip_3']}
production|={'gonzotech:'+x+'_wire' for x in ['copper','gold','silver','aluminum']}
production|={'gonzotech:'+x+'_plate' for x in ['copper','aluminum','iron','steel','nickel','stainless_steel','gold','redstone','titanium','zirconium','semiconductor']}
production|={'gonzotech:redstone_core','gonzotech:semiconductor_core','gonzotech:uf_tvel'}
# Farm/drop resources also have reversible packing recipes; those recipes must not
# make the source look like an unseeded cycle. Sticks remain crafted for this audit.
world_sources={'minecraft:wheat','minecraft:slime_ball','minecraft:gunpowder'}
alloutputs={c['out'] for c in craft.values()};allitems=alloutputs|set().union(*(set(a) for c in craft.values() for a in c['ins']))
def solve(cut):
 depth={x:0 for x in allitems if x not in alloutputs or x in noncraft or x in production or x in world_sources or x in cut}
 witness={x:None for x in depth}
 for _ in range(len(alloutputs)+1):
  changed=False
  for rid,c in craft.items():
   inputs=[min((depth.get(x,10**6),x) for x in alt) for alt in c['ins']]
   n=1+max((v for v,x in inputs),default=0)
   if n<depth.get(c['out'],10**6):depth[c['out']]=n;witness[c['out']]=rid;changed=True
  if not changed:break
 return depth,witness
base,wb=solve(stations);full,wf=solve(set())
gt,wg=solve(stations|{x for x in allitems if x.startswith('minecraft:')})
gt_full,wgf=solve({x for x in allitems if x.startswith('minecraft:')})
def calc(c,depth):return 1+max((min(depth.get(x,10**6) for x in a) for a in c['ins']),default=0)
def chain(c,depth,witness):
 result=[];seen=set()
 while c['ins']:
  dep=max((min(a,key=lambda x:(depth.get(x,10**6),x)) for a in c['ins']),key=lambda x:depth.get(x,10**6))
  if dep in seen:result.append('CYCLE:'+dep);break
  seen.add(dep);result.append(dep)
  rid=witness.get(dep)
  if rid is None:break
  c=craft[rid]
 return result
rows=[]
for rid,c in craft.items():
 if not rid.startswith('gonzotech:'):continue
 rows.append({'recipe':rid,'output':c['out'],'depth':calc(c,base),'expanded_depth':calc(c,full),'gt_only_depth':calc(c,gt),'gt_expanded_depth':calc(c,gt_full),'gt_chain':chain(c,gt,wg),'gt_expanded_chain':chain(c,gt_full,wgf),'chain':chain(c,base,wb),'expanded_chain':chain(c,full,wf),'ingredients':c['ins']})
data={'method':'minimum construction depth: 1 + max(min alternative ingredient depth); noncraft production and old machines are boundaries. Parenthesized expansion opens consumed machines only. Counts recipe root, ignores batch quantities, does not expand production inputs or equipment needed to operate machines. No loot/trades/world-pack overrides. Unresolved leaves are not proof of survival availability.',
 'author_metric':'gt_only_depth(gt_expanded_depth); vanilla items are prepared inputs. depth/expanded_depth are supplementary vanilla-expanded sensitivity, not the epoch target.',
 'gt_recipe_types':dict(collections.Counter(d['type'] for k,d in recipes.items() if k.startswith('gonzotech:'))),
 'ordinary_craft_count':len(rows),'distinct_outputs':len({x['output'] for x in rows}),
 'depth_distribution':dict(sorted(collections.Counter(x['depth'] for x in rows).items())),
 'gt_only_depth_distribution':dict(sorted(collections.Counter(x['gt_only_depth'] for x in rows).items())),
 'world_source_cycle_anchors':sorted(world_sources),
 'unresolved_tags':sorted(unknown_tags),'custom_recipes_manual_review':custom,
 'station_boundaries':sorted(stations),'explicit_production_boundaries':sorted(production),
 'vanilla_jar_sha256':hashlib.sha256(jar.read_bytes()).hexdigest(),
 'gt_recipe_digest':hashlib.sha256(b''.join(p.name.encode()+p.read_bytes() for p in sorted((root/'src/main/resources/data/gonzotech/recipe').glob('*.json')))).hexdigest(),
 'rows':sorted(rows,key=lambda x:(-x['depth'],x['recipe']))}
dest.parent.mkdir(parents=True,exist_ok=True);dest.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(json.dumps({k:v for k,v in data.items() if k not in ['rows','station_boundaries','explicit_production_boundaries']},ensure_ascii=False,indent=2))
for x in data['rows']:
 if x['gt_only_depth']>4 or x['gt_only_depth']!=x['gt_expanded_depth']:
  print(x['recipe'],'GT',str(x['gt_only_depth'])+'('+str(x['gt_expanded_depth'])+')',' <- '.join(x['gt_chain']))
