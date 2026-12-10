# Проверки проекта и история использования

**Исторический статус 05.11.2026, runtime 0.3.337:** D-PORTMODE1 и HUD-FLOW2 **ЗАКРЫТЫ** по игровой приёмке автора («Режимы работы вшитых портов приняты, всё работает»; «С кайфом по проверке в игре всё норм»), удержание обоих до 0.3.341; активных незакрытых задач в CURRENT нет. Принят весь стек 0.3.337: grace без вспышки `сшито <?>`, цифры раз в 1–2 тика, серверный срез `getHud` (окно 2 тика), только текущие потоки >0 ед./тик, три строки подсказки. Игровая приёмка — факт автора, не GameTest и не нативная сборка. [Закрытие 0.3.337](#hud337-closed), [приёмочная правка](#hud337-accept), [первая редакция](#hud337), [приёмка 335](#embedded-port335-accept), [режимы 336](#portmode336). Ниже хронологические срезы; прежние ожидания приёмки не являются действующей очередью.

## Команды и доказательства

- `python3 audit/run_all.py` — все `*_test.py` отдельными процессами. **SKIP ≠ PASS**, FAIL не маскируется. Код возврата 0 только без FAIL.
- `python3 audit/validate.py` — ресурсы, JSON, локализации и связность контента; это не MC-компиляция.
- `python3 audit/doc_links.py` — Markdown-ссылки, локальные пути и старые текстовые ссылки с явной картой архива. Замороженные архивные тексты не правятся ради нового layout.
- `python3 audit/docs_structure_test.py` — 75 SHA-256, полный исходный inventory, маршруты переноса/все 4173 source-пункта, whitelist корня, разные task ID и четыре патча удержания, разделение доски/заметок и наличие реестра Sinks/ресурсных BE. Проверяет сохранность текста/структуры, **не математически полную сохранность авторского смысла**.
- `python3 audit/content_inventory.py` — ресурсный census в `audit/reports/content-inventory.csv`, не в docs. `--check` сравнивает с локальным отчётом. Это не survival reachability solver: машинные таблицы/события и намерение автора проверяются отдельно.
- JDK/harness/typecheck и Minecraft build/GameTest — разные уровни. Общие скобки/Tree-sitter не доказывают Mojmap/API compatibility. Недоступный JDK/Pillow отмечается как SKIP.
- JDK 21 + зависимости: `./gradlew build runRadiationTest --offline --no-configuration-cache`. Тестовый мир `run-radiation-merge-tests-311`, namespace gonzotech; по исходникам 333:23 GameTest в RadiationGameTests +2 в PipeInteractionGameTests +4 в CriticalStateGameTests =29 всего (source-count, не новый запуск). Не считать наличие тестов выполнением клиентского ЛКМ/ПКМ/Q.

## Реестр Python-инструментов

Описание взято из docstring; конкретный контракт — в самом скрипте. История введения/изменений восстанавливается из Git и версионных записей [HISTORY](HISTORY.md), не по предположению о дате имени файла. Java self-tests и stubs лежат рядом в audit; ряд Python wrappers компилирует/запускает их.

| Скрипт | Назначение/самоописание |
|---|---|
| [_ver.py](../audit/_ver.py) | Единая проверка версии мода для пинов (08.10.2026). |
| [virtual_replacement_test.py](../audit/virtual_replacement_test.py) | PERF-001/11: actualsetVirtual/get/remove/callers,9363assertions/8mutants incl exact323; MC/storage/manualMixinboundaries, не nativeBE. |
| [slot_capacity_test.py](../audit/slot_capacity_test.py) | PERF-001/2: production slot/admission и upstream wrappers,354assertions/10mutants; MC doubles/manual mixin wiring, не native bootstrap. |
| [routing_cache_test.py](../audit/routing_cache_test.py) | PERF-001/4: production cache methods, пустой/положительный кэш, version/TTL, lookup boundaries;126assertions и5mutants, не native cart/transfer test. |
| [legacy_accumulator_test.py](../audit/legacy_accumulator_test.py) | PERF-001/7–8: настоящие receive/push методы I/II + GtBuffer/Defs/TickIntakeBudget, aggregate intake/equilibrium; --mutation-check8assertion kills, не fullMC compile. |
| [model_texture_paths_test.py](../audit/model_texture_paths_test.py) | TEX-001: реальные item/blockstate/model цепочки и существование текстур после авторского переноса в third/; --mutation-check проверяет9подмен, не GPU render. |
| [achievement_tree_test.py](../audit/achievement_tree_test.py) | Static regression contract for the Energy advancement tree and event triggers.""" |
| [air_filter_test.py](../audit/air_filter_test.py) | Actual filter core + GUI/resource wiring. Not an in-game NeoForge test. |
| [alcohol_test.py](../audit/alcohol_test.py) | Compile/run the actual pure-Java alcohol-dose core, without Gradle/Minecraft. |
| [audit_followup_test.py](../audit/audit_followup_test.py) | 27 Sep follow-up: execute production method bodies with API stubs (NOT Minecraft). |
| [autominer_markers_test.py](../audit/autominer_markers_test.py) | Pins 0.3.256-0.3.263 — метки автошахтера, Плотник, сеть, сейсмика и буры. |
| [plotnick_budget_test.py](../audit/plotnick_budget_test.py) | Actual server dispatcher/FIFO + selected BE methods;2107assertions/9mutants/exact329negative,2048BE/two-world fairness and bounded preflight. MC/events/logger doubles, not native/TPS. |
| [config_tooltips_test.py](../audit/config_tooltips_test.py) | RU/EN labels and tooltip keys for all explicit server/client config translations; missing-key mutants and exact330 resource negatives. Not rendered GUI. |
| [payload_ingress_test.py](../audit/payload_ingress_test.py) | Actual guard/window/config/Plotnickhandler/Fenceregistration + pinned upstream registrar/wrapper;4416assertions/7mutants/3exact329negative. Executor/connection/menu/codec doubles, not Netty/native. |
| [worldguard_bridge_test.py](../audit/worldguard_bridge_test.py) | Actual optional adapter/policy/session + BE gates/mutations +13pinned WG7.0.13 engine sources in plugin-only loader;1326assertions/9mutants/exact331negative,100000absentAPIcalls. Host/geometry/Guava doubles, not native hybrid. |
| [plotnick_work_test.py](../audit/plotnick_work_test.py) | Production selected BE methods + whole gate/revision;388assertions/12mutants/exact328negative. MC/Forge boundaries, not full BE/native/TPS. |
| [radiation_fence_test.py](../audit/radiation_fence_test.py) | Actual handler/creative bridge/core;73assertions/7mutants/exact328handler negative. Packet/menu/copy-hook doubles, not native bootstrap. |
| [blast_furnace_test.py](../audit/blast_furnace_test.py) | Blast furnace (0.3.65): pure 3x3x3 layout self-test via ECJ + wiring pins. |
| [cleanroom_test.py](../audit/cleanroom_test.py) | Compile/run the actual pure-Java clean-room core, without Gradle/Minecraft. |
| [composite_bundle_test.py](../audit/composite_bundle_test.py) | Вспомогательный скрипт / source check |
| [content_inventory.py](../audit/content_inventory.py) | Reproducible resource inventory, NOT a survival reachability solver. |
| [custom_alloy_name_test.py](../audit/custom_alloy_name_test.py) | Пин name-hook'а custom_alloy (инструмент агента, 08.10.2026). |
| [desolation_biome_injection_test.py](../audit/desolation_biome_injection_test.py) | Пин: desolation в оверворлде — мутация пресета ПОСЛЕ сборки реестров. |
| [dispensing_tap_color_test.py](../audit/dispensing_tap_color_test.py) | Ensure the dispensing tap uses the same liquid text colors as the source machines.""" |
| [distiller_raw_fluid_test.py](../audit/distiller_raw_fluid_test.py) | Static regression pins for exclusive mash/wort buffering in the distiller.""" |
| [double_chest_routing_test.py](../audit/double_chest_routing_test.py) | Whole production routing with fresh54 compoundviews, current physical owners, replacement/selfroute/shield; exact325negative/7assertionmutants. Not nativeMC. |
| [item_loaded_chunks_test.py](../audit/item_loaded_chunks_test.py) | Whole production ItemRouting + ItemFilterRouting/SlotCapacity; observed loaded boundaries; exact324routers/comparator negatives and23assertion mutations. Not nativeMC. |
| [docs_structure_test.py](../audit/docs_structure_test.py) | Архив, whitelist, маршруты, task ID/retention и проекции текущего кода. |
| [embedded_port_mode_336_test.py](../audit/embedded_port_mode_336_test.py) | 0.3.336 D-PORTMODE1: четыре авторских решения (общий бюджет/направление/один режим на узел/сохранение при распаде), отрицательные пины снятой заглушки и перебалансировки, lang-паритет, защита отсутствия записи MODE при распаде. Не нативная сборка/GameTest. |
| [hud_337_test.py](../audit/hud_337_test.py) | 0.3.337 HUD-FLOW2 (уточнено по приёмке): только потоки >0, серверное окно `HUD_WINDOW_TICKS=2`/`getHud` для `FlowTracker`/`ItemFlowTracker`, отрицательные пины на маскировку нуля и «строку априори», grace без вспышки `<?>`, `FLOW_REQUEST_INTERVAL=2`, лимит 24/20, удаление четвёртой строки AUTO, закрытие D-PORTMODE1. Исторические пины 0.3.104/тик-барьера не ослаблялись. Не нативная сборка/GameTest. |
| [embedded_port_335_test.py](../audit/embedded_port_335_test.py) | 0.3.335: source-контракты HUD-NODE1/REACT-VAL1/REACT-VAL2 + приёмка автора (ГОСТ-многострочие, отсутствие классической строки до подтверждения, кэш по `BlockPos` без TTL, пачка владельцев по области); отрицательные пины старого поведения, lang-паритет 1297/1297 и защита от реализации D-PORTMODE1. Не нативная сборка/GameTest. |
| [doc_links.py](../audit/doc_links.py) | Проверка ссылок на документы Gonzo Tech. |
| [door_leak_test.py](../audit/door_leak_test.py) | Open hermetic-door physics (0.3.61): outside drain -8%/s, cross-room |
| [explosives_content_test.py](../audit/explosives_content_test.py) | Regression pins for the gunpowder block and industrial TNT content.""" |
| [faint_ui_test.py](../audit/faint_ui_test.py) | Execute extracted production hook bodies against tiny API stubs, plus static wiring. |
| [filler_scale_test.py](../audit/filler_scale_test.py) | Pin third_filler's exact milli sync, tenth-unit labels, and user-selected capacity.""" |
| [foam_test.py](../audit/foam_test.py) | Compile/run the actual pure-Java fluid-foam core, without Gradle/Minecraft. |
| [gate_tooltip_test.py](../audit/gate_tooltip_test.py) | Headless production-core checks + static policy/resource wiring checks. |
| [graphite_tvel_test.py](../audit/graphite_tvel_test.py) | Regression pins for graphite synthesis and the first reactor-fuel content slice.""" |
| [greatsword_content_test.py](../audit/greatsword_content_test.py) | Static content/regression checks for the monolith and greatsword feature.""" |
| [gui_alignment_test.py](../audit/gui_alignment_test.py) | Static production wiring + actual PNG geometry, not an in-game renderer test. |
| [inside_exposure_test.py](../audit/inside_exposure_test.py) | Actual insideDose/physical collector/owner-slot bodies + real contour/cluster core; world boundary doubles; mutation mode. |
| [instrument_hud_test.py](../audit/instrument_hud_test.py) | Actual InstrumentHud registration/callback + source contracts; not GPU/chat rendering. |
| [java_bracket_balance_test.py](../audit/java_bracket_balance_test.py) | 0.3.277-f2: баланс {} () [] во всех java-файлах src/main/java. |
| [jei_display_test.py](../audit/jei_display_test.py) | Static contract checks for JEI categories, GUI geometry, recipes, and GOST tooltips.""" |
| [lead_chest_test.py](../audit/lead_chest_test.py) | Пины раунда 11 (0.3.111): свинцовый ящик + 14-связный контур. |
| [liquid_fire_radiation_test.py](../audit/liquid_fire_radiation_test.py) | Static regression contract for 0.3.159 liquid-fire effects and corium radiation.""" |
| [litho_room_link_test.py](../audit/litho_room_link_test.py) | Litho machine <-> room ledger link: tooltip, ledger and reject roll agree. |
| [machine_gui_darkening_test.py](../audit/machine_gui_darkening_test.py) | Use vanilla world darkening and draw only the machine GUI sandwich above it.""" |
| [machine_gui_theme_test.py](../audit/machine_gui_theme_test.py) | Static contracts for machine GUI paths, theme selection, and per-machine NEO art.""" |
| [mash_timer_test.py](../audit/mash_timer_test.py) | Static contract: fermented alcoholic drinks reset the Telifon no-mash timer.""" |
| [micro_patch_148_test.py](../audit/micro_patch_148_test.py) | Regression checks for the 0.3.148 filler, capacity, tooltip and litho fixes.""" |
| [multiblock_node_rules_test.py](../audit/multiblock_node_rules_test.py) | Static contracts: правила узлов мультиблоков (0.3.255, автор). |
| [music_debug_command_test.py](../audit/music_debug_command_test.py) | Static contracts for the client-authoritative music debug roll.""" |
| [naming_scan.py](../audit/naming_scan.py) | Сверка правил именования Gonzo Tech (автор, 21.09.2026). |
| [noble_moss_test.py](../audit/noble_moss_test.py) | Static regression checks for the 0.3.209 noble-moss block family.""" |
| [node_cap_test.py](../audit/node_cap_test.py) | 0.3.71: узлы дороже не делать обшивкой — лимиты узлов на структуру (авторские числа). |
| [node_clump_sim.py](../audit/node_clump_sim.py) | Текущая модель: НЕ зависит от поршней (кэша нет, каждый тик полный BFS).""" |
| [node_clump_test.py](../audit/node_clump_test.py) | Вспомогательный скрипт / source check |
| [node_perf_rad_test.py](../audit/node_perf_rad_test.py) | Вспомогательный скрипт / source check |
| [notes_favorites_test.py](../audit/notes_favorites_test.py) | 0.3.308 source/resource contracts, NOT a Java or in-game execution claim. |
| [notes_model_test.py](../audit/notes_model_test.py) | Notes model compile-gate (0.3.78): the whole chalkboard/notes package is |
| [nuclear_firebox_fuel_test.py](../audit/nuclear_firebox_fuel_test.py) | Nuclear firebox fuel-duration and per-item GTH-yield contract (0.3.143).""" |
| [onboarding_content_test.py](../audit/onboarding_content_test.py) | Пин онбординга первого запуска (инструмент агента, 11.10.2026). |
| [pcfsoz_test.py](../audit/pcfsoz_test.py) | PCFSOZ centrifuge (0.3.89, author 04.10.2026): clone of Tsf1UR with the |
| [pet_bowl_healing_test.py](../audit/pet_bowl_healing_test.py) | A successful pet-bowl bite heals cats and wolves by four health points.""" |
| [pipe_loss_test.py](../audit/pipe_loss_test.py) | Per-block GTU/GTH losses (0.3.58, author's numbers): pure math + wiring pins. |
| [pipe_routing_diagnostics_test.py](../audit/pipe_routing_diagnostics_test.py) | Opt-in, behavior-neutral diagnostics for pipe routing and node-clump rebuilds.""" |
| [pipe_routing_perf_test.py](../audit/pipe_routing_perf_test.py) | PipeRouting perf fix (0.3.90, author report: absorber field killed TPS, |
| [pipe_routing_tail_test.py](../audit/pipe_routing_tail_test.py) | Regression contract for the capacity-induced zero-step pipe-routing tail. |
| [qol_batch_test.py](../audit/qol_batch_test.py) | Static regression checks for the QOL batch and the 0.3.212 dead-slime fog rework.""" |
| [rad_materials_audit.py](../audit/rad_materials_audit.py) | Аудит экранирования (раунд 14, автор 03.10.2026). |
| [radiation_behavior_test.py](../audit/radiation_behavior_test.py) | Текущая radiation wiring/storage/flows и неизменённые лекарственные контракты; без held-state. |
| [radiation_contour_test.py](../audit/radiation_contour_test.py) | Compile/run the actual pure-Java radiation-contour core, without Gradle/Minecraft. |
| [radiation_engine_test.py](../audit/radiation_engine_test.py) | Реальное Java-ядро, извлечённые flow/claim/children; 11 групп + `--mutation-check`, не Minecraft. |
| [raw_ore_blocks_test.py](../audit/raw_ore_blocks_test.py) | Regression checks for all 26 compressed raw-ore blocks and processing recipes.""" |
| [reactor_fuel_storage_test.py](../audit/reactor_fuel_storage_test.py) | Regression contracts for per-sheath fuel ownership and lossless break rounding.""" |
| [reactor_gui_test.py](../audit/reactor_gui_test.py) | Static regression checks for the reactor panel GUI follow-up.""" |
| [reactor_matrix_integration_test.py](../audit/reactor_matrix_integration_test.py) | Contracts for cached ReaCalc 1.2 operating metrics and per-sheath TVEL ownership.""" |
| [reactor_matrix_test.py](../audit/reactor_matrix_test.py) | Compile the matrix, loaded metrics, ReaCalc 1.7 dynamics, and Java oracles.""" |
| [reactor_radiation_trace_test.py](../audit/reactor_radiation_trace_test.py) | Static contracts for the first reactor components and the five-second dose trace.""" |
| [reactor_runtime_test.py](../audit/reactor_runtime_test.py) | Static contracts for the ReaCalc 1.7 runtime, pipe I/O, and live reactor GUI.""" |
| [reactor_structure_assets_test.py](../audit/reactor_structure_assets_test.py) | Static contracts for reactor forming, shielded port rules, and owned textures.""" |
| [reactor_structure_lifecycle_test.py](../audit/reactor_structure_lifecycle_test.py) | Regression contracts for the reactor's saved-bounds/event lifecycle.""" |
| [resource_texture_coverage_test.py](../audit/resource_texture_coverage_test.py) | Resolve every mod JSON model path and verify its inherited texture references.""" |
| [run_all.py](../audit/run_all.py) | Единый гейт аудит-сьютов (инструмент агента, 08.10.2026). |
| [scale_format_test.py](../audit/scale_format_test.py) | Форматы тултипов шкал (раунд 14, автор 03.10.2026). |
| [second_lumber_test.py](../audit/second_lumber_test.py) | Static regression checks for the tier-two wool/grinder and lumber mill feature.""" |
| [second_pass_test.py](../audit/second_pass_test.py) | Execute production bodies with small API stubs; NOT Minecraft or a full mod build. |
| [sedative_worldgen_test.py](../audit/sedative_worldgen_test.py) | Static regression checks for worldgen and sedative behavior.""" |
| [sketch_page_video_test.py](../audit/sketch_page_video_test.py) | Static contract for the Scholar Notes video/audio playback and overlay ordering.""" |
| [space_sky_rotation_test.py](../audit/space_sky_rotation_test.py) | Static regression contract for sky-star rotation and the Overworld path.""" |
| [spent_reprocessing_test.py](../audit/spent_reprocessing_test.py) | Static contracts: отработка ТВЭЛов и Измельчитель II (0.3.253).""" |
| [steam_power_tooltips_test.py](../audit/steam_power_tooltips_test.py) | SteamGen balance curve, exchanger efficiency, and Steam/GTH tooltip contract. |
| [steamgen_endpoint_test.py](../audit/steamgen_endpoint_test.py) | Execute the actual 0.3.307 virtual-endpoint methods against tiny world stubs. |
| [sun_event_snow_test.py](../audit/sun_event_snow_test.py) | Regression pins for vanilla and custom snowfall support checks.""" |
| [surface_worldgen_test.py](../audit/surface_worldgen_test.py) | Static contract checks for the all-biome surface ruin and waste generators.""" |
| [third_epoch_test.py](../audit/third_epoch_test.py) | Пины раунда 10 (0.3.110): экранированная семья эпохи 3 + свинцовые поршни. |
| [tongs_ladle_test.py](../audit/tongs_ladle_test.py) | Tongs & ladle (0.3.79, EPOCH3-BASE 2.8): pure storage logic compiled and |
| [third_storage_test.py](../audit/third_storage_test.py) | ENG-001: real Java budget/loss/sync core, mutation mode, static loot/GUI/JEI wiring; not MC build. |
| [typecheck_test.py](../audit/typecheck_test.py) | Вспомогательный скрипт / source check |
| [validate.py](../audit/validate.py) | Статическая валидация ресурсов Gonzo Tech (без Java/Minecraft). |
| [vanilla_polish_test.py](../audit/vanilla_polish_test.py) | Static contracts: «Улучшение ванили» и компоненты 0.3.254 (автор).""" |
| [docs_structure_test.py](../audit/docs_structure_test.py) | Введён при docs migration 0.3.311; integrity, task lifecycle, source/section inventory, профильные таблицы |

## История результатов

| Срез | Результат | Уровень/ограничения |
|---|---|---|
| 0.3.307 | 54 PASS / 19 SKIP / 0 FAIL из 73 | Исторический source/harness-прогон, не blanket-вердикт по 42 пунктам |
| 0.3.308–310 | 55 PASS / 19 SKIP / 0 FAIL из 74 | Заметки/creative/шаблоны; сборка/игра отдельно |
| c15083f / 42730c3, 0.3.311 | 53 PASS / 19 SKIP / 2 FAIL из 74 | autominer_markers_test:31 ожидает 310; radiation_behavior_test:47 — старый held-state; ниже остаются RadDoseIndex-пины |
| Авторская 0.3.311 | build + 11 GameTests успешны по отчёту автора | Здесь без JDK независимо не повторены; ручной клиентский тест не заменяют |
| DOC-001, 0.3.311, 27.10.2026 | **54 PASS / 19 SKIP / 2 FAIL из 75** | Новый docs_structure_test PASS; те же два исходных FAIL, runtime не изменён |
| DOC-001: сохранность/навигация | 75/75 SHA-256 и Git 42730c3; 4173 пункта; 69 исходов; 0 битых ссылок | Структурные проверки не доказывают автоматически всю семантику |
| DOC-001: ресурсы/census | validate: 0 ошибок / 0 предупреждений; content_inventory + --check PASS | 606 item definitions, 792 recipe files; CSV в audit/reports, не в docs |

### DOC-002: проверка расширенной структуры (27.10.2026, 0.3.311)

- docs_structure_test: PASS — **29** живых документов, инвентарь 51 страницы в SCHOLAR_NOTES, технические владельцы CHALKBOARD/MULTIBLOCK, все Sinks и BE с буферами/receive* отражены в MACHINES; прежние 75 оригиналов и 4173 source-пункта сохранены. Наличие названия метода в документе не доказывает полной семантической корректности.
- doc_links: **0** битых ссылок; validate: **0 ошибок / 0 предупреждений**; git diff --check: чисто.
- run_all: **54 PASS / 19 SKIP / 2 FAIL из 75**. Те же autominer_markers_test и radiation_behavior_test, assertions не менялись. Новых code/asset/dependency изменений нет; игровой/Gradle-прогон не выполнялся.
- Пределы радиационных тестов и D-AUD1 остаются; этот документальный проход их не «озеленяет».

## Исторические fixtures и текущие контракты

Существующие source suites читают тексты прежних docs; пути явно перенесены в `docs/archive/legacy-0.3.311/`, утверждения не удалены. Это сохраняет прежнюю проверку исходного свидетельства, но не выдаёт архив за текущую спецификацию. Новая структура проверяется отдельным docs_structure_test. Для новых регресс-пинов использовать актуальный тематический файл и код, не архивный ответ.

Известные 2 FAIL сохраняются как FAIL, задача D-AUD1 в [DEFFERED](DEFFERED.md). Нельзя менять sentinel или удалять старые assertions в рамках документального переноса только ради зелёного отчёта. Остальные baseline-результаты историчны и не гарантируют нынешний игровой исход.

## DOC-003: 0.3.312, 27.10.2026

Новые инструменты: [psyche_contracts_test.py](../audit/psyche_contracts_test.py) — P04: source-пин 0,2%/с и извлечённое арифметическое выражение с дробным остатком/низкими значениями; P14: source-пин правильного отсчёта и все 256 последовательностей восьми интервалов 1/2 тика. Дополнительно шкальные границы/вероятности, P13=220, материалы/реестр debug проверены против PSYCHE. **Это Python/source-модель, не запуск Java/NeoForge.** [docs_snapshots.py](../audit/docs_snapshots.py) — hash/bytes/source_commit зарегистрированных OUTDATED, интегрирован в docs_structure и doc_links; README/metadata архива не исключены из ссылочных проверок. Авторский файл-указатель разрешён явно, не удалён.

- `python3 audit/run_all.py`: **55 PASS / 19 SKIP / 2 FAIL из 76**. Новая psyche-регрессия PASS. Прежние FAIL: autominer_markers_test.py:31 жёстко ждёт 0.3.310; radiation_behavior_test.py:47 ждёт старую запись `ItemRadioactivity.setInduced(stack, state.value);`. Assertions не ослаблялись; D-AUD1 остаётся открытым.
- `python3 audit/docs_structure_test.py`: PASS, 29 живых профилей + авторский указатель; **75** legacy-оригиналов побайтно; **4173** исходных пункта / **69** решений; дополнительно **3** полные редакции перед DOC-003, SHA-256/размер/сравнение с Git 6cf8daa.
- `python3 audit/doc_links.py`: 0 битых ссылок; зарегистрированные исторические тела не переписываются, новые навигационные ссылки проверяются.
- `python3 audit/validate.py`: **3275 JSON**, 606 item definitions, en=ru=1279; **0 ошибок / 0 предупреждений**. `git diff --check`: чисто.
- Нет java/javac; Gradle/11 Minecraft GameTests и авторский игровой тест chemical/tremor **не выполнялись**. 19 SKIP из-за JDK/Pillow — не успешные прогоны. Исправление интервала клиентского тремора не означает проверку FPS/ощущения в реальном клиенте.
- Изменения Java ровно два: PsycheChemical (согласованный спад) и PsycheTremorClient (согласованный счётчик); radiation/, PlotnickBlock, ресурсы/ассеты/build-настройки не изменены. Версия в gradle.properties 312. Полная хроника/ответы P01–P14 — HISTORY; прежние редакции — [архив](archive/editions/0.3.311/README.md).

## RAD-001: 0.3.313, 27.10.2026

База 863ef748, только радиационная заявка. Проверки идут на установленном JDK 21.
Новые GameTests: perItemSourceSelection (одиночная стопка; 1/16/64 источников; одинаковые уран/плутоний/радий с разделениями 1/2/31/32/33/63 по 100 шагов), sourceSnapshotTiesAndOrder, nestedSourceStrength, radiationPanelPixelLayout. Первый прогон 14/15: фикстура порядка слотов использовала уже обработанный t=100; следующий расчёт законно пропускался. Фикстура исправлена на t=120, runtime обхода пауз не добавлялся.

Пиксельная сверка: все светлые/тёмные пиксели кромки и четыре срезанных угла совпали с авторским 1×-образцом 160×19. Проверялся рендер прямоугольников из RadiationPanel, без клиентского игрового прогона; предпросмотр содержит авторские глифы только для проверки отступов. Логи и снимок базы: `C:/Users/User/Documents/Codex/2026-10-20/new-chat/work/rad-fix-313`.

Итог 0.3.313:

- `gradle build runRadiationTest --offline --no-configuration-cache` — **BUILD SUCCESSFUL, 15/15 обязательных GameTests**, 27.10.2026. `gradle build --offline` — **BUILD SUCCESSFUL**, configuration cache сохранён. JAR: `build/libs/gonzotech-0.3.313.jar`.
- `git diff --check` — PASS. SHA-256: **5 326** ранее отслеживаемых файлов вне задачи неизменны; изменения только в перечисленных радиационных классах, версии и документах. Все исходные ресурсы и остальные Java-классы (включая новые PsycheChemical/PsycheTremorClient 0.3.312) сохранены.
- Неизменённые `docs_structure_test.py` / `doc_links.py` в Windows падают на старом `OUTDATED_DOC-003_PSYCHE.md`: checkout CRLF не совпадает с сохранёнными LF-хешами. Неизменённый `validate.py` выдаёт 202 ложных отсутствия вложенных моделей из-за сравнения `os.path.relpath` с `\` и ResourceLocation с `/`.
- Отдельный проверочный адаптер **в рабочей папке Codex, не в проекте** нормализует CRLF только если полученный SHA-256 точно совпадает с прежним manifest; для ресурсного скрипта приводит только разделитель относительного пути к `/`. С этим явно обозначенным условием: docs_structure PASS (7 редакций, 75 legacy-оригиналов, 4173 пункта), doc_links — **1183 ссылки, 0 битых**; validate — **3275 JSON, 0 ошибок / 0 предупреждений**. Исходные FAIL-логи и PASS-логи адаптера сохранены отдельно; старые assertions, архивы и ресурсы не исправлялись ради зелёного результата.
- Существующая ошибка загрузки рецепта third_grinder (неиспользованный ключ G) в Minecraft-логе осталась; этот ресурс не входит в радиационный патч. Статический validate не проверяет весь семантический контракт ванильного рецепта.
- Реальный клиент/ЛКМ/ПКМ/Q, `/tick rate 200` и авторская приёмка панели не выполнялись. Серверные тесты и пиксельная сверка — успешны, игровой баг до авторской проверки не объявлен закрытым.
 Исторические source-пины старого NBT/held-state не ослаблялись; D-AUD1 остаётся отдельной задачей.


## D-RAD2: 0.3.314, 27.10.2026

- `gradle build runRadiationTest --offline --no-configuration-cache`: **BUILD SUCCESSFUL**. Первый прогон 21/21, после проверки двойного сундука и уточнения его критериев соединения финальный **22/22 обязательных GameTests** (3,943 с исполнения тестов). Не считать временем обработки обычного игрового тика или полноценным серверным benchmark.
- Новые проверки: одинаковые 1/30 источников, count 1/64, порядок слотов, равные природные пресеты без наведёнки; активные шaлкер/bundle без записи item data; изоляция владельцев; свинцовая передача ×0,2 и независимый вход чанка; 5000 шагов замкнутой обратной связи при 1/41 слотах ×1/64 предметах; неизвестная панель скрыта; закрытый сундук/armor stand реально обрабатываются расписанием; двойной сундук с наведением между половинами и сохранением внешней дозы. Прежние 15 регрессий также прошли.
- Повторный пользовательский `gradle build --offline`: **BUILD SUCCESSFUL**, configuration cache сохранён. JAR `build/libs/gonzotech-0.3.314.jar`, version в META-INF проверена, новый RadiationCluster.class присутствует. SHA-256: `343cb3b3e419dd6649fb488dca0f35d7a5c93bb561cd5f156f921ba3b59dc083`.
- `git diff --check`: PASS. По SHA-256 снимка незакоммиченной 0.3.313 сохранены **5 324** исходных файлов вне изменяемого списка; нет удалённых или неожиданных изменённых файлов. В том числе сохранены авторские ресурсы, Плотник, прочие Java-классы и весь замороженный архив. Резервный ZIP и логи: `C:/Users/User/Documents/Codex/2026-10-20/new-chat/work/rad-clusters-314`.
- Прежний отдельный Windows-адаптер из rad-fix-313: docs_structure PASS (7 сохранённых редакций, 75 исходных файлов, 4173 пункта/69 решений); doc_links **1182 ссылки, 0 битых**; validate **3275 JSON, 0 ошибок / 0 предупреждений**. Условие адаптера прежнее: CRLF нормализуется только до уже записанного manifest SHA, относительный путь модели — до `/`. Это не утверждение, что исходные Windows-скрипты без адаптера исправлены. Сами audit-скрипты/архивы не менялись; общий исторический source-аудит не перезапускался и не объявлен целиком зелёным.
- В Minecraft-логе остаётся прежний ERROR рецепта `third_grinder` — неиспользованный ключ `G`; радиационные тесты проходят, рецепт не входит в данный патч.
- Интерактивный клиент, ощущения панели/ЛКМ/ПКМ/Q и приёмка автора не выполнялись. D-RAD2/RAD-001 остаются «реализовано, ждёт проверки», игровые баги автоматически закрытыми не объявляются. Для стороннего IItemHandler-only хранилища нужен адаптер владельца; общая математика этого не заменяет.


### Окончательная поставка 0.3.314 после исправления копий

Повторный build + **23/23 обязательных GameTests PASS**, 27.10.2026; independentNestedCopies подтверждает раздельные вложенные экземпляры/дозы при одинаковых компонентах и сериализации, точные индексы пустых слотов, выбранный элемент bundle и полную сумму эмиссии. Ранее перечисленные 21/22-тестовые прогоны — промежуточные этапы этой версии. Обычный `gradle build --offline` также успешен.

Финальный JAR: `build/libs/gonzotech-0.3.314.jar`; SHA-256 `3700ec71e232e49a5e35f810836b715b1e952259c1a67ade2674ab61f86deacb`. Сохранены **5 322** файла исходного снимка вне задачи; дополнительно к радиационным классам изменены hook ItemStack.copy и регистрация конструктора immutable-контейнера в mixins.json. Неожиданных изменений/удалений нет. Формат динамической дозы остаётся внешним, исходные PNG/OGG/модели и прочий авторский Java-код сохранены. Глубокое отделение выполняется только при копировании контейнерного предмета до глубины 4, с затратой O(S) по вложениям; нагрузочная приёмка реального сервера отдельно от регрессий.

Лог окончательного прогона: `C:/Users/User/Documents/Codex/2026-10-20/new-chat/work/rad-clusters-314/test-copy-isolation.log`. Все ранее обозначенные границы (ручной клиентский тест, адаптеры сторонних хранилищ, старый ERROR third_grinder и Windows-условия валидаторов) сохраняются.

## Ознакомление с авторской 0.3.315 и CRASH-001 (27.10.2026)

База `5ce51b8`, сравнение с доставленным `863ef74`: 36 файлов, 1875 добавлений/435 удалений. Изучены docs и текущие RadiationCluster/RadiationCopies/ItemRadioactivity/расписание владельцев/панель/приоритет труб, crash-миксин и источники LEDGER. Это обзор/разбор присланных фрагментов, **не игровой воспроизводящий запуск** и не новый балансный патч. Отчёт автора о 23/23 GameTests 0.3.314 сохранён выше; здесь независимо не повторялся.

- Локально `python3 audit/run_all.py`: **52 PASS / 19 SKIP / 5 FAIL из 76**, exit 1. Два прежних: autominer_markers_test.py:31 (exact version 310), radiation_behavior_test.py:47 (старый held-state write). Ещё три текущих source-FAIL после переписывания RadiationSystem: lead_chest_test.py:87 ищет `effectiveEmission, CHEST_TO_CHUNK_RATE`; node_perf_rad_test.py:48 — старый call `scanContainersInto(level, chunkKey, data, nowTick)`; reactor_radiation_trace_test.py:133 — старые текстовые ключи `inventoryContribution=`/`strongestOtherSource=`. Текущий код имеет cluster-target transfer, world-tick scheduler и trace `strongestOther/item=`; assertions не ослаблялись. Эти FAIL не являются доказательством причины закрытия клиента и не объявлены исправленными. Полная актуализация source-контрактов остаётся отдельным D-AUD1, не активированным данным обзором.
- `python3 audit/docs_structure_test.py`: PASS — 29 профилей + указатель, 75 неизменных legacy, 4173 source-пункта/69 решений, **7** зарегистрированных предыдущих редакций, SHA/байты/Git. В этом Linux checkout адаптер EOL/путей не нужен.
- `python3 audit/doc_links.py`: 0 битых ссылок. `python3 audit/validate.py`: 3275 JSON, 606 items, en=ru1279, **0 ошибок/0 предупреждений**. `git diff --check` — PASS для текущих изменений.
- java/javac отсутствуют; Minecraft client/Gradle/23 радиационных и 2 новых pipe GameTests здесь не запускались. Подтверждение причины завершения 27.10 заблокировано отсутствием полного лога/exit code/актуального crash-report или hs_err. Новых runtime/source-test правок не делалось.

## D-AUD1 — code-first ремонт пинов и полный Java-прогон 0.3.315

27.10.2026, база `6497c9a` + авторская 0.3.315. Задача активирована автором после предыдущего обзора и закрыта в пределах audit-контрактов. **Runtime/src/build/игровые зависимости/ассеты не менялись**, повышения версии нет. Ни crash, ни игровой баг этим не объявлены исправленными.

### Что именно доказано

- Новый radiation_engine_test: **11 поведенческих групп / 450560 assertions PASS**, реальная Java-реализация 8 классов, дословные children/transfer/claim и world-transfer statements. Проверяется утверждённая 314/315 формула с 0.0013/mZt, не Python-зеркало старой 0.00097; count/order/self/subtree, lazy catchup, один active tick во вложении, x0.75, оба свинцовых направления и независимость входящего чанка, count-preserving copy/merge, изоляция деревьев, feedback 5000 шагов (1/41 × 1/64).
- `python3 audit/radiation_engine_test.py --mutation-check`: **11/11 KILLED**, в временных копиях без правок src. Это проверки чувствительности, не «11 найденных багов»: старый uptake, потеря MILLI, отсутствие вычитания intrinsic/x0.75, deep+single tick, свинец=1, включение чанка при =30 mZt, self-subtree в источниках, сумма induced вместо max, общий nested stack копий, сумма per-item rates вместо взвешенного merge.
- `_radiation_contracts` — только source-wiring: физические inventory slots, world-tick phases/getChunkNow/unload, double-chest canonical owner, update BE при изменении, cap суммарного переноса, новая trace-схема, отсутствие возвращённого RadDoseIndex/re-equip/clamp. Click/creative/thread-guard/LEDGER, рецепты/ассеты и нереляционные autominer/network требования сохранены.
- Typecheck: **52 реальных файла + 131 compile-only стаб, 0 ошибок**. Не исключён ни один прежний real-file; добавлен реальный ProcessingRecipeDisplay. Восстановлены поверхности новых mod-owned зависимостей, inherited menu и используемых MC типов. Стабы — проверка внутренней согласованности, не независимое доказательство Mojmap/API.
- Reactor matrix/operating/thermal oracle: **7358 assertions PASS**. Исправлен setup reload-проверки: production восстанавливает outputCurve из live matrix, а transient slopes линейной fixture не входят в Saved. Сохранены требования горячего охлаждения/положительного остаточного выхода; добавлен повторный restore. Runtime и режим formed-port не менялись.
- GUI: **914 static + actual PNG checks PASS**. Кризисный blit уже с 285 использует явный source-size overload/vertex alpha; пин исправлен на фактические 13 аргументов с прежними 23 кадрами 128×72, не на изменение PNG. Остальные ранее скрытые wiring/dependency FAIL разобраны в HISTORY.

### Промежуточные результаты не скрыты

Baseline без toolchain: **52 PASS / 19 SKIP / 5 FAIL из 76**. После пяти ремонтов + нового harness с Java: **66 PASS / 5 SKIP / 6 FAIL из 77** (audit_followup, blast_furnace, pipe_loss, radiation_contour, tongs_ladle, typecheck). После этих ремонтов: **72 PASS / 5 SKIP / 0 FAIL**. После Pillow и ECJ-поддержки двух оставшихся wrappers: **75 PASS / 0 SKIP / 2 FAIL** (gui_alignment old blit pin, reactor_matrix linear reload fixture). После их разбора: **77 PASS / 0 SKIP / 0 FAIL**, exit 0. Список tests не фильтровался, assertions не отключались.

### Среда/повторение

Обычная среда: JDK 21 (java/javac через JAVA_HOME или PATH), Python + Pillow; `python3 audit/run_all.py`. Либо Java 21 runtime + ECJ: wrappers принимают `ECJ_JAR` (в том числе теперь reactor_matrix и steamgen_endpoint). Только tools в .cache; они не входят в Git и могут отсутствовать после восстановления workspace.

Фактически здесь: jdk4py **21.0.8.2**, Temurin **21.0.8+9-LTS**; ECJ **3.46.100**, извлечён из npm `exoproc-jjit@0.6.5` (SHA-256 jar `74c93172475fee0cd4e6eefb44233516dd40525642da35d009146d97ea598229`); Pillow **12.0.0**. Java runtime поставлен PyPI в `.cache/java-toolchain`, Pillow — `.cache/python-toolchain`, compiler — `.cache/package/deps`. Ни бинарники инструментов, ни сгенерированные классы не коммитятся.

```sh
export JAVA_HOME="$PWD/.cache/java-toolchain/jdk4py/java-runtime"
export ECJ_JAR="$PWD/.cache/package/deps/ecj-3.46.100.jar"
export PYTHONPATH="$PWD/.cache/python-toolchain"
python3 audit/run_all.py
python3 audit/radiation_engine_test.py --mutation-check
python3 audit/docs_structure_test.py
python3 audit/doc_links.py
python3 audit/validate.py
git diff --check
```

Minecraft/Gradle/23 авторских GameTests и реальный клиент здесь **не запускались**. Boundary doubles для ItemStack/preset/material/components/transactions не гарантируют реальное сохранение owner sidecar, packets, codecs, MC event/Mixin injection или сторонние IItemHandler. RAD-001/D-RAD2/UX-001/D-VAL1 остаются отдельной игровой приёмкой. Невоспроизводимое закрытие 27.10 по-прежнему неизвестной причины, отчёт 25.10 исключён автором.

Контроль документации этого шага: structure **9** previous editions/29 live/75 byte-identical legacy/4173 source items/69 dispositions; doc_links **1192**, 0 broken; validate **3275 JSON/606 items/en=ru1279, 0 errors/0 warnings**; diff-check чисто.

## ENG-001 / 0.3.316 — новые III-хранилища и JEI-preview

Среда та же, что D-AUD1: Java21 (.cache/java-toolchain/jdk4py/java-runtime), ECJ3.46.100 (.cache/package/deps), Pillow12 (.cache/python-toolchain); бинарники не входят в Git. Команда:

```bash
JAVA_HOME="$PWD/.cache/java-toolchain/jdk4py/java-runtime" \
ECJ_JAR="$PWD/.cache/package/deps/ecj-3.46.100.jar" \
PYTHONPATH=.cache/python-toolchain python3 audit/third_storage_test.py --mutation-check
# тот же env: python3 audit/run_all.py
```

- `ThirdStorageSelfTest` компилирует **настоящие ThirdStorageDefs + TickEnergyStorage**, без MC doubles. **1535705 assertions:** точные8констант, combined intake/output в одном tick, множество источников/приёмников, simulate и probe другого tick без сброса clock, capacity/empty/отрицательные/Long.MAX_VALUE, loss32раз/тик/без долга, battery stable10000ticks, energy conservation, 100000 случайных sync roundtrip + carry/full/signed-short boundaries, 2×5000×30 модельных операций.
- 68 static checks: registrations/gate/creative/no invented recipe, ordinary CarrierItem storage, actual path-loss debit, read-only simulate wiring, long NBT/CUSTOM_DATA, loot-context single drop/no manual drop path, placement, 512 PNG/literal slot interiors/gauge opening+backing, independent client sync limbs, six live Kind forms + cell/greatsword getters, JEI-only composition-free display.
- `--mutation-check`: **10/10** temporary code regressions rejected by AssertionError; compile failure is **not** counted as kill. Per-call input/output, mutation during either simulate, rounded charge, missing/double loss, wrong intake budget, discarded fraction and short overflow. Actual src is untouched by mutations.
- Aggregate first pass after implementation: **78 PASS / 0 SKIP / 0 FAIL**, `/tmp/gonzo-eng316-initial.log`; old77tests retained + third_storage_test. GUI theme expectation is now72 Classic512 sheets (new pair), not70; per-screen distinct NEO checks remain. Added both screens to III X.Y format suite.
- Upstream API research: JEI tagv20.0.0 has minecraftVersion1.21.4, display-aware vanilla factory/builder verified; real repository PetBowlBlock establishes MC getDrops/LootParams signature; NeoForge1.21.4 DeferredRegister confirms custom item properties overload/useBlockDescriptionPrefix. Cached sources are not dependencies or committed artifacts.

**Limits:** no full MC/NeoForge/Gradle build, client rendering, actual loot engine/codec/network integration, optional-JEI runtime or GameTests executed here. Existing typecheck covers its own selected sources/stubs, **not all new MC-facing classes**; this run is not claimed as their compilation. Real-core long restore is not proof that MC loot lifecycle supplies BE in every modded destruction path. New devices, actual survival break/place/quit/rejoin, creative loot behavior, slots/shift, mixed-tier/parallel network and all8 JEI pages + real same/mixed alloy crafting need author playtest. Placeholder visual quality is intentionally not final. No radiation/Plotnick runtime changed.

Финальный повтор после синхронизации всех профилей и cleanup: run_all **78 PASS / 0 SKIP / 0 FAIL** (`/tmp/gonzo-eng316-final.log`); docs_structure — 9 previous editions / 29 live / 75 immutable originals / 4173 source items / 69 dispositions; doc_links — **1199 / 0 broken**; validate — **3285 JSON / 608 items / en=ru1281 / 0 errors / 0 warnings**; git diff --check — чисто. Проверено отсутствие изменений radiation runtime, PlotnickBlock и прежних tracked PNG. Runtime0.3.316; build/dependencies без изменений.

## HUD-RAD-001 / 0.3.317 — авторский игровой репорт, новый direct dose contract

После вопроса о конфликте current+legacy40%-block-only автор явно выбрал5% полной физической эмиссии окружения/с до личной защиты, все источники; свой inventory unchanged, выход в чанк режется F. Это авторская норма, не «подгонка» прежних проверок. Новый world path не доказывает, в каком историческом commit возникло отличие от ожидания автора.

- Новый `inside_exposure_test.py`: **57 assertions**, actual Containment.insideDose/contentsEmission/containsSource + RadiationOwners.slots/children bodies и настоящие RadiationContour/RadiationCluster/ItemRadioactivity/ExternalRadiation/deep-copy/math классы. Границы мира/сущностей/lookup — doubles, не MC API proof. Full counts/induced vs strongest target, сундук, вложения, floor/frame, другие игроки, mob equipment, container entity+hand dedup, миска/две physical halves, boundary/frame vs beyond-wall, observer exclusion, NO ender chest, live mutations/no source aging/count change, F=0/F=.8, actual closed two-layer geometry/open corridor/unloaded observer.
- `--mutation-check`: **7/7 assertion kills**, compile failures не считаются kill: старый40% вес, chunkTarget вместо total, observer included, умножение на outgoing F, игнорирование room membership, потерянный chest path и remote ender inventory. Все мутанты только во временной директории.
- Новый `instrument_hud_test.py`: настоящий InstrumentHud callback проверяет одну registerAbove CHAT регистрацию/ID и вызов двух renderer без повторов; source guards подтверждают прежние positions/colors/F1/hands/speed и отсутствие Post/depth hacks. Это не GPU depth-buffer test. Полные SolarWatchHud/SpeedometerHud/InstrumentHud добавлены в существующий typecheck.
- `radiation_contour_test.py`: прежние160 geometry checks сохранены, только численные dose expectations пересчитаны с40% на утверждённые5%; отдельно9cache/lifecycle/order checks. geometry/cache/layer material policy не менялись.
- `typecheck_test.py`: **55 real / 148 boundary stubs / 0 errors**. Новые surfaces соответствуют используемым repository MC1.21.4 APIs/verified NeoForge source. RadiationSystem/DebugCommand call-site edits не выдаются за полную их MC-компиляцию; actual-body harness/typecheck и авторский build — разные доказательства.
- Первый aggregate **80 PASS / 0 SKIP / 0 FAIL** (`/tmp/gonzo317-first.log`), прежние78 сохранены +2новых. Java21/ECJ3.46.100/Pillow12 восстановлены в исключённой .cache (не Git). В этом sandbox JAVA_HOME теперь `.cache/python-toolchain/jdk4py/java-runtime`, ECJ_JAR `.cache/package/deps/ecj-3.46.100.jar`, PYTHONPATH `.cache/python-toolchain`.

```bash
JAVA_HOME="$PWD/.cache/python-toolchain/jdk4py/java-runtime" \
ECJ_JAR="$PWD/.cache/package/deps/ecj-3.46.100.jar" \
PYTHONPATH=.cache/python-toolchain python3 audit/inside_exposure_test.py --mutation-check
# тот же env: python3 audit/instrument_hud_test.py; python3 audit/run_all.py
```

Полный Minecraft/NeoForge Gradle build, GameTests, GPU/chat fade/open-chat и повтор автора **не выполнялись**. Нужны survival/direct-dose проверки всех owner categories внутри/снаружи/с открытой дверью, без двойного inventory, с личной защитой и сохранением внешнего F. Патч реализован, не объявлен игровым закрытием. Нет изменения source aging/transfer formulas/PNG/PlotnickBlock/migration. GUI source upstream: NeoForge1.21.4 `GuiLayerManager.java`, `RegisterGuiLayersEvent.java`, `VanillaGuiLayers.java` (GitHub).

Финальная сверка диагностического UI317: прежние RU/EN labels «Доза от блоков внутри» / «Internal block dose» заменены на общий direct-dose inside-enclosure текст: значение включает и физическое содержимое, не только блоки. Добавлены source checks одинакового observer-excluding call в tick/getdose и актуальности обеих локализаций. Новых ключей/единиц/параметров не добавлено.

Финальный повтор после всех docs и RU/EN diagnostic labels: **80 PASS / 0 SKIP / 0 FAIL** (`/tmp/gonzo317-final.log`), 55real/148boundary typecheck PASS; 9 previous-edition hashes /29live /75immutable /4173source-items /69dispositions PASS; doc_links **1200/0broken**; validate **3285JSON/608items/en=ru1281/0errors/0warnings**; diff-check clean. Предыдущие radiation_engine/inside_exposure suites не исключены. README/PIPE/PNG/PlotnickBlock, engine/ItemRadioactivity и build dependencies неизменны; изменения radiation ограничены новым room exposure/diagnostic caller и разрешённым весом5%.

## Уточнение HUD-RAD-001 / 0.3.318 — входящий фон свинцового ящика

- База e420651 / 0.3.317. Прежние kernel, native GameTest и документы явно требовали неослабленного свинцом входа. Автор заменил это правило: ×0,2 применяется и к входу; на отдельный вопрос выбрал порог **после** умножения. Исторические утверждения выше относятся к прежним версиям, не к текущему контракту.
- Production-изменение только в RadiationCluster.step: incomingChunk=chunkEmission×policy.internalTransfer, затем строгий >CHUNK_THRESHOLD. NORMAL=1/LEAD=0,2 сохранены; нет F, второго множителя вложения или изменения исходящих путей/ItemRadioactivity/прямых5%.
- radiation_engine_test.py --mutation-check: **11 поведенческих групп / 450609 assertions PASS; 12/12 mutants assertion-killed**. Проверяются обычный/свинцовый вход на 30, 30+epsilon, 100, 149, 150, 150+epsilon, 151, 500 mZt/s; trace, неизменность count, вложенное однократное ослабление, вычитание intrinsic после экрана. Добавлен мутант отсутствующего входящего свинцового коэффициента; строгий порог по-прежнему mutation-проверяется.
- Первый полный aggregate: **80 PASS / 0 SKIP / 0 FAIL**, `/tmp/gonzo318-first.log`; прежние exposure/HUD/contour/outgoing/storage checks сохранены. Среда Java21/ECJ/Pillow та же, что для317, boundary typecheck55real/148stubs.
- Native clusterLeadAndIncomingChunk обновлён для 40/100/150/150+epsilon/500 mZt/s; **Minecraft/Gradle/GameTests/игра не запускались**. Headless harness не объявляется native integration proof. Авторская игровая приёмка остаётся открытой.

Финальный повтор318 после синхронизации профилей: **80 PASS / 0 SKIP / 0 FAIL**, `/tmp/gonzo318-final.log`; повтор mutation-check12/12 assertion-killed, `/tmp/gonzo318-mutations.log`. Docs:9previous-edition hashes/29live/75immutable/4173source-items/69dispositions; links1200/0broken; validate3285JSON/608items/en=ru1281/0errors/0warnings; diff-check clean. Изменены только11файлов согласованного исправления/тестов/версии/документов. Доставка commit/push в фиксированную рабочую ветку разрешена автором; HUD-RAD-001 остаётся ждать игры.

## BUILD-001 / 0.3.319 — фактический compileJava FAIL автора

Автор прислал лог сборки318: два `package ModMachines does not exist` в TierThreeCrafting.isGatedOutput (строка184, оба новых III item). Причина — обращение к короткому имени без импорта; сам реестр существует в machines.registry, поля зарегистрированы. Это пропуск agent-патча316, не радиационная ошибка318. Прежний third_storage source-пин подтверждал наличие условий, а typecheck не включал TierThreeCrafting: 80PASS не означали успешную Minecraft-компиляцию.

Исправление production — одна строка импорта; версия319. typecheck_test теперь компилирует **весь TierThreeCrafting**, вместе с прежними55классами: **56real/154boundary stubs/0errors**. Дополнены только используемые registry/progress/event/recipe/player/menu surfaces по вызовам, существовавшим в репозитории и принятой компилятором части авторской сборки. Registry refs здесь item-границы, не реальная регистрация; Phase3Events/MC/NeoForge остаются doubles. Гейт прогрессии, callback-поведение и recipe-book в игре этой компиляцией не проверены.

При каждом typecheck временная копия TierThreeCrafting **без импорта ModMachines** компилируется с тем же набором исходников, без baseline классов в classpath. Компилятор обязан отказать с упоминанием ModMachines; иначе тест падает. Проверено **1/1 rejection**. Рабочее дерево не мутируется; временные классы/копии удаляются. Первый полный aggregate: **80 PASS / 0 SKIP / 0 FAIL**, `/tmp/gonzo319-first.log`.

Полный Gradle/NeoForge/Minecraft build здесь **не выполнялся**. Закрытие BUILD-001 ждёт повторной авторской сборки; предупреждения deprecated/unchecked из лога не объявляются ошибками и попутно не правятся. Runtime радиации/энергии/рецепты/PNG/Plotnick не менялись.

Финальный повтор319 после обновления docs: **80 PASS / 0 SKIP / 0 FAIL**, `/tmp/gonzo319-final.log`. Typecheck56real/154stubs, негативная компиляция без импорта1/1 rejected; docs9editions/29live/75immutable/4173source-items/69dispositions, links1200/0broken, validate3285JSON/608items/en=ru1281/0errors/0warnings, diff-check clean. Native Gradle build не выполнялся; готово к commit/push по разрешению автора.

## TEX-001 / 0.3.320 — модели после авторского731ff19

База remote731ff19 / runtime319. Из-за восстановления sandbox локальный HEAD оказался bf5e72e, но полное дерево рабочего каталога, собранное отдельным временным индексом, **побайтно совпало** с доставленным61c9324 (tree cfeab77aac32bcbf6cb14d9569d329e2afc861cc). Только после доказанного равенства восстановлены branch/index на61c9324 и выполнен fast-forward к авторскому731ff19; чужие изменения не присваивались/не стирались. Авторский коммит:13перемещённыхPNG и6обновлённыхPNG, без изменения models.

До исправления audit/validate.py: **18errors/0warnings**, все — старые second/texture slots в7JSON. Исправлены только ссылки second→third; аккумулятор/батарейка уже корректны. После исправления: **3285JSON/608items/en=ru1281/0errors/0warnings**. PNG/Java/blockstates/items/родители/UV/геометрия не менялись; версия320.

Новый model_texture_paths_test.py входит в run_all:9 реальных item/blockstate/model цепочек с точными parents/face slots/facing rotations,1098локальных texture slots по всем моделям; проверяются существование PNG и lower-case paths, без хэш-пинов против будущей авторской перекраски. --mutation-check:7возвратов старого пути (по модели), валидный но неверный battery north-face PNG и сломанная inventory-ссылка — **9/9 assertion-rejected**, данные меняются только во временной in-memory копии.

Первые два aggregate: **80 PASS / 0 SKIP / 1 FAIL из81** (`/tmp/gonzo320-first.log`, `/tmp/gonzo320-second.log`), оба autominer_markers_test: старый жёсткий textures/block/second/. Три таких чтения в тесте перенесены в third/ по авторским реальным файлам; проверки16×16/GUI/логики и весь остальной набор не удалялись. Отдельный autominer_markers_test после исправления PASS. Java21/Pillow12/ECJ3.46.100 восстановлены в ignored.cache; native Gradle/Minecraft/client/GameTests/GPU/resource reload не выполнялись. Исторические audit FAIL сохранены, не объявлены PASS.

Финальный прогон после всех ресурсных исправлений и профильных документов: **81 PASS / 0 SKIP / 0 FAIL из81**, `/tmp/gonzo320-final.log`;9/9ресурсных мутаций отвергнуты. Docs9editions/29live/75immutable/4173source-items/69dispositions PASS; links1201/0broken; validate3285JSON/608items/en=ru1281/0errors/0warnings; git diff --check чистый. Сравнение с авторским731ff19: PNG, Java, blockstates/items неизменны. Коммит/пуш в фиксированную ветку разрешены; клиент/Gradle/визуальная приёмка не выполнялись.

## PERF-001 — постановка и начальная валидация, 28.10.2026

Автор подтвердил восемь реализованных задач и отдельно установил внешнюю причину CRASH-001: фоновый процесс драйвера по системному логу. Все9записей закрыты/немедленно архивированы по прямому указанию автора, без нового агентского native build/playtest. Архив CURRENT изa4aae45 зарегистрирован SHA-256/bytes/Git source; предыдущие81PASS остаются историческим прогоном320, не тестом новых14исправлений.

Все14пунктов зарегистрированы в PERF-001. Source подтверждает1(wrapper==),2(menu1 vs container max),3(sentinel2 overwritten),4(OR TTL),6(no payload rate gate/repeated Fence begin),7/8(I→II gap/per-call intake),10(remove(0)),11(insert/dump in setter),12(chunk cache remove/global + stack copies),13(repeated full path),14(strong values/no local unload cleanup). Для5 обнаружены getBlockState/Hopper lookup без local loaded guard: объём загрузок требует отдельной инструментированной пробы, он не измерен. Авторские server-пробы1/2/3 не повторялись здесь; пользовательское воспроизведение дюпа11 отсутствует. TPS/heap не измерены.

Официальный source/API research9 через gh api: EngineHub/WorldGuard version/7.0.x RegionContainer.java115 get(World), RegionManager.java303 getApplicableRegions(BlockVector3); EngineHub/WorldEdit master BukkitAdapter.java124 adapt(org.bukkit.World). Полученные исходники в ignored.cache/research, не в Git. Конкретный WG bridge/сервер не запускался. Неизвестны endpoint-load tickets, bridge mapping/failure policy и budgets кнопок; вопросы вынесены до runtime. Ни игровой код, ни версия/баланс/ресурсы/пины старых тестов этим шагом не менялись.

Документальная проверка шага записывается после исполнения. Полные cycle2/3 regression/mutation/native проверки новых исправлений ещё не выполнены.

Проверки документального шага исполнены: docs_structure_test PASS (10previous editions с Git/hash/bytes,29live,75immutable,4173source-items,69dispositions); doc_links1202/0broken; git diff --check clean. Промежуточная проверка до завершения HISTORY/переноса указателя D-RAD2 дала3broken anchors, после завершения0; это не runtime FAIL. Код/ресурсы/gradle.properties не изменены, runtime320. Нового aggregate/native/GameTest/TPS/heap прогона не было;81PASS относится к предыдущему завершённому runtime-шагу. Следующий шаг — ответы на blockers5/6/9 и воспроизводимые root-регрессии, не обещание готовых14фиксов.

## PERF-001, цикл7/8 — 0.3.321

После постановки038fc35 автор ответил на4вопроса:5только adjacent endpoint через chunk boundary;9bridge выбирают создатели серверов, targetWG7.0.13/WE7.4.x, выбран optional_strict_regions;6coalesce/reject/Stop priority +cache+тихое10секКД после completion отдельно по операции. Ответы перенесены в CURRENT/связанные профили; не объявлены реализацией5/6/9.

Production: TickIntakeBudget + receiveGtu обоих старыхBE, branchII в I.pushGtu; версия321. Числа вMachineDefs/SecondTierDefs и GtBuffer не менялись; NBT/save/load/loss/output/III/радиация/PNG/Plotnick неизменны. budget owner-local, transient, clock=level.gameTime (до присвоенияlevel0), probe не пишет даже future-tick clock, accepted-only commit.

Новый legacy_accumulator_test.py компилирует **реальные неизменённые GtBuffer/MachineDefs/SecondTierDefs/TickIntakeBudget и точные fields/imports/receiveGtu/pushGtu обоихBE**. Узкие doublesLevel/BlockPos/NBT/route dispatcher/III boundary не nativeAPI/lifecycle proof. Real GtBuffer decimal string save/load прогоняется противNBTboundary, не настоящего world save. Route loss17 — заданный dispatcher результат для проверки source debit, не реальный routing algorithm.

Результат **80605assertions PASS**, randomized200ticks×100calls×2stores; simulation/capacity/tick reset/accepted-only/independent owners and callbacks, future probe readonly, outflow не пополняет intake. ВсеI/II equal/lower/higher направления;IIIветка сохраняется;5источников с реальнымIoutput заполняют общийIIintake. Начальная fixture ошибочно ожидала насытить144000intakeII двумя источникамиI с32000output каждый; assertion честно упал64000, fixture исправлена на5источников, баланс/проверяемый код не подгонялись.

--mutation-check **8/8 assertion-killed**, compiler failures не считаются: missingIIbranch/full-diff, no-used budget, mutating simulation, requested-vs-accepted debit, never reset tick, oldper-callI, oldper-callII. Генератор harness берёт именно нужные productionimports, не скрывает забытый импорт wildcard. Первый aggregate **82PASS/0SKIP/0FAIL**, `/tmp/gonzo321-first.log` (81старый+новый). Java21/ECJ/Pillow восстановлены в ignored.cache; fullMC Gradle/build/GameTests/direct+wire/reload/playtest не запускались. Оставшиеся12пунктов PERF-001 не исправлены, вся задача не закрыта.

Финальный повтор321 после полного обновления профилей: **82 PASS / 0 SKIP / 0 FAIL**, /tmp/gonzo321-delivery.log; legacy80605assertions/8of8assertion-killed. Docs11editions сGit/hash/bytes,29live/75immutable/4173source-items/69dispositions PASS; links1209/0broken; validate3285JSON/608items/en=ru1281/0errors/0warnings; diff-check clean. Новые изменения ограничены7/8, helper/test/version и документами/архивом. FullMC/native/gameplay не запускались, остальные12пунктов не исправлены. Подготовлено к commit/push по стоящему разрешению автора.

## PERF-001/4 — небольшой цикл0.3.322

Автор попросил лёгкие независимые фиксы за один заход, тяжёлое/спорное оставить на потом в текущей задаче. Формат handoff: номера реализации, отдельный игровой чек-лист/ожидаемое поведение; архив только после явного «добро». В этом цикле выбран только4;7/8из321 включены в очередь приёмки, их код не менялся.

После snapshot-восстановления HEAD/indexbf5e72e: временный индекс доказал полное равенство worktree с origin707bc30 (tree3af78b34234f60e3129b79295f5c051cf1a9da99). Только затем mixed-reset на origin, без перезаписи WIP. Java21/ECJ/Pillow восстановлены в ignored.cache. Production: ItemRouting.sinksCached OR→AND, комментарии о TTL/live-проверке и version322; TTL40/budget2048/throughput/физические lookup/liveSinks/sinkLive/радиация/accumulators/PNG/Plotnick не менялись.

routing_cache_test.py компилирует дословные Sink/CachedSinks records/cache fields/constants и методы onWorldEdit/topoVersion/sinksCached/liveSinks. BFS discovery/контейнерный lookup/часы — узкие doubles, не настоящий мир. **126assertions PASS:** пустой поиск→появился endpoint без block edit; age1..40reuse/age41refresh; положительный кэш тоже истекает, hits не сдвигают builtTick; version change внутриTTL; live rejection→удаление cache entry; разные миры/старты; прежний client branch; exhausted-budget fallback и retry при следующем доступном tick. Source sinkLive/path и transfer не переписывались; весь ItemRouting компилируется прежним typecheck с boundary stubs.

--mutation-check: **5/5 assertion-killed**, включая точный старыйOR, игнорированиеTTL/версии, вечный пересчёт и сдвиг границы40. Ошибки компиляции не считаются kill, рабочий файл не мутируется. Первый aggregate **83PASS/0SKIP/0FAIL** (/tmp/gonzo322-first.log):82старых+новый. Native Gradle/Minecraft/GameTests/вагонетка/перенос/TPS не запускались. При исчерпанном BFS-бюджете fallback оставлен — пункт3ещё не закрыт; обещания жёсткого времени discovery на перегруженной сети нет. Архивировать4/7/8без нового ответа автора запрещено.

Финальная доставка322: повтор полного suite **83PASS/0SKIP/0FAIL**, /tmp/gonzo322-final.log; повтор cache126assertions/5of5assertion-killed, /tmp/gonzo322-mutations.log; whole ItemRouting в typecheck56real/154stubs/0errors. Docs11editions/29live/75immutable/4173source-items/69dispositions; links1210/0broken; validate3285JSON/608items/en=ru1281/0errors/0warnings; diff-check clean. Ни одного изменения archive/DEFFERED;4/7/8остаются вCURRENT до авторского ответа. Native Minecraft/build/GameTests/игровой перенос не запускались. Подготовлено к commit/push в фиксированную ветку по разрешению автора.

## 0.3.322 — игровая приёмка4/7/8 автором, docs-only

28.10.2026 автор подтвердил в игре вагонетки/аккумуляторы/правильный суммарный BE max input/t и прямо разрешил немедленный архив этих записей. Это новый уровень авторского игрового свидетельства, не результат прежних headless harness и не native запуск агентом. ПримерIII:38+38=76GTU/t допустим при достаточном собственном лимитеBE/ёмкости; wire limits и aggregateBE input/t различаются. Исправный runtime/баланс не менялись.

CURRENT сохраняет11открытых пунктов со старыми номерами;4/7/8 вынесены в archive/editions/0.3.322 с точным исходным CURRENT460edfb и manifest. MACHINES/CAPABILITIES/HISTORY/archive index синхронизированы. Прежний полный suite83PASS и mutation результаты — исторические, не новый прогон этого docs-only шага. Проверки документации записываются ниже после исполнения.

Проверки docs-only закрытия: docs_structure PASS —12предыдущих редакций сGit/hash/bytes,29live/75immutable/4173source-items/69dispositions; doc_links1222/0broken; validate3285JSON/608items/en=ru1281/0errors/0warnings; diff-check PASS после удаления концевого пробела в цитате ответа (слова автора не менялись). Полный code-suite/nativeMinecraft не перезапускались: код/тесты/ресурсы не менялись. Рабочая ветка arena/48845eec-gonzotech, runtime0.3.322.

## PERF-001/2 — одноштучные слоты на подаче,0.3.323

Автор разрешил фикс2и расширил формулировку на единичные слоты вроде карт/TNT «во всех возможных стезях». После вопроса о raw setItem прямо отверг «записать64и потом выбрасывать»: из64на входе берётся1,63остаются у источника. Production SlotCapacity, A/B/TNT capacities, admission gates вItemRouting/InvWrapper/SidedInvWrapper/Hopper и проверки raw replacement реализованы; только новые invalid replacements fail-fast, не drop/trim. Legacy in-place/старый TNTloadSurplus сохранены, обычный склад/GTU/баланс/радиационный закон/PlotnickBlock/PNG не менялись.

slot_capacity_test354assertions: обе карты/TNT,1/2/16/64offers через реальные upstream InvWrapper/SidedInvWrapper algorithms, simulate/commit/repeat/occupied, остаток/сумма/компоненты/caller mutation/dirty, обычный склад и depot64, sided index≠physical index иinvalid, реальные ItemRouting.insertOne/tryPlace, bulk/reject/occupied Hopper, глобальный container max1, raw invalid replacement без изменения/drop, legacy безtrim/in-place update. Тела BE/труб извлечены из production; storage/dimensions/registry/тип мира — doubles (виртуал сокращён для пробы, не новая смета). Hopper original из явно неофициального decomp mirror. Все три полные mixin source тоже компилируются против annotation/API doubles; ручной вызов hook bodies не выдаётся за реальную Mixin weaving/bootstrap. Existing ExternalRadiation.merge в этой count-пробе — boundary double; действующие radiation tests идут общим suite.

--mutation-check **10/10 assertion-killed**: отключитьslot cap; отключитьraw replacement guard; игнорироватьglobalmax1; вернутьA/B64; отключитьInv/Sided hook; перепутатьwrapper/physical index; передатьHopperполнуюстопку вместоoffer; вpipeиспользоватьslot0вместонужного; разрешитьoccupiedA/B. Ошибки компиляции не считаютсяkill, рабочие файлы не мутируются. Неожиданный runtime invalid write в пробе превращается в явную AssertionError нарушения admission, не маскируется как проход.

Upstream fixtures LGPL2.1/origin/hash сохранены offline; byte equality сNeoForge f4b4... и Hopper mirror6e967... проверена gh contents по pinned commits. MixinExtrasWrapMethod проверен на0.4.1; API точного установленного NeoForge21.4.157/nativeMC не компилировался. Первый aggregate **84PASS/0SKIP/0FAIL**, /tmp/gonzo323-first.log; whole SlotCapacity/ItemRouting typecheck57real/154stubs/0errors (+missing-import negative1). Java21/ECJ/Pillow восстановлены вignored.cache.

Пункт2ждёт игры/запуска автора, не архивируется. Выявленные head-card permission vs comment и старые AUTOMINER512/54 vs current runtime64/216 отдельно показаны автору; ответа пока нет, эти политики/баланс не выбирались. Other10пунктов не применены, принятые4/7/8не открыты заново.

Финальный повтор323: **84PASS/0SKIP/0FAIL**, /tmp/gonzo323-final.log; новый admission-тест **354assertions/10of10assertion-killed**, /tmp/gonzo323-mutations.log (добавлены wrong-type offers, raw-guard/globalmax mutants и проверки injector declarations/GUI1). Typecheck57real/154stubs/0errors и missing-import negative1. Docs12snapshots сGit/hash/bytes/29live/75immutable/4173source-items/69dispositions; links1223/0broken; validate3285JSON/608items/en=ru1281/0errors/0warnings; diff-check PASS. Архив/DEFFERED/PlotnickBlock/радиационныйruntime/энергобаланс/PNG не менялись. Пункт2готов к авторской игре, не закрыт и не архивирован. NativeMinecraft/Gradle/Mixinbootstrap не запускались; два смежных вопроса заданы, ответа пока нет. Подготовлено к commit/push в фиксированную ветку по разрешению автора.

## PERF-001/2 принята; следующий независимый11 —0.3.324,30.10.2026

Автор: «Проверено всё, можно закрывать этот пункт подтвержено проверкой в игре»;2принят и сразу архивирован по standing workflow. Уточнение: не ограничивать карты внеA/B, функционал только вA/B, комментарий не источник механики. Native запуск агентом не приписывается этому ответу. Точные старые CURRENT@e4da112 сохранены вarchive0.3.323сmanifest, закрыт только2. Вопрос старой512фразы не трактован как ответ на баланс.

Выбран11как небольшой независимый следующийфикс. ProductionsetVirtual больше не split/insert/dump/возвращаетcur, только requireReplacement/замена/dirty/stats; empty→empty/invalidindex no-op. Caller audit: один directprivatecaller setItemvirtualbranch; GUI/shift virtual не показывают, real ItemRouting/InvWrapper/SidedInvWrapper делаютпредварительныйadmission/merge, removeItem/removeItemNoUpdate дают явный ownership, hopperfailedtransfer восстанавливаетsnapshot. Старыеstates/legacyNBTне мигрировались; исходные load/save/removeне менялись. Устаревшиеcard/sided source comments уточнены без измененияполитики. Version324. Other9openнеприменены; SlotCapacity/mixins/energy/radiation/PlotnickBlock/ресурсы untouched.

virtual_replacement_test:9363assertions на productionsetter/get/remove/capacity/actualsetItem и upstreamwrapperalgorithms; MCstorage/registries/components/virtualdimensions/ContainerHelper — явные doubles, nativeMixinbootstrap вручнуюwired каквпредыдущемтесте. Сокращённыйvirtual24вместо216дляfixture —не новыйruntimeбаланс. Разные item/components/0/1/3/7/63/64counts, same/different/emptyreplacement, callerownedold/incomingunchanged, storage+explicitownercounts, dirty/stats, invalidindices, nonstackable/oversizedatomicrejection, legacyinplaceno-trim, removeNoUpdate, ordinary/sidedhandler simulate/merge/extract, pipes,100failedhopperrollbackиsuccess. Нет автоматическихinsert/dumpcall, лишнегоclone/grow/split. Existingradtransfer вcount-probe boundary, общийradiationsuite сохраняется.

--mutation-check8/8assertion-killed: exactold0.3.323setterизe4da112(negativefixtureсGit/hash/bytes), auto-insertold, auto-dropold, merge, skipclear, missinglimit, missingstats, missingdirty. Compilerfailure killнеявляется, unexpectedinvalidreplacement вprobe — явнаяAssertionError. Старый2400charwindow sourcepin заменён точнымmethodparser+запретgrow/split/insert/dump, не ослаблен. Wholetypecheck остаётся57real/154stubs/0errors; fullnativeBEcompile/GameTest/Minecraft/TPS не запускались.

Первыйaggregate85PASS/0SKIP/0FAIL, /tmp/gonzo324-first.log; Java21/ECJ/Pillow вignored.cache.11готовк авторской игре, не закрыт/не архивирован;2/4/7/8не открытызаново. Docs/current/profile/frozenprevious/HISTORY обновлены тем же шагом; новые тонкие вопросы не выбраны молча.

Финальный повтор324: **85PASS/0SKIP/0FAIL**, /tmp/gonzo324-final.log; virtualreplacement **9363assertions/8of8assertion-killed**, /tmp/gonzo324-mutations.log, в томчисле exact323fixture сGit/hash/bytes. Документы:13зарегистрированныхprevioussnapshots сGit/hash/bytes,29live/75immutable/4173sourceitems/69dispositions; links1236/0broken; validate3285JSON/608items/en=ru1281/0errors/0warnings; diff-check PASS. Typecheck57real/154stubs/0errors +negativeimport1. Archive323 —только принятое2;11не закрыт/не архивирован, остальные9неприменены. НативныйMinecraft/полныйGradle/BE/GameTests/TPS агентом не запускались; авторская игра подтвердила только2. Баланс/радиация/SlotCapacity/mixins/PNG/PlotnickBlock/DEFFERED не изменены. Подготовлено к commit/push в фиксированную ветку по разрешению автора.

## 0.3.324 —11принят автором31.10.2026, docs-only

Автор на игровой handoff11ответил «Да, отлично, тоже закрываем это в историю» и попросил уточнить следующие крупные фиксы.11закрыт/сразу архивирован по standingworkflow, CURRENT432b848побайтно сохранён вarchive/editions/0.3.324/manifest; предыдущиеиздания неизменны. Открыты9пунктов1/3/5/6/9/10/12/13/14. Runtime/код/тесты/баланс/радиация/ресурсы не менялись. Прежний полный85PASS и9363/8mutants — результат доставки432b848, не новый code-suite этого шага; native запуск агентом не заявляется. Следующее предложено1, далее проектирование3/13/14; incomplete-deliverypolicy3и старый документальный54/512вопрос ждут ответа. Проверки документации фиксируются после исполнения.

Дополнительное необходимое уточнение для5: разрешена ли единственная boundedпроба непосредственного неизвестного соседнего чанка, если она может показать неendpoint, либо использовать только ранее подтверждённыеадреса и ждать внешней загрузки новых? Безчтения/метаданных неизвестныйтип неопределим; existing adjacent-only/no-cascade policy невыдаётся за ответ наcold-discovery. Этот выбор пока не сделан; новыйruntimeкод5неприменён.

Проверки docs-only приёмки11: docs_structure PASS —14previoussnapshots сGit/hash/bytes,29live/75immutable/4173sourceitems/69dispositions; doc_links1248/0broken; validate3285JSON/608items/en=ru1281/0errors/0warnings; diff-check PASS. Code-suite/Gradle/nativeMinecraft не перезапускались, runtime0.3.324/код/тесты/ресурсы не менялись.11архивирован,9остальных открыты; никакая предложенная политика BFS/unknownchunk/doc512 не применена без ответа.

## 0.3.324 — уточнение1автором31.10.2026, docs-only

Автор сообщает работающий перенос/разный первыйGUIслот1/28, ставит под вопрос нужностьфикса1. Это не подтверждениеwrappertransfer0. ItemRouting.containerAtнет27limit, он делегируетванильномуHopperlookup; sinkLive==самостоятельныйsource-risk. Внешнийdecompmirror/NeoForgebranchpatchнеравныпроверкеточногоruntime. Рекомендованы fullhalf→emptyother insertion иemptyhalf→stockother extraction; поодномупервомуслотунельзяразличитьпорядок54иrealhalf-only27. Код1не менялся, обязательныйфикс приостановлен, не закрыт/не архивирован. Native/Minecraft/code-suite не запускались, runtime0.3.324. Документальные проверки ниже после запуска.

Проверки docs-only уточнения1: docs_structure PASS(14previoussnapshots/Git/hash/bytes,29live/75immutable/4173sourceitems/69dispositions), doc_links1248/0broken, validate3285JSON/608items/en=ru1281/0errors/0warnings, diff-check PASS. Новых native/code-suite запусков нет, код/ресурсы/runtime0.3.324/архив неизменны;1открыт как исследование и не изменён по гипотезе.

## 0.3.325 —PERF-001/5,loaded-only;1без изменения порядка

База3224f15,31.10.2026. Автор уточнил54-доступ28–54→1–27и разрешил начать5. В отдельном выборе отверг иcold-probes, иknown-endpoint loaders: вообще никакой загрузки чанков трубами, обычныйserverlifecycle. Предыдущие adjacent-loading предложения отменены, не остаются текущимвариантом.1не закрыт/не реализован каккосметика; практические conservation/self-route/topology пробы записаныCURRENT.

Production: ItemRouting loadedroot/source/BFSnode+frontier/cachedpath+lastpipe/containerlookup. Chestcompanionguard до vanillaHoppercombiner, иначе последний может читать unloadedhalf. ItemFilterRouting имел собственные directHopperlookup/BFS; они тоже переведены на sharedguard, добавлены loadedcarrierroot/frontier/queuednode/commitpath/endpoint и powereddeletion boundary. Sinkдобавилroot/containerPosтолько для loadedпроверки, не изменялowneridentity/ordering. Каналы/бюджеты/TTL/радиация/BEreplacement/PlotnickBlock/баланс/ресурсы не менялись. Нетtickets/probes/новогокэша илизагрузчика.

Новый item_loaded_chunks_test компилирует **оба целыхproductionrouter, scavengerI/II, UniversalNodeComparator, LoadedItemChunks + реальныйSlotCapacity**, не переписанные алгоритмы. Level/Container/MCblock+chestcombiner/itemcomponents/BE/flow/radiation boundary — явныеdoubles. Мир считаетstate/containerlookup и падает AssertionErrorприunloadedworld/inventoryread. Проверкиloadedобычного переноса/сумм, coldsource/target/root, warmedendpoint, capturedsourceвключаяchestcompanion, middlepathcut/singlelastpipe/queuedunload, LEFT/RIGHTcompanion/SINGLEboundary, longline10000и100повторов безрасширенияloadedset, внешняязагрузка+обычныйTTLexpiryбезworldedit, actualfilterpass/reject/IIdeletion/mid-discoveryunload/commitcut/longline. Не заявлятьреальныеserverchunk lifecycle/TPS/модовуюchestidentity/sidecarphysicsпоэтоймодели.

Exactoriginal324ItemRouting+ItemFilterRouting сохранены сGitcommit/SHA256/bytes; тест компилируетобоихстарых и требуетAssertionError, отдельно старыйfilterсновымItemRoutingтоже долженпровалиться. --mutation-check:23/23assertion-killed (8ItemRouting +13filter +2indirectredstone): entry/source/node/frontier/cachepath/lastpipe/endpoint/chestguard; filterentry/discovery/frontiers/queued/commit/root/segments/deletion/directvanillalookup. Compilerfailure не считаетсяkill. Старыйwaste/rendersecond_pass обновлён наактуальнуюsinkrecordформу иисполняетновыйsinkLoaded сявнойall-loadedграницей, его прежниепроверки неослаблены; новая loadedрегрессия не имитируетfilterплейсхолдером.

Финальныйtypecheck включает ItemFilterRouting/scavengerI/II/LoadedItemChunks/UniversalNodeComparator:61реальныхфайлов/162compileboundarystubs/0ошибок +negativeimport1/1. Перваяпопытка новогоCheststub ошибочноиспользовалаProperties.of, отсутствующий вexistingstub; исправлен толькоstubconstructor, productionAPIне подгонялся. API TYPE/ChestType/getConnectedDirection сверены сMCP1.21.4mirror, vanillaDoubleBlockCombinerчитаетneighborstate безloadedcheck; источникнеавторитетен, это не полныйMojmap/nativebuildproof. JDK21.0.8/ECJ3.46.100/Pillow12вignored.cache. Первыйfullsuite86PASS/0SKIP/0FAIL (/tmp/gonzo325-first.log); финальныеповторы ниже. NativeGradle/Minecraft/GameTests/реальныеchunkunload/TPS не запускались. Игроваяприёмка5обязательна отдельно.

### Дополнительная root-сверка325: косвенные redstone-reads, не ложное завершение5

Первый86PASS/18mutants относился к простому boundarydoubleisPowered, не к нативномуredstone. Финальнаясверка SecondItemScavengerBlock→Level.hasNeighborSignal→SignalGetter/getSignal/getDirectSignalTo +RedStoneWireBlockgetConnectionState выявила косвенныеgetBlockStateбезloadedguard. Автору прямо сообщено, что предыдущийharnessнепокрывалэтотпуть, и5неполностьюготов. Вask_userвыбран **endpoint_unavailable**: unknownIIpowerисключаетendpointполностью, дажеобычнуюrejectветку. Не считать неизвестноеOFF.

ProductionдобавленcanCheckPower наscavengerI/II, sharedLoadedItemChunks сfourcornerhasChunkAtдляконсервативнойvanillareadокрестности±3X/Z; это не загрузка/кастомныйрадиусигрока. ActualIisPoweredнетredstoneчтений; IIвходитвванильныйhasNeighborSignalтолькопослегейта. В vanillaLevel.updateNeighbourForOutputSignal выявленещёвторойgetBlockStateзаconductorбезпроверки; UniversalNodeComparator теперь откладываетнебезопасноеуведомлениепреждезаписиLAST_SIGNALS, повторяетпослевнешнейзагрузки. Самsignal/потокнеизменны.

Harnessрасширенactualscavengers+actualcomparator+actualreadenvelope, nolongerfakeisPowered. NativeLevel.signal/conductor/wire-read/notificationcallbacks по-прежнемумодельные! Guards проверяютсянаknownthird-hopwirefootprint, недоступнойIIreject-веткеприloadedлокальномreceiver, passiveI, loadedunpoweredIIcap2/loadedpoweredIIcap2, negativeXZ/углах/границах, delayedanalogpublication/retry/rising/falling. Естьточныйnegativeoriginal324comparatorсGit/hash/bytes, дополнительноизолированныйoldfilter+fixedpipe истарыеобаrouter. **393assertions**, **21/21assertionmutants**; compilefailuresнеkill. Redstonemirrorисточники: KernelDotDLL/mcp-1.21.4SignalGetter.java, RedStoneWireBlock.java, Level.java; sourceпроверка неавторитетногоdecompmirrorнеравнаnativeMCдоказательству илиподдержкепроизвольныхmoddedcallbacks. Новыйfullsuiteпослеactualredstoneправок86PASS/0SKIP/0FAIL (/tmp/gonzo325-redstone.log). Окончательныйповторпоследокументовниже.

Финальная доставка325: добавленповторныйloadedpower-envelopecheckнепосредственнопередIIdeletionиreject-insertion, чтобыснимокON/OFFнепереживалвыгрузкуокрестностиприпоиске; источник/endpoint/receiverприэтоммогутоставатьсяloaded. Actualproductionregression **399assertions/23of23assertionmutants**, включаяэтидвановыхnegativeсценария; exact324routers/isolatedoldfilter/oldcomparatorвсекомпилируютсяипадаютAssertionError. Полныйпоследнийsuite **86PASS/0SKIP/0FAIL** (/tmp/gonzo325-final.log), typecheck61real/162stubs/0errors+negativeimport1. Docs16previoussnapshots/Git/hash/bytes/29live/75immutable/4173sourceitems/69dispositions;1259links/0broken;validate3285JSON/608items/en=ru1281/0errors/0warnings;diff-checkPASS. Одиночныйsecond_passвызовбезPYTHONPATHполучилmissingPIL; повторполногоsuiteсPillowвPYTHONPATHпроходитбезSKIP, ошибкаокруженияневыдаётсязарегрессиюкода.5реализован, ждётигры;1непеределан/не закрыт;остальныеоткрытыепунктынеобъявленывыполненными. NativeMinecraft/полныйGradle/GameTests/TPSне запускались. Подготовлено кcommit/push вфиксированнуюветкупоразрешениюавтора.

## 0.3.326 — PERF-001/1 блокирующий doublechest;5принят

31.10.2026, база1370c30. Автор: после«фикса»двойнойсундукневидимкакsourceиreceiverпривсехподключениях; отдельно«Выгрузка чанков и стоп/возобновление передачи работает правильно. Это можно закрывать».5закрыт в326поавторскойприёмке325, не приписывать nativeпрогон всех7вариантовпрежнегочек-листа. Короткаязакрытаязаписьостаётсядо330пообычным4патчам, немедленноеудаление незапрошено.1активныйblockingfix, не optionalcosmetic. СтарыеCURRENT/CAPABILITIES/MACHINES1370сохраненыполностью/Git/hash/bytes; immutableпредыдущиеизданиянетронуты.

Установленactualsource/harnessблокер: freshCompoundContainer→sinkLive`==`→rejecttarget. Сравнениебыло идо325; этоне доказываеттемпоральнуюпричинностьпоследнегоизмененияиливсеsourceсимптомы автора. Предыдущийloadedtest моделировалchestкакстабильныйone-slotBox, не собиралfresh54wrapper;399PASSнеявлялисьchestproof. Новыйsuiteвключаетfreshvieweverylookupи27+27реальныхдляfixtureфизическихслотов, но MCworld/BE/combiner/components/flow/radiationboundariesпо-прежнемумодельные. Exact325ItemRouting+ItemFilterRoutingпобайтносохраненыиGit/hashverified; оба компилируются, затемпадаютdestinationAssertionError. Compilerfailureнеkill. MojmapCompoundContainer.contains(Container)сверенпоpinnedMCPmirror6e96771cc9652af23d86d558e30f9f39a7378225: обаchildпоreferenceidentity; это неавторитетныйmirror, неnativeбинарныйbuildproof.

Production326: sameContainerAtfreshlookup+ordinaryexactidentity/compoundbothcurrentBEinbothviews, loadedguardsпередstate/BEread. Нельзя принять replacementпооднимкоординатам/54size. Sourceпослеdiscoveryповторнопроверяется; sharedsameInventoryисключаетaliasвpipesиfilter; получательCompoundstampитcompanion, sourceповторнопроверяетsame-tickstampпередpush. Нетновогокэша/forcedloads/ordering/rebalance/NBT/radiationchanges.3/13/14непеределаны, acceptedTTL4/слоты2/replacement11/PlotnickBlock/прогрев/PNGunchanged.

Новыйdouble_chest_routing_test: **7498assertions**. 4горизонтальныхpairing/2TYPE/каждыйиз54слотов:ordinary→double/double→ordinary/double→double;63+2→64+1/fullbackpressureнаPULL/PUSH;64warmcacheticks/freshwrappers;currentnear/far/bothreplacementtargetиheldsource, split/re-pair, genuinecompoundunload/reloadвобоихнаправлениях, sameinventory2подключения/no-fictitious-flow,companionshield, AUTOsourcefacescapturedbeforeinsert,filteralias. **9/9assertionmutants:**wrapper==/coordinates-only/only-near/only-far/source-owner/selfroute/companionstamp/capturedsourcestamp/filterselfroute. Loadedtestrunnerрасширенoptionalextra/mainиCompound/BEboundaryAPI, его старые399assertions/23mutantsпродолжаютпроходить; новаяреальнаядляfixtureassemblyвключаетсяявно, не подменяет старыеуказанныеполитики.

Первыйaggregate86PASS/1FAIL: autominer_markersдержалсамдефект`containerAt(...)==sink.container`какобязательныйпин. Онзаменён точнымmethodbodyпиномsameContainerAt: sinkLiveвызов, ordinaryidentity, compoundtypes, currentBEreadsиmembershipобеихполовинвобоихviews. Охранаreplacementнеослаблена;9мутацийпроверяютэтоexecution. Повторaggregate **87PASS/0SKIP/0FAIL** (/tmp/gonzo326-first.log). WholeItemRouting+ItemFilterRoutingвtypecheck61real/163stubs/0errors+negativeimport1. FullGradle/Minecraft/GameTests/TPSне запускались. Прямообъявленаобязательнаяноваяигроваяприёмка1,5неоткрытзаново. Финальныеповторыниже.

Финальная проверка326: **87 PASS / 0 SKIP / 0 FAIL**, /tmp/gonzo326-final.log. Doublechest **7498 assertions / 9of9 assertion-killed**, exact325routerpairnegative; loaded **399 assertions / 23of23 assertion-killed**. Typecheck61real/163stubs/0errors+negativeimport1. Docs19previoussnapshotsсGit/hash/bytes,29live/75immutable/4173sourceitems/69dispositions;1272links/0broken;validate3285JSON/608items/en=ru1281/0errors/0warnings;diff-checkPASS. Промежуточныйdocs_structureFAIL был вызван отсутствием пробелов вформатныхполях«Закрыто в 0.3.326 / Удалить при 0.3.330»; исправлентекст, проверкаретенции не ослаблялась.5закрыт поавторскойприёмке325,1исправлениждётавторскойигры326. НативныеMinecraft/Gradle/GameTests/TPSне запускались. Подготовлено кcommit/pushвфиксированнуюветкупоразрешениюавтора.

## 0.3.327 — PERF-001/1: независимые входы и same-tick forward; cold-source диагноз открыт

31.10.2026, базаccdfa6e. Авторская игра326: ordinary→double теперь работает, cold double→ordinary отказывает, warm single→double продолжает, double→double непоследователен. Уточнено: cold отказ изолированно и при подаче, режимы направленные правильные, не AUTO. Автор выбрал allow_forward: несколько входов/транзит в том же тике, заменить blanket source freeze защитой истории обратных/циклических переносов.1 остаётся открытым;5 не переоткрывается (закрыт326/удалить330),2/4/7/8/11 уже приняты,3/6/9/10/12/13/14 не реализуются в этом шаге.

Production: ItemTransferGuard — чистый per-tick DAG owner keys/denial memo/repeated edge fast path; WeakHashMap поLevel, value безLevel/Container/ItemStack. Обычный block address/entity UUID bits, compound оба текущих физическихBE после независимой membership проверки. Overlap/reverse reachability запрещают self/cycle; независимые inputs/forward разрешены. Только successful insert/source debit записывает edge; следующий gameTime очищает историю. ItemRouting удаляет LAST_INSERTED и receiver mutex; ItemFilterRouting делит TransferAttempt/историю с pipes. Physical identity326/source revalidation/alias/loaded/path checks/TTL/BFS/limits/flow/sidecars сохранены. Нет radiation/balance/PlotnickBlock/PNG/NBT изменений. Оптимизации3/13/14 не присваиваются этому графу.

PipeRoutingDiagnostics: существующий opt-in defaultfalse pipeRoutingDiagnostics, item-сэмплирование раз в20тиков. Root/source state, реальные классы/оба владельца, cache age/version/budget/BFS defer/result, live targets, cycle denial, moved result. Off-path без дополнительных diagnostic world reads. Реальная utility typechecked; router execution tests используют diagnostic boundary stub, её logger нативно не запускался. Config зарегистрирован в GonzoTechMod без custom filename; каталог конкретного развёртывания не установлен, не выдумывается. Временно включить существующий флаг, перезапустить и собрать [GONZOTECH ITEM-DIAG] с failing coordinates, затем выключить (общая pipe диагностика высокообъёмная).

Нативный cold отказ не воспроизведён: cold/warm headless controls проходят и не доказывают устранение. Снятый source freeze объясняет starvation после входящего потока/receiver mutex, **не доказывает отдельную изолированную cold причину**. Ни native Minecraft/полного Gradle/GameTests/TPS, ни новой авторской приёмки327 нет.

Проверки: новый item_parallel_inputs_test4321assertions, три входа/6порядков/single-double/caps1-2/агрегат5/почти full/forward через другую половину/реальный reversed public router/filter shared history/world-tick isolation/3000 transitive-closure oracle trials. Exact326 router pair Git/hash/bytes pinned, успешно компилируется и assertion-fails тот же hub test.9of9 assertion-killed mutants; первоначальный no-cycle mutant выжил на API-only проверке, добавлен настоящий reverse route, теперь убит assertion. Doublechest7498assertions/7of7mutants/exact325negative: obsolete blanket-shield мутанты заменены, физические owner мутации отключают обе дублирующие membership границы; это не прежние9 мутаций326. Loaded399assertions/23of23mutants, exact previous negatives сохранены. Typecheck62real/163stubs/0errors+missing-import negative1. Первый aggregate86PASS/2FAIL был устаревшими static pins о freeze/однострочном guard/формулировке комментария; проекции обновлены к согласованному контракту, повтор88PASS/0SKIP/0FAIL.

CURRENT/CAPABILITIES/MACHINES/AUDIT/HISTORY синхронизированы; полные предыдущие CURRENT/CAPABILITIES/MACHINES ccdfa6e сохранены побайтно/Git/hash/bytes в [OUTDATED](archive/editions/0.3.326/README.md#before-transfer-dag). Старые311–326 snapshots не переписаны; archive README/manifest дополнены. DEFFERED/README не активируют чужие задачи. Архивные старый shield/«1ждёт игры326» читаются как прежний контракт, не действующая политика. Старые вопросы AUTOMINER512 и incompleteBFS3 остаются вне этого шага, решения не выдуманы.

**Финальная проверка327:** полныйsuite **88PASS/0SKIP/0FAIL**, /tmp/gonzo327-final.log. Повторены mutation suites: parallel4321/9of9, double7498/7of7, loaded399/23of23; все kills — assertion, exact предыдущие router fixtures компилируются и отбрасываются проверками. Typecheck62real/163stubs/0errors/negativeimport1. Docs22previoussnapshots поGit/hash/bytes,29live/75immutable/4173sourceitems/69dispositions;1283links/0broken. Validate3285JSON/608items/1281en=ru/0errors/0warnings; git diff --check PASS. Protected runtime/resources неизменны. В финальном doc review обновлены также нижние ссылки CURRENT с перепрогона326 на327; прежние байты уже сохранены в OUTDATED.1 открыт, cold-source не диагностирован,5 закрыт326/удалить330. Native Minecraft/полный Gradle/GameTests/TPS не запускались. Доставка в фиксированную ветку по разрешению автора.

## 0.3.328 — два узла не означают исчерпание бюджета

Новый `item_bfs_budget_test.py` исполняет wholeproduction ItemRouting/FilterRouting/Guard на observed MC boundaries: **340assertions**. Точно2узла/линия;2sources→1receiver, A→B→C и2раздельные осевые линии между одними doubleсундуками (не fork), caps1/2/оба порядка/cold/cache/edit/conservation; остаток2048→2046→2044. Limits0/1/2/3, complete2 против partial2сqueuedтретьим, запретpartialcache и бесплатныйcachehit. Exact327 frozen/Git/hash/bytes **компилируется и assertion-fails** ту же проверку.5of5assertion-mutants: sentinel2/unbounded/falsecompletion/nevercache/freecost.

Обновлён typed result в прежнем cacheharness:126assertions/5of5TTLmutants. Старые sourcepins autominer/node_perf теперь требуют bounded-loop/complete-cache вместо ошибочного sentinel, не подавлены. Заново: loaded399/23of23, parallel4321/9of9, double7498/7of7, exactold negatives. Полный финальныйsuite: **89PASS/0SKIP/0FAIL**, включаяECJtypecheck. Docs:25snapshot hashes/bytes/Git,75legacy originals,1297links/0broken; diffcheck чист. [Предыдущие редакции327](archive/editions/0.3.327/README.md) побайтные.

Author327native отрицательный; ITEM-DIAG показывает бюджетное голодание готовогоsource после полного2-node поиска. Headless не означает native MC/Gradle/GameTests/TPS или игровую приёмку328;1 открыт,3 count/completion исправлен частично, frontier/resumable/fairness остаются. Инвентарные фазы/перенос не переписаны. [Полная хроника](HISTORY.md#perf-001-two-node-bfs).

Команды328 (JAVA_HOME=локальнаяJava21, ECJ_JAR=ecj3.46.100, PYTHONPATH=toolchain Pillow):
```sh
python3 audit/item_bfs_budget_test.py --mutation-check
python3 audit/routing_cache_test.py --mutation-check
python3 audit/item_loaded_chunks_test.py --mutation-check
python3 audit/item_parallel_inputs_test.py --mutation-check
python3 audit/double_chest_routing_test.py --mutation-check
python3 audit/run_all.py
python3 audit/docs_structure_test.py
python3 audit/doc_links.py
git diff --check
```

### Документальный шаг328 — приёмка1 и переносостатка3

Автор подтвердил штатную работу328 и явно разрешил закрытие1; это игровая приёмка автора, не новыйnativeпрогон агента. Остаток3перенесён вD-PIPE2на позже,13/14покаактивны. Следующий10a только предложен/обследованread-only, код не менялся. Прежний89PASS остаётся последнимполнымcodeпрогоном, заново не выполнялся радиdocs-only. Проверкиэтогошага: docs_structure_test (30snapshot Git/hash/bytes,75legacy), doc_links (0broken), gitdiffcheck. Полная хроника/решения — [HISTORY](HISTORY.md#perf-001-item-accepted).

## 0.3.329 — первый ограниченный патч6/10

`plotnick_work_test.py`:388assertions,12assertionmutants; selectedproductionBE methods (admission/dispatch/cancel/surface/row/3queues/NBTpositionhelpers), wholePlotnickTaskGate/WorkRevision. MC/Forge/worldlookup/inventory/protection/effects/старыеoperationcallbacks—границы; не fullBE/nativeintegration.1000дубликатовдоBEtick→0вызововнаpacketпути→1расчёт, cooldown200/exactboundary/failure/persistence/cancel, FIFO1/4/32/256/retryheadtail/worldfail/reservereturn/NBT, row26→1blockreadsнастабильныйпустойслой, chunkboundary/worldedit/full/protection/tags/newY, worldisolation/lifecycle/interesteviction. Это счётчтений, **не MSPT/TPS**.

`radiation_fence_test.py`:73assertions/7mutants; actualhandler+wholeunchangedcreativebridge+actualcore, menu/player/codec/copyinjectionдубли. Нетповторногоsnapshotдля1/2/100/1000beginдоACK,stalebegin/end,close/replacement(noninventorytoo),ACK,server-knownprovenance/count,2players. Тристарыхконтроля328(handleButton/collectOreRow/Fencehandler) Git/hash/bytes; компиляцияуспешна, assertionfailureобязателен. Compilerfailureне считаетсяkill. Новыеfixturesowncode6ddd502, прежниезамороженныеfixturesнеправились. AutominerstaticпиныadaptedкDeque/pending-safechecks, не отключены.

Полныйsuite91PASS/0SKIP/0FAIL включаяtypecheck; новыеизменённыеметодыBE иFenceисполняютсявextractionharness, анеполнойnativeсборке. НовыеGate/Revisionиexistingcoreкомпилируютсяцеликомвharness.6ещёбезsliceworkbudget/общегоpacketcap,10ждётигры; нехваткареальногобюджетаоткрыта,не скрытаподadmission. БезnativeGradle/GameTests/клиентскогопрогона/TPSизмерений. Документацияпроверяетсяdocs_structure/doc_links/diffcheckотдельно.

```sh
python3 audit/plotnick_work_test.py --mutation-check
python3 audit/radiation_fence_test.py --mutation-check
python3 audit/run_all.py
python3 audit/docs_structure_test.py
python3 audit/doc_links.py
git diff --check
```


<a id="perf-budget330"></a>
## PERF-001/6 — цельный бюджет и ingress330, 01.11.2026

`plotnick_budget_test.py`: **2107 assertions / 9 assertion-mutants**, whole actual PlotnickServerBudget/PlotnickFairQueue + selected BE admission/dispatch/lifecycle methods. Проверены2startsнаMinecraftServerтик через2мира,2048ожидающихBE→1024тикапоследовательногообслуживания,64invalidpreflights/тик, reentryeventтого жетика,identityFIFO/firstactor,preflight/Stop/packUp (включаяотменуticketприактивномpackCD),livecardновыйmodeCD,disconnect/worldchange/removedidentity,GUIbudget,exceptionCD,levelunloadдругоймир/stopновыйserver. MC/logger/eventcallbacks/операция-эффект —дубли; setRemoved/onChunkUnloadedwiringпин, не native unload.

`payload_ingress_test.py`: **4416 assertions / 7 assertion-mutants**, whole production PayloadFloodWindow/Guard/Config/Plotnickpayload, actualFence registration; whole unchanged pinnedNeoForgePayloadRegistrar/HandlerThread/MainThreadPayloadHandler иFMLModConfigEvent. Проверены128default/диапазон1–4096/exactboundary/trueslidingwindow/outstandingпосле10secidle/concurrent16producers,100000uniqueinvalidrequestsпослеdisconnectбезenqueue/киклавины,shared2channels/perconnectionisolation,нетmenu/playerчтенийNetty,принятыйbegin→модельнаяvanillamutation→endFIFO,configloading/reloading/unloadingvolatilepublication/unrelatedspec,executor/handlerfailurecreditrelease,logouttombstone/stop/newconnection. Connection/executor/menu/codecs/events/NetworkRegistry—дубли, не реальныйNettyилиvanillaпакетныйbootstrap. Fencecore73assertionsпроверяетсяотдельно, не выдаётсязасовместныйнативныйтест.

Exact329negativecontrolsиз9c2d9b3: небюджетированныйBEprocessCalculation, весьстарыйPlotnickpayload, oldFence register, oldMAINPlotnickregister. Git/hash/bytes проверены, каждый компилируется и обязан assertion-fail, compilerfailureнеkill. UpstreamfixturesAPIs/source/лицензия — [payload_ingress](../audit/fixtures/payload_ingress/README.md), собственныестарыефайлы —[work_329](../audit/fixtures/work_329/README.md). Остальныеupstreamфайлывmanifest —sourceAPIпины, не исполняемыйnativeAPIproof; branchcommits не объявленыexact21.4.157jar.

Воспроизведение (JDK21 + ECJ; Pillow для полного набора):
```bash
python3 audit/plotnick_budget_test.py --mutation-check
python3 audit/payload_ingress_test.py --mutation-check
python3 audit/plotnick_work_test.py --mutation-check
python3 audit/radiation_fence_test.py --mutation-check
python3 audit/run_all.py
python3 audit/docs_structure_test.py
python3 audit/doc_links.py
git diff --check
```

Первыйfull330:92PASS/1FAIL — старый GUIsourcepin ожидал прямойBEtickrefresh; заменён на event/viewer/dirty **иbudget.start** вactualscheduledcallback +BEregistrationpin, не ослаблен. НовыеexecutableGUIbudgetпробы подтверждаютограничение. Следующийfull:93PASS/0SKIP/0FAIL; послефинальногопроходаповтор. СохраненыстарыеPlotnick388/12 иFence73/7mutants/exact328. NativeGradle/NeoForge/реальныйNetty/MixinGameTests/измеренныйMSPT/TPSнепроводились; авторская«Всёштатно»относитсяк329 и не закрывает6/10. Budget2wholejobs—толькокнопки/GUI, неавтоматическийциклбуров и не hard-msгарантия. Сеть—толькодваC2S, неуниверсальныйDDoS/vanilla/othermodsщит. [Решения/хроника](HISTORY.md#perf-001-budget330).

Финальный330повторпослекода/документации: **93PASS/0SKIP/0FAIL**. Docs:41previouseditions/29live/75immutable/4173sourceitems/69dispositions,1356links/0broken;11историческихтекстовыхцитатсявнымархивныммаршрутом. Scopedfixture.gitattributesсохраняетточныеupstreamбайты/пробелы, не ослабляетproduction/test/docswhitespacecheck.


## PERF-001/6/10 — приёмка и tooltip-localization331

Автор подтвердил: «Окей да всё работает Я потестил», разрешил закрыть6/10. Это игровая приёмка механики330, без перечня отдельных нагрузочных/перезапускных сценариев. Java/протокол/квоты/цикл буров не меняются. В331 только RU/EN `floodRequestThreshold.tooltip`; причина проверена по NeoForge ConfigurationScreen на commitf4b4a9655362b103b95769258ed6586597d8b7f4: getTranslationKey(key)+".tooltip", иначе commentfallback. Новый `config_tooltips_test.py` проверяет все явные translationключи server/client: label+tooltip RU/EN и кириллицу RU, два missingtooltipmutants и два exact330negative ресурса. Это resource regression, не открытый GUI.

Команды: `python3 audit/config_tooltips_test.py`, `python3 audit/run_all.py`, `python3 audit/docs_structure_test.py`, `python3 audit/doc_links.py`, `git diff --check`. Полный331прогон: **94 PASS / 0 SKIP / 0 FAIL**. Новая проверка:7явныхconfigключей ×RU/EN label+tooltip,2missingkeymutants и2exact330negative. Docs:48previouseditions/29live/75immutable/4173sourceitems/69dispositions;1380links/0broken. [Приёмка/история](HISTORY.md#perf-001-accepted331).

<a id="perf-001-wg332"></a>
## PERF-001/9 — production optional bridge332

`python3 audit/worldguard_bridge_test.py`:1326assertions/9assertionmutants/exact331compilednegative;100000вызовов безBukkitAPI,0block/chunkreads. Actual adapter/policy/session + неизменённые extractedBE mayTouchPlace/Break/touchCached/digStep/строительство/oreRow/dismantle/TNT;13exact WG7.0.13 classes (FlagValueCalculator/RegionResultSet/NormativeOrders/Flag/StateFlag/BuildFlag/association/groups/interfaces) исполняются из plugin-only classloader. MC/Bukkit/bootstrap/spatial-region lookup/Guava/EnumFlag parse — doubles. Не wholeBE/MC/Gradle/GameTests/actualhybrid/pluginjar acceptance/TPS. Старый306presence-pin invented aliases/getFlagState/permanentfailopen заменён production wiring assertions + поведенческой регрессией, не просто удалён. Exact331source сверяется с Git/hash/bytes и компилируется до assertion failure.

Матрица81×2gate; build veto/both permissions/unset fallback/explicit piston; nativepriority/ties/parent/group; globalauthoroverride и72ordinary-region nativeoracle cases; installedbroken classloader/disabledWG/WE/missingmappedworld/virtualregiondata с bounded diagnostics и recovery; regionmanagerreplace/same-tickflags/unload/start/stop; отсутствиеWG сохраняет eventcache/другиеNeoForgeотказы. Все6mutationpaths реально исполняются с WGdeny, no mutation/debit/award/queue loss и со штатным повтором после allow (build retry harness явно будит прежнюю stalled queue, не меняет runtime wake-up).

Исходники/APIпины: [manifest](../audit/fixtures/worldguard_7/manifest.json), [границы](../audit/fixtures/worldguard_7/README.md). WG7.0.13 82fdc65d0eec1a55b3346824e4e586983e85d62c; WE7.4.2 ff8ccac9d4934b036a18640f54388ef8b543a075; Paper1.21.4 73116ac9dd1d55c59db411a55de7e91e025a0c80. ИсполняемыеWGфайлы сохранены побайтно; неисполняемыеWGmanager/flags/container, WEadapter иCraftWorld — только source pins, не бинарная проверка релизныхjar. Source license/header сохранены, локальныйgitattributes ограничен frozen.txt.

Автор выбрал9 и уточнил target-only/все правки включая ore suction/оба разрешения/buildfallback/explicitpistons; отдельно выбрал globalbuildALLOWoverride после сообщения о nativeWGlegacyисключении. Реального hybridhost пока нет;9 остаётся **открытым для native-приёмки**,12/13/14 не изменялись. Новые признаки прохождения nativeигры не сочиняются. Полные7предыдущихliveредакций exact13be401 в [архиве331](archive/editions/0.3.331/README.md); принятый1 удалён по сроку332,6/10 удерживаютсядо335.

Полный332прогон: **95 PASS / 0 SKIP / 0 FAIL** (`JAVA_HOME` JDK21, ECJ, Pillow; `python3 audit/run_all.py`). Документы:55exactpreviouseditions/29live/75immutable/4173sourceitems/69dispositions;1402ссылки/0broken,11историческихцитатсархивныммаршрутом. `docs_structure_test.py`, `doc_links.py` и `git diff --check` — отдельные проверки; native/Gradle не запускались.

<a id="status-reset332"></a>
## Повторный аудит332: внешние свидетельства и новая регистрация CRIT

**Это сведения переданного пользователем отчёта, не результаты запуска в этой среде.** Проверенная в отчёте базаbc1da5bc / Minecraft1.21.4 / NeoForge21.4.157 / Java21.

| Уровень | Что сообщено | Что это не доказывает |
|---|---|---|
| JAR/штатный GameTest | Сборка и25штатных тестов прошли | Не исправление A1/A2 и не ручная игра |
| Изолированные дополнительные пробы | 25+6=31/31; A1/A2/A3 observation-tests зелёные при дефекте | Не инвариантные регрессии исправленного поведения |
| Python audit | 95/95 после Windows/JDK-адаптации запуска без смены проверяемого runtime/assertions | Не portable-запуск исходных скриптов без адаптации |
| Общая Gradle-команда | build runRadiationTest selfTest завершилась ошибкой:3selfTest failures | Нельзя объявить весь прогон успешным |
| Рецепт | Minecraft отвергает third_grinder при валидномJSON | JSON-синтаксис не доказывает загрузку рецепта |
| WG/нагрузка | Hybrid WG, heap-profile и полный TPS-benchmark не проведены | Закрытие№9 решением автора не является native-свидетельством |

Артефакты указаны на внешней Windows-машине: `C:\Users\User\Documents\Codex\2026-10-20\new-chat\work\audit-332` (`probes-reactor.log`, `build-tests.log`, `results.json`, `retry-results.json`, `portable_run.py`, `probe-project`). Здесь не предоставлены и не воспроизведены; не зависимости сборки. Карта содержит14исходных вопросов/6пакетов, а не14новых активных задач. Подробности A3–A9 не представлены, они не активированы.

Текущий шаг: пользователь подтвердил CRIT-1/CRIT-2 **только сверка/план**, №9 закрыть без native-claim,12 отложить отдельно,13/14 вD-PIPE2. Source-сверка обнаружила захваченный final sheath-list и formed/count-only guards ReactorFuelInventory/ReactorMenu (fresh cache validation в ReactorFuelStorage не защищает уже захваченный GUI-list), отдельный SidedInvWrapper.insertItem и отсутствие radiation sidecar-hook в его SlotCapacity-mixin. Это не новый native-test и не исправление. Полный сценарий/приёмка — CURRENT; нужны отрицательные инвариантные регрессии и отдельная будущая игровая приёмка. Радиационные единицы — mZt/s, не /t; count-dupe/новый краш не установлены.

Старые95PASS/1326WGchecks и исторические результаты выше не перезаписаны новыми значениями. Runtime остаётся0.3.332; новые GameTest/Gradle/полный Python-suite в этом документальном шаге не запускались. Предыдущие11liveредакций exactbc1da5bc сохранены полностью; этот fetch не менял local HEAD/index/чужой WIP. [Архив](archive/editions/0.3.332/README.md), [решения](HISTORY.md#status-reset332).

Проверки документального шага: `python3 audit/docs_structure_test.py` — PASS (66previouseditions с hash/bytes/Git,29live/75immutable/4173sourceitems/69dispositions); `python3 audit/doc_links.py` —1454links/0broken,11историческихцитат с явным архивным маршрутом. Проверка whitespace выполнена через `git diff --no-index --check` по14реально изменённым файлам относительно exactbc1da5bc (часть docs локально Git-untracked, обычный diff их не покрывает); отрицательный контроль с trailing space обнаружен. Пять исходников CRIT (ReactorFuelInventory/ReactorMenu/ReactorFuelStorage/InvWrapperRadiationMixin/SidedInvWrapperSlotCapacityMixin) побайтно совпали с базойbc1da5bc. Hash-сверка со снимком начала шага подтверждает отсутствие изменений Java/resources/.gitignore/README/постороннего WIP и отсутствие удалений. Полный95suite/Gradle/GameTests/selfTest не перезапускались; runtime0.3.332. Коммит/пуш этого документального шага не выполнялись: локальная ветка наbf5e72e, remote наbc1da5bc, рабочее дерево содержит ранее существовавший большой дифф. Историю/индекс не перестраивали и чужие изменения не коммитили.


> Историческая запись авторской упаковки до переноса в audit/author test. Приведённые в ней успешные link-check относятся к прежнему расположению, не к push6ea3f43; новые результаты и решения ниже имеют приоритет. Полный оригинал 6ea3f43 сохранён в OUTDATED_AUTHOR_PUSH332.


<a id="audit-packages332"></a>
## 0.3.332 — упаковка задач повторного аудита

01.11.2026: по запросу автора создана [карта шести пакетов](archive/editions/0.3.332/OUTDATED_AUTHOR332_00.md) в info. Это docs-only: код и ресурсы не менялись, runtime-тесты на этом шаге не перезапускаются. Результаты предыдущего аудита: build JAR PASS; штатные GameTest25/25; изолированные 25+6=31/31 (часть доказывает дефекты); Python95/95 с адаптацией Windows/JDK; selfTest3 FAIL; реальный загрузчик отвергает рецепт third_grinder. Эти границы сохранены в пакетах. Текущие проверки упаковки и результаты добавляются после их выполнения.

Результат проверки упаковки: docs_structure_test PASS (29 live, 75 immutable originals, 55 previous editions); doc_links PASS (1416 ссылок, 0 битых); дополнительная проверка всех ссылок новых пакетов и SHA-256 доставки 7 файлов PASS; прежние байты трёх дополненных документов сохранены; git diff --check PASS. Первый docs_structure прогон выявил недостающий маркер статуса новой записи CURRENT, он исправлен, повторный прогон PASS. Runtime-проверки повторно не запускались.

<a id="author-sync332"></a>
## Авторский push6ea3f43: проверка доставки и единый срез

**Доставка.** Remote ветки `arena/48845eec-gonzotech` подтвердил commit `6ea3f4330136353ca845c0cbc5cb3e7b142895c3` (`test`), parent `bc1da5bc`. Семь новых Markdown-пакетов и три дополненных документа, ноль runtime/build/version-изменений. Это задания/сводки, не исполняемые тесты и не логи. GitHub check-runs:0; новый CI/native-прогон не подтверждён. Проверка 720 ссылок по 10 изменённым документам pushed tree выявила 18 неверных путей: ../docs и ../src из audit/author test разрешались внутри audit, а docs ссылались на отсутствующую info. Push успешен; документальная навигация была сломана.

**Безопасная Git-база.** Старый HEADbf5e72e — предок remote; весь runtime уже совпадал. Различались 14 локальных документальных правок, а 7 пакетов отсутствовали. С разрешения автора при пустом индексе выполнен mixed fast-forward HEAD/index на 6ea3f43, без перезаписи всех 5637 существовавших рабочих файлов (побайтно проверено). Пакеты прочитаны из Git. Предыдущая работа сохранена checkpoint-коммитом a6be9ac; три remote-редакции и 11 снимков status-reset уже в архиве. Дополнительно сохранены 16 следующих профилей и все 7 исходных пакетов. Старые авторские записи AUDIT/HISTORY объединены; их info-link направлен на архив, полный original6ea3f43 сохранён. Hard reset/force-push/другая ветка не использовались.

**Действующая очередь.** CURRENT — пакет 02/CRIT-1/CRIT-2, только сверка и план. DEFFERED — D-PIPE2(01,A3/A5/13/14/остаток 3), D-SEC1(03,A6/A7), D-PERF12(04,12), D-CONTENT1(05,A4), D-QA1(06,A8/A9). SEC-3 не открыт: автор повторно оставил№9 закрытым без native-claim. Все 88 старых некатегоризированных task bodies/ID сохранены дословно вне пакетов. D-ENG1 лишь перемещён из позиции после «Не являются открытыми задачами» к открытым uncategorized; D-PLOT1 остаётся ближайшим deferred. Существующие рецептурные/JEI/прочие задачи к пакетам не присоединены.

**Source-сверка и границы.** Подтверждены per-face perItemMap в pushItems, поиск sinks фильтра до no-work return, unusedG в third_grinder и crisis_click→enqueueWork→onItemUsed. Эти вопросы не исправлялись. Пакеты — задания/сообщённые результаты, не logs/probes; Windows-артефакты и 6 дополнительных test bodies не загружены. JAR/GameTest/selfTest/полный Python runtime-набор здесь не перезапускались. Source-count:23 в RadiationGameTests +2 в PipeInteractionGameTests =25 всего, не 25 в одном классе и не новый запуск; само старое 23 класса корректно. AUTOMINER описывает существующие 216 мест/54 группы по 4 стопки/MAX_STACK64 с обычными лимитами типа; прежние 54/512 в архиве. Новый баланс/миграция не выбирались, QA/DOC-пакет не закрыт.

**Архивный контроль.** docs_snapshots расширен только на непосредственные Markdown-источники audit/author test, не произвольный audit. Hash/size/exact-Git/проверка незарегистрированных OUTDATED сохранены. Новый docs_snapshots_test проверяет разрешённые docs/author sources и отклонение чужого audit, вложенных путей, абсолютных путей, traversal, symlink-выходов, повреждений размера/hash, дубликатов, отсутствующих/незарегистрированных снимков, чужой папки manifest и несовпадения с Git. Ранний doc_links выявил два ложных textual path в отрицательных test fixtures; несуществующие образцы теперь собраны из частей, правила checker не ослаблялись. Автоматическая расстановка пробелов затронула перемещённый D-ENG1: guard поймал отличие, исходный body восстановлен; все 88 проверены повторно. Это документальные корректировки, не runtime-дефекты.

Runtime0.3.332. [Исходники и редакции](archive/editions/0.3.332/README.md#author-sync332), [текущая работа](CURRENT-STATE.md), [отложенная очередь](DEFFERED.md). Итоговые исполненные проверки — ниже.



**Исполненные проверки синхронизации:**
- `python3 audit/docs_snapshots_test.py` — PASS,13 тестов с положительными и отрицательными случаями; проверяются также exact-Git и запрет незарегистрированных снимков.
- `python3 audit/docs_structure_test.py` — PASS:92previous editions с hash/bytes/Git,29live docs,75immutable originals,4173source items,69historical roadmap dispositions; lifecycle/ownership/code projections сохранены.
- `python3 audit/doc_links.py` —1559 проверенных ссылок,0 битых;11 исторических цитат имеют явный архивный маршрут. Независимый расширенный разбор Markdown, включая `<пути с пробелами>`, проверил1556 навигационных ссылок без ошибок; frozen исключены только по регистрации.
- Семь исходников автора совпали побайтно с6ea3f43; прежние архивные payloads неизменны. Все88 старых uncategorized task bodies/ID/membership сохранены дословно; первая секция DEFFERED содержит ровно пять пакетов, CURRENT — CRIT-1/CRIT-2 без runtime-разрешения.
- Все5428 файлов pushed tree вне документального контура/его validator совпали с6ea3f43; pre-existing non-doc work сохранён.23+2GameTest definitions и константы216/54/64 сверены по исходникам, не исполнением игры. `git diff --check` — PASS.

Доставка выполняется обычными commit/push в `arena/48845eec-gonzotech`, без force и без смены ветки; итоговый SHA сверяется с remote и сообщается автору. Runtime0.3.332; full runtime-suite/Gradle/GameTest/selfTest/native WG/heap/TPS в этом документальном проходе не запускались.

<a id="crit333"></a>
## 0.3.333 — CRIT-1/CRIT-2: root fixes и отрицательные регрессии

Автор разрешил перейти от планирования к двум фиксам и подтвердил закрытие старого GUI при внешнем расформировании/изменении реактора. Version333; оба пункта не закрываются без native/авторской приёмки. Полные 10 предыдущих редакций 332 сохранены с exact462183e/hash/bytes/Git в архиве; предыдущие immutable тексты не менялись.

CRIT-1: runtime-only fuelInventoryRevision на configure/clear/load/remove; immutable captured owners, panel/sheath physical identity, level/loaded/bounds/count checks. getItem проверяет конкретного владельца, не сканирует весь объём на слот. clicked и прямой quickMoveStack проверяют актуальность до vanilla-debit; closeContainer только для своего текущего GUI. Cursor возвращается стандартно, включая drop при заполненном инвентаре. Устаревший вызов не закрывает другое меню. Реакторный storage/redistribution/термодинамика не переписывались.

CRIT-2: SidedInvWrapperRadiationMixin зарегистрирован отдельно, require=2 для full/partial commit grow. До grow accepted-copy объединяется со старым слотом через текущий ExternalRadiation.merge; обе дозы взвешены по фактическим count. simulate/reject/остаток/source/SlotCapacity/обычный InvWrapper не менялись. Внешняя MenuDoseTransaction проверена без двойного merge.

`audit/critical_state_test.py --mutation-check` компилирует целые production ReactorFuelInventory/ReactorMenu/BaseMachineMenu и ExternalRadiation/DoseMath/MenuDoseTransaction, извлекает configure/clear panel bodies, использует hash-pinned NeoForge wrappers с дословными production hook bodies.1692 reactor +2566 radiation assertions PASS. Оба exact462183e baseline assertion-killed;7/7 target mutants assertion-killed, compile failure не считается kill. Первоначальный shift-mutant выжил: тест вызывал shift только после закрытия; добавлены независимые entry-path проверки direct shift/click, повторный прогон ловит оба. Проверены owner replacement даже без removed flag, reconfigure при том же count, foreign level/bounds, unloaded panel/sheath/bounds, два viewers, explicit reopen, direct stale extraction/clear, другой активный GUI, distance, weighted merge в обе стороны, empty/partial/full/face remap/reject, simulate, original offer, incompatible type и outer transaction.

**Граница:** world/slot/click/close/storage/copy hooks и ручная вставка hook bodies — doubles, не настоящий Mixin application/MC/Mojmap/codec/save-load. Panel load/remove increment проверен source-wiring, не runtime NBT. Добавлены 4CriticalStateGameTests с настоящими menu.clicked/SidedInvWrapper/ExternalRadiation/MenuDoseTransaction: replacement-before-debit/GUI-close, clear+reconfigure, insert matrix, outer transaction. Reactor fixture связывает реальные BE напрямую, не доказывает полноценную shell validation/thermal physics. В 333 теперь 29 штатных определений (23+2+4); прежние внешние 25/31 остаются результатами базы 332, не этими новыми тестами. Native GameTest/Gradle/client/save-load здесь не выполнены; это не 29PASS.

Инструменты: Java21.0.8 runtime из jdk4py21.0.8.2 (PyPI) и ECJ3.39.0 с -21, не полный JDK/javac. ECJ взят из GitHub Maven-cache blob0cfc706f6795974c0c9756f600233d567f8fee1a, checksum проверен; SHA-25601f5a92ac19bb2b3bf85e295a68f2c73c264369109158b566ce9b490af982948. Бинарники/Pillow13 и отчёты только в ignored.cache. Прямая загрузка Temurin JDK остановилась на недоступном release-assets host; Gradle distribution/Minecraft/Maven dependencies и полноценного JDK здесь нет. Не выдавать ECJ с MC doubles за сборку мода. Полный runtime/resource/source Python-набор и docs-проверки фиксируются ниже по результатам.

Для native-проверки автора: `./gradlew build runRadiationTest --no-configuration-cache` с JDK21 и зависимостями. Известные selfTest3FAIL/third_grinder unusedG остаются D-QA1/D-CONTENT1 и не лечатся этим патчем; selfTest не добавляется в эту команду ради обхода известного результата, а сохраняется отдельным незелёным долгом. Ни WG9, ни deferred, ни баланс/legacy/шалкеры/PlotnickBlock.java не активированы. [CURRENT](CURRENT-STATE.md), [история/решение](HISTORY.md#crit333), [точные предыдущие редакции](archive/editions/0.3.332/README.md#crit333).

Предыдущая редакция: [333 перед исправлением сборки](archive/editions/0.3.333/OUTDATED_BEFORE_API334_AUDIT.md); [разбор334](HISTORY.md#crit334).


**Итоговые исполненные проверки333:**
- Полный набор97Python test-скриптов —97/97PASS:95runtime/resource/source-скриптов (включая новый critical_state_test) и2 документальных. Во внутренних логах нет SKIP; документы/ссылки проверены повторно после синхронизации.
- CRIT-regression:1692reactor +2566radiation assertions PASS; exact462183e baseline2/2 и7/7target mutants assertion-killed. Compile failure не считается kill.
- Соседние усиленные прогоны: slot_capacity_test --mutation-check —354assertions,10/10mutants; radiation_engine_test --mutation-check —450609assertions/11groups,12/12mutants. Это production-core/extracted-flow с указанными doubles, не native Minecraft.
- Targeted typecheck:62 реальных исходника +163stubs,0 ошибок; missing-ModMachines-import negative1/1. Это не полный Mojmap classpath. Native CriticalStateGameTests не объявляются собранными/выполненными: четыре новых определения используют настоящие menu/wrapper API; радиационные величины native fixture масштабированы через RadUnits.MILLI.
- docs_snapshots_test:13 тестов PASS; docs_structure_test:102 предыдущие редакции exact hash/bytes/Git,29live,75immutable originals,4173source items,69roadmap dispositions PASS. doc_links:1587 проверенных ссылок,0 битых,11 исторических цитат имеют явный архивный маршрут.
- Scope guard: ровно32 целевых пути,5645 прежних файлов вне них побайтно неизменны. Все88uncategorized task bodies/ID/membership сохранены, пять deferred-пакетов не активированы; HISTORY сохранила полный прежний prefix, старые архивные payloads не менялись. PlotnickBlock.java/PlotnickBlockEntity, рецепты/текстуры/закон радиации/README/.gitignore не менялись. Version333 и min333 regression pin согласованы;29GameTest source definitions — не29PASS. git diff --check PASS; после selective staging проверяется также cached diff.

Оба CRIT остаются **реализованы, не закрыты; ждут native-прогона и игровой приёмки автора**. Сборка Gradle/Minecraft/native Mixins/client/save-load/selfTest здесь не заявлена. Известные3FAIL selfTest и third_grinder остаются в своих deferred. Доставка — обычный commit/push в фиксированную arena/48845eec-gonzotech без force; итоговый SHA сверяется с remote в конце шага.


<a id="crit334"></a>
## 0.3.334 — исправление native GameTest caller после compileJava FAILED у автора

Автор передал настоящий лог сборки333 на Windows: compileJava FAILED, одна ошибка и два предупреждения, BUILD FAILED за55s. Ошибка в CriticalStateGameTests.sidedInsertInsideMenuTransaction: `ChestMenu.oneRow(40,player.getInventory(),box)` не существует; доступна фабрика только `(int,Inventory)`. Предупреждения `[removal] makeMockServerPlayerInLevel` не являются причиной этой остановки. JAR/native GameTest/игровая проверка этим запуском не подтверждены. Прежние97PASS относились к Python/harness, не к компиляции этого native caller — это оказался реальный пробел покрытия агента.

Исправление334: публичный пятиаргументный конструктор `new ChestMenu(MenuType.GENERIC_9x1,40,player.getInventory(),box,1)`. Это привязывает реальный девятислотовый box к меню/внешней MenuDoseTransaction. Добавлены assert identity menu.getContainer()==box и row count1: пустая фабричная копия больше не может незаметно подменить тестируемого владельца. Две deprecated server-player фабрики оставлены: тестам нужен настоящий серверный closeContainer; ни замены на Player-заглушку, ни SuppressWarnings ради зелёного вывода нет. Production runtime CRIT-1/CRIT-2 из333, радиационный закон/баланс/слоты и deferred не менялись; поднята версия334 и min334 pin.

API сверено с MCP1.21.4 mirror `KernelDotDLL/mcp-1.21.4`, commit6e96771cc9652af23d86d558e30f9f39a7378225, ChestMenu.java; сохранены лишь две публичные декларации в audit/fixtures/chest_menu_api с source path/commit/full-source hash/excerpt hash. Это API-signature fixture, не реализация Minecraft и не полный NeoForge/Mojmap classpath. Авторский compiler diagnostic независимо подтверждает двухаргументную фабрику.

Расширен существующий critical_state_test: теперь дословно извлекается и компилируется именно production native-метод sidedInsertInsideMenuTransaction, затем исполняется с API/MC doubles и настоящим radiation core/transaction/wrapper hook bodies. Положительный проход —10assertions (identity/layout и оба направления merge/outer reconciliation). Точный старый caller333 из31fc7ed компилируется отдельно и обязан получить ошибку oneRow arguments (1/1). Это специально ожидаемый **compile-negative**, не behavioral mutant kill; в прежних2baseline/7behavioral mutants compiler failure по-прежнему не засчитывается. Повторный behavioral прогон:1692reactor +2566radiation PASS, baseline2/2 иmutants7/7 assertion-killed. Первый запуск нового шаблона выявил пересечение placeholder CTOR/FACTORY; исправлен порядок подстановок, положительный compiler pass и отрицательный caller перепроверены.

Полная native сборка334/реальное применение Mixins/GameTest/клиент всё ещё требуют повторного запуска автора с JDK21. Локальная проверка использует Java21 runtime+ECJ и явные doubles, не выдаётся за Minecraft. Все4GameTest сохранены (29source-определений всего), утверждения не удалялись ради сборки. Два полных документа333 до смены статуса сохранены exact31fc7ed в архиве с manifest/Git/hash/bytes; HISTORY остаётся append-only. CRIT-1/CRIT-2 остаются реализованными и не закрытыми, теперь ожидают успешного build/native334 и авторской приёмки. [CURRENT](CURRENT-STATE.md), [предыдущий статус](archive/editions/0.3.333/README.md).


Проверки334 выполнены: native-caller API fixture —10assertions PASS; точный старый333 caller получил ожидаемую ошибку компиляции oneRow (1/1 compile-negative). CRIT behavioral1692+2566assertions PASS, baseline2/2 и7/7mutants assertion-killed. Полный набор97Python test-скриптов —97/97PASS (95runtime/resource/source +2docs), внутренних SKIP нет. docs_snapshots_test13PASS; docs_structure104exact snapshots/29live/75immutable/4173items/69dispositions PASS; doc_links1598/0broken,11исторических цитат с явным архивным маршрутом. Whitespace и selective scope проверяются перед commit. Native Gradle/JAR/GameTest334 здесь не выполнялись, авторская приёмка не заявлена.


<a id="reactor-review334"></a>
## Приёмка334 и новые HUD/реакторные задачи — документальный шаг

**Источник:** сообщение автора «Оба теста прошли штатно, фиксы применены, уносим в закрытое» и три новых наблюдения; уточнение через вопрос: «Любая сшитая группа». Этого достаточно для закрытия CRIT-1/CRIT-2 по его решению. Новых логов/счёта всего native suite нет: не заявлять29/29, полный save/load прогон или новый агентский native run. Исторический333 compileJava FAILED не скрыт; исправленный caller334 остаётся регрессионно защищённым.

Новые задачи не исправлялись: HUD-NODE1 — мигает строка группы; REACT-VAL1 — смена режима встроенного узла даёт неформируемое состояние; REACT-VAL2 — после возврата обшивки поршнем formed-текстура расходится с GUI/валидностью. Автор сообщает рабочий поршневой контроль на парогене/турбине; агент его не запускал. Source-сверка: WrenchHud REQUEST_INTERVAL5/FLOW_STALE_TICKS15 и shared FlowEntry.clumpSize; ReactorStructure world-edit invalidation/placement-only initialize; gthPortLimit и MachineDefs=16 364GTH/т на вывод. Это направления расследования, не доказанные root causes. Частота полного пересчёта не измерялась.

План доказательства будущих исправлений: стабильный/сменившийся HUD target с задержками; смена режимов всех допустимых реакторных портов без распада/ресурсного reset и ordinary-node контроль; завершённое piston out/in с проверкой panel/bounds/index/endpoints/GUI, сохранением ресурсов и отказом на настоящем проломе/unknown chunks. Принятые critical regressions сохраняются; не лечить маскировкой invalid GUI или одним декоративным formed.

В этом шаге выполнены только документальные/scope проверки, результаты приведены в HISTORY. Java/resources/Gradle/version/баланс не меняются. Десять прежних документов334 сохранены exactec3ba9d с Git/hash/bytes в [архиве](archive/editions/0.3.334/README.md); старые архивы неизменны. №9/deferred/88uncategorized не переоткрываются и не переупаковываются. [CURRENT](CURRENT-STATE.md), [HISTORY](HISTORY.md#reactor-review334).

Предыдущая редакция: [до авторской приёмки334](archive/editions/0.3.334/OUTDATED_BEFORE_REACTOR_REVIEW334_AUDIT.md); [новое решение](HISTORY.md#reactor-review334).

<a id="embedded-port335"></a>
## 0.3.335 — один микропатч: HUD-NODE1, REACT-VAL1, REACT-VAL2

**Область.** `gradle.properties` → `0.3.335`. Изменены 9 production-файлов (7 Java: `NodeClumpIndex`, `ReactorStructure`, `LevelChunkCleanRoomMixin`, `ReactorControlPanelBlockEntity`, `PipeFlowNetwork`, `PipeRouting`, `WrenchHud`; плюс lang-пары ru/en), добавлены `FormedPorts`, `EmbeddedPortMode`, `audit/embedded_port_335_test.py`, обновлён стаб `ReactorStructure.isMember` в `audit/stubs`. 12 docs-снимков до правок зарегистрированы в `docs/archive/editions/0.3.335/manifest.json` (schema 1, SHA-256/bytes/`source_commit=5426f74f…`). Решения зафиксированы в CURRENT/HISTORY/DEFFERED/RULES/DOCS_RULES и шести профилях; правило 26 соблюдено. Никаких новых PNG: новых айтемов/блоков/GUI нет.

**Новый тест.** `embedded_port_335_test.py` — это source-контракты и отрицательные пины: отдельный reactor-гвард в `kindOf` при сохранённой turbine/steamgen строке; `detachPorts` на всех boundary-портах; `onNodeChanged` после распада; `isCosmeticStateChange`/`onWorldEditStateOnly`/`isShellPart`; `PISTON_REVALIDATION`/`tickPistonRevalidation`/`revalidateSavedBounds`/`clearFormedVisuals` и запрет первичной автосборки; отделение `clumpSize` от `FlowEntry`, `<?>` ключ, фильтр `aimedPos`, один `AllFlowRequestPayload`; `PortInfoPayload`, реальное имя блока и три режима; паритет 1289/1289 lang-ключей; `EmbeddedPortMode.resolve -> current` и закомментированные (не активные) точки вызова в `PipeRouting`. Тест **отвергает** реализацию D-PORTMODE1 в этом патче.

**Границы доказательств (обязательны к цитированию).** Все проверки — локальные Python/ECJ/stubs/source, **не** нативная Gradle/NeoForge/JAR-сборка, не Minecraft-клиент/сервер, не применение Mixins, не 5000-узловой сценарий, не GPU/TPS/производительность, не GameTest и не авторская игровая приёмка 0.3.335. ECJ 3.39.0 взят из npm `@ctxo/lang-java-analyzer` 0.13.0 и репакован как `/tmp/gtvenv/ecj-3.39.0-repacked.jar` (14 659 037 байт); это **не** байт-пин Maven-jar SHA `01f5a92…`. Java 21 — JRE из `jdk4py==21.0.8.2`, без `javac`; Pillow 13.0.0. `SKIP` не считается `PASS`. Известные исторические FAIL `D-AUD1` (`autominer_markers_test.py:31`, `radiation_behavior_test.py:47`), `selfTest3FAIL`, неиспользуемый `G` в `third_grinder` не скрывались и не ослаблялись. `java_bracket_balance_test.py` и tree-sitter-разбор синтаксиса не заменяют компиляцию; полная компиляция всех 710 production-файлов против неполных NeoForge-стабов даёт ожидаемые ошибки отсутствующих MC-типов и потому не выдаётся за proof.

**Счёт полного набора 0.3.335:** `audit/run_all.py` → **98 PASS, 0 SKIP, 0 FAIL / 98**, exit 0 (97 прежних скриптов + новый `embedded_port_335_test.py`). `audit/typecheck_test.py` — 62 реальных файла + 163 стабов, 0 ошибок ECJ; `audit/validate.py` — JSON 3285, items 608, models/item 361, models/block 427, blockstates 294, loot 284, lang en=1289/ru=1289, ошибок 0/предупреждений 0; `audit/doc_links.py` — 1715 ссылок, 0 битых, 11 исторических цитат; `audit/docs_snapshots_test.py` — 13/13 OK; `audit/docs_structure_test.py` — 126 зарегистрированных хешей/байтов/Git-источников, 29 живых документов, 75 оригиналов, 4173 пункта, 69 dispositions; `audit/java_bracket_balance_test.py` — 710 файлов PASS. `git diff --check` чист. Native Gradle/NeoForge/JAR/GameTest/авторская приёмка не выполнялись; патч не утверждён до решения автора. [Хроника](HISTORY.md#v-0-3-335), [CURRENT](CURRENT-STATE.md), [D-PORTMODE1](DEFFERED.md#d-portmode1).

<a id="embedded-port335-accept"></a>
## 0.3.335 — приёмка автора: два замечания к HUD, закрытие трёх задач (05.11.2026)

**Область.** Z не менялся (`one_patch`, патч ещё не был утверждён). Изменены `FormedPorts.java` (`OWNER_*` и `ownerId`), `PipeFlowNetwork.java` (`PortInfoPayload(pos,int ownerId)`, `AllFlowRequestPayload(pos,boolean probe)`, `respondAll(...,probe)`, пачка по области `PORT_PROBE_RADIUS=3`/`PORT_PROBE_LIMIT=96`), `WrenchHud.java` (`Map<BlockPos,PortInfo>` без TTL, `ownerKey`, четыре короткие строки `&f`/`&7`, отсутствие заголовка при `info == null`), lang-пары (+8 ключей на язык), `audit/embedded_port_335_test.py`, живые документы по правилу 26. Новых PNG/ассетов нет.

**Замечание 1.** Длинная однострочная подсказка (`image-1.png`, ушла за край экрана) заменена компактной многострочной: белая `&f` строка «Вшитый корпусный порт <канал> — режим: <режим>», серые `&7` «Хост: <реальное имя блока>», «Принадлежит: <реальное имя сборки>» и (только для `AUTO`) отдельная короткая строка с пояснением «авто (обе стороны, делят общую проводимость порта)», снятая с первой строки. Владельцы — все пять formed-сборок; `OWNER_NONE` = обычный узел.

**Замечание 2.** `image-2.png` показал классическую подпись обычного узла на стене вшитых портов. Причина — не «запоздалая замена», а то, что классическая строка рисовалась ДО прихода `PortInfoPayload`. Владельца нельзя вывести из блокстейта узла (`third_universal_node.json` — одна пустая вариантная модель; `MODE/WATERLOGGED/AXIS/PRESENT` не несут признака formed). Теперь при отсутствии записи в кэше заголовок не рисуется вовсе, классическая строка допустима только при подтверждённом `ownerId == OWNER_NONE`; кэш по позиции живёт без срока жизни и не сбрасывается при смене цели, а сервер на смену цели присылает владельцев всей области разом. Инвалидация — только по замене блока. Это отдельный дефект, не возврат мигания `сшито узлов`.

**Регрессии.** `embedded_port_335_test.py` получил точные отрицательные пины удалённого (`portEmbedded`, `portInfoPos`, `PortInfoPayload(...,boolean)`, `respondAll(ServerPlayer,BlockPos)`, длинная строка с `(%s)`) и положительные пины нового (`portOwners`, `if (info == null)`, `ownerId`, `PORT_PROBE_RADIUS`, `ownerKey`, `wrench_embedded_port.host/.owner.*`, lang-паритет). Известные исторические FAIL не ослаблялись.

**Счёт полного набора после приёмки:** `audit/run_all.py` → **98 PASS, 0 SKIP, 0 FAIL / 98**, exit 0, прогон после всех правок повторён. `audit/typecheck_test.py` — **64** реальных файла + **168** стабов, 0 ошибок ECJ: в набор real-файлов добавлены `FormedPorts.java` и `EmbeddedPortMode.java`, а под них заведены минимальные стабы `BlastFurnaceLayout`/`BlastFurnaceStructure`/`FireboxBlockEntity`/`SiliconFactoryStructure`/`SiliconFactoryBlockEntity` и реальная сигнатура `BlockPos.offset(int,int,int)`; прежняя «недоказанная» нестыковка стаба снята. tree-sitter — 710 Java / 0 синтаксических ошибок; `audit/validate.py` — JSON 3285, items 608, models/item 361, models/block 427, blockstates 294, loot 284, lang **en=1297/ru=1297**, 0 ошибок/0 предупреждений; `audit/doc_links.py` — **1733** ссылок, 0 битых, 11 исторических цитат; `audit/docs_snapshots_test.py` — 13/13; `audit/docs_structure_test.py` — 126 хешей/байтов/Git-источников, 29 живых документов, 75 оригиналов, 4173 пункта, 69 dispositions; `audit/java_bracket_balance_test.py` — 710 файлов PASS. Квалифицированные константы `case FormedPorts.OWNER_* ->` проверены минимальной компиляцией ECJ 3.39.0. `git diff --check` чист.

**Границы (обязательны к цитированию).** Скриншоты автора — визуальное свидетельство двух дефектов, не GameTest и не нативная сборка. Не запускались и не заявляются: native Gradle/NeoForge/JAR, Minecraft-клиент/сервер, Mixins-рантайм, GPU/TPS, 5000-узловой сценарий, GameTest «29/29», повторная игровая проверка уже исправленного HUD, реализация D-PORTMODE1. ECJ — 3.39.0 из npm `@ctxo/lang-java-analyzer` 0.13.0 (14 659 037 байт), **не** байт-пин Maven-jar SHA `01f5a92…`. `SKIP` не считается `PASS`. [Хроника приёмки](HISTORY.md#v-0-3-335-accept), [CURRENT](CURRENT-STATE.md#d-portmode1), [D-PORTMODE1](CURRENT-STATE.md#d-portmode1).

<a id="portmode336"></a>
## 0.3.336 — D-PORTMODE1: реальные режимы вшитых портов (05.11.2026)

**Область.** `gradle.properties` → `0.3.336`. `EmbeddedPortMode.java` переписан из заглушки в серверную политику (`nodeMode`, `allowsIntake`, `allowsOutput`, `resolve`, `portCap`, `sharedRemaining`, `charge`, `cappedIntake`, `WeakHashMap` по миру). `PipeRouting.java`: гейт выдачи на исходном порту, `effectiveBudget` по общему остатку, списание факта, гейт приёма + `cappedIntake` на обоих BFS-сайтах `portRaw`; ordinary machine lanes под прежним `modeOf`. `WrenchHud.java` показывает `nodeMode`. Добавлен `audit/embedded_port_mode_336_test.py`, обновлён блок заглушек `audit/embedded_port_335_test.py`, в стабы добавлены реальные сигнатуры `gthPortLimit`/`steamPortLimit`/`outputPortLimit`. Новых PNG нет.

**Четыре решения автора (дословно в [HISTORY](HISTORY.md#v-0-3-336)):** общий бюджет на сумму приёма и выдачи с ротацией по `gameTime`; «Забор принимает, отдача отдаёт, через отдачу нельзя ввести в условный пароген воду»; один режим на весь узел; сохранение режима в блокстейте при распаде. Разные каналы не делят один счётчик — подробность реализации зафиксирована явно, а не выбрана молча.

**Без перебалансировки.** `REACTOR_GTH_PER_PORT_MILLI = 16_364×MILLI` (16 364 GTH/т на вывод), `gthPortLimit` — потолок реактора, трубы хранят свои лимиты, `PipeType.HEAT` (комментарий 388000 / код 256000) не тронут; `PipeFlowLedger` и левелинг дорожек не переписывались. Общий бюджет не вводит новый потолок выше существующего: `portCap = max(структурный потолок, лимит трубы)`.

**Регрессии.** `embedded_port_mode_336_test.py` пинует: `cap - slice.usedOutput - slice.usedInput`, `(gameTime & 1L) == 0L`, резерв `cap/2`, `if (!simulate …) charge`, `PortKey(pos,type)`, `WeakHashMap`/сброс на тике, `allowsIntake = AUTO||PULL`, `allowsOutput = AUTO||PUSH`, `"mode-output-blocked"`, два `cappedIntake`, `nodeMode` через `PipeType.values()`, отсутствие `setValue(...MODE)` в пяти структурах/индексе, `EmbeddedPortMode.nodeMode(state)` в HUD, точную константу 16 364 в `MachineDefs`, отсутствие дублирования числа в политике, снятые комменты `0.3.336+ D-PORTMODE1` и `// PipeMode effective = …`, lang-паритет RU/EN. Исторические FAIL не ослаблялись.

**Счёт полного набора 0.3.336:** `audit/run_all.py` → `99 PASS, 0 SKIP, 0 FAIL / 99`, exit 0; `audit/typecheck_test.py` — 64 реальных файла + 168 стабов, 0 ошибок ECJ (`EmbeddedPortMode.java`/`FormedPorts.java` в компилируемом ядре); `audit/validate.py` — JSON 3285, items 608, models/item 361, models/block 427, blockstates 294, loot 284, lang `en=1297/ru=1297`, 0 ошибок/0 предупреждений; `audit/doc_links.py` — `1784` ссылок, 0 битых, 11 исторических цитат; `audit/docs_structure_test.py` — `138` хешей/байтов/Git-источников, 29 живых документов, 75 оригиналов, 4173 пункта, 69 dispositions; `audit/docs_snapshots_test.py` — 13/13; `audit/java_bracket_balance_test.py` — 710 файлов PASS; tree-sitter — 710 Java / 0 синтаксических ошибок; `git diff --check` чист.

**Границы (обязательны к цитированию).** Все проверки — локальные Python/ECJ/stubs/source, **не** нативная Gradle/NeoForge/JAR-сборка, не Minecraft-клиент/сервер, не Mixins-рантайм, не GPU/TPS/5000 узлов, не GameTest «29/29», не игровая приёмка режимов 0.3.336. ECJ 3.39.0 из npm `@ctxo/lang-java-analyzer` 0.13.0 (14 659 037 байт), **не** байт-пин Maven-jar SHA `01f5a92…`; Java 21 — JRE из `jdk4py==21.0.8.2` без `javac`. `SKIP` не считается `PASS`. [Хроника](HISTORY.md#v-0-3-336), [CURRENT](CURRENT-STATE.md#d-portmode1), [снимок](archive/editions/0.3.336/README.md).

<a id="hud337"></a>
## 0.3.337 — HUD-FLOW2: стабильность строк и частота цифр (05.11.2026)

**Область.** `gradle.properties` → `0.3.337`. `WrenchHud.java`: `PENDING_GRACE_TICKS = 2`, `FLOW_REQUEST_INTERVAL = 2`, `flowWaitStartTick`, подавление `сшито узлов: <?>` до grace, `flowLine` без `return null` при нуле/устаревании (ноль и полная строка `поток: <?>`), `itemFlowLines` без гашения по свежести, удаление четвёртой строки `hud.gonzotech.wrench_port_mode.auto` (`ArrayList<>(3)`). `PipeFlowNetwork.java`: `FLOW_REQUESTS_PER_WINDOW = 24` для `pipeFlowAll`/`pipeItemFlow` вместо 8. `PortInfoPayload`, `PORT_PROBE_*`, `PipeRouting`, `EmbeddedPortMode`, `FormedPorts` и lang-пары не переписывались. Новых PNG/ассетов нет.

**Причина (диагностика по исходникам, не нативный профиль).** `flowLine` возвращал `null` при `total <= 0`, при ответе старше `FLOW_STALE_TICKS = 15` и до первого ответа; `сшито узлов: <?>` рисовалась до подтверждения. Отсюда «1 сек есть / 1 сек нет» в статике и вспышка в первый кадр. Серверный троттлинг 8/20 тиков при запросах раз в 5 тиков не был причиной, но мешал участить опрос до 1–2 тиков.

**Решения автора (дословно в [HISTORY](HISTORY.md#v-0-3-337)):** убрать вспышку `сшито <?>`; убрать мерцание «поток»; цифры раз в 1–2 тика; D-PORTMODE1 принят; нижнюю строку AUTO убрать целиком. Прежнее `stale_initial=show_before_first` снято: `<?>` только после grace, то есть только при реально медленном сервере/пересчёте; полная строка и запрет вечного скрытия сохранены.

**Регрессии.** `hud_337_test.py` пинует `PENDING_GRACE_TICKS = 2`, `flowWaitStartTick`, `awaitingFirst`, `if (!grace)`, отсутствие трёх старых `return null`, `Math.max(0L, e.pos3d + e.neg3d)`, `GtUnits.rate("<?>", …)`, `FLOW_REQUEST_INTERVAL = 2`, `REQUEST_INTERVAL = 5`, `FLOW_REQUESTS_PER_WINDOW = 24` (3 вхождения), оба троттлинга, `ArrayList<>(3)`, отсутствие `hud.gonzotech.wrench_port_mode.` в HUD при сохранении ключей в RU/EN, `**Статус: закрыто.** … Закрыто в 0.3.337. Удалить при 0.3.341.` и неизменность реализации режимов 0.3.336. Пины четвёртой строки в `embedded_port_335_test.py`/`embedded_port_mode_336_test.py` переведены в отрицательные по явному указанию автора; остальные исторические пины целы, `pipe_routing_perf_test.py` не изменялся.

**Счёт полного набора 0.3.337:** `audit/run_all.py` → `100 PASS, 0 SKIP, 0 FAIL / 100`, exit 0; `audit/typecheck_test.py` — 64 реальных файла + 168 стабов, 0 ошибок ECJ; `audit/validate.py` — JSON 3285, items 608, models/item 361, models/block 427, blockstates 294, loot 284, lang `en=1297/ru=1297`, 0 ошибок/0 предупреждений; `audit/doc_links.py` — `1836` ссылок, 0 битых, 11 исторических цитат; `audit/docs_structure_test.py` — `150` хешей/байтов/Git-источников, 29 живых документов, 75 оригиналов, 4173 пункта, 69 dispositions (проверена и пара 337→341); `audit/docs_snapshots_test.py` — 13/13; `audit/java_bracket_balance_test.py` — 710 файлов PASS; tree-sitter — 710 Java / 0 синтаксических ошибок; `git diff --check` чист.

**Границы ECJ-набора.** `audit/typecheck_test.py` компилирует 64 реальных файла и 168 стабов; `WrenchHud.java` в этот набор **не входит** (клиентские API без полного набора стабов), поэтому правки HUD проверены tree-sitter (710 Java / 0 синтаксических ошибок), балансом скобок (710), `audit/hud_337_test.py` и source-контрактами 335/336, а НЕ ECJ-компиляцией клиентского класса. Это ограничение гейта, а не доказательство native-сборки; `PipeFlowNetwork.java` при этом входит в ECJ-набор и проверен. **Границы (обязательны к цитированию).** Скриншот `image-3.png` — визуальное свидетельство четвёртой строки, не GameTest и не нативная сборка. Все проверки — локальные Python/ECJ/stubs/source, **не** нативная Gradle/NeoForge/JAR-сборка, не Minecraft-клиент/сервер, не Mixins-рантайм, не GPU/TPS/5000 узлов, не GameTest «29/29», не игровая приёмка HUD 0.3.337. ECJ 3.39.0 из npm `@ctxo/lang-java-analyzer` 0.13.0 (14 659 037 байт), **не** байт-пин Maven-jar SHA `01f5a92…`. `SKIP` не считается `PASS`; известные исторические FAIL не ослаблялись. [Хроника](HISTORY.md#v-0-3-337), [CURRENT](CURRENT-STATE.md#hud-flow2), [снимок](archive/editions/0.3.337/README.md).

<a id="hud337-accept"></a>
## 0.3.337 (приёмочная правка) — только текущие потоки >0, лечение среза, а не строки (05.11.2026)

**Замечание автора (дословно в [HISTORY](HISTORY.md#v-0-3-337-accept)):** «Почему-то узлы теперь показывают ВСЁ и сразу. То есть даже если потока нет всё равно висит кипа подсказок. Хотя должны отображаться только текущие потоки которые >0 ед./тик», и уточнение: «Мелькание 1 сек есть - 1сек нет … было не из-за потока! поток был 100% однородный и постоянный … речь шла именно о "багованном" мелькании». Визуальное свидетельство `image-4.png`: 15 строк, 14 нулевых.

**Диагноз.** `PipeFlowNetwork.respond` читал мгновенный `FlowTracker.get(...)` с окном ≤1 тик; при постоянном потоке пакет периодически попадал в фазу, когда срез обнулился, и сервер слал `FlowPayload` с нулём. Клиент гасил строку по `total <= 0` → секундное мелькание. Первая редакция 0.3.337 замаскировала дефект, сделав строку всегда видимой (`поток: 0.0`), и тем самым нарисовала кипу.

**Изменения.** `FlowTracker.HUD_WINDOW_TICKS = 2`, `getHud(...)` (последний подтверждённый срез в ед./тик за окно 1–2 тика, без усреднения/максимумов/замороженного числа), `ItemFlowTracker.getHud(...)`; `respond`, кламп-ветка и `respondItemFlow` переведены на `getHud`, предметы `count <= 0` отброшены. `get()` для компаратора/редстоуна остался с окном 1 тик, `FlowTracker.getLoss` и пин `second_pass_test.py` 0.3.104 не тронуты. `WrenchHud.flowLine` снова возвращает `null` при свежем подтверждённом нуле; `lastPositiveTick`/`itemFlowPositiveTick` дают `<?>` только типам с недавней подтверждённой передачей. Grace, частота 2 тика, лимит 24/20 и три строки подсказки сохранены. Версия **не поднималась** — `one_patch` внутри 0.3.337.

**Границы ECJ-набора.** `WrenchHud.java` не входит в ECJ-набор (клиентские API без полных стабов) и проверен tree-sitter/brackets/source-контрактами; `FlowTracker.java`, `ItemFlowTracker.java`, `PipeFlowNetwork.java` входят и откомпилированы. Все проверки — локальные Python/ECJ/stubs/source, **не** native Gradle/NeoForge/JAR, не Minecraft-клиент/сервер, не Mixins/GPU/TPS/5000 узлов, не GameTest «29/29», не игровая приёмка исправленного фильтра. `SKIP` не считается `PASS`; известные исторические FAIL не ослаблялись. [Хроника](HISTORY.md#v-0-3-337-accept), [CURRENT](CURRENT-STATE.md#hud-flow2), [снимок](archive/editions/0.3.337/README.md).

<a id="hud337-closed"></a>
## 0.3.337 — закрытие HUD-FLOW2 по игровой приёмке (05.11.2026)

**Основание:** «С кайфом по проверке в игре всё норм, закрываем? куда идём дальше? Что осталось в текущей задаче и в пакетах?» — прямая игровая приёмка автора, достаточная для закрытия по [DOCS_RULES](DOCS_RULES.md), как и в 334/335/336.

**Статусы.** HUD-FLOW2 → `**Статус: закрыто.** … Закрыто в 0.3.337. Удалить при 0.3.341.`; D-PORTMODE1 закрыт ранее в том же патче с той же парой. Обе записи перенесены в CURRENT в раздел «Принято и закрыто — краткое удержание»; активных незакрытых задач нет. HUD-NODE1/REACT-VAL1/REACT-VAL2 — до 0.3.339, CRIT-1/CRIT-2 — до 0.3.338; просроченные пометки «Удалить при 0.3.336» у PERF-001 и AUDIT-PACKAGES-332 оставлены без молчаливого удаления.

**Очередь.** Реестр не менялся: пять пакетов 332 (`D-PIPE2`, `D-SEC1`, `D-PERF12`, `D-CONTENT1`, `D-QA1`), ближайшая `D-PLOT1`, 88 некатегоризированных пунктов; перенос записи не разрешает реализацию. [DEFFERED](DEFFERED.md), [хроника](HISTORY.md#v-0-3-337-closed).

**Границы.** Код в коммите закрытия не менялся, полный локальный набор перезапущен: `run_all.py` `100 PASS, 0 SKIP, 0 FAIL / 100`, typecheck 64+168/0 ECJ, validate lang 1297/1297 0/0, doc_links `1881`/0/11, docs_structure 150/29/75/4173/69 (пара 337→341 проверена), snapshots 13/13, brackets 710, tree-sitter 710/0, `git diff --check` чист. Игровая приёмка **не** заменяет и не добавляет: native Gradle/NeoForge/JAR, Minecraft-клиент/сервер как агентский прогон, Mixins/GPU/TPS/5000 узлов, GameTest «29/29», количественный профиль кадров. `WrenchHud.java` не входит в ECJ-набор; `SKIP` не считается `PASS`; `D-AUD1`, `selfTest3FAIL`, неиспользуемый `G` в `third_grinder` не скрывались.

<a id="rad-valid1"></a>
## 0.3.337 — RAD-VALID1: валидация матрицы взаимодействий радиации

**Запрос.** Автор: «По радиации приоритетно проверить все виды взаимодействий и валидировать. Подготовь разбор и таблицу все виды взаимодействий + расчёты (формула, ожидаемое поведение, кодовое подтверждение) … Блок в чанке / Блок в контуре / Игрок в контуре / Свинцовый ящик с предметами в конутре / и тд / Вообще все возможные взаимодействия». Порядок: радиация → крафты/баланс/цепочки → трубы → серверная валидация и защита сверх всего. Матрица создана и показана, но commit/push пропущены; автор 08.11.2026 указал, что ласт коммит — закрытие HUD-FLOW2. Шаг закрывает доставку.

**Артефакт.** [`RADIATION_INTERACTIONS.md`](../RADIATION_INTERACTIONS.md#rad-matrix337), root-level, разделы A–H, ~70 строк с колонками «формула / ожидаемое поведение / `файл:строки`» + обозначения, схема потоков, итоги, 9 пробелов и границы. Это рабочий артефакт валидации, не новый профиль docs; 29 живых документов и навигация DOCS_RULES не менялись.

**Пины.** Добавлен `audit/radiation_matrix_test.py`: проверяет якорь и все 13 разделов матрицы, строки A1/A7/B10/C11/D11/E9/F1/F6/G8/H7, реальное наличие формул в `RadiationContour.java`, `Containment.java`, `RadiationSystem.java`, `ChunkRadiationData.java`, `RadiationCluster.java`, `ItemRadioactivity.java`, `CarrierItem.java`, `ThirdLeadChestBlock.java` (14-связность, `INSIDE_DOSE_WEIGHT=0.05`, `VISIT_CAP/RANGE/MAX_LAYERS`, `CACHE_TTL_TICKS/CACHE_MAX`, три `CACHE.remove(level)`, `contents*INSIDE_DOSE_WEIGHT`, `RadiationCluster.inspect(roots).total()`, `entity != observer`, `0.1`/`1.35e8`, три ставки переноса, `transferTowardChunk`, свинцовая цель `0.2×T×F`, `DOSE_CLEAR_FLOOR`/`RECOVERY_RATE`, `SHED_TO_CHUNK`/`SHED_CEILING`, `MAX_PROBES_PER_CHUNK=16`/`PLACED_CONVERGE`/`DECAY`, `CHUNK_THRESHOLD=30mZt` + `Policy.LEAD=0.2`, `chunkTarget()` без count, `GROWTH`/`UPTAKE_COST`/`INDUCED_REEMIT`, `RADIOACTIVITY_FACTOR=0.60`), границы (`native Gradle`, TPS-профиль, `SKIP ≠ PASS`, `selfTest3FAIL`, `third_grinder`, `D-AUD1`, ECJ 14 658 971, 23 `@GameTest`) и синхронные якоря `rad-valid1` в шести живых документах + `d-perf12` в DEFFERED. Тест не ослабляет и не заменяет существующие сьюты.

**Результаты.** 11 специализированных радиационных сьютов rc=0 (`radiation_engine_test.py` 450 609 assertions, `radiation_contour_test.py` 160+9, `inside_exposure_test.py` 57, `cleanroom_test.py` 3850, `liquid_fire_radiation_test.py` 142, `lead_chest_test.py` 54, `rad_materials_audit.py` 340/295/55, `radiation_fence_test.py` exact328 REJECTED и др.). Полный набор 101 PASS / 0 SKIP / 0 FAIL / 101; `doc_links.py` 1942 ссылки / 0 битых / 11 исторических цитат; `docs_structure_test.py` 150 хешей/байтов/Git-источников, 29 живых документов, 75 оригиналов, 4173 пункта, 69 dispositions; snapshots 13/13, typecheck 64 реальных файла + 168 стабов / 0 ошибок ECJ, `validate.py` JSON 3285/items 608/models-item 361/models-block 427/blockstates 294/loot 284, lang 1297/1297 0/0, brackets 710, tree-sitter 710/0, `git diff --check` чист. `/tmp` в начале шага вновь сброшен: venv и ECJ-репак пересобраны из npm `@ctxo/lang-java-analyzer` 0.13.0 (tgz 24 164 080, jar 14 761 676, repack **14 658 971**, `-version` OK); это другой байтовый артефакт, **не** Maven SHA `01f5a92…`, прежние 14 659 029/14 659 031/14 659 037 не выдаются за него. Повторный stale `.git`-глюк (`bf5e72e…`, 850 строк status, 461-файловый diff) вылечен `git fetch` + `git reset --mixed origin/arena/a5aec272-gonzotech`; реальная правка только в новых/синхронизируемых файлах.

**Не заявлено.** Нет native Gradle/NeoForge/JAR-сборки, Minecraft-клиент/сервера, Mixins-рантайма, GPU/TPS/аллокационного профиля, GameTest «29/29», количественного профиля кадров, полного детерминированного old/new сравнения. `WrenchHud.java` по-прежнему не в ECJ-наборе. `SKIP` не считается `PASS`; `D-AUD1`, `selfTest3FAIL`, неиспользуемый `G` в `third_grinder`, архивные конфликты #24/#25 не скрыты. Не доказаны дефекты: F4 lead+enclosure+insideDose без отдельного covering-теста, F3 численное сравнение асимметрии, B9/C11 профиль, B8 `synchronizedMap(WeakHashMap)` + составные compute/put, A3 >16 источников, G8 observer projection, H1/H3 нативная приёмка. `docs/DEFFERED.md#d-perf12` остаётся «отложено», реализация Этапов 1/2 не начата. Код/ресурсы/баланс/`mod_version=0.3.337` не менялись. [Хроника](HISTORY.md#rad-valid1), [CURRENT](CURRENT-STATE.md#rad-valid1), [RAD_WORLD](RAD_WORLD.md#rad-valid1), [RAD_ITEMS](RAD_ITEMS.md#rad-valid1), [CAPABILITIES](CAPABILITIES.md#rad-valid1).

<a id="pipe-ii-design337"></a>
## Проект D-PIPE2 / 0.3.337, 08.11.2026

Выполнено чтение текущего кода, профилей и исторического PIPE-плана; создан [проект реформы](<../info/07 — Проект Великой реформы труб II.md>). Проверяемая база e0e8cb7e, runtime0.3.337. Это проектирование: новая компиляция, GameTest, heap/TPS-профиль и игровая проверка не выполнялись. Авторские6ms/tick и70+FPS — исходные наблюдения, не результат этого прохода. В плане отдельно указаны подтверждённые исходниковые ограничения, прошлые доказательства и будущие критерии. Документальные проверки фиксируются после выполнения.

Проверки08.11.2026: docs_structure_test PASS (29 live,75 originals,150 previous editions,4173 items/69 dispositions); doc_links1911/0broken;14ссылок внутри нового плана и SHA-256доставка PASS;5436файлов src/audit не изменены; git diff --check PASS. Использован прежний Windows/JDK-адаптер чтения архивных EOL только при совпадении manifestSHA. Компиляция/игровые/нагрузочные проверки новой архитектуры не выполнялись: реализация отсутствует.

Проверка переноса поверх0b3a82f5: docs_structure_test PASS (150редакций,29live/75originals); doc_links1973/0broken; radiation_matrix_test PASS. Новая матрица, audit/radiation_matrix_test.py, RAD_ITEMS/RAD_WORLD и весь src сохранены без локальных изменений относительно полученного commit. Полный файл плана совпадает побайтно с резервной копией; git diff --check PASS. Git-скрипт проверен чтением ветвей ошибок, реальный batch с commit/push не запускался. Runtime-сборка не требовалась: изменения документальные.

<a id="pipe338"></a>
## D-PIPE2 / 0.3.338 — реализация и проверка

База `f798fc507ab1d8d4c081716e0913ebe5a52d107c`, исходники/хэши эталона сохранены до изменения. Native build исходной 337 проходит; исходный GameTest имеет 2 FAIL в `replacedSheathRejectsBeforeCursorDebit`/`reformedStructureRejectsOldMenu`: `tooltip_gates may not be sent to the client`. Это существовавшие падения mock-player тестов, не объявляются зелёной базой.

Новый `audit/pipe_reform_test.py` компилирует настоящий сервис/предметные роутеры со строго наблюдаемой границей мира: >2048 progress, 73728 pipes, горячий cache без world reads, разрыв, unknown/load, 10000 dirty-событий → 1 job, пустой leaf, whole-node cap, conservation, shutdown. Native `PipeReformGameTests` отдельно проверяет настоящие block hooks, перенос предметов и resource loss/разрыв. Проверка ядра завершена 10.11.2026; общая задача D-PIPE2 не закрыта.

**Результаты 338.** `gradle build --offline --no-configuration-cache` с JDK21 проходит, JAR `build/libs/gonzotech-0.3.338.jar`. Native `runRadiationTest`: 32 теста, 30 PASS / 2 FAIL; все три `PipeReformGameTests` проходят. Имена и причина двух FAIL совпадают с исходной337 (29 тестов, 27 PASS / 2 FAIL): ошибка отправки `gonzotech:tooltip_gates` mock player. Сборка успешна, совмещённая команда с `runRadiationTest` имеет ненулевой результат именно из-за этих двух тестов.

Целевые Python-сьюты: 24 PASS / 0 SKIP / 0 FAIL: item_loaded_chunks, double_chest_routing, item_parallel_inputs, pipe_reform, pipe_routing_perf/tail/diagnostics, pipe_loss, embedded_port_335/embedded_port_mode_336, node_perf_rad, reactor_runtime, autominer_markers, docs_structure, doc_links, typecheck, node_cap, multiblock_node_rules, node_clump, hud_337, instrument_hud, radiation_matrix, item_bfs_budget, routing_cache. Применён Windows/JDK21-адаптер: javac вместо ECJ; архивные EOL нормализуются только при точном исходном manifest hash. Новый стенд: 10 077 assertions; 9/9 мутаций отклонены именно assertion, не компиляцией. Дополнительно проверены отсутствие голодания позднего запроса при фиксированном порядке вызовов и квоте1, отзыв lease после ухода entity-приёмника и удаления его бывшей ветки, атомарное динамическое обнаружение без block edit. В первой версии теста `east()` отсутствовал в boundary-stub: заменён эквивалентным `relative(EAST)`; compiler failure не засчитывался как доказательство. Старые cache/BFS-фрагменты заменены successor-проверками реального сервиса, source-pins обновлены без ослабления поведенческих oracle; HUD-пин не требует отсутствия любых новых задач и ровно версии337, но продолжает требовать принятого HUD-контракта.

**Измерение, не обещание FPS/TPS.** Исходный whole-router стенд337: линия4096/73728 не передала предмет за16 вызовов из-за прежней незавершаемой границы поиска. Новый плотный стенд192×192×2 = 73 728 труб (другая геометрия, поэтому это не прямой коэффициент ускорения): 320,536 ms суммарного холодного wall-time,94 синтетических тика; 10 000 готовых запросов10,590 ms,0 новых geometry reads. 32 реальных вызова предметного роутера: p50 0,152 ms / p95 0,847 ms,772 world reads суммарно, итог32+32=64 предмета. Прогон параллельно с native-загрузкой дал1031,793 ms/269 тиков и p95 3,313 ms — шум/нагрузку не выдаём за гарантию. Квота3 ms проверяется порциями и не ограничивает всю стоимость распределения/GC/первого JIT.

**Остатки и приёмка.** Цель полного холодного плана <30 ms не достигнута. Нет игрового TPS/FPS/heap-профиля на модпаке, массового сценария многих источников/приёмников, доказанного ограничения памяти при бесконечной серии разных локальных листьев или native-поршневого нагрузочного прогона. 10 000 dirty-вызовов проверяют coalescing, а не весь жизненный цикл поршня. Ячейки индексируют зависимости; они пока не являются сжатым межкластерным графом. Общие разрывы/циклы вызывают новый порционный обход, одиночный пустой лист — локальную правку. Распределение сохраняет прежний max-min/ledger; добавлен кэш физических путей, но не новая агрегация всех получателей. Уборка idle-записей периодическая, ещё не отдельная ограниченная по времени задача. Сварка отложена до доказанного выигрыша. Эти ограничения оставлены открытыми, а не закрыты фактами компиляции.

**Доведение стенда 10.11.2026.** Финальная сводка обнаружила один FAIL старого `item_loaded_chunks_test`: тест захваченного кэша предполагал завершение поиска одним синхронным вызовом, а незакрытые миры предыдущих сценариев оставляли работу в общей очереди. Явно добавлены ожидание READY без переноса предметов и закрытие мира между сценариями; защитные assertions не удалены. Итог: 399 assertions PASS, точные старые роутеры324/старый фильтр/старый comparator по-прежнему assertion-negative. Мутации этого сьюта обновлены под новый код: 12/12 независимых world/container/power guards assertion-killed; удалённые BFS и смена поколения покрываются 9/9 мутациями `pipe_reform_test`. Исторические 23/23 старого алгоритма не выдаются за нынешний запуск. Runtime/JAR после последней native-проверки не менялся.

<a id="pipe339"></a>
## D-PIPE2 / 0.3.339 — эксперимент A/B, 11.11.2026

Автор запросил сохранение текущего среза, эксперимент со сваркой/маршрутами и два собственных запуска на одном производстве. Оригинал338 сохранён до правок (commit b1779c93, source ZIP/JAR и SHA-256). A — прежняя семантика с общим новым логгером; B — точные наблюдения и ограниченный кэш цепочек. Это не доказательство ускорения.

Новый `pipe_experiment_test.py` запускает оба режима: точные родители BFS после200 детерминированных правок, реальные попадания corridor-cache, разрыв/восстановление/unload, лимит3 с сохранением функциональности, раздельные наблюдения в одной ячейке, закрытие неиспользуемого ребра и отзыв при открытии. `pipe_benchmark_test.py` выполняет настоящий logger в двух JVM: окна200, reset, частичный flush, UUID/variant, затем реальный parser с warmup и отрицательными проверками. Существующий reform-стенд проверяет73728 труб и бюджет/очередь; это headless с doubles мира, не Minecraft MSPT.

**Результаты339:** оба `gradle build --offline --no-configuration-cache` с JDK21 PASS; A/B JAR имеют идентичные записи, кроме embedded `gonzotech-pipe-snapshot.properties`. Все24 прежних целевых сьюта PASS (15 основных +9 дополнительных). Новый experiment: A231/B233 assertions PASS, включая FILTER/RESOURCE replay и отсутствие replay PORT; четыре намеренных дефекта assertion-killed. Reform:10077 assertions PASS в A и B,9/9 мутаций отвергнуты. Logger/parser PASS: настоящие Java-окна A/B + negative-сценарии выбора сессии/режима/дубликатов/недостаточного прогрева. PowerShell-launcher прошёл синтаксический разбор; интерактивный клиент им агент не запускался.

Native `runRadiationTest` отдельно A и B: **30/32 PASS в каждом**, все три PipeReformGameTests проходят. Оба FAIL совпадают с337/338: `reformedstructurerejectsoldmenu`, `replacedsheathrejectsbeforecursordebit`, `Payload gonzotech:tooltip_gates may not be sent to the client!`. Поэтому задача GameTest имеет exit2, а не полностью зелёный результат. В обоих native-логах подтверждены правильные snapshot/variant/profile и partial flush; оба дали NODE_ITEMS46 и WIRE10000 за тесты. Эти короткие прогоны не доказывают производительность/сохранность игрового мира автора; native-набор не содержит длинного коридора, его replay проверен headless.

Масштаб73728 подтверждён функционально. Времена синтетических прогонов не сравниваются: выполнялись вместе с компиляцией/другими проверками; игровой TPS/FPS и холодная цель<30ms не заявлены. Полные логи/результаты сохранены локально в `pipe-snapshots/339-AB/validation`, исходники/хеши — manifest и ZIP. Игровую приёмку и выбор A/B выполняет автор; задача остаётся открытой.

<a id="pipe340"></a>
## 0.3.340 — выбор B, универсальный персист, гриндер III

Основание выбора B — прямое решение автора13.11.2026 после A/B339. Одинаковый интервал601–4000: Pre→Post10,703/9,005ms, рестарты188/51, отзывы211/13, точные пропуски0/2672, corridor replay0/1(9позиций), предметы28438/50421. Автор продолжал тот же мир без ручных изменений; это различная производственная нагрузка, не доказанное причинное ускорение16%. TPS20в обоих профилях. Сварка почти не участвовала; общий метаграф не добавлен. Архивные снимки остаются нетронутыми.

Причина PIPE-LOAD1: clumpsOf проверял instanceof NodeBlock и пропускал U1/U2/U3, хотя kindOfBlock их умеет. Регрессия исполняет production NodeClumpIndex+NodeClumpSavedData с наблюдаемыми doubles мира и NBT: все3тира по30членов, обычные узлы/потери, сериализация→новый мир→restore, восстановление отсутствующей группы, отсутствие повторного обхода, unload guard, внешний30рядом с каждым из3видов портов. Мутации старого фильтра и отключённого восстановления должны падать AssertionError, не ошибкой компиляции. Native PipePersistenceGameTests отдельно использует реальные блоки/CompoundTag/SaveData и scheduled tick; это не полный запуск/закрытие клиента на мире автора.

D-CONTENT1: автор явно выбрал гриндер II в центр. Native test ищет recipe в настоящем RecipeManager, проверяет matches PHP/PGP/PSP, assemble1third_grinder и отказ без центра. Нативный loader ранее отвергал исходный unused-G (логи339 A/B); JSON-syntax проверка не заменяет этот тест. **Результаты340:** clump persistence158 assertions PASS, старый фильтр/отключённое восстановление2/2 assertion-killed; тест использует три вида port-membership doubles. Native34теста: **32PASS/2FAIL**, оба новых PipePersistenceGameTests прошли. Реальные U1/U2/U3 по30членов сериализованы в NBT и восстановлены; scheduled tick восстановил потерянную группу II; RecipeManager содержит third_grinder, правильный крафт даёт1III, безIIцентр не совпадает. Ошибка unused-G в окончательном native-логе отсутствует. Оставшиеся2FAIL прежние mock-player tooltip_gates: reformedstructurerejectsoldmenu/replacedsheathrejectsbeforecursordebit, совмещённый запуск имеет exit2. Первый промежуточный native-прогон дал3FAIL из-за искусственного повторного recovery без нового чанка в тесте; сценарий уточнён, runtime-ограничение once-per-load не отключалось ради зелёного теста.

Дополнительно PASS: node_clump_test, typecheck67real/168stubs, pipe_benchmark_test (включая отказ смешанным версиям), pipe_experiment_test A231/B233 и reform10077/73728позиций, embedded_port335, HUD337. Интерактивный клиент/реальный выход-вход на мире автора не запускался. Игровая приёмка двух фиксов ожидается.

Финальный самостоятельный `gradle build --offline --no-configuration-cache` PASS; JAR `build/libs/gonzotech-0.3.340.jar` содержит340/B и PHP/PGP/PSP. Все три хеша архивных339 A/B/source совпали с manifest. docs_structure:176снимков,75legacy; doc_links:2042/0битых; diff-check чист. Логи и SHA-256 артефакта сохранены локально в `audit/reports/0.3.340`. Проверка снимков получила точечное разрешение для `info/PIPE-AB-339.md`; остальные ограничения пути и проверки Git/байтов/SHA сохранены.

<a id="perfqa340"></a>
## 0.3.340 — начало D-PERF12 / D-QA1, ожидание приёмки четырёх задач

По запросу автора RAD-VALID1, D-PIPE2, PIPE-LOAD1 и D-CONTENT1 заморожены в CURRENT как «ждёт приёмки», **не закрыты**. D-PERF12/D-QA1 перенесены в CURRENT; их прежние редакции сохранены побайтно в [срезе](archive/editions/0.3.340-perf-qa/README.md). Runtime, версия и баланс не менялись.

**QA, стартовый gate:** на базе `fb011ba` запуск `audit/run_all.py` в этой среде дал 102 PASS / 1 SKIP / 2 FAIL / 105. `reactor_structure_lifecycle_test.py` проверял старое выражение индекса; актуальный код создаёт `member`, затем индексирует и оповещает сервис. Тест требует все три действия и их порядок. `second_pass_test.py` ожидал старую `Lane(raw,…)` и имел устаревший double `ItemRouting_Sink` без lease: обновлены ожидания и тестовая модель, добавлены проверки отозванного плана, смены owner и unloaded-границы; исполнительный production-body harness даёт 9616 assertions. Это не замена нативной проверки, проверки графа/владельцев сохраняются и в специализированных сьютах.

Отдельно `node_clump_persistence_test.py` ранее SKIP из-за отсутствия javac. Для этого запуска использован временный wrapper `javac` над ECJ 3.39.0 (`java -jar … -21`/`--release 21`) и JRE21 jdk4py, а не настоящий JDK javac; отдельный стенд дал 158 проверок. Повторный локальный полный `run_all.py` — 105 PASS / 0 SKIP / 0 FAIL / 105 с этим wrapper и ECJ; это headless/source/stubs, **не** native Gradle, GameTest или игра. Ранее документированные 32/34 native GameTest 340 и два FAIL tooltip_gates не перезапускались этим шагом. `selfTest3FAIL` остаётся открытым до отдельной проверки контракта, не исправлен. `SKIP ≠ PASS`.

**D-PERF12:** разобраны точки `Containment.insideDose/contentsEmission` и invalidation load/unload, `MenuDoseTransaction`/`ItemStack.copy`, `ChunkRadiationData.baselineOf/screenFactor`. В CURRENT записан план baseline на одинаковых копиях мира, с распределениями времени/аллокаций и раздельными сценариями; реальные измерения, TPS, профилировщик и оптимизация ещё не выполнены. Значения, фактическая нагрузка и выигрыш не выдуманы. D-PERF12 и D-QA1 остаются в работе, не считаются завершёнными.


<a id="two-packages340"></a>
## 0.3.340 — перегруппировка двух пакетов

Изменены документы очереди и статусные assertions `radiation_matrix_test.py`; формульные/source-пины не менялись. SEC-1/2 — анализ исходников, не измеренный DoS/дюп. PIPE-LOAD1: прежние native 0.3.340 проверки и игровая приёмка отдельно, нового native/игрового запуска нет. D-PERF12: нет новых замеров TPS, аллокаций или реализации; 200 сундуков — сценарий. D-QA1: selfTest не запускался; 2 прежних FAIL tooltip_gates нельзя приравнивать к игровому дефекту. `SKIP ≠ PASS`. [Хроника](HISTORY.md#two-packages340).

Проверки этого документального шага: `python3 audit/docs_structure_test.py` PASS (192 предыдущих редакции, Git/байты/SHA; 29 live docs, 75 оригиналов, 4173 пункта, 69 dispositions); `python3 audit/docs_snapshots_test.py` PASS 13/13; `python3 audit/radiation_matrix_test.py` PASS; `python3 audit/doc_links.py` PASS, 2026 ссылок, 0 битых, 11 исторических цитат; `git diff --check` PASS. Полный gate, native Gradle, GameTest, selfTest и игра в этом шаге не запускались.


<a id="server-start340"></a>
## 0.3.340 — инвентаризация C2S и начало серверного этапа

Source-аудит всех `playToServer` в `src/main/java` на базе `365a7e58`: 16 регистраций. Учёт исходников и вызовов — не сетевой перфоманс-тест и не анализ внутреннего NeoForge decode/очереди. Тест `audit/c2s_inventory_test.py` требует сверить матрицу при появлении новой регистрации и сохраняет NETWORK/pre-enqueue для двух уже защищённых маршрутов; он не фиксирует отсутствие защиты на других маршрутах.

| Регистрация (класс и payload) | Кодек, текущая обработка и граница проверки |
|---|---|
| `GonzoTechMod:CesiumBlastRequestPayload` | позиция; throttle 2/20 на main, высота/дистанция/hasChunk/блок до взрыва. |
| `GonzoTechMod:PlotnickButtonPayload` | два varint; NETWORK + PayloadFloodGuard до enqueue, затем актуальное меню/id/stillValid. |
| `GonzoTechMod:InventoryLedgerPayload` | long; enqueue и запись клиентского числа в диагностический ledger, без отдельного throttle; число не считать серверным фактом. |
| `ChalkboardNetwork:SyncRequestPayload` | unit; throttle boardSync 4/20 после enqueue, серверная синхронизация. |
| `ChalkboardNetwork:BoardPresencePayload` | unit; throttle boardPresence 3/20 после enqueue, отметка присутствия. |
| `ChalkboardNetwork:SaveExprPayload` | int и ограниченные codec strings: выражение Serde.MAX_JSON_CHARS=32768, рисунок 256 Ki; throttle boardSave 4/20 после enqueue, затем серверная проверка прогресса и draft. Декодирование до прикладного throttle. |
| `ChalkboardNetwork:SubmitPayload` | int и строка с codec limit 32768; throttle boardSubmit 6/20 после enqueue, серверные индекс/claim. Декодирование до прикладного throttle. |
| `NotesNetwork:FavoriteNotePayload` | varint/bool; throttle notesFavorite 20/20 после enqueue, существование страницы и серверный unlock. |
| `NotesNetwork:NotesRequestPayload` | unit; throttle notesSync 4/20 после enqueue. |
| `PsycheCrisisNetwork:ClickPayload` | unit; enqueue → onItemUsed без отдельного throttle, server-side creative/spectator/порог и случайный swap. Клиентский ЛКМ по воздуху не подтверждён действием сервером. |
| `PipeFlowNetwork:RequestPayload` | позиция/varint; throttle pipeFlow 8/20 после enqueue, дистанция 8, тип/блок. |
| `PipeFlowNetwork:AllFlowRequestPayload` | позиция/bool; throttle pipeFlowAll 24/20 после enqueue, дистанция 8; probe дополнительно 4/20, до 7³ позиций и 96 ответов. Явной loaded-проверки перед чтением области нет. |
| `PipeFlowNetwork:ItemFlowRequestPayload` | позиция; throttle pipeItemFlow 24/20 после enqueue, дистанция 8 и проверка блока. |
| `PipeFlowNetwork:FilterStorageRequestPayload` | позиция; throttle pipeFilter 8/20 после enqueue, дистанция 8, тип блока и BE. |
| `PipeFlowNetwork:TungstenAbsorberRequestPayload` | позиция; throttle pipeTungsten 8/20 после enqueue, дистанция 8, тип блока и BE. |
| `RadiationViewNetwork:Fence` | varint/varlong/bool/count/fingerprint; NETWORK + PayloadFloodGuard до enqueue; последовательность/menu/count, begin/end и ACK. |

Все пять PipeFlow-обработчиков проверяют расстояние, но перед `getBlockState` на целевой позиции явного `hasChunk`/`getChunkNow` нет; area-probe дополнительно читает соседние позиции. Из этого одного не следует доказанная реальная форс-загрузка: проверить поведение именно NeoForge/Minecraft в native-стенде и случаи границ мира/чанков. Для остальных C2S не заявляется исчерпывающая проверка прав или цена работы; измерить normal/burst, decode, длину main-очереди и отказы. Plotnick/Fence делят действующий flood threshold, но расширять его или менять disconnect без измерений и анализа begin/end нельзя.

SEC-2: `PsycheCrisisClient` посылает сигнал по переходу attackDown и допускает воздух; server-side обработчик проверяет режим и процент, но не доказывает сам клик и не дедуплицирует его. ПКМ имеет отдельные серверные события. Нельзя подменять семантику ЛКМ по воздуху серверным hit-only или выдавать rate limit за доказательство события. Не утверждать дюп, DoS или конкретную критичность без воспроизведения.

D-PERF12: native профиль, производительность/TPS и аллокации не измерены, оптимизация не реализована. 200 сундуков — стресс-пример; loaded-only радиации — прежний инвариант, не объявленный регрессией.

Проверки этого шага: `python3 audit/c2s_inventory_test.py` PASS, 16 регистраций (source-only); `python3 audit/radiation_matrix_test.py` PASS; `python3 audit/docs_structure_test.py` PASS (202 снимка, Git/байты/SHA; 29 live docs, 75 оригиналов, 4173 пункта, 69 dispositions); `python3 audit/docs_snapshots_test.py` PASS 13/13; `python3 audit/doc_links.py` PASS, 2041 ссылка, 0 битых, 11 исторических цитат; `git diff --check` PASS. Полный gate, native Gradle, GameTest, selfTest, нагрузочный и новый игровой прогон не выполнялись.


<a id="validate-03341"></a>
## 0.3.341 — диагностический профиль /gonzotech validate-03341

`/gonzotech validate-03341` (OP2) — запуск одной сессии на 300 секунд; повтор не перезаписывает активную, `/gonzotech validate-03341 stop` завершает досрочно. В чат — пошаговые инструкции: обычная база/ожидание, ключ/узлы/фильтр, доска/заметки с возвратом избранного, безопасная работа с меню/предметами, граница чанков, второй игрок по возможности. Нет генерации невалидных запросов, стрессовой загрузки, установки кризиса или изменения баланса. Промежуточные снимки раз в 60 секунд и итог `manual`, `timeout` или `server_stop` — в `logs/latest.log` между `GT-VALIDATE-03341 BEGIN/END`. При жёстком падении до первой минуты отчёт может отсутствовать. Встроенная диагностика не пишет имена/координаты/items/поля запросов, но stack traces и общий лог могут содержать личные данные.

14 прикладных C2S обёрнуты после получения регистрационным handler, FloodGuard измеряется общим каналом для Plotnick/Fence. Для каждого: `observed/started/finished/error`, `throttle_allow/reject`, `in_flight/max_in_flight`, пик в фиксированную секунду, среднее/максимум времени ожидания обёртки и работы; `pipe_area_throttle` считает вложенный area throttle отдельно. Неиспользованный `NOT_OBSERVED` не зелёный статус. Факт получения на handler не охватывает decode, работу до него и общую очередь NeoForge, поэтому ждать нулей не означает отсутствие возможного DoS. Случаи до запуска или после итогового снимка не относятся к сессии; `in_flight` — ещё не начатые/завершённые работы на момент снимка. Исключения вызываемого handler логируются первыми 8 стек-трейсами за сессию и пробрасываются; счетчик ошибок не ограничен. Отдельная ошибка диагностического `hasChunkAt` не подменяет игровую логику.

Для 5 HUD-запросов `pipe_read` считает проверку загруженности целевой позиции непосредственно перед прежним чтением, у area-probe отдельно каждую соседнюю; unloaded — наблюдение до чтения, **не** доказательство загрузки или генерации. Не ходить по миру ради сканирования. Счётчики guard фиксируют решения общего pre-enqueue flood-window, не размер общей очереди и не трафик до decode. `crisis_click=CLIENT_REPORTED_NOT_SERVER_PROOF`: обычный клиент и отсутствие ошибок не доказывают достоверность/повторы. Интервалы между `ServerTickEvent.Pre` (до 6000 сэмплов, p50/p95/p99/max, dropped) включают ожидание следующего тика, не измеряют стоимость тика/TPS сами по себе. Профилировки доз/контуров/аллокаций здесь нет, D-PERF12 остаётся открытой.

Профиль трубной реализации помечается `pipe-II-341-A/B` в соответствии с версией JAR: маршрутизатор не менялся, сравнение с 340 как с той же сборкой запрещено.

Проверки 341: `JAVA_HOME=/tmp/gt341/home ECJ_JAR=/tmp/gt341/ecj.jar PYTHONPATH=/tmp/gt341 python3 audit/run_all.py` — **107 PASS / 0 SKIP / 0 FAIL / 107**. Среда: JRE21 из `jdk4py`, ECJ 3.39.0 (repack npm `@ctxo/lang-java-analyzer`) и wrapper `javac`, Pillow; это **не** native Gradle/NeoForge/реальный javac/игра. `server_validation_341_test.py` исполнил production-классы диагностики на API doubles — 32 checks (запуск/повтор/ручная остановка/таймаут/stop, исключения/rethrow/лимит логов, late callback, счётчики/ошибка пробы, ограничение массива); `payload_ingress_test.py --mutation-check` — 4416 проверок, 3 старые exact329 регистрации и 7 мутаций отвергнуты, ingress-харнесс использует no-op диагностику, отдельный тест исполняет активную. Реальный pipe A/B logger проверяет версии идентичности, полные/частичные окна и несовпадение версий. Tree-sitter: 718 Java-файлов, 0 синтаксических ошибок; `doc_links` 2055/0 битых/11 исторических, `docs_structure` 212 снимков по Git/байтам/SHA, `docs_snapshots` 13/13, diff-check чист.

Промежуточный прогон после обязательного удаления истёкшего удержания дал 104 PASS / 3 FAIL: три старых теста требовали записи 337 в живом CURRENT. Статусные пины перенаправлены на точный срез 340 и проверяют закрытые указатели в живом CURRENT; все пины реализации и приёмки в HISTORY оставлены. Повтор — 107/0/0/107.

Нативный Gradle/JAR, NeoForge, сервер и игровой сценарий не запускались: нет установленного полноценного JDK/Gradle-дистрибутива и доступных зависимостей в текущем окружении. Наблюдения source/стабов не являются компиляцией мода, измерением TPS или авторской приёмкой.

Для `ServerTickEvent.Pre#getServer()` дополнительно сверён исходник ветки NeoForge `1.21.4` на коммите `f4b4a9655362b103b95769258ed6586597d8b7f4`, файл `src/main/java/net/neoforged/neoforge/event/tick/ServerTickEvent.java` (Git blob `9c48e8103c9b6124590f468e7064f42a5b583af8`); это сверка API ветки, не сборка точного бинарного NeoForge 21.4.157.


<a id="validate-log341"></a>
## 0.3.341 — разбор игрового validate5min1.log автора

Файл [validate5min1.log](../validate5min1.log), commit `b0054fd8f361292bccd2bde3d7f1dffd4fc332de`, SHA-256 `b740fc0c2de7e293040efb37943f5fec8d23b574081a1577be3559525bb7fa77`. Dev-клиент NeoForge 21.4.157 / Java 21, интегрированный сервер, мод 0.3.341; отдельных данных о других игроках не получено. Не считать этот запуск отдельным Gradle build/GameTest/JAR-прогоном. Лог содержит пользовательские пути, данные мира и игровой чат; не копировать их в отчёты.

**Итог:** `reason=timeout elapsed_s=300.019`, 5993 интервала тиков, p50 50,003, p95 51,412, p99 51,866, max 571,647 мс (интервалы старта, включают ожидание, а не CPU-время/TPS). Во всём файле 0 записей ERROR/FATAL; 75 WARN, из них 39 LEDGER и 20 mixin, включая не найденный optional-класс другого мода и refmap-предупреждения в dev-среде. Это не общий вердикт о корректности клиента или модпака. Отчёт завершился, но лог обрывается сразу после него и не доказывает обычное завершение процесса.

**C2S:** ledger 300, board_sync/presence/save по 1, notes_favorite 8, notes_sync 1, crisis_click 7, pipe_all 230, pipe_item 11, pipe_filter 7; все заявленные начатые работы завершены, `error=0`, in_flight=0. Общая защищённая группа Plotnick/Fence: accepted=494, exceeded=0, closed=0, выполнено 494, max_in_flight=3; какой именно из двух маршрутов вызван и более ранний decode этим не определяются. `cesium`, `board_submit`, `pipe_flow`, `pipe_tungsten` — NOT_OBSERVED, не PASS. Пакеты других модов/ваниль, злонамеренный ввод, новый перегрузочный профиль и мультиплеер не измерены.

`pipe_area_throttle`: 56 разрешений и 26 отказов для дополнительного area-probe; основной `pipe_all` 230/230 принят. В `PipeFlowNetwork.respondAll` адресный `PortInfo` отправляется **до** area throttle, а отказ отключает только предзагрузку окружения; `WrenchHud.maybeRequestAllFlow` повторяет адресные запросы и периодически просит область. Из 26 отказов нельзя вывести неверный HUD/мерцание, но надо уточнить, было ли наблюдение в игре. Не повышать квоту без необходимости и теста нормальных/бурстовых сценариев. HUD чтения: target=2130, area=19152, unloaded=0, diagnostic_failures=0: разгруженные позиции в этом сценарии не встретились, исходный риск не опровергнут и форс-загрузка не доказана.

`board_sync` — одна операция 95,654 мс; в том же фрагменте видна первичная генерация 16 задач `ChalkboardWorldData` за 91 мс, а `sendSyncToPlayer` обращается к `ChalkboardWorldData.get`. Это холодный одиночный случай, не среднее повторных открытий и не доказательство постоянной деградации. `board_save` — одно измерение 21,157 мс; без повторов нельзя выбрать лечение.

LEDGER содержит изменения сумм и кратковременные расхождения сервер/клиент при кликах, а также действия выдачи предметов. `menuItemCount` считает текущее меню и курсор, клиент присылает раз в секунду, земля — только текущий чанк; данные не дают полной истории легитимного производства/дропов/смены меню. Сам по себе рост или рассогласование не доказывает ни дюпа, ни его отсутствия; не менять количество и не переоткрывать CRIT-2 по одному логу. Нужен контекст автора и, если он заметил реальную прибавку/потерю, отдельная изолированная воспроизводимая проверка.

Результат не измеряет радиационные contour/source scans, аллокации, несколько игроков или native нагрузку отказов. Без достаточных данных не выбраны новые сетевые квоты, не отключены защиты и не заявлено закрытие SEC-1/SEC-2/D-PERF12.


<a id="validate-log341-accept"></a>
## 0.3.341 — ответ автора и следующий исследовательский шаг

Автор в ответ на разбор: HUD труб не мерцает, заметного дюпа нет, ~96 мс на генерацию доски считает быстрыми; по его словам доска уже защищалась и валидировалась в 0.2.x. Фикс по этим отдельным показателям не назначается. Это опыт одного прогона, не доказательство полного отсутствия ошибок/атак, а утверждение об исторической валидации не подменяет проверку конкретной новой версии. Лимиты, физика, содержимое инвентаря и серверная реализация доски не менялись.

**Подготовка D-PERF12, только исходник:** `RadiationSystem.onServerTick` обходит в каждом ServerLevel одну фазу `ACTIVE_CHUNKS`, проверяет `shouldTickBlocksAt`, затем `scanContainersInto` использует per-chunk `claimContentScan` и `getChunkNow`; это не обход сохранённого мира и не свидетельство принудительной загрузки. Но количество проверяемых и реально обрабатываемых чанков, цена сканирования и нагрузка при разных игроках пока не измерены. `Containment.result` проверяет `cachedResult` и при промахе делает `RadiationContour.probe`; `insideDose` вызывает `contentsEmission` для закрытого контура каждого наблюдателя, работая с живыми физическими владельцами и исключая самого наблюдателя. `ChunkRadiationData.baselineOf`/`screenFactor`, обходы инвентарей и `MenuDoseTransaction` — другие кандидаты; вывод об оптимизации раньше профиля недопустим.

Для будущего opt-in профиля нужны ограниченные агрегаты без ID/координат: количество фазовых кандидатов, ticking/сканов/пропусков, цена реальных обходов; отдельно вызовы, стоимость и распределения cache hit/miss/probe и `insideDose`/`contentsEmission`, по желанию безопасные счётчики владельцев/слотов без хранения объектов; отдельно baseline/screen и транзакции. Вложенные интервалы не суммировать как независимые затраты. Также измерять саму длительность серверных тиков, нагрузку профилирования и по возможности GC/аллокации внешним инструментом; использовать ограниченные массивы/гистограммы, без обходов мира ради счётчика и изменения инвалидации/дозы. Сценарии: одинаковая копия мира и прогрев; один игрок, два рядом в одной комнате/чанке и два в разных чанках; отдельно изменения/загрузка чанков и ограниченный стресс по согласованному плану. Один игрок не заменяет мультиплеер, 200 сундуков — только пример, не требование. Это **план**, не готовая инструментировка и не результаты.


<a id="multiplayer-core341"></a>
## 0.3.341 — первый проход по мультиплееру

По запросу автора анализируются персональное и общее состояние, взаимодействие игроков в одном/разных чанках и измерениях. Ответ о пяти игроках, матрица доменов, исходниковые риски, проверки и незакрытая область — [MULTIPLAYER_CORE_AUDIT](../MULTIPLAYER_CORE_AUDIT.md). Разовое чтение фона каждым игроком не умножает запись заражения; отдельные инвентари/спад/очищение могут каждый внести вклад. Source-only и тесты на doubles не являются двухклиентской игрой. `radiation_engine_test.py`: 12 групп, 450635 assertions; `radiation_contour_test.py`: 160 + 9 source; `radiation_fence_test.py`: 73; `multiplayer_cesium_probe.py` выполнил тела/поле цезия на стабах и воспроизвёл межизмеренческую коллизию. Полный gate 107/0/0/107 в JRE21+ECJ+стабы до документационного дополнения; native/двух игроков нет. Runtime не изменён.


<a id="multi-rad-author341"></a>
## 0.3.341 — авторский контракт 10 игроков и изоляция

По уточнению автора индивидуальные вклады каждого игрока сохраняются, не сравниваются и не распределяются. Никакие баланс-константы и текущий мягкий предел спада/очистки не изменены. [`radiation_multiplayer_test.py`](../audit/radiation_multiplayer_test.py) — 50 assertions и 3 отклонённые мутации, реальные извлечённые ветви производства на doubles. `payload_ingress_test.py --mutation-check` — 4447 assertions и 7 guard mutations плюс 3 exact329, десять моделей соединений, отказ одного не блокирует девять других. Fence и Plotnick делят per-connection guard; Ledger и другие pre-enqueue границы вне этого теста. Полный локальный gate: 108 PASS / 0 SKIP / 0 FAIL / 108, JRE 21 + ECJ wrapper/API doubles. Native клиент/NeoForge/Netty, общий backlog и нагрузка не проверены; вывод не является общей защитой сервера и не закрывает D-SEC1/D-PERF12. [Подробные границы](../MULTIPLAYER_CORE_AUDIT.md#авторское-решение-и-серверные-границы-03341).

<a id="sec342"></a>
## SEC342 — серверная защита 0.3.342

База 0b67479d. Все 15 C2S через NETWORK; 13 через новый общий pending guard, 2 Plotnick/Fence прежние. Размеры decode не расширялись, кризисный payload удалён по выбору автора. Профиль validate-03341 теперь печатает version342/queue accepted/exceeded/closed отдельно от старого guard; это по-прежнему не сырая очередь/decoder/весь Netty. Физика радиации не менялась.

`server_security_342_test.py --mutation-check`: 149 queue assertions PASS на production PayloadQueueGuard/config и API/executor doubles; 5 мутаций отвергнуты выполнением, не ошибкой компиляции. Проверены 128 pending, 129-й запрос/повторный flood, FIFO, независимые 10 connection, disconnect/stop, исключения enqueue/handler, конкурентный вход 8 потоков; extracted onItemUsed — повтор/следующий тик/два игрока/dead/creative/spectator/порог. Не Netty и не замер TPS. `server_validation_341_test.py`: 33 проверки диагностики PASS. C2S inventory — 15 регистраций/source-пин NETWORK, не доказательство полномочий всех действий.

Нативный ServerSecurityGameTests исполняет ванильный handleAnimate с реальным Mixin и отдельными ServerPlayer/listener без логина, five HUD handlers при незагруженной близкой цели, горячий/холодный/отключённый/сохранённый/дробный вольфрам. Это автоматические сценарии Minecraft, не два подключённых клиента. Результат финального прогона приведён ниже.

Остаток по рискам: ядро радиации screenFactor/loaded-only, межпространственные данные солнца/цезия/литографии и реальные shared-container транзакции ещё не закрыты; [матрица341](../MULTIPLAYER_CORE_AUDIT.md). Отсутствия дюпов во всех случаях/устойчивости к любой атаке не заявляем. Главные следущие проверки — фактические два клиента, один контейнер, disconnect в переносе, смена измерений и злонамеренный ввод. Очередь ограничена на connection, не суммарно на сервер; rapidly completed flood/decode/ваниль требуют отдельного измерения/решения.


**Финальные проверки 0.3.342:** полный набор 109 audit-сьютов проверен с Windows-adapter (JDK21/javac вместо ECJ; нормализация архивного CRLF только при совпадении зарегистрированного SHA). После устранения ошибок окружения (Pillow, cwd и argv unittest) и обновления двух устаревших пинов — 108 PASS; один docs_snapshots_test не завершён: 11/13 тестов прошли, две проверки symlink получили Windows error 1314 (нет привилегии создания symlink), не ошибки содержимого snapshots. Не выдавать это за 109/109. Из реальных пинов исправлены удалённый attackWasDown и snapshot-метка 342. Новая конфигурация pendingRequestLimit включена в config-double, старый floodRequestThreshold не ослаблен.

Нативный третий запуск: **37 тестов, 35 PASS, 2 FAIL**. Все три новых ServerSecurityGameTests PASS: реальный vanilla handler/Mixin/два ServerPlayer/сохранность количества; пять unloaded HUD handlers; вольфрам cold-connected/hot-disconnected/save-load/cooling/fractional остаток. Два прежних FAIL — reformedstructurerejectsoldmenu и replacedsheathrejectsbeforecursordebit, оба на helper-login `Payload gonzotech:tooltip_gates may not be sent to the client!`; этот прогон не подтверждает их меню-сценарии. Первые два промежуточных прогона с ошибками нового стенда сохранены, они не объявлены успешными. Подключённых игровых клиентов не было.

Дополнительно: старый Plotnick/Fence ingress 4447 assertions, 7 mutants и 3 точных historical negatives PASS; новый queue/crisis 149 queue assertions + extracted-body checks, 5 mutants PASS; диагностика 33 PASS; second_pass 9616 PASS; typecheck 67 production files/168 API doubles PASS. docs_structure: 220 snapshot hashes/bytes/Git, 75 legacy-оригиналов PASS; doc_links: 2138 ссылок, 0 битых. Это разные уровни доказательств. Полные логи/артефактный манифест — локально audit/reports/0.3.342 (служебная игнорируемая папка), результаты также зафиксированы в HISTORY.

Финальный `gradle build --offline --no-configuration-cache` — PASS. Проверен JAR `build/libs/gonzotech-0.3.342.jar`: версия, новый guard/Mixin и отсутствие удалённого ClickPayload; SHA-256 `b944b62f681e42e5ace86b8cef8280225fbf61cf680383fd8387f1333ff51eb8`. Клиент и сервер нужно обновлять одной версией, состав C2S изменился.


<a id="sec343"></a>
## SEC343 / 0.3.343 — измерения, неизвестные чанки и общие меню

База `4eed6e3d`, автор принял SEC342 29.11.2026. Новые проверки — ServerWorldIsolationGameTests (6 сценариев); server_world_isolation_test.py --mutation-check (112 assertions, 3 мутации отвергнуты: rollback, чужой unload, отсутствие очистки). Это разные уровни доказательства: headless извлекает production-тела с doubles, native использует реальные ServerLevel/меню/Mixins; нет connected-client/hostile-Netty/TPS теста.

Native первый прогон 39/41 PASS: четыре новых сценария прошли; две прежних reactor-проверки упали при mock login на tooltip_gates. После замены fixture на реальный ServerPlayer/listener без login, с сохранением всех assertions, и добавления литографии/декодеров: **43/43 PASS**, Gradle runRadiationTest успешен. Реакторный runtime не менялся. Новые сценарии: общее SavedData солнца, КД цезия/8 тиков/rollback/unload, warm/frozen и cold/save-load radiation index без chunk load, два меню/500 операций/сохранность count и dose, litho fallback двух миров, завышенные prefix lengths доски. Для litho/Cesium часть состояния задаётся/вызывается reflection: это проверка границ данных, не две игровые постройки/взрыва.

Сохранение радиации не расширено: оперативные per-source cache не сериализуются, неизвестный cold source до загрузки не получает выдуманную эмиссию. C2S: строки доски уже ограничены; остальные сообщения компактные скаляры, HUD и Plotnick дополнительно проверяют цель/меню. Никакой новый rate limit не выдуман; pending-защита342 не покрывает decoder, ваниль, другие моды или бесконечное число connections. Полного security closure нет.

Финал SEC343: отдельный `gradle build --offline --no-configuration-cache` PASS; JAR `build/libs/gonzotech-0.3.343.jar`, 82304389 bytes, SHA-256 `4cffd228b4a7d3d012684fe2d49e7b5ce72e288f05db0d007cbfa89489a90a4b`. Проверены metadata343, новый native-класс/TransientState, B=experimental и profile=false. Повторный native43/43 после server-only guard в Cesium unload тоже PASS. Выбранные 18 профильных audit-сьютов PASS (новый тест112/3mutants, queue342149/5mutants, ingress4447/7mutants, second_pass9616, typecheck67/168 и радиационные/cleanroom/реакторные проверки). Матрица сначала упала на устаревшем статусе D-PERF12/D-SEC1; исправлен только статусный pin под уже принятое решение342/343, формулы не ослаблялись; повтор PASS. Отдельные docs_structure/doc_links PASS:226 hashes/bytes/Git,75 legacy-оригиналов,2170 ссылок/0 битых на этом прогоне; весь прежний набор110 сьютов заново не запускался.

Дополнительный `selfTest` доски снова FAIL на **трёх прежних проверках**, ранее учтённых в D-QA1. Поэтому объединённая команда `build runRadiationTest selfTest` имеет ненулевой exit, хотя build и native выполнены успешно. Исходники доски/её solver/баланс не менялись. Это не новый критический дефект SEC343 и не «все проверки зелёные». D-QA1 остаётся отложенной. Реальные два клиента/hostile transport/TPS не проверены; общий серверный пакет остаётся открытым, новый этап ожидает игровой приёмки. Логи/manifest сохранены в ignored `audit/reports/0.3.343`.

Логи локально в audit/reports/0.3.343 (ignored), тесты в исходниках. Команды: gradlew runRadiationTest --offline --no-configuration-cache; python audit/server_world_isolation_test.py --mutation-check; профильные audit-сьюты через Windows adapter с JDK21. Версия диагностики и pipe snapshot tag обновлена на343, выбранный B и profile=false прежние.

<a id="notes344"></a>
## NOTES344 — 0.3.344

Изменение книги: 53 страницы, гейты, серверные флаги знакомства, правый анимированный рецепт. notes_model_test проверяет 104 стабильных ID, порядок вставок, все 16 сочетаний радиационного гейта, границы 144000 тиков и независимые флаги пород, неизменный гейт металлургии, размеры/координаты схем и избранное. notes_favorites_test сохраняет исходные проверки старых ID, крафтов, локализаций и интерфейса; изменён только пин наблюдения предметов. NotesExpansionGameTests проверяет реальные registry ID иллюстраций, сериализацию флагов/изоляцию объектов прогресса и совпадение 54 клеток литографии с runtime-раскладками.

Результаты финального прогона фиксируются ниже. Это не визуальная приёмка шрифтов/листания, не литературная ревизия и не прогон с двумя подключёнными клиентами. Новые серверные флаги не вмешиваются в радиацию/перенос предметов.

Финальный прогон 30.11.2026: `gradle build runRadiationTest` PASS, **46/46** нативных GameTests, включая три новых. `notes_model_test.py`, `notes_favorites_test.py`, `notes_expansion_test.py` PASS; последний сравнивает 46 кадров крафта с реальными JSON/паттернами специальных рецептов и проверяет RU/EN без повторных ключей. В первом нативном прогоне исправлена потеря namespace у `sulfur_ingot:2`; итоговый прогон выполнен после исправления. JAR: `build/libs/gonzotech-0.3.344.jar`.

Полные `doc_links.py`/`docs_structure_test.py` остановились на прежнем `archive/editions/0.3.311/OUTDATED_DOC-003_PSYCHE.md`: байтовый размер checkout не совпадает с manifest. Старый файл не менялся NOTES344; архив не переписывали ради зелёного теста. Новые семь снимков отдельно проверены по bytes/SHA-256/Git, ссылки изменённых живых профилей проверены отдельно. Визуальная/литературная приёмка книги остаётся за автором.

<a id="notes344-review"></a>
## NOTES344 — приёмочные исправления 30.11.2026

База 41134067, версия остаётся 0.3.344 по правилу приёмки незавершённого патча. `gradle build runRadiationTest` PASS, **46/46**; лог build/notes344-review-validation.log. notes_model_test.py PASS: 104 страницы, preview открывает каждую при нулевом времени/закрытых открытиях, удаление preview восстанавливает естественные гейты. Codec GameTest дополнительно проверяет сохранение/удаление preview, старое/новое избранное и изоляцию игроков. notes_favorites_test.py и notes_expansion_test.py PASS (53 новых страницы, 46 кадров реальных рецептов, RU/EN). git diff --check PASS.

Компиляция проверяет JEI API и клиентские методы, GameTests — headless server; это не визуальный прогон. Автору: all unlock в свежем мире → туф/сланец/кальцит; all forget → естественные условия; схемы комнаты/реактора; GUI 1/2/3 — совпадающая доска, клики, drag, мел, поиск, resize; R/U по ингредиенту/выходу, назад в книгу, пустая клетка и отсутствие JEI. Старый сбой docs_structure/doc_links на байтах OUTDATED_DOC-003_PSYCHE (CRLF в неизменённом checkout архива) не исправляется этим пакетом; см. предыдущую запись NOTES344. Новые архивы/PNG не создавались.

NOTES344, витрины 30.11.2026: build + runRadiationTest PASS, 46/46. Дополненная everyNewIllustrationUsesRegisteredItems сравнивает витрину комнаты со всем реестром через CleanRoomDetector.kind: 30 герметиков без пропусков и лишних блоков. notes_expansion_test.py PASS; git diff --check PASS. Лог: build/notes344-showcase-validation.log. Прокрутка, hover и JEI требуют клиентской приёмки; PNG/рецепты/гейты не менялись.


NOTES344, страница105: gradle build runRadiationTest PASS, 47/47 нативных GameTests. LeadRoomIllustrationTransmission исполняет production Containment.cell и RadiationContour.probe для зарегистрированных состояний модели: во всех 27 внутренних позициях F=0.02, при открытой двери контур размыкается. Внешнее пространство — воздух, содержимое контейнеров не задано. Это проверка модели и алгоритма, не игрового scheduler/GUI. notes_model_test.py (105 страниц), notes_expansion_test.py (54 новые страницы, 46 кадров крафтов), notes_favorites_test.py PASS. Лог: build/notes344-contour-validation.log. JAR: build/libs/gonzotech-0.3.344.jar. Радиационный runtime не менялся.

<a id="og345"></a>
## 0.3.345 — OG Creeper / Экрексимания

`gradle build runRadiationTest` (JDK 21, NeoForge 21.4.157): **BUILD SUCCESSFUL**, **55/55 required GameTest PASS**. Локальный лог: `build/og345-validation.log`, итог 01.12.2026 16:50, длительность тестов 3,437 с. Добавлены восемь OgCreeperGameTests: границы/персональность/сохранение очков; +29% и остаток, относительное снятие/КД/copyOnDeath; персональная агрессия/кэш SwellGoal/ручной поджиг; очки TNT/серия туннельных сегментов; реальный MerchantMenu/расход обеих цен/uses/save-load/пополнение/закрытие допуска; выбор 1–3 криперов; посадка розы в горшок; натуральная замена и исключения загрузки/яйца.

Пределы: native server bootstrap и реальные MC-объекты, но без подключённых игровых клиентов. Outgoing send у тестового listener пустой, поэтому фактическая доставка пакетов/UI не проверена. copyAttachmentsFrom проверяет механизм NeoForge копирования attachments, а не полную смерть/вход игрока. Тест импульса проверяет выбор и радиус, не весь AI-путь/ритм 5 секунд; тест спавна детерминированный, не статистический замер. Игровая приёмка OG345 открыта.

Промежуточные неуспешные проверки не скрываются: исправлена несовместимая instanceof-проверка тестового класса; затем restoreFrom и gain в тестах попадали в незаведённый сетевой channel фиктивного игрока. Стенд переведён на штатный attachment-copy и no-op outgoing listener, production-проверки не ослаблялись. Один повторный запуск не состоялся из-за лимита автоматической проверки разрешения; после Continue сборка и 55 тестов завершились успешно. Проверки документации/ресурсов записываются отдельно ниже.

Финальная проверка 01.12.2026: `validate.py` с прежним Windows-adapter — 3302 JSON, RU/EN 1422/1422, 0 ошибок/предупреждений; `docs_structure_test.py` — 233 снимка (hash/bytes/Git), 75 архивных оригиналов, lifecycle/ownership PASS; `doc_links.py` — 2222 ссылки, 0 битых. Прямой запуск без adapter остановился на CRLF архивного OUTDATED_DOC-003_PSYCHE и на Windows-разделителях имён вложенных моделей (202 ложных отсутствия). Adapter нормализует CRLF только при точном совпадении зарегистрированного SHA; архивные файлы и assertions не менялись. Это переносимый прогон, а не PASS исходных запусков без adapter.

Семь новых PNG проверены как RGBA (NPC 64×32, прочие 16×16), просмотрен увеличенный общий лист; vanilla parent flower_pot_cross и texture keys сверены с ресурсами 1.21.4. JAR содержит версию 0.3.345 и новые изображения. `git diff --check` PASS. SHA-256 JAR: `175cc985cd1bc8ab4af917aaccc73e69a61e37fdfeb6012eaede27aea44b83fb`. Перед фиксацией fetch подтвердил базу HEAD=origin/arena/a5aec272-gonzotech, новых удалённых изменений не было. Клиентская приёмка остаётся открытой.

<a id="soil346"></a>
## SOIL346 — проверка почв и питомца

Первичная `compileJava --offline` PASS. Первый `build runRadiationTest --offline`: build/JAR собраны, **61/62 GameTest PASS, один FAIL** — petPlacementFeedingAndSave: тестовый игрок имел UUID, но не был зарегистрирован в ServerLevel, поэтому vanilla isOwnedBy/getOwner не находил владельца. Исправлен стенд через level.addNewPlayer с no-op outgoing listener; production-проверку владельца не ослабляли. Затем добавлен реальный hurtServer-сценарий для 44% сопротивления и проверки нескладываемости.

Восемь новых сценариев: нормы/категорийный cap; четыре преобразования/расход/индекс; фактический спавн рыбы без воды, collision и граница 24; питомец/кормление/сохранение; прямые/вложенные слоты и смерть; 200 тиков/сохранение/одноразовость/ignite; настоящее снижение взрывного урона; обновление старого компостного оффера с сохранением использований. Фактический scheduler с реальным клиентским tracking и частоты за игровые сутки отдельно не доказаны тестом placement-этапа. Финальный результат повторного прогона записывается ниже.

Продолжение SOIL346: автор добавил ПКМ-подбор своего питомца в предмет и повторный выпуск. Реализованы перенос HP/имени/КД, отказ при полном инвентаре, приоритет кормления мхом; новый сценарий pickup/release проверяет количество и HP. Статические компоненты в этом предмете меняются только при переходе item↔entity, радиационная архитектура не затронута.

Второй native-прогон: 61/63 PASS, две ошибки тестового окружения. Зарегистрированный owner-fixture стоял в целевой клетке и честно блокировал размещение; перенесён рядом. Тестовый ServerPlayer не имел clientLoaded, поэтому vanilla защищала его от любого урона; в fixture выставлен штатный флаг завершённой загрузки. Runtime-правила collision/неуязвимости не ослаблены. Добавлено разделение нормы по 3×3 соседним секторам: поле 25×25 на границе не получает несколько полных норм; сохранённый scheduler остаётся bounded, без обхода всей цепи.


Промежуточные полные прогоны og346-validation3.log и og346-final.log: **63/63 PASS**, build PASS; второй включает общее окно частоты соседних секторов. Заключительная проверка исходников выявила и исправила ещё три края: сохранение 0,25 HP вместо подъёма до 1 HP при выпуске; false-success vanilla Inventory.add при полном creative-инвентаре; исключение обычных persistent/MISC мобов из лимита с сохранением лимита для помеченных почвой NPC. Эти случаи добавлены в существующие нативные сценарии.

Ресурсы: validate.py через прежний Windows-adapter — 3319 JSON, RU/EN 1427/1427, 0 ошибок/предупреждений. docs_structure_test.py — 233 снимка (hash/bytes/Git), 75 оригиналов, lifecycle/ownership PASS. doc_links.py — 2229 ссылок, 0 битых. Adapter и ограничения те же, что в OG345; архивы и assertions не менялись. Четыре новые почвенные PNG и question_mark — свои 16×16 RGBA-заглушки; авторские ресурсы не менялись.


Финальный SOIL346, 01.12.2026: `build runRadiationTest --offline` **PASS, 63/63** после последних исправлений (лог build/og346-final2.log). Восемь новых сценариев проверяют конверсию и индекс; нормы/границы поля/мобкап; размещение/занятость/blacklist; питомца/кормление/save/load/pickup/release с дробным HP и полным creative-инвентарём; прямые/вложенные слоты и смерть; однократную задержку/ручной поджиг; фактический hurtServer и нескладываемость защиты; обновление цены без пополнения запаса. В JAR проверены версия, новые классы, ресурсы всех четырёх почв и частицы. SHA-256: `d26f9824864a7263d03868c4d00ccd613dcef4a2a7393e47ccc7379d2369b38c`.

Граница доказательства: тестируется native server с фиктивными игроками, без доставки пакетов живому клиенту. Вызов placement-stage в тесте не является проверкой полной статистической частоты/всего scheduler. Автору остаются визуальная проверка модели/частиц, следование питомца в реальном мире, многопользовательский подбор/полный инвентарь, длительные поля при разных размерах и заполненном мобкапе. Массовый TPS-профиль не снят. Игровая приёмка SOIL346 открыта.


<a id="baby347"></a>
## BABY347 — авторская модель питомца

Новый audit/BabyCreeperModelSelfTest.java запускает реальные клиентские ModelPart/CreeperModel и production BabyCreeperModel без окна. Команда: gradle -I audit/baby_model_test.gradle build babyModelTest --offline --no-configuration-cache. Сверяются границы шести кубов, все 144 вершины/UV/нормали и шесть авторских шарниров с сохранённым JSON; анимация сравнивается с ванильной при разных фазах/скоростях, включая ноль и сброс позы. Выгрузка геометрии mesh.json служит для отдельного предварительного просмотра, не заменяет клиентскую приёмку. Результат выполнения записывается ниже.


02.12.2026: первый проход build PASS, model test FAIL на pivot Y торса (16 вместо 19): после компиляции поступил второй JSON, fixture/проверка пивотов уже обновились, скомпилированный класс ещё содержал первую промежуточную геометрию. Повторный полный проход с окончательными пивотами `build babyModelTest runRadiationTest` **PASS**, 1001 проверка модели и **63/63** GameTest (build/baby347-final.log). Проверка идёт на настоящих клиентских классах, без заглушек MC. Java test перенаправляет свои логи в build/audit/baby347; технические пустые логи первого запуска перенесены туда из корня.

PNG и сохранённый JSON побайтно совпали с авторскими baby_creeper.png и baby_cre2eper.json. SHA-256 PNG: 57a13dd7c42727934ed7b6447a0e2c680e9431fd05f6fa8e3231665622ccc158. JAR 0.3.347 содержит новый класс, точную PNG и нужную версию; SHA-256: 73ca67049d6718868b65dd173c87b3dd30596ae245e888a0741ac52b85f58204. По выгрузке production ModelPart построен и просмотрен программный лист front/back/idle/walk+head turn; это не кадр запущенного клиента. Авторская текстура не имеет нарисованной мордочки; рисунок не додумывался и не исправлялся.

validate.py через прежний Windows-adapter: 3319 JSON, RU/EN 1427/1427, 0 ошибок/предупреждений; docs_structure_test.py: 233 снимка, 75 оригиналов, lifecycle/ownership PASS; doc_links.py без битых ссылок. git diff --check PASS. Серверные механики и размеры коллизии не менялись. Визуальная приёмка в движущемся клиенте остаётся открытой: частота шага, шарниры при поворотах, соответствие авторской модели.


<a id="baby348"></a>
## BABY347 — Sodium UV и близкий игрок (0.3.348)

Автор подтвердил анимации/поведение, прислал игровой дефект разбиения граней. PNG совпадает с исходной SHA-256 57a13dd7c42727934ed7b6447a0e2c680e9431fd05f6fa8e3231665622ccc158. javap установленного sodium-neoforge-0.6.13+mc1.21.4.jar подтвердил: CubeMixin.onInit конструирует отдельный ModelCuboid по стандартным UV, onCompile рисует его вместо массива polygons. Прежний тест модели без Sodium и программный preview проверяли polygons, поэтому конфликт не покрывали.

Исправление: отдельный FaceUvCube.compile без super-вызова. Регрессия дополняет прежнюю сверку JSON захватом реальной выдачи ModelPart.render в VertexConsumer (144 вершины, UV/позиции/нормали) и проверкой отдельной реализации compile — возвращение обычного Cube запрещено тестом. Сам Sodium в этом headless-тесте не загружается; основание обхода — установленный bytecode и виртуальный dispatch subclass, не заявленная клиентская приёмка. Новый GameTest allSoilsAllowPlayerNearby проверяет размещение моба в двух блоках от зарегистрированного игрока для каждой почвы. Серверный спавн-код менять не потребовалось.


Финальный проход 02.12.2026: `build babyModelTest runRadiationTest --offline --no-configuration-cache` PASS, **2153 проверки модели/выдачи вершин, 64/64 нативных теста**. Лог build/baby348-final.log. Близость игрока проверена отдельным новым GameTest на всех четырёх почвах; остальные 63 сценария сохранены. JAR 0.3.348 содержит FaceUvCube, авторская PNG совпала побайтно; SHA-256 JAR `a8bcfe669fba1c781723a05220cc76564dacda6be00c5aa63926c118cf007e73`. На игровом клиенте с Sodium исправление агентом не запускалось; визуальная приёмка UV остаётся за автором.


Документационные проверки 0.3.348 через прежний Windows-adapter: docs_structure_test.py PASS (233 снимка, 75 оригиналов, lifecycle/ownership); doc_links.py — 2233 ссылки, 0 битых; git diff --check PASS. Новые ресурсы/JSON в этом исправлении не создавались.


<a id="soil349"></a>
## SOIL346 / 0.3.349 — полный путь почв и резерв

Расширение CompostPetGameTests: soilSharedReserve проверяет совместное использование 14 мест разными категориями, старое ванильное превышение, освобождение бюджета и запрет при нуле spawning chunks. soilSchedulerAndPendingBudget проходит event bus → индекс → бросок → условия чанка/игрока/бюджета → реальное создание на всех четырёх почвах; затем насыщает базовый/дополнительный бюджет, проверяет ожидание без накопления, освобождение одного места и удаление выбранной почвы. Время/RNG контролируются fixture; это не измерение частот в клиенте. Прежний proximity-тест остаётся placement-тестом. compileJava PASS; нативный прогон/сборка и документационные проверки выполняются.


Итог проверки 0.3.349: compileJava и build PASS; runRadiationTest — **66/66 required PASS**, включая оба новых теста. Первый прогон остановился на выключенном по умолчанию doMobSpawning в GameTest-мире; fixture теперь явно включает правило на время изолированного теста и восстанавливает исходное значение в finally. Runtime-проверка gamerule не обходится. Логи: build/soil349-tests.log (первый FAIL fixture), build/soil349-tests2.log (PASS), build/soil349-build.log (PASS). docs_structure_test.py — PASS (233 снимка/75 оригиналов/4173 source items), doc_links.py — 2233 ссылки, 0 битых; git diff --check PASS. Применён прежний Windows-адаптер путей/EOL без ослабления проверок. JAR build/libs/gonzotech-0.3.349.jar, SHA-256 `9c1c5fff716b49b9dc22a9a8378049235ca1dff3e11c771a7dba9f5b3161bbdc`. Игровая приёмка автора, длительная статистика поля и нагрузочный профиль с модпаком остаются открытыми.


<a id="soil350"></a>
## SOIL346 / 0.3.350 — настройка интенсивности и анализ прогона

Последний авторский лог 03.12.2026 15:30:25: активная SPAWNED=9/OCCUPIED=10, порочная SPAWNED=1; няшная rolls=596/won=0, абсолютная rolls=5072/won=0. Это реальные серверные счётчики прогона, не игровая приёмка всех почв. Новая expectedWins показывает математическое ожидание выигравших бросков, а не готовых сущностей.

soilChanceCommand выполняет зарегистрированные команды через серверный dispatcher: 249 для всех, 100000 только absolute, выборочный/общий reset; отвергает 0/100001/−1/дробь/неизвестный вид и изменение без прав 2. Проверяет масштаб интенсивности ×2,49, снижение до 1%, конечность/границы вероятности и сохранение дневного правила CUTE. Остальные нативные тесты полного scheduler/резерва сохранены. Сборка/прогон выполняются; итог ниже.


Итог 0.3.350: `build runRadiationTest --offline` PASS, **67/67 required GameTest PASS**, включая реальный dispatcher команды и прежний полный путь всех почв; лог build/soil350-final.log. docs_structure_test.py PASS (233 snapshots/75 originals/4173 source items), doc_links.py PASS (2233 ссылки/0 битых), git diff --check PASS; прежний Windows-адаптер путей/EOL, проверки не ослаблены. JAR build/libs/gonzotech-0.3.350.jar, SHA-256 `8f5ad372bb60ae613cb1a9b3ba1ae50cab4c67afa29e28f871c00aba1e330365`. Подбор значения и игровая приёмка всех почв остаются открытыми; нынешние 100% и частоты не заменены новым постоянным балансом.


<a id="soil351"></a>
## SOIL346 / 0.3.351 — постоянные значения и исключения

soilChanceCommand проверяет точные штатные 8200/14000/31000/44000 после reset, выборочный reset ABSOLUTE=44000 и эквивалентность default probability явному выбранному значению (без двойного множителя). Прежняя шкала setchance проверяется относительно 100. soilPlacementAndOccupation проверяет новые IRON_GOLEM/GIANT/ALT вместе с пятью прежними исключениями, WARDEN/SNOW_GOLEM остаются разрешены. Полный scheduler/бюджетные и остальные нативные тесты сохранены. Сборка и проверки выполняются; итог ниже.

Итог 0.3.351: `build runRadiationTest --offline` PASS, **67/67 required GameTest PASS**, лог build/soil351-final.log. docs_structure_test.py PASS (233 снимка/75 оригиналов/4173 source items). Первый doc_links.py застал незавершённое обновление AUDIT и показал отсутствовавший тогда soil351; после завершения документов проверка повторена. JAR build/libs/gonzotech-0.3.351.jar, SHA-256 `27520c1371015ab6475602ca27c52aa6d36ddbee9b701590195d02bafa766f17`. Авторский выбор баланса закреплён; повторная клиентская приёмка патча не подменяется нативными тестами.

Финальная документационная проверка 0.3.351: doc_links.py PASS, 2236 ссылок, 0 битых; git diff --check PASS. Прежний Windows-адаптер путей/EOL, проверки не ослаблены.


<a id="factory352"></a>
## FACTORY352 — проверка процедурной фабрики

FactoryGameTests: 400 seed геометрии (границы/заглубление, детерминизм, связность с основанием, формы/группа NPC), 40000 выборок долей подстилки и посыпки, размещение по чанкам в прямом/обратном порядке со сравнением блоков, NBT-перезагрузка посередине и после генерации, отсутствие повторных NPC/записей, сторожевой блок за bounding box, реальная команда `/place structure gonzotech:abandoned_factory` и загрузка datapack codec. Тестовые площадки находятся в отдельном GameTest-мире. Автоматический прогон PASS (71/71); клиентская красота эрозии и эмпирическая частота естественной генерации ещё не приняты автором.

Финальный прогон FACTORY352, 03.12.2026: `build runRadiationTest --offline` PASS, **71/71 required tests PASS**, лог build/factory352-final.log. Первый прогон: 70/71, /place отклонял superflat из-за нижнего запаса bounding box; исправлено сравнение реального фундамента с minY, запас box разрешён ниже мира, запись по-прежнему ограничена clip. Командное размещение в ServerLevel теперь использует WORLD_SURFACE вместо отсутствующей WORLD_SURFACE_WG; прежние генераторы сохраняют старый default overload. Финальный лог не содержит ERROR/Unprimed heightmap.

Документационные проверки PASS: docs_structure_test.py (233 снимка, 75 оригиналов, 4173 source items) и doc_links.py (2240 ссылок, 0 битых). Использован прежний Windows-адаптер; архивные EOL нормализованы только в памяти при точном manifest SHA-256, исходные файлы/утверждения тестов не изменены. Прямой запуск без адаптера обнаруживает прежнее CRLF-расхождение OUTDATED_DOC-003_PSYCHE.md. git diff --check PASS. JAR build/libs/gonzotech-0.3.352.jar, SHA-256 `0e816b25ae6ff89d158b304e401eabb0be607c9a4a5859fda8ea47710af8e384`. Тесты подтверждают кодовые/серверные границы, не визуальную приёмку и не бенчмарк массовой генерации обычного мира.

<a id="factory353"></a>
## FACTORY353 — пол, лут и crash-2026-12-03_21.07.11-server.txt

Краш: ArrayIndexOutOfBoundsException (-1, length 513) в LongLinkedOpenHashSet.add из ChunkMap.setChunkUnsaved, вызванного тиком FireBlock. Непосредственный кадр фабрики отсутствует. Нельзя по этому стеку установить производителя повреждения очереди или обвинить Lithium. Добавлен защитный перенос чужих потоков и диагностический стек первого вызова. В latest.log независимо подтверждены предупреждения о неподдерживаемом PostProcessing при /place; для готовых чанков исправлено обновление форм.

FactoryLootGameTests: 4000 seed реальных JSON loot tables, лимиты 8 слитков/3 вида и 1..20 самородков, радий <=5, только Pu242 как редкий отдельный изотоп; сохранение нераскрытой/раскрытой таблицы, загрузка без реролла, опустошение без refill; пространственная корреляция и статистические доли пола, совместимость FactoryVersion=1. Реальный worker отправляет 1000 одинаковых dirty-уведомлений: vanilla set до mailbox не изменяется, main-thread путь немедленный. Существующие FactoryGameTests продолжают проверять chunk order/NBT/население и /place. Build и 75/75 required GameTest PASS; исходный краш в модпаке не воспроизведён и не считается закрытым.


Итог 0.3.353, 03.12.2026: `build runRadiationTest --offline` PASS, **75/75 required GameTest PASS**, лог build/factory353-tests.log. Предупреждение GT-CHUNK-SAVE в этом прогоне намеренно вызвано тестовым worker; это не установление источника пользовательского краша. ERROR и предупреждений Unsupported PostProcessing в финальном прогоне нет. Проверки docs_structure_test.py PASS (233 снимка, 75 оригиналов, 4173 source items), doc_links.py PASS (2242 ссылки, 0 битых), прежний Windows-адаптер без ослабления утверждений. JAR build/libs/gonzotech-0.3.353.jar, SHA-256 `f58afad0539f854ea62a84666e6fa71dc50705f0a87d96fe36cba23a3b1cedf4`. Старые фабрики v1 и уже пустые контейнеры не заполняются задним числом; новое оформление/лут проверять в новых чанках или новым /place. Визуальная приёмка изменений и воспроизведение исходного краша остаются за игровым прогоном.


<a id="alt354"></a>
## ALT354 — нативная проверка ИИ

Новые сценарии: 2000 стартовых карманов (4–6 типов, 1–5 каждого, максимум одна стартовая зарисовка), NBT без реролла/с сохранением дома; оплата ровно одной единицей и восстановление резерва/покупателя; пустой запас/стыд; отсутствие циклов оплаты NPC-дропом; три порции и сохраняемый сон; whitelist противников, 3 урона и исчезновение снаряда; парный обмен через реальные ItemEntity/подбор и смерть без дублирования руки; эффектные/безэффектные зелья и одноразовый персональный гейт зарисовки. Итог: 82/82 required GameTest PASS. Fake ServerPlayer не является двумя подключёнными клиентами; визуал/проходимость сложных руин/массовая нагрузка требуют игровой приёмки.

Промежуточные прогоны ALT354: 79/81, затем 80/81; не прошли видимость при боевом броске и подборе в тесном radiation_empty. Диагностика показала hasLineOfSight=false из-за стенки тестового шаблона. Актёры перенесены на свободную площадку над ним (проверки видимости в runtime не отключались), следующий прогон 81/81 PASS. Пустой Escrow теперь читается только при наличии compound, устранён ERROR ItemStack.parse({}) при десериализации. Добавлена отдельная проверка слияния посылок разных адресатов; финальный итог ниже.

Итог ALT354, 04.12.2026: `build runRadiationTest --offline` PASS, **82/82 required tests PASS**, build/alt354-delivery.log; ERROR в финальном логе нет. Полный JAR build/libs/gonzotech-0.3.354.jar, SHA-256 `f54c9efae5f53bdccb6f7825f11b85ba37737dc70367a21f1aa29ed3ff8da497`. docs_structure_test.py PASS (233 снимка/75 оригиналов/4173 source items), doc_links.py PASS (2249 ссылок/0 битых), прежний Windows-адаптер без изменения архивных файлов/ослабления утверждений. git diff --check PASS. Клиентская анимация/положение бутылки/сон/навигация по сложной руине и два реальных подключённых игрока ещё не приняты; это не нагрузочный бенчмарк. Для игровой проверки домашней области нужны новые жители новой фабрики; старых не перепривязываем по решению автора.


<a id="alt354-accept1"></a>
## Приёмка 0.3.354 — ALT и глотки напитков

`build runRadiationTest --offline`: PASS, **85/85** нативных GameTest, `build/alt354-accept2.log`. Первая компиляция (`alt354-accept.log`) выявила несовместимость Player/ServerPlayer у joinRetaliation; исправлено проверкой серверного типа до вызова. Повторная сборка успешна.

Новый altProvocationDamageWindowAndPersistence проверяет принятый/отклонённый урон, кадры неуязвимости, раздельный счётчик для игроков, окно 600 тиков, сброс после третьего удара, сохранение счётчика/ожидающего ответа и выбор четырёх пьяных голосовых событий. altRetaliationOneShotAndLocalCall использует зарегистрированного ServerPlayer и живых соседей: личный ответ + часть соседей в сфере 16, вне сферы ответа нет, у союзников нет права вызова, повторных бутылок после cooldown нет. altSocialExchangeAndDeathNoLoot сохраняет проверку двух настоящих обменных дропов и проверяет отсутствие дропа кармана/резерва/экипировки при настоящей смерти.

alcoholUsesVanillaSipCadence вызывает ItemStack.onUseTick с реальным LivingEntity-приёмником звука для водки, кружки и ведра: ровно шесть вызовов GENERIC_DRINK за 32 тика, без пищевых частиц. Настоящий finishUsingItem с ServerPlayer возвращает ровно один пустой пузырёк/ведро либо расходует кружку; нет второго списания из нового компонента. 31 событие alt.* зарегистрировано с пустыми звуковыми списками, авторская озвучка ещё не добавлена.

Серверные тесты не подтверждают клиентскую слышимость или положение спрайта: для приёмки нужны глотки всех трёх напитков, обычное удержание бутылки ALT, удар/отход/однократный ответ и отсутствие карманного дропа в игре. Визуальное изменение — обычный CrossedArmsItemLayer вместо пользовательской трансформации головы. Новые дозы/тайминги алкоголя не вводились.

JAR: `build/libs/gonzotech-0.3.354.jar`, SHA-256 `fc6fd412c2e2984175489e99877f1f5f8b88d3d59baeb433a36c95463d5c528a`. Приёмочный one_patch остаётся 0.3.354.

**Документы приёмочной редакции:** portable docs_structure_test PASS (29 живых документов, 233 снимка, 75 оригиналов, 4173 исходных пункта, 69 dispositions); doc_links PASS (2250 ссылок, 0 битых); git diff --check PASS. Адаптер Windows проверяет исходные manifest-хэши до нормализации архивных CRLF, сами архивы не изменены.


<a id="notes355"></a>
## NOTES355 — проверка переходов страниц, зарисовки и вопросика

Нативные GameTest: noteAvailabilityTransitionsPersist проверяет тихую первую базу, переход по времени, отсутствие повторов, CODEC round-trip и чтение прежних сохранений без новых полей, debug forget → повторное открытие. everyPageUsesBookPredicate сравнивает все страницы с общим предикатом книги в пяти состояниях, включая двухматериальный радиационный гейт, туф и all-preview. strangeWritingUnlockAndPotionRules дополнительно проверяет настоящее достижение, один S2C визуал и один список ID38 за два ПКМ; исходные запреты на зелья с эффектами сохраняются. Статистика 2000 детерминированных стартовых карманов проверяет диапазон вокруг 1/6, не более одной зарисовки и прежние 4–6 типов/1–5 единиц. altExchangeCanBeStolenWithoutReplacement выполняет настоящий парный выброс/подбор ServerPlayer и проверяет отсутствие восстановления украденного резерва.

Клиентские NotesUnlockNotification/QuestionMarkParticle компилируются в полной сборке, но серверные тесты не доказывают положение/слои уведомления, тотемный визуал или исчезновение частицы в сборке с неназванным сторонним модом. Для приёмки: уведомление слева при закрытой книге и в инвентаре, достижения/рецепты справа, однократная активация без чата/GUI, вопросик с затуханием без красной вспышки. PNG вопросика не изменяется, провайдер HeartParticle удалён.


**Результат NOTES355:** полная сборка и `runRadiationTest --offline` PASS, 88/88 нативных GameTest (`build/notes355.log`). JAR `build/libs/gonzotech-0.3.355.jar`, SHA-256 `73b31e936718990544fabaa0517b345f47c415cd786796583b2a7a3639b5b8a0`. CURRENT переведён в «реализовано, build/88 тестов PASS; игровая приёмка ожидается». Это не визуальная приёмка всплывающего окна/тотемной анимации/частицы.

**Документальная проверка NOTES355:** portable docs_structure_test PASS (29 живых документов, 233 снимка, 75 неизменных оригиналов, 4173 пункта, 69 dispositions); doc_links PASS (2254 ссылки, 0 битых); git diff --check PASS. Использован прежний Windows-адаптер с проверкой manifest-хэшей архивов, архивные файлы не менялись.


<a id="notes355-toast"></a>
## NOTES355 — приёмочная правка плашки, 05.12.2026

`gradle build --offline` PASS (`build/notes355-toast.log`). JAR `build/libs/gonzotech-0.3.355.jar`, SHA-256 `6209c517566316c10e00e930a228ae1f70676f797eb4c23e724f611488dacc1e`. Авторский PNG проверен: 160×32, RGBA8, все 5120 пикселей совпадают с RGB-образцом после добавления alpha=255. RU/EN строки и ресурс включены в сборку; `git diff --check` PASS. Предыдущие 88/88 GameTest относятся к базе `6ac7cdd2`; повторный серверный прогон для этой чисто клиентской правки не выполнялся. Проверка вида плашки в клиенте (иконка, кириллица, левый край, открытый экран и узкое окно) ожидается; сборка не считается визуальной приёмкой.

Документальные проверки этой правки: структура PASS (233 сохранённых редакции, 29 живых документов, 75 исходников, 4173 source items, 69 dispositions); 2259 ссылок, 0 битых. Логи `build/notes355-toast-docs.log`, `build/notes355-toast-links.log`.


<a id="tel356"></a>
## TEL356 — проверки 0.3.356

Новые native-сценарии ThelyphonusGameTests: 12HP/габариты/ответная цель и spawn без требования темноты с сохранением грунта; 6000 seeded roll лута, нитки1–2 и отсутствие прибора; фактическая загрузка всех10 рецептов, сетки/выходы, перестановка бесформенного рецепта, недопустимость прибора вместо хитина, гейтIII и книжная выдача. Общий прогон и сборка: build/thelyphonus356-tests.log (результат добавляется после завершения).

Текстурная сверка: PNG128×64 RGBA8; левая область64×32 побайтно по декодированным RGBA совпадает с vanilla spider, правая64×64 — с авторским PNG. Генератор модели сохраняет9 кубов/авторские pivots/повороты, UV+64U. Просмотрены нативный PNG, увеличенная карта и независимый CPU-рендер спереди/сзади. Это не игровая приёмка: ходьба/лазание, прозрачные плоскости, текстура в клиенте и фактическая частота естественного спавна ожидают прогона автора.

Результат TEL356: build и runRadiationTest --offline PASS, 91/91 нативных GameTest (build/thelyphonus356-tests2.log). В первом прогоне единственный сбой был в тестовой сцене: отметка удара на нулевом тике совпадала с исходным timestamp HurtByTargetGoal; исправлен tickCount теста, production AI не менялся. Повторный полный прогон прошёл. JAR build/libs/gonzotech-0.3.356.jar, SHA-256 1afa0e40bbd191348ecf2599ed935781e6aceb906788c044d17b242f7d18c3b0. Сборка включает сохранённую пользовательскую текстуру notes_unlocked.png; этот отдельный WIP не включается в коммит TEL356.

Документальные проверки: docs_structure_test PASS (29 живых документов, 233 сохранённые редакции, 75 неизменных оригиналов, 4173 source items, 69 dispositions); doc_links PASS (2272 ссылки, 0 битых). Логи build/thelyphonus356-docs.log и build/thelyphonus356-links.log. Игровая визуальная приёмка модели/UV и наблюдение естественного спавна остаются открытыми.

<a id="tel357"></a>
## TEL356 — проверка правки жвал 0.3.357

gradle build --offline PASS (build/thelyphonus357-build.log). JAR build/libs/gonzotech-0.3.357.jar; SHA-256 859aa213c71d153da751aad63f00c16b79442cd2fd51a5e7340ff3cb61152591. Diff модели содержит только Y=7→9 у двух сегментов 4×4×8, геометрия/UV/повороты остальных частей неизменны. Серверные GameTest повторно не запускались для этой клиентской правки; 91/91 относятся к 0.3.356. Внешний вид требует повторной проверки автором. Пользовательская notes_unlocked.png сохранена и включена в локальную сборку, в коммит правки не входит.

<a id="tel358"></a>
## TEL356 — наземное движение 0.3.358

build + runRadiationTest --offline PASS, 92/92 GameTest; лог build/thelyphonus358-tests2.log. Новый native-сценарий thelyphonusUsesGroundPathsAndJumps использует отдельную область 9×8×9: проверяет наземную навигацию, невозможность включить climbing, STEP_HEIGHT меньше 1, настоящий подъём моба прыжком на одноблочную площадку за 60 тиков, недостижимость цели за трёхблочной стеной. JAR build/libs/gonzotech-0.3.358.jar, SHA-256 e655891a4d8f1079510f2598f47d05b6e6f5b408cdc072c03d9ac15b88fb6bf5. Ручная игровая проверка движения ожидается. 0.3.357 модель принята автором; серверные тесты не подменяют эту приёмку. Пользовательская notes_unlocked.png включена в локальный JAR, в коммит пакета не включается.

<a id="craft358"></a>
## CRAFT358 — аудит структуры крафтов 0.3.358, 10.12.2026

**Область:** исходники на базе fa4aadaa; runtime не изменён. 802 recipe JSON: 454 обычных верстачных рецепта (281 shaped + 173 shapeless), 328 печных (142 smelting + 141 blasting + 45 smoking), 12 stonecutting и 8 динамических сериализаторов GT. 454 записи дают 368 различных выходов; варианты металла считаются разными рецептами. Рецепты мира/datapack, CraftTweaker из run/scripts, сторонние моды и способы получения через торговлю/лут не подменяют исходники мода в этом анализе.

**Метод:** граф обычных shaped/shapeless рецептов GT плюс vanilla 1.21.4 из локального client.jar. D=1+max глубин входов; для альтернатив и вариантов тегов берётся минимальная доступная глубина. Машинный/печной/камнерезный выход и неизвестный графу источник — граница глубины 0; это не доказательство его достижимости в survival. Для результатов пресса/химзавода/литографии заданы проверенные явные границы. Пшеница, слизь и порох помечены добываемыми ресурсами, чтобы обратная распаковка не создала ложную бесконечную цепь. Получение палки из бамбука учитывается как крафт, случайный дроп палок не используется. Нет неразрешённых ingredient-тегов и бесконечных результатов в GT-строках. Пакетные количества, время/энергия/стоимость не оцениваются. Длиннейший произвольно выбранный альтернативный путь не выдаётся за обязательную глубину. Обзор не доказывает достижимость всех ресурсных листьев и не учитывает полный процесс до границы станка.

Старые расходуемые GT-станки в текущих обычных рецептах — first_electric_furnace и second_grinder; также исключены ванильные производственные рабочие блоки, например furnace. Трубы/узлы/обшивки остаются компонентами. В скобках раскрываются только расходуемые станки; постройка оборудования для производства входов никогда не прибавляется.

**Основной результат по решению автора — только сборки GT:** 451 из 454 записей укладываются в 1–4, три варианта chip_soup имеют 5. Распределение: 1→266, 2→136, 3→31, 4→18, 5→3. **Справочно с раскрытием vanilla:** 417 записей имеют 1–4, 37 записей / 31 выход — 5–8; эти 37 не считаются нарушениями основной метрики. Распределение полного графа: 1→207, 2→133, 3→50, 4→27, 5→20, 6→11, 7→3, 8→3. Сравнение с будущими эпохами V+ невозможно: полные цепочки ещё не реализованы. Все 454 обычных рецепта помещаются в 3×3 (shapeless не более9 ингредиентов).

| Рецепт | Основная глубина GT D(D*) | Справочно GT + vanilla |
|---|---:|---:|
| [first_accumulator](../src/main/resources/data/gonzotech/recipe/first_accumulator.json) | 2 | 2 |
| [first_item_node](../src/main/resources/data/gonzotech/recipe/first_item_node.json) | 2 | 5 |
| [logic_module](../src/main/resources/data/gonzotech/recipe/logic_module.json) | 1 | 4 |
| [transistor](../src/main/resources/data/gonzotech/recipe/transistor.json) | 2 | 5 |
| [chip_blank](../src/main/resources/data/gonzotech/recipe/chip_blank.json) | 3 | 6 |
| [chip_blanky](../src/main/resources/data/gonzotech/recipe/chip_blanky.json) | 4 | 7 |
| [chip_soup](../src/main/resources/data/gonzotech/recipe/chip_soup.json) | 5 | 8 |
| [motherboard](../src/main/resources/data/gonzotech/recipe/motherboard.json) | 3 | 6 |
| [telifon](../src/main/resources/data/gonzotech/recipe/telifon.json) | 4 | 7 |
| [third_uranium_reactor_control_panel](../src/main/resources/data/gonzotech/recipe/third_uranium_reactor_control_panel.json) | 4 | 7 |
| [third_air_cleaner](../src/main/resources/data/gonzotech/recipe/third_air_cleaner.json) | 4 | 5 |
| [third_grinder](../src/main/resources/data/gonzotech/recipe/third_grinder.json) | 3(4) | 3 |
| [second_nuclear_firebox](../src/main/resources/data/gonzotech/recipe/second_nuclear_firebox.json) | 2 | 2 |

Особенно показательная ветка только GT: logic_module(1) → transistor(2) → chip_blank(3) → chip_blanky(4) → chip_soup(5). Если раскрыть ваниль: бамбук → палка(1) → редстоун-факел(2) → компаратор(3) → logic_module(4) → transistor(5) → chip_blank(6) → chip_blanky(7) → chip_soup(8). Таким образом «все нынешние рецепты 1–4» не подтверждается даже в мягком варианте подсчёта. Литограф не добавляется к этой цепочке, а его готовые chip_1/2/3 становятся новой производственной границей.

**Проверка идеи.** В recipe JSON нет выхода chip_1/2/3. SiliconFactoryBlockEntity принимает CHIP_SOUP и выполняет травление/фотолитографию/вулканизацию; три готовых чипа выдаёт outputItem. motherboard.json использует три готовых чипа, энергомодули, транзистор, резину и целлулоид — это сборка устройства, не печать чипа из сырья. PressRecipes выпускает пластины, провода и ядра; ChemicalPlantRecipes выпускает полимеры. Катушка/индуктивный модуль/электромотор и улучшение гриндера — осмысленные сборки функциональных частей. Экранированный провод оборачивается экраном и резиной. Все 8 динамических рецептов просмотрены в AlloyEquipmentRecipe/AlloyGreatswordRecipe/HeatExchangerCellRecipe: они собирают снаряжение/теплоячейку из уже полученного custom_alloy с сохранением состава; их нельзя объявить отсутствующими по пустому JSON. Их глубина не включена в статистику 454.

**Спорные места по смыслу, а не по цене:** photoresist (хромовая пыль + цианат натрия + костная мука); porcelain (шихта → сразу готовый блок); transistor (готовые ядро/пластина — достаточная активная часть или лишь материал?); sedative и rad_absorbent (ручная смесь или полноценный препарат?). Это вопросы границы условности, не доказанные ошибки и не утверждённые задания перенести их в химзавод. Заготовка/основа/суп-набор — ещё не отпечатанный чип; сам факт их крафта не нарушает запрет печати. Пылевые сплавы дают смесь для последующей плавки, а не готовый слиток. Старый архив EPOCH3-LITHOGRAPHY-PLAN-2026-09-26 прямо называет transistor дискретным элементом и logic_module сборочным промежуточным компонентом; новая памятка не даёт разрешения молча пересмотреть эти роли.

Все записи выше 4 в варианте GT + vanilla:

- `gonzotech:chip_soup`: 8
- `gonzotech:chip_soup_from_gold_wire`: 8
- `gonzotech:chip_soup_from_silver_wire`: 8
- `gonzotech:chip_blanky`: 7
- `gonzotech:telifon`: 7
- `gonzotech:third_uranium_reactor_control_panel`: 7
- `gonzotech:chip_blank`: 6
- `gonzotech:dosimeter`: 6
- `gonzotech:motherboard`: 6
- `gonzotech:third_item_node`: 6
- `gonzotech:third_pcfsoz`: 6
- `gonzotech:third_silicon_factory`: 6
- `gonzotech:third_silicon_factory_from_copper_wire`: 6
- `gonzotech:third_silicon_factory_from_gold_wire`: 6
- `gonzotech:third_silicon_factory_from_silver_wire`: 6
- `gonzotech:third_sticky_lead_piston`: 6
- `gonzotech:third_universal_node`: 6
- `gonzotech:canister`: 5
- `gonzotech:canister_from_stainless_steel`: 5
- `gonzotech:dust_meter`: 5
- `gonzotech:first_item_node`: 5
- `gonzotech:first_universal_node`: 5
- `gonzotech:second_item_node`: 5
- `gonzotech:second_universal_node`: 5
- `gonzotech:third_air_cleaner`: 5
- `gonzotech:third_air_filter`: 5
- `gonzotech:third_chemical_plant`: 5
- `gonzotech:third_distiller`: 5
- `gonzotech:third_fermentation_vat`: 5
- `gonzotech:third_filler`: 5
- `gonzotech:third_item_pipe`: 5
- `gonzotech:third_lead_piston`: 5
- `gonzotech:third_rectifier`: 5
- `gonzotech:third_uranium_reactor_valve`: 5
- `gonzotech:third_wort_kettle`: 5
- `gonzotech:transistor`: 5
- `gonzotech:uv_meter`: 5

**Воспроизведение:** [скрипт](../audit/craft_depth358.py), [полный JSON с цепочками и SHA-256 исходных данных](../audit/reports/craft358/depths.json). Запуск: python audit/craft_depth358.py <repo> <minecraft_1.21.4_client.jar> <report.json>. Скрипт только читает рецепты и пишет указанный отчёт; это анализ зависимостей, не изменение gameplay и не GameTest. Для кода/ресурсов сохраняется прежний результат 92/92 версии 0.3.358; новый запуск игры для документационного прохода не нужен.

Уточнение метрики принято: нормативные значения JSON — gt_only_depth и gt_expanded_depth, цепочки — gt_chain и gt_expanded_chain. Параметры depth/expanded_depth оставлены только для справочного варианта с ванилью. Реальный пример звёздочки: third_grinder = **3(4)** по основной методике; скобки не включают ванильные крафты. Это статическое исследование исходников, не оценка стоимости или времени игры.

CRAFT358, итоговая проверка 10.12.2026: повторный запуск audit/craft_depth358.py воспроизвёл JSON-отчёт без различий. docs_structure_test.py PASS (29 живых документов, 233 снимка, 75 оригиналов, 4173 исходных пункта, 69 dispositions); doc_links.py PASS (2296 ссылок, 0 битых). Применён прежний Windows-адаптер с проверкой manifest-хэшей, архивные файлы не изменялись. Логи: build/craft358-analysis.log, build/craft358-docs.log, build/craft358-links.log. git diff --check PASS. Сборка и GameTest заново не запускались: игровые исходники и рецепты в этом проходе не менялись.

<a id="craft359"></a>
## CRAFT359 — нативные рецепты и read-only разбор воды, 0.3.359

`build runRadiationTest --offline` PASS, **93/93 required GameTest PASS**, build/craft359-tests.log. Новый Crafting359GameTests проверяет серверную загрузку всех девяти JSON, реальный подбор рецепта без перехвата чужим крафтом, результат/количество, физический III-gate и книжный список. Дополнительно: кислота возвращает одно пустое ведро, вода её не заменяет, крафт батарейки не создаёт заряд. Старые проверки страниц/серверных механик также прошли. Это не клиентская визуальная приёмка/не два подключённых клиента.

Повторный статический анализ audit/craft_depth358.py: 811 JSON/463 обычных крафта, новые девять D=1..4; прежний суп-набор остаётся5. [Срез новых цепочек](../audit/reports/craft359/recipes.json); полный локальный результат build/craft359-depths.json, лог build/craft359-depths.log. Процентная палитра прямых пластин12:6:2 проверена по сеткам, не включает вложенную металлосмету.

Итоговый JAR build/libs/gonzotech-0.3.359.jar; SHA-256 `8eccdabae2d8d7971e7064fd94a124a9dcc57a4663b569582ef50544a6d340e9`. Пользовательская notes_unlocked.png включена в локальную сборку как актуальный ресурс, но не редактировалась и исключена из коммита пакета.

WATER359: просмотрены реализации всех WaterSink/HotWaterSink, обычные/горячие буферы, реакторный runtime, парогенератор/турбина, канистра/тара и соседние алкогольные машины. [Таблица](MACHINES.md#water359) описывает фактические поля/операции; найденные особенности наполнителя и солепереноса отмечены, не исправлены. Новых температурных тестов нет, поскольку температурного runtime не добавлено. Сверены архивные EPOCH3-BASE, EPOCH3-BRAINSTORM, PIATILETOKA: старые будущие химреактор/общие жидкостные свойства не выдаются за текущую реализацию; прежняя lithium-идея заменена прямым поручением никель/сталь для новых рецептов.

CRAFT359, финальный прогон после смысловой ревизии карты (микроконтроллер chip_3): build +93/93required GameTest PASS, build/craft359-final-tests.log, ERROR в логе нет. Первый прогон также93/93. Глубины пересчитаны по окончательным JSON, максимум новых рецептов4. Проверки документации: docs_structure_test PASS (29 профилей/233 снимка/75 оригиналов/4173 исходных пункта/69 dispositions), doc_links PASS (2347 ссылок/0 битых); прежний Windows-адаптер без изменений архивов. git diff --check PASS.
