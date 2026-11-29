# Предметная радиация — действующая спецификация

**Сверено с кодом 27.10.2026, runtime 0.3.318.** D-RAD2: единый предметный обработчик, подавление наведённой обратной связи через чанк, приём −0,13% на каждый mZt. Свинец ×0,2 ослабляет внутреннюю предметную передачу и, по уточнению HUD-RAD-001, входящий фон чанка до проверки порога. Хранение/перенос внешней дозы сохраняет основу c15083f и RAD-001. Предыдущие заменённые формулировки сохранены дословно в [HISTORY](HISTORY.md#v-0-3-318).

Действующая спецификация. История — [HISTORY](HISTORY.md); мир/доза — [RAD_WORLD](RAD_WORLD.md); правила — [RULES](RULES.md). Происхождение реализации: исходные отчёты автора сохранены в архиве.

## 1. Что изменилось

- Динамические **наведённая эмиссия одного предмета и время последнего расчёта** живут вне NBT/data components ItemStack. Они не участвуют в ванильном сравнении компонентов, не требуют последующего flush в предмет и не меняют количество предметов.
- `ExternalRadiation` хранит `Dose(rate, tick)` по экземплярам ItemStack в слабых картах `VIEWS` и `CONTENTS` (вторая — груз щипцов/ковша). Это runtime-состояние с адаптерами копирования/переноса и сохранением у владельцев, **не самостоятельный список источников мира**.
- В коде больше нет `RadDoseIndex`, `RadReequipGate` и `ItemInHandRendererMixin`. Нет прежних quiet-окон записи, held-cache/отложенного flush и радиационного обрезания количества. `RadiationClickWatch` также не является действующим механизмом.
- Радиоактивность рисуется отдельной paint-only панелью. Обычный `RadTooltip` добавляет только токсичность. Панель, сетевой fence и снимки не записывают дозу в ItemStack и не исправляют инвентарь.
- Природные пресеты, экранирование, ядро роста/спада, лекарства и шкала игрока остаются отдельными механизмами. Новый способ хранения не означает автоматически нового игрового баланса.

Источники: [ExternalRadiation](../src/main/java/com/gonzotech/radiation/engine/ExternalRadiation.java), [ItemRadioactivity](../src/main/java/com/gonzotech/radiation/ItemRadioactivity.java), [список миксинов](../src/main/resources/gonzotech.mixins.json).

## 2. Перенос: значение на предмет, не сумма стопки

Пусть `a`, `b` — наведённые эмиссии **одного** предмета, `n`, `k` — количества. При объединении:

```text
merged = (a × n + b × k) / (n + k)
```

Сохраняется `rate × count` переносимого материала, а не сумма двух per-item значений. Например, 8 предметов по 2 mZt/s + 8 по 6 mZt/s → 16 по 4 mZt/s (полная наведённая эмиссия 64 mZt/s). При split обе части наследуют per-item rate исходной стопки. Рост/спад радиации и создание нового материала — отдельные операции, не нарушение этого инварианта переноса.

- `copy` переносит внешний rate/tick и состояние груза; `copyTree` сопоставляет вложенные слоты до глубины 4. Миксин ItemStack.copy обслуживает стандартную цепочку копирования/разделения.
- `ExternalRadiation.merge(destination, source, added)` вызывается **до** увеличения количества назначения; tick берётся как максимум двух времён. Этот метод сам не потребляет и не создаёт предметы.
- Новый продукт рецепта по умолчанию имеет induced = 0 (его природная эмиссия при этом никуда не исчезает). При добавлении чистого продукта к существующему выходу `dilute` разбавляет наведёнку по той же взвешенной формуле. Это не правило «вся радиация сырья переходит в продукт».
- Разные новые внешние значения наведёнки больше не мешают обычному стакингу. Все **остальные** ограничения ванильного сравнения предмета/компонентов сохраняются.
- `DoseMath.finite` отбрасывает неположительные/нефинитные значения. Порог очистки 1 mZt применяется в `ItemRadioactivity.setInduced`; не следует подменять им взвешенное усреднение в `DoseMath`.

**Покрытие 333/CRIT-2:** отдельный зарегистрированный SidedInvWrapper-hook добавлен к обычному InvWrapper; headless-регрессия проходит; авторская приёмка334 закрыла CRIT-2, без заявления нового native-прогона здесь. Это не универсальная гарантия для любого стороннего handler.

Адаптеры охватывают стандартные copy, Inventory, Hopper, SimpleContainer, Slot.safeInsert, ItemStackHandler (с учётом simulate), InvWrapper и SidedInvWrapper, объединение ItemEntity и BundleContents.Mutable; есть явные вызовы в станках, печах, маршрутизации и носителях GonzoTech. Это **не** гарантия для любого стороннего способа пересоздания предметов.

Источники: [DoseMath](../src/main/java/com/gonzotech/radiation/engine/DoseMath.java), [ExternalRadiation](../src/main/java/com/gonzotech/radiation/engine/ExternalRadiation.java), [ItemRadiationCopyMixin](../src/main/java/com/gonzotech/mixin/ItemRadiationCopyMixin.java), [BundleRadiationTransferMixin](../src/main/java/com/gonzotech/mixin/BundleRadiationTransferMixin.java).

## 3. Сохранение у владельца, не в item codec

`RadiationOwners` пишет sidecar **`GonzoItemRadiationV2`** в сохраняемые данные владельца. Поддержаны инвентарь и эндер-сундук игрока, PetBowl, владельцы `Container`, ItemEntity, ItemFrame и экипировка LivingEntity. Используются стабильные индексы слотов и проверка **Item id + count** при восстановлении; это не проверка полного произвольного набора компонентов.

Запись слота содержит `Slot`, `Item`, `Count`, `Rate`, `Tick`; при необходимости — вложенные `Contents` до глубины 4 и `CargoRate`/`CargoTick` для груза носителя. `RadiationOwners.children` включает пустые слоты CONTAINER, чтобы их адреса не смещались, и содержимое BUNDLE_CONTENTS; для ItemContainerContents есть accessor к реальным слотам. В активном проходе тот же стабильный обход используется `RadiationCluster`; `RadSources.contentsOf` обслуживает суммарное отображение и пассивные операции. Сохранение владельца переживает выгрузку/загрузку без добавления дозы в сериализованный ItemStack.

- BlockEntity hook: `saveWithFullMetadata` / `loadWithComponents`. `saveToItem`/`saveCustomOnly` не должны вкладывать этот sidecar в предмет.
- Entity hook: `saveWithoutId` / `load`; игрок включает и ender inventory.
- Слабые карты сами по себе не являются дисковым хранилищем. Произвольный non-Container `IItemHandler` или собственный сторонний item codec требует адаптера владельца/переноса.
- Старые item-NBT значения **не мигрируют, не читаются как новая наведёнка и автоматически не очищаются**. Различающиеся legacy-компоненты всё ещё могут мешать ванильному стакингу. Проверка новой архитектуры проводится на свежих предметах; мира пользователя этот документ не изменяет.
- Щипцы/ковш по-прежнему хранят вид/количество содержимого, а не полный произвольный набор его компонентов. Внешний перенос дозы не является переделкой общего формата их груза.

Источники: [RadiationOwners](../src/main/java/com/gonzotech/radiation/engine/RadiationOwners.java), [BlockEntityRadiationSaveMixin](../src/main/java/com/gonzotech/mixin/BlockEntityRadiationSaveMixin.java), [EntityRadiationSaveMixin](../src/main/java/com/gonzotech/mixin/EntityRadiationSaveMixin.java), [ContainerContentsRadiationMixin](../src/main/java/com/gonzotech/mixin/ContainerContentsRadiationMixin.java).

## 4. Меню и креатив

`MenuDoseTransaction` оборачивает **серверный** `AbstractContainerMenu.clicked`: снимает прежние партии и согласует результат по объектам/происхождению копий, затем по доступному материалу. В QUICK_CRAFT старая партия целевого слота резервируется отдельно от добавленного материала. Bundle/носители сообщают custom transfer, чтобы общий reconcile не считал их операцию второй раз. Это учёт **внешней дозы**, не замена vanilla click/count logic; обрезания излишка как «лечения дюпа» нет.

`CreativeRadiationBridge` использует только серверу известные партии. Образец из каталога — новый чистый материал, а не клиентский источник наведёнки. Для cursor metadata принимаются только ограниченные count 0…64 и fingerprint, **не переданная клиентом доза**. Приоритет сопоставления — идентичность объекта, прежний слот, перенос доступной партии.

Ванильный creative-пакет не сообщает намерение при перестановке двух полностью одинаковых по item/components/count стопок с разной внешней дозой. В этом неоднозначном случае нельзя обещать индивидуальную историю каждой стопки; сохранение совокупной эмиссии и количества не доказывает такую идентичность. Старый открытый creative-сценарий из истории дюпа не объявляется автоматически закрытым игровым тестом.

Источники: [MenuDoseTransaction](../src/main/java/com/gonzotech/radiation/engine/MenuDoseTransaction.java), [CreativeRadiationBridge](../src/main/java/com/gonzotech/radiation/engine/CreativeRadiationBridge.java), [MenuRadiationTransferMixin](../src/main/java/com/gonzotech/mixin/MenuRadiationTransferMixin.java).

## 5. Сеть и отдельная панель

`RadiationViewNetwork` передаёт S2C `item_radiation_view`: menu, state, ack и списки inventory/slots плюс carried, с `slot`/`fingerprint`/`rate`. Здесь `Entry.rate` — **полная deep-эмиссия стопки** (`RadSources.emissionDeep`), включая природную эмиссию и count, не чистая per-item наведёнка из ExternalRadiation. C2S `item_radiation_fence` несёт menu, sequence, begin и cursor count/fingerprint. Это согласование отображения и происхождения серверных партий, а не клиентское управление дозой.

- Снимок проверяется сразу при смене menu/state/ack, иначе раз в 5 тиков; одинаковые снимки повторно не отправляются. Лимит списка — 1024 слота. При logout/остановке сервера состояние очищается.
- `RadiationPanel` ставит fence вокруг мыши/клавиатуры; незакрытый жест закрывается в ClientTick.Post. До актуального ack, совпадения menu/state и fingerprint слота панель не рисуется: неизвестное значение не означает положительную радиоактивность. Плейсхолдер «…» удалён, поэтому взаимодействие с чистым предметом не создаёт вспышку окна. Подтверждённое положительное значение возвращается после снимка; без подтверждения цифра не удерживается. Для creative state-проверка отличается от обычного меню; образцы каталога показывают природную эмиссию.
- Панель находится над tooltip, при нехватке места — под ним, с ограничением границ экрана. Геометрия в логических GUI-пикселях: ширина `font.width(label)+12`, высота `font.lineHeight+10`, текст `(x+4,y+6)`. Начальный x совпадает с внешним краем основного tooltip (`tooltipTextX−4`), между рамками 3 px. Снаружи тёмный фон `#F0100010` со срезанными углами; кромка внутри на 1 px: верх/лево `#CCE82C`, низ/право `#8AA51D`. Проверка 1×-образца: рамка 160×19 для строки шириной 148 px. У подтверждённой эмиссии < 1 nZt/s панели нет. Вне сопоставленного слота/для образца возможен fallback `RadSources.emissionDeep`, а не универсальная серверная синхронизация произвольного tooltip.
- Подпись «Радиоактивность:», число/единица — `#CEEB2D`; форматтер `GtUnits.zt`, суффикс **`/s`**, не `/t`. Токсичность остаётся строкой стандартного tooltip (`RadTooltip`), цвет/формат — `GtUnits.tx`.
- Панель предмета и приборная визуализация частиц — разные каналы. [План/реализация частиц](archive/legacy-0.3.311/RADIATION-VISUAL-PLAN-2026-09-25.md) не описывает этот slot snapshot.

Источники: [RadiationViewNetwork](../src/main/java/com/gonzotech/radiation/engine/RadiationViewNetwork.java), [RadiationPanel](../src/main/java/com/gonzotech/radiation/client/RadiationPanel.java), [RadTooltip](../src/main/java/com/gonzotech/radiation/client/RadTooltip.java), [GtUnits](../src/main/java/com/gonzotech/core/text/GtUnits.java).

## 6. Актуальное математическое ядро

Внутренние rates — **nZt/s**; `1 mZt = 10⁶ nZt`, `1 Zt = 10⁹ nZt`. Основной шаг — 20 игровых тиков (1 игровая секунда при обычных 20 TPS); `/tick rate 200` ускоряет шаги по реальному времени, но не меняет суффикс единиц.

| Параметр ItemRadioactivity | Значение |
|---|---|
| `GROWTH` | 1.25 |
| `INDUCED_CAP` | 5 Zt на предмет |
| `UPTAKE_COST` | 0.0013 на каждый mZt текущей наведёнки |
| `SELF_DISCHARGE` | 0.25 |
| `DISCHARGE_ANCHOR` | 33 mZt |
| `CLEANUP_FLOOR` | 1 mZt |
| `INDUCED_REEMIT` | 0.75 только в передаче наведёнка → другой предмет |

Для текущего per-item `L` и локального источника `sourceNzt`:

```text
target = clamp(sourceNzt − intrinsicPerItem, 0, 5 Zt)
seeded = max(L, 1 mZt)
uptake = (1 − 0.0013) ^ (seeded / 1 mZt)
discharge(x) = x × (1 − 0.25 × tanh(x / 33 mZt))
```

При источнике, `target ≥ 1 mZt`, положительном factor и `L ≤ target`:

```text
next = discharge(min(seeded + seeded × 0.25 × (1 − seeded / target) × factor × uptake, target))
```

При `L > target` либо отсутствии пригодного источника применяется саморазряд текущего `L`. Значения ниже 1 mZt очищаются. Каждый mZt снимает 0,13% **оставшегося** приёма: геометрический множитель, не вычитание процентных пунктов. Существующий мягкий закон `tanh` сохранён; отдельная новая логарифмическая формула не вводилась.

### Единый проход физического владельца

`RadiationCluster` сначала фиксирует per-item источники всего кластера, затем обновляет внешние rate/tick. Сила кандидата — `presetPerItem + inducedPerItem`; при равенстве выбирается больший передаваемый уровень. После выбора передаётся `presetPerItem + 0.75 × inducedPerItem`. **Ни count, ни число одинаковых источников не усиливают выбранного кандидата.** Prefix/suffix-максимумы дают линейный проход O(S) по доступным вложенным слотам, без перебора S² пар и без разворачивания каждой стопки в 64 объекта.

Собственный предмет исключается по идентичности. Оболочка также исключает своё содержимое из источников для себя (включая груз носителя); остальные вложенные слоты могут облучать друг друга и предметы снаружи упаковки. Два свежих одинаковых природных предмета не наводят друг другу радиацию: `source − intrinsic = 0`. Равная наведёнка не удерживается взаимно благодаря ×0,75 и саморазряду. Источник одного предмета не изменяется от порядка обхода слотов в текущем проходе.

Поддержанные физические кластеры: 41 слот инвентаря игрока, Container BE (в том числе станки), PetBowl, две соединённые половины обычного сундука, ItemEntity, ItemFrame, экипировка LivingEntity (включая armor stand), сущности Container. Открытие меню не объединяет сундук с игроком. Курсор и эндер-хранилище не добавлены в физический кластер игрока; сохранение ender sidecar само по себе не делает его источником.

CONTAINER/BUNDLE_CONTENTS теперь получают активное наведённое облучение через тот же обработчик, глубина ≤4; предметы упаковки и содержимого суммируются один раз. Щипцы/ковш сохраняют коэффициент груза ×0,6 и внешний cargo sidecar. Их формат хранения предметов не переделан. В свинцовом ящике выбранный предметный источник умножается на **0,2**; коэффициент выхода в чанк **0,2** применяется отдельно. Природные пресеты не затухают.

Второй кандидат — фон чанка, сначала умноженный на коэффициент владельца: **×1 для обычного кластера, ×0,2 для свинцового ящика**. Только результат **строго >30 mZt/s** допускается как входящий источник; `Step.chunkSource` показывает этот принятый ослабленный фон, иначе 0. Поэтому в свинце внешние 100 mZt/s→20 mZt/s и 150 mZt/s→30 mZt/s не дают наведёнки от чанка, внешнее >150 mZt/s проходит. Коэффициент применяется один раз, включая вложения, не повторно на каждой глубине. Затем берётся максимум принятого фона и передаваемой силы одного чужого предмета; из него вычитается собственная природная эмиссия цели. Более холодный источник не нагревает более горячий предмет. **F контура не уменьшает входящий фон**: это отдельный односторонний экран, не свинцовый коэффициент владельца. Прямые 5%→игрок и исходящие формулы не изменены.

Игрок обновляется раз в 20 игровых тиков. Остальные владельцы — по загруженным ticking-чанкам, распределённым на 20 фаз; меню и присутствие игрока в конкретном чанке не нужны. Неактивные/выгруженные чанки не симулируются и не загружаются принудительно. При возобновлении пропущенные интервалы считаются пассивным спадом (до 1024 итераций), не историческим активным заражением. Двойной сундук привязан к канонической половине по BlockPos; учитываются обе загруженные активные половины, выход идёт из позиции канонической. При недоступной соседней половине обрабатывается только доступная.

Сам проход не меняет item/count/components; изменение внешнего состояния помечает BE для сохранения. Произвольный non-Container IItemHandler и нестандартное хранилище стороннего мода всё ещё требуют адаптера владельца — общий расчёт не обнаруживает неизвестный формат автоматически.

Полная эмиссия панели/дозы — сумма `(preset + induced) × count` с экранами носителей. **Жёсткое плато 10 mZt и старый item-порог 100 nZt не действуют.** Отдельный `DOSE_CLEAR_FLOOR = 100 nZt/s` восстановления шкалы игрока сохранён.

Источники: [RadiationCluster](../src/main/java/com/gonzotech/radiation/engine/RadiationCluster.java), [ItemRadioactivity](../src/main/java/com/gonzotech/radiation/ItemRadioactivity.java), [RadiationSystem](../src/main/java/com/gonzotech/radiation/RadiationSystem.java).

## 7. Потоки игрок/предметы → чанк

Пусть `C` — contamination (без природного baseline), `P` — сумма природной эмиссии кластера с count и экранами, `Lmax` — сильнейшая **единичная** наведёнка с экраном носителя, `F` — фактор контура. Согласованная цель `T = P + Lmax`: природная часть сохраняет количество, наведённая не получает множителя 64/числа слотов. Доза/панель остаются полной суммой. Понятия «сильнейшая стопка» в расчёте больше нет.

| Источник | Вклад в contamination |
|---|---|
| Инвентарь игрока | `0.01 × 0.95 × F × max(T − C, 0)` |
| Обычный контейнер, экипировка, конечный ItemEntity/ItemFrame | `0.01 × F × max(T − C, 0)` |
| Свинцовый ящик | `0.01 × max(0.2 × T × F − C, 0)` |
| Радиоактивный BlockItem на полу/в рамке | Прежняя placed-like цель `blockEmission × count × F`, отдельная сходимость ChunkRadiationData |

Сумма обычных вкладов мировых кластеров за скан ограничена оставшейся разницей до максимальной их цели: даже сотни контейнеров не должны одним шагом перескочить выше всех источников и создать обратный разгон. Природные поставленные блоки и placed-like BlockItem используют прежний отдельный путь. Контур ограничивает выход; уже заражённый чанк продолжает воздействовать внутрь.

Доза игрока складывается из полной эмиссии собственного инвентаря, 0.1 полного фона чанка и `Containment.insideDose`: с 0.3.317 **5% полной эмиссии физических источников общей закрытой полости**, не только поставленных блоков. Затем прежние psyche multiplier, hazmat и абсорбция дозы. Собственный инвентарь исключён из room scan; F не уменьшает direct exposure. Приращение шкалы и перенос в contamination — разные расчёты; не следует применять ×0.75 ко всей дозе игрока.

Лекарства не переработаны этим движком: прямое снятие текущей дозы у ДТПА/Пентасина не тождественно `RadCleanse`; абсорбция предотвращает входящую дозу. Очищенная `RadCleanse`/естественным спадом доза обрабатывается отдельным путём передачи в чанк с потолком 100 mZt. [Таблица лекарств и подробности](RAD_WORLD.md).

Источник: [RadiationSystem](../src/main/java/com/gonzotech/radiation/RadiationSystem.java), методы `onPlayerTick`, `scanContainersInto`, `scanDroppedItemsInto`, `transferTowardChunk`; [ChunkRadiationData](../src/main/java/com/gonzotech/radiation/ChunkRadiationData.java).

## 8. Проверки и честные границы доказательств

[RadiationGameTests](../src/main/java/com/gonzotech/radiation/engine/RadiationGameTests.java) сохраняют проверки переноса/меню/creative, owner persistence, труб и резерва Плотника. Для общего движка добавлены регрессии одинаковых 1/30 источников, count/order-независимости, отсутствия самооблучения пресетов, активных вложений, изоляции владельцев, свинца, входящего чанка и замкнутой обратной связи (5000 шагов, 1/41 слот × 1/64 предмета). Отдельно проверяются скрытие неизвестной панели и реальное расписание закрытого сундука/стойки без GUI.

Запуск: `gradle build runRadiationTest --offline --no-configuration-cache`, JDK 21, каталог `run-radiation-merge-tests-311`. Результаты текущего прогона — [AUDIT](AUDIT.md); ручная приёмка интерфейса, быстрых ЛКМ/ПКМ/Q, `/tick rate 200` и перезахода не заменяется серверными тестами. RAD-001 и D-RAD2 не объявлены закрытыми авторским игровым вердиктом.

Финальный прогон 0.3.314: **23/23 GameTests + build PASS**, включая двойной сундук и сохранение внешней дозы после активной обработки; обычный build с configuration cache также PASS. Подробные границы — AUDIT.

Независимый audit-прогон 0.3.315: **77 PASS / 0 SKIP / 0 FAIL**, Java 21 + ECJ, Pillow. Новый [radiation_engine_test.py](../audit/radiation_engine_test.py) компилирует неизменённые ItemRadioactivity/RadiationCluster/ExternalRadiation/RadiationCopies/DoseMath/RadUnits/CarrierItem/ContainerContentsAccess; children и чистые фрагменты RadiationSystem извлекаются дословно. 11 поведенческих групп: текущая формула/единицы, взвешенный перенос, источник без count, snapshot/order/self/subtree, активные вложения без двойного decay, свинец/чанк, cargo, copy isolation, catchup, потоки и 5000-шаговая петля. 11/11 временных мутаций реализации отвергнуты.

Source-контракты отдельно держат подключение копий, владельцев, расписания и полей trace. Item/preset/material/component/transaction границы harness используют маленькую тестовую модель: это не Minecraft API, не проверка реальных codecs, owner-save, регистрации events или применения Mixins. Авторские 23 GameTests здесь не повторены; ручная приёмка всё ещё нужна. Параметры/движок/счётчики предметов не менялись. [Полная предыдущая редакция с прежними baseline](archive/editions/0.3.315/OUTDATED_D-AUD1_RAD_ITEMS.md); подробный разбор пинов — AUDIT/HISTORY.

## История предметной системы

0.3.249/268/298 — развитие ядра, не новая очередь; 0.3.294 — прежний RadDoseIndex; 0.3.300–301 — прежний anti-bob. 0.3.311 (`c15083f`) заменяет эту архитектуру внешним движком/owner sidecar. `42730c3` сверяет документы; следующий docs-only шаг переносит эту спецификацию сюда без изменения runtime. Полный лог — [HISTORY](HISTORY.md).

Уточнение границы обхода 0.3.314: глубина 4 ограничивает дерево вложенных контейнеров; груз щипцов/ковша остаётся частью собственной эмиссии носителя даже на этой глубине и обрабатывается отдельным листом. Временные отметки чанков удаляются на ChunkEvent.Unload, без повторного полного обхода карты при каждом скане больших наборов чанков.


### Независимость вложений при копировании

Ванильный ItemStack.copy может переиспользовать неизменяемое значение CONTAINER/BUNDLE_CONTENTS вместе с внутренними объектами ItemStack. Внешняя наведёнка привязана к экземпляру предмета, поэтому такая ссылка не должна соединять две физические копии хранилища. RadiationCopies и ItemRadiationCopyMixin отделяют вложенные объекты **при создании новой копии**, до глубины 4. Значения компонентов, item/count, сериализованные данные, пустые слоты и выбор предмета мешка сохраняются. Доза копируется исключительно во внешний слой; радиационный тик не переписывает компоненты, исходный живой предмет не меняется. Это копирование существующего содержимого, не лечение количеством и не добавление дозы в NBT.

0.3.315: текст отдельной панели опущен на 2 GUI-px без изменения рамки и радиационного расчёта.

## Границы диагностики кликов и внезапного завершения

Текущий ContainerClickRadiationMixin shadow-ит только `ServerPlayer player`; MinecraftServer берёт через `player.getServer()` с проверкой `isSameThread()` перед snapshot/отчётом. Unconditional AtomicLong-счётчик расположен **до** этого guard: один пакет может дать строки на Netty и серверном входах; это не два выполненных переноса предметов. Ошибка `@Shadow field server was not located` не соответствует текущему исходнику (поле уже удалено в 41745d6).

LEDGER сравнивает серверное меню+курсор с последним присланным клиентом секундным снимком; ground — ItemEntity только в текущем чанке, `мир Σ` — сумма этих ограниченных областей, не глобальный инвентарь мира. Несовпадение само не доказывает ни дюп, ни краш; изменения количества требуют контекста легитимных действий. При закрытии процесса без нового отчёта нужен полный лог той же сессии и exit code/hs_err при наличии; старый последний crash-report нельзя автоматически приписать новому завершению. Текущий разбор — CRASH-001 в CURRENT/HISTORY.

## Физические предметные источники общей комнаты — 0.3.317

Отдельная заявка HUD-RAD-001 разрешила исправить пропущенный direct dose path: Containment читает full read-only RadiationCluster.inspect.total всех физических owner roots в своей замкнутой полости. Сундуки/машины/миска, drops/frames, другие игроки/сущности и вложения дают5% полной эмиссии/с до личной защиты, без выходного F контура. Собственный инвентарь остаётся отдельным прежним вкладом; другой игрок не приносит в комнату свой remote ender storage. Двойной сундук читается физическими половинами, не combined/menu view; предмет в container entity+equipment считается однажды по identity.

Это чтение не тикает источник повторно, не меняет ExternalRadiation/count/components, не вмешивается в sidecar persistence/copy/меню/legacy. Существующий transferTowardChunk/свинцовые коэффициенты/наведённая модель не менялись. Построение геометрии и chunk attenuation отдельно — RAD_WORLD; новая проверка охватывает actual collectors/cluster, но MC lifecycle остаётся за игровым прогоном.

## Приёмка и новая PERF-001/6/12

28.10.2026 автор подтвердил и закрыл RAD-001, D-RAD2 и HUD-RAD-001/318; старое ожидание приёмки относится к редакциям до этого ответа, исходный CURRENT сохранён полностью. Новая заявка ограничена безопасной последовательностью/throttle Fence и стоимостью копирования menu/creative snapshots. Нельзя отбрасывать допустимый end, терять ACK/дозу/provenance или создавать count-repair. Сами per-item закон/хранение/экраны и миграция не пересматриваются. Протокольная защита Fence329 дополнена в330 pre-enqueue квотой; оптимизация самих menu/creative snapshotcopies12ещёнеприменена.

## PERF-001/6 — Fence pending/sequence и ingress330; протокол, не радиационный закон

ДоACK повторныйbeginраньшепересоздавалSession/stackcopies. Теперьpending(menuobject,sequence)отдельноотACK: старый/повторныйbeginигнорируется, новыйтого жеmenuсохраняетпервыйserver-knownprovenancesnapshot и двигаетграницуend; переносы/доза/countнетронуты. Старый/mismatchedendне завершаетновуюфазуинепродвигаетACK. Допустимыйend в пределах общего ingressпорога не имеет отдельногоthrottle и проходитдажееслиэкрануже закрыт; endбезpendingсохраняетпрежнююACKbarrierсемантику. ЗаменаmenuobjectсначалаreconcilesпрежнююcreativeSession,затемначинаетновую(сохраняетсяпрежнийboundedcursorfallbackfinishбезпозднегостарогоend). Logout/stopчистятpendingсостарымиACK/LAST/creativeowners.

Fence C2S теперь HandlerThread.NETWORK: общий с PlotnickButtonPayload perconnectionдопуск **доenqueue**. В server TOML `floodRequestThreshold = 128`, диапазон1–4096; максимум128 принятых запросов в любой скользящей секунде и128 outstandingmainзадач при default. Begin/end, повторы, новыеsequence и invalidпакеты считаются одинаково. Превышение любого предела **всегда disconnect**, не silentdrop подключённому игроку; RU/EN reason содержитпорог. Configloading/reloadingпубликуютvolatileint; Netty не читает меню/мир/инвентарь/configcache. Уже закрытыйbacklog пропускаетсябезworld/menu работы; logout/stop сохраняют прежнийcreativeforget/reconcile и очищают PENDING/ACK/LAST. Closedconnectionbucket —weakkey/tombstone безобратнойссылки наplayer/world.

Принятые begin→vanilla inventorymutation→end ставятся в прежнюю mainочередь немедленно, безtickbuffer/coalescingend; тем самым не пересекают границы provenance. Это лимит двух конкретных C2S, не универсальный100%DDoS/vanilla/othermods/decoderщит и не hard-msлимит для разрешённых snapshot. НезависимыеMenuDoseTransaction/CreativeRadiationBridgeкопирования12неоптимизированы,формулы/коэффициенты/count/legacy/law313–315сохранены. Этометаданныеserver-knownпартий,неклиентскоеуправлениедозой/предметами.

`radiation_fence_test.py`:73assertions/7assertion-mutants, exact328handlerкомпилируетсяиassertion-fails(Git/hash/bytes). Исполняютсяactualhandler, wholeCreativeRadiationBridge иactualcore; menu/packet/player/срабатываниеcopyhookмодельные. Провереныreplay/newerbegin/staleend/close/menuobjectreplacement/двоеигроков, ACK/count/doseprovenance. Прежнийsuite329:91PASS; прогон330:93PASS; актуальный331:94PASS, не nativeMC/TPS. Автор подтвердил штатную работу330 после своего игрового теста и разрешил закрыть6/10 в331. Отдельные неназванные пробы не приписываются ему. [Хроника](HISTORY.md#perf-001-work329),[прошлаяредакция](archive/editions/0.3.328/README.md).

Ingress330: actualguard/window/config/Plotnickhandler/Fenceregistration +pinnedNeoForgeRegistrar/MainThreadWrapper,4416assertions/7mutants/3exact329negative. Queue/Connection/menu/codecs/eventsдубли, не реальныйNetty илиMixinbootstrap. ОтдельныйglobalbudgetPlotnick2целыхрасчёта кнопок/GUI/тик не throttlesFence до тика и не меняетдобычу/40тиковыйциклбуров. [Хроника330](HISTORY.md#perf-001-budget330), [предыдущие тексты329](archive/editions/0.3.329/README.md).

**Приёмка:** автор протестировал330 и подтвердил штатную работу; PERF-001/6/10 закрыты в331 по его прямому разрешению. Не перечислять неназванные отдельные сценарии как пройденные. В331 исправлена только RU/EN подсказка настройки порога, механика330 неизменна. [Хроника приёмки](HISTORY.md#perf-001-accepted331). В331 только локализация hover-описания общей настройки Plotnick/Fence, без изменения радиации/ACK/provenance/квоты.

<a id="crit-2"></a>
## CRIT-2 — side-aware перенос наведёнки

**Закрыто в 0.3.334 по авторской приёмке01.11.2026:** «Оба теста прошли штатно, фиксы применены, уносим в закрытое». Новый агентский native-прогон/точное число GameTest не заявляются. Внешний опыт 332:4×6+4×2mZt/s давали 16/48 вместо 32 при неизменном count8; обычный InvWrapper сохранял 32. Это ошибка наведёнки, не количества; прежнее сообщение о native-воспроизведении не выдаётся за новый агентский запуск.

SidedInvWrapper имеет собственный insertItem; поэтому зарегистрирован отдельный SidedInvWrapperRadiationMixin. Redirect требует обе commit-точки grow: accepted-copy с дозой входной части объединяется с существующим слотом до grow на его старый count, через текущий ExternalRadiation.merge. simulate/reject не вызывают hook, original offer/остаток не меняют дозу; empty insert использует обычный copy/owner путь. SidedSlotCapacity-mixin и обычный InvWrapper не переписывались. Внешняя MenuDoseTransaction восстанавливает ту же weighted величину из исходных lots, не удваивает эффект.

Без тика распада/облучения оба порядка 4×6+4×2 дают 8×4=32mZt/s. Headless2566 assertions охватывают empty/partial/full, лимиты/face remap/reject, original offer, simulate без dirty/rate/count mutation, несовместимый тип и внешнюю транзакцию; baseline462183e и 2 dose mutants assertion-killed. Добавлены native matrix/outer-transaction тесты; новый запуск здесь не заявляется. Автор принял оба фикса; компоненты/cursor/save-load и соседние InvWrapper/воронка/трубы остаются регрессионным контрактом, не открытой очередью приёмки. Радиационная физика 313–318, sidecar-формат, баланс, NBT/components, паузы/count-trim и legacy не менялись. [CURRENT](CURRENT-STATE.md#crit-2--sidedinvwrapper-создаёт-или-стирает-наведёнку-при-объединении), [AUDIT](AUDIT.md#crit333), [HISTORY](HISTORY.md#crit333).

## Пакет 04 отдельно от закрытого CRIT-2

RAD-PERF-1/№12 в [D-PERF12](DEFFERED.md#d-perf12): сначала профиль rebuild/source scans/observer reuse/copy allocations и хвостов, затем ограниченный выбор snapshot/invalidation. Сохраняются per-item источник, strongest rule, независимость владельцев/GUI, обратная связь, lead и provenance/rollback; динамические NBT/components/паузы/trim не возвращать. CRIT-2 из пакета02 закрыт в334; широкая оптимизация не реализована и остаётся отдельно. Исходные Markdown-пакеты теперь доступны, но нативные логи и код дополнительных проб не предоставлены.


Предыдущая редакция: [до CRIT333](archive/editions/0.3.332/OUTDATED_BEFORE_CRIT333_RAD_ITEMS.md); [решение и проверки](HISTORY.md#crit333).

Предыдущая редакция: [до авторской приёмки334](archive/editions/0.3.334/OUTDATED_BEFORE_REACTOR_REVIEW334_RAD_ITEMS.md); [новое решение](HISTORY.md#reactor-review334).

<a id="rad-valid1"></a>
## RAD-VALID1 — предметный кластер в матрице (0.3.337)

Строки D1–D11 и G1–G8 полной [матрицы](../RADIATION_INTERACTIONS.md#rad-matrix337) фиксируют без изменений: `source=max(strongestOther×policy, V×policy)` со строгим `>30mZt/s` **до** роста, `Policy.NORMAL=1/LEAD=0.2`, `target=min(max(0,source−intrinsic),5e9)`, `uptake=(1−0.0013)^(seeded/1mZt)`, `discharge(x)=x(1−0.25 tanh(x/33mZt))`, `GROWTH=1.25`, `INDUCED_CAP=5Zt`, `INDUCED_REEMIT=0.75`, `DoseMath.merge=(a·n_a+b·n_b)/(n_a+n_b)`, `copyTree depth<4`, `RadiationOwners.KEY="GonzoItemRadiationV2"`, `MenuDoseTransaction` provenance/rollback и `RadiationViewNetwork` begin/end/ACK/fingerprint; `CarrierItem=0.60`; обновление кэша после переноса/смены владельца/load-unload. Запреты динамической радиации в components/NBT, пауз, косметического срезания count и расширения шалкерной механики сохранены. F3/F4 — пробелы покрытия (численное сравнение асимметрии свинца и lead+enclosure+insideDose), не доказанные дефекты; G8 observer projection не реализована. 23 `@GameTest` не запускались, `SKIP ≠ PASS`. D-PERF12 [в текущем пакете](CURRENT-STATE.md#d-perf12). [CURRENT](CURRENT-STATE.md#rad-valid1), [AUDIT](AUDIT.md#rad-valid1).


Мультиплеер 341: `insideDose` исключает наблюдателя и читает физических других игроков; совместные действия с одним контейнером и сохранение sidecar требуют отдельного двухклиентского теста. [Пределы](../MULTIPLAYER_CORE_AUDIT.md).


Автор 341 подтвердил независимые вклады игроков; общий physical snapshot не должен сливать собственные инвентари или менять индивидуальную дозу. Предметный перенос и provenance/ACK не менялись. [Серверные границы](../MULTIPLAYER_CORE_AUDIT.md#авторское-решение-и-серверные-границы-03341).


## SEC343 — проверка двух меню одного владельца

Нативный GameTest создаёт двух ServerPlayer с разными ChestMenu одного SimpleContainer; проверяет PICKUP после чужого изъятия, QUICK_MOVE, смену слота вторым игроком между фазами QUICK_CRAFT, 500 чередующихся операций и закрытие обоих меню. После каждого шага сохраняются 64 предмета и сумма наведёнки 6400; физический контейнер учитывается **один раз**, оба курсора/инвентаря — отдельно. Production-движок и Mixins исполняются, правил переноса не меняли. Это один общий контейнер и прямые серверные операции, не два сетевых клиента, не все станки/разрыв сети/creative-пакеты. [AUDIT](AUDIT.md#sec343).
