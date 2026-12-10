# Машины и производственные цепочки

Актуализировано на runtime **0.3.331**,01.11.2026. Документальная база миграции:0.3.311/42730c3; действующие ресурсные/I/O-контракты ниже.


## Где искать истину

Рецепты верстака — `src/main/resources/data/gonzotech/recipe`. Машинные рецепты — `machines/processing/*Recipes.java`; особые циклы — соответствующий BE. Энергетические параметры — `MachineDefs`, `SecondTierDefs`, `PlotnickDefs` и локальные runtime-константы. Перенос в документацию не является перебалансировкой. Изменение displayRecipes/JEI не должно менять find/consume производственного цикла.

## Системы и маршруты

| Система | Действующая роль | Источник |
|---|---|---|
| Электропечи I/II | Загруженный SMELTING с параметрами своего тира, побочные эффекты плавки отдельно | ElectricFurnaceBlockEntity / SecondElectricFurnaceBlockEntity / SmeltHelper |
| Дробилка | Host/raw/ванильные входы → продукты обработки | CrusherRecipes |
| ЦФ1УР | Рудные семейства и специальные разделения, не изотопный реактор | CentrifugeRecipes |
| Измельчитель | Пыли/древесина/простые материалы; ОЯТ без корпуса → опасные шлаки | GrinderRecipes |
| Пресс | Пластины/провода/ядра/руды и сборка уранового ТВЭЛа с оснасткой | PressRecipes / SecondPressBlockEntity |
| Завод сплавов | Полный состав 5×5 → именной либо custom сплав | AlloyFoundryRecipes / AlloyFoundryBlockEntity |
| Химзавод III | Девять craft-ячеек, катализаторы/GTU, синтезы и графит | ChemicalPlantRecipes / ChemicalPlantBlockEntity |
| Наполнитель | Реакции/наполнение/жёлтый кек/ампулы; не универсальная утверждённая модель взрывов смешивания | FillerBlockEntity |
| Брожение/котёл | Динамическая брага/сусло, спирт/гниль | FluidBlends и соответствующие BE |
| Дистиллятор/ректификатор/кран | Дистиллят → ректификат; фасовка напитков | соответствующие BE |
| ПЦФСОЗ | Кек и с 0.3.253 шлаки → изотопные/вторичные продукты | PCFSOZRecipes / PcfsozBlockEntity |
| Измельчитель II (`third_grinder`) | ОЯТ + расходуемый пустой корпус → умеренные шлаки + бочка | ReprocessingRecipes / ReprocessingGrinderBlockEntity |
| Литографическая фабрика | Три стадии конвейера/три варианта чипа, брак от чистоты | SiliconFactoryBlockEntity / Structure |

**Закатной станок — не отдельная открытая машина.** Роль герметизации/сборки ТВЭЛа перешла прессу; `PressRecipes` обслуживает реальный маршрут. Не возвращать старый список 22.09 в backlog. Отдельный химреактор и опасные универсальные баки остаются неутверждёнными идеями, а не недописанными BE.

## Генерация и многоблоки

Топка/ядерная топка генерируют GTH; ядерная топка не первый реактор. Котёл, Стирлинг, парогенератор, турбина, теплообменники и конденсаторы имеют разные балансы и topology. Номинал одной операции не равен устойчивому потоку через ограниченные I/O-порты. У литографа три материала D взаимозаменяемы во всех вариантах; номер чипа выбирает матрица формы, не материал D (подтверждено автором в DOC-002).

Разрешения узлов задаются правилами конкретного многоблока: экранированные heat/universal узлы не следует отклонять просто из-за тира. Для реактора только разрешённые III-узлы; это не универсальное правило «любой узел подходит везде». Топология/кэш должны уважать загруженность чанка и идентичность BE. Геометрия/формирование/порты — [MULTIBLOCK](MULTIBLOCK.md); транспорт — [CAPABILITIES](CAPABILITIES.md), физика реактора — [REACTORS](REACTORS.md).

## Слоты, перенос и сохранение

`Container.setItem` заменяет значение, не дополняет. Вставка/симуляция/rollback обязаны иметь одного владельца предмета; не «чинить» лишнее количество обрезкой. С 0.3.311 явные ExternalRadiation.merge/dilute сопровождают перенос и чистый выход. Новая обработка не означает наследование всей наведёнки сырья продуктом.

GUI — [SUPER_CRUCIAL_FILE](SUPER_CRUCIAL_FILE.md); прогрессия — [PROGRESSION](PROGRESSION.md); описание рецептов JEI — [JEI](JEI.md). Старый XLSX сохранён как исторический баланс-снимок, не как текущий источник констант.

## BE: владение инвентарём, ресурсами и тиком

`BaseMachineBlockEntity` — `BlockEntity implements Container, MenuProvider`, `NonNullList<ItemStack>` фиксированного размера. База реализует доступ/remove/setItem, stillValid и NBT предметов через ContainerHelper с HolderLookup. Она **не** хранит общую энергию всех машин и **не** задаёт универсальный процесс: буферы, slots/sided I/O, receive*, serverTick и NBT ресурсов принадлежат конкретному BE. Не каждый BE машины обязательно наследует эту базу.

Обычный `setItem(slot, stack)` **заменяет** значение. В базе отдельно существует специальный путь наполненного `CarrierItem` (щипцы/ковш): проверка вместимости, извлечение содержимого в слот, ExternalRadiation.merge при сложении, выброс носителя рядом. Этот путь нельзя обобщать до «setItem всегда добавляет»; существующий clamp не является лечением дюпа. Стороны `WorldlyContainer`, canPlace/canTake и слоты меню проверяются у наследника, а не угадываются по наличию Container.

Серверный tick проверяет доступность входа/выхода, затраты, прогресс, commit/побочные выходы; нельзя списывать ресурсы при одном лишь displayRecipes/JEI-показе. При изменении ресурсов нужен корректный dirty/save путь. Пример: ElectricFurnace.receiveGtu вызывает setChanged только при реальном положительном приёме. База сериализует items; это не автоматическая сериализация произвольных полей наследника.

## Буферы: тип, единицы и границы

| Тип | Представление и ёмкость | Приём/выдача и NBT |
|---|---|---|
| `energy/GtBuffer` | BigInteger в milli: 1 GTU/GTH = 1000 mGTU/mGTH; capacity null или отрицательная = unlimited | receive/extract(long, simulate) возвращают реально принятую/выданную порцию; simulate не меняет amount. Десятичная строка milli в NBT; неверная/пустая строка → 0. amountAsLong и GUI int getters насыщают представление, не меняют запас |
| `energy/ResourceBuffer` | int amount/capacity, clamp в 0…capacity; вода/пар и жидкие продукты обычно mB | long-запрос насыщается до int, затем ограничивается свободным местом/остатком; simulate без записи. NBT int. Единицы задаёт владелец, а не одно только имя класса |
| Локальные поля BE | Не все машины используют buffer-классы | Химзавод: currentGtuMilli (long); наполнитель: currentGthMilli/currentGtuMilli + левые/правые typed tanks, состав/соль; Distiller/Rectifier/WortKettle/FermentationVat имеют свои поля состава и тепла. Читать их receive/save/load, не добавлять второй GtBuffer «по аналогии» |
| Сформированные структуры | Ёмкости зависят от формы | SteamGenCore/TurbineRotor создаются с нулевыми буферами до формирования и пересоздают их по math класса при form; это не реальные всегда нулевые capacities. Реакторная расчётная матрица и буфер воды — разные сущности |

**Capacity ≠ intake ≠ output ≠ расход операции.** Большой BigInteger-запас не даёт бесконечный throughput; long используется для порции. Константы — MachineDefs/SecondTierDefs/NuclearDefs и локальные поля BE; менять их без автора нельзя. Server storage точный, а ContainerData/GtFormat даёт клиентское представление (включая packed mantissa/tier и split-поля для отдельных жидкостей); GUI не источник истины о количестве.

## Синки: реальные интерфейсы приёма

`energy/Sinks` — собственные Java-интерфейсы, **не** автоматически зарегистрированные NeoForge capabilities и не Forge Energy. Sink означает приёмник ресурса; «синк GUI» означает сетевую синхронизацию и не является тем же API. Перечень актуальных методов:

| Интерфейс | Сигнатура | Единицы / смысл |
|---|---|---|
| `GthSink` | `receiveGth(long amount, boolean simulate)` | mGTH |
| `SteamSink` | `receiveSteam(long amount, boolean simulate)` | mB |
| `GtuSink` | `receiveGtu(long amount, boolean simulate)` | mGTU |
| `WaterSink` | `receiveWater(long amount, boolean simulate)` | mB |
| `MashSink` | `receiveMash(long amount, double alcoholPercent, double rotPercent, boolean simulate)` | mB; alcoholPercent и rotPercent |
| `WortSink` | `receiveWort(long amount, double alcoholPercent, boolean simulate)` | mB; alcoholPercent |
| `DistillateSink` | `receiveDistillate(long amount, boolean simulate)` | mB |
| `RectificateSink` | `receiveRectificate(long amount, boolean simulate)` | mB |
| `HotWaterSink` | `receiveHotWater(long amount, boolean simulate)` | mB |
| `PoisonPotionSink` | `receivePoisonPotion(long amount, boolean simulate)` | mB |
| `SulfuricAcidSink` | `receiveSulfuricAcid(long amount, boolean simulate)` | mB |
| `EthyleneSink` | `receiveEthylene(long amount, boolean simulate)` | mB |
| `AminoblazeethanolSink` | `receiveAminoblazeethanol(long amount, boolean simulate)` | mB |
| `FormaldehydeSink` | `receiveFormaldehyde(long amount, boolean simulate)` | mB |


`simulate=true` оценивает текущий приём, `false` делает реальную запись; возвращаемое значение — принятая порция, не свободная ёмкость и не обещание на будущее. Метод без Direction сам по себе не задаёт разрешённую сторону: её проверяет вызывающий routing/порт либо конкретный BE.

Примеры важных исключений:

- Boiler.receiveGth/receiveWater ограничивают **вызов** соответствующим MachineDefs intake и свободным местом; Boiler реализует SteamSink, но receiveSteam всегда возвращает 0. Наличие интерфейса не означает работающий вход пара.
- ElectricFurnace.receiveGtu ограничивает вызов ELECTRIC_GTU_INTAKE и свободный GtBuffer; после commit отмечает BE dirty. Такой Math.min без ledger нельзя называть общим лимитом всех источников за тик.
- SteamGenCore.receiveGthFromPort/receiveWaterFromPort используют formed/root/порт и tick ledger. Это другой контракт, чем простой clamp одного вызова; GTH дополнительно учитывается по портам.
- Mash/Wort переносят состав, а не только объём. Distiller не должен одновременно принимать несовместимые raw-fluid состояния; Filler выбирает совместимый typed tank. simulate не меняет состав/соль/тип и не запускает реакцию.

`Transfer.Receiver.receive(long, boolean)` унифицирует endpoint; `Transfer.distributeAmong` делит бюджет B на N стабильных receivers поровну, остаток раздаёт с rotation. Прямой helper делает commit долей и возвращает фактически moved; источник списывает именно moved. Трубы (`PipeRouting`, `PipeFlowNetwork`) добавляют поиск, лимиты и виртуальные endpoints. Не приписывать всем путям обязательную двухфазную транзакцию: там, где есть simulate, commit всё равно проверяет живое состояние заново. Ограничения кэша/чанков/идентичности — [CAPABILITIES](CAPABILITIES.md), портов — [MULTIBLOCK](MULTIBLOCK.md).

## Реестр BE с ресурсными буферами и точками приёма

Пути относительно `src/main/java/com/gonzotech/machines/`. Ниже **инициализаторы полей**, не развёрнутая смета и не итоговые ёмкости formed-структур. «Локальные поля» означает отсутствие GtBuffer/ResourceBuffer-инициализатора, а не отсутствие ресурса. Перечислены BE, объявляющие эти буферы или public receive*-методы; безресурсные/унаследованные классы не выдаются за отсутствующие в моде.

| BE / исходник | Объявленные буферы: тип, поле, исходное выражение capacity | Public receive*-точки |
|---|---|---|
| [AccumulatorBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/AccumulatorBlockEntity.java) | `GtBuffer gtu: (long) MachineDefs.ACCUMULATOR_GTU_CAPACITY` | `receiveGtu` |
| [AlloyFoundryBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/AlloyFoundryBlockEntity.java) | `GtBuffer gtu: (long) SecondTierDefs.ALLOY_FOUNDRY_GTU_CAPACITY` | `receiveGtu` |
| [BoilerBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/BoilerBlockEntity.java) | `GtBuffer gth: (long) MachineDefs.BOILER_GTH_CAPACITY`; `ResourceBuffer water: MachineDefs.BOILER_WATER_CAPACITY`; `ResourceBuffer steam: MachineDefs.BOILER_STEAM_CAPACITY` | `receiveGth`, `receiveSteam`, `receiveWater` |
| [CentrifugeBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/CentrifugeBlockEntity.java) | `GtBuffer gtu: (long) MachineDefs.CENTRIFUGE_GTU_CAPACITY`; `ResourceBuffer water: MachineDefs.CENTRIFUGE_WATER_CAPACITY`; `ResourceBuffer hotWater: MachineDefs.CENTRIFUGE_HOT_WATER_CAPACITY` | `receiveGtu`, `receiveWater`, `receiveSteam` |
| [ChemicalPlantBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/ChemicalPlantBlockEntity.java) | Локальные поля / иной layout; см. исходник | `receiveGtu` |
| [CobbleGeneratorBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/CobbleGeneratorBlockEntity.java) | `GtBuffer gtu: (long) MachineDefs.COBBLE_GTU_CAPACITY`; `ResourceBuffer water: MachineDefs.COBBLE_WATER_CAPACITY` | `receiveGtu`, `receiveWater` |
| [CrusherBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/CrusherBlockEntity.java) | `GtBuffer gtu: (long) MachineDefs.CRUSHER_GTU_CAPACITY` | `receiveGtu` |
| [DispensingTapBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/DispensingTapBlockEntity.java) | `ResourceBuffer distillate: DISTILLATE_CAPACITY`; `ResourceBuffer wort: WORT_CAPACITY` | `receiveDistillate`, `receiveWort` |
| [DistillerBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/DistillerBlockEntity.java) | `ResourceBuffer water: WATER_CAPACITY`; `ResourceBuffer boilingWater: HOT_WATER_CAPACITY`; `ResourceBuffer distillate: OUTPUT_CAPACITY`; `ResourceBuffer poison: OUTPUT_CAPACITY` | `receiveGth`, `receiveWater`, `receiveMash`, `receiveWort` |
| [ElectricFurnaceBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/ElectricFurnaceBlockEntity.java) | `GtBuffer gtu: (long) MachineDefs.ELECTRIC_GTU_CAPACITY` | `receiveGtu` |
| [FermentationVatBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/FermentationVatBlockEntity.java) | Локальные поля / иной layout; см. исходник | `receiveGth` |
| [FillerBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/FillerBlockEntity.java) | Локальные поля / иной layout; см. исходник | `receiveGth`, `receiveGtu`, `receiveWater`, `receiveRectificate`, `receiveSulfuricAcid`, `receiveEthylene`, `receiveAminoblazeethanol`, `receiveFormaldehyde`, `receiveDistillate`, `receiveMash`, `receiveWort`, `receiveHotWater`, `receivePoisonPotion` |
| [FireboxBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/FireboxBlockEntity.java) | `GtBuffer gth: (long) MachineDefs.BLAST_FURNACE_GTH_CAPACITY` | Нет объявленных public receive* |
| [NuclearFireboxBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/NuclearFireboxBlockEntity.java) | `GtBuffer gth: (long) NuclearDefs.NUCLEAR_FIREBOX_GTH_CAPACITY` | Нет объявленных public receive* |
| [PcfsozBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/PcfsozBlockEntity.java) | `GtBuffer gtu: (long) MachineDefs.PCFSOZ_GTU_CAPACITY`; `ResourceBuffer water: MachineDefs.PCFSOZ_WATER_CAPACITY`; `ResourceBuffer hotWater: MachineDefs.PCFSOZ_HOT_WATER_CAPACITY` | `receiveGtu`, `receiveWater`, `receiveSteam` |
| [PlotnickBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/PlotnickBlockEntity.java) | `GtBuffer gtu: GTU_CAPACITY_MILLI` | `receiveGtu` |
| [PumpBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/PumpBlockEntity.java) | `GtBuffer gtu: (long) MachineDefs.PUMP_GTU_CAPACITY`; `ResourceBuffer water: MachineDefs.PUMP_WATER_CAPACITY` | `receiveGtu`, `receiveWater` |
| [ReactorControlPanelBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/ReactorControlPanelBlockEntity.java) | Локальные поля / иной layout; см. исходник | `receiveWaterFromPort` |
| [RectifierBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/RectifierBlockEntity.java) | `ResourceBuffer distillate: DISTILLATE_CAPACITY`; `ResourceBuffer rectificate: RECTIFICATE_CAPACITY` | `receiveGth`, `receiveGtu`, `receiveDistillate` |
| [ReprocessingGrinderBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/ReprocessingGrinderBlockEntity.java) | `GtBuffer gtu: (long) SecondTierDefs.GRINDER2_GTU_CAPACITY` | `receiveGtu` |
| [SecondAccumulatorBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/SecondAccumulatorBlockEntity.java) | `GtBuffer gtu: (long) SecondTierDefs.ACCUMULATOR_GTU_CAPACITY` | `receiveGtu` |
| [SecondCobbleGeneratorBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/SecondCobbleGeneratorBlockEntity.java) | `GtBuffer gtu: (long) SecondTierDefs.COBBLE_GTU_CAPACITY`; `ResourceBuffer water: SecondTierDefs.COBBLE_WATER_CAPACITY` | `receiveGtu`, `receiveWater` |
| [SecondElectricFurnaceBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/SecondElectricFurnaceBlockEntity.java) | `GtBuffer gtu: (long) SecondTierDefs.ELECTRIC_GTU_CAPACITY` | `receiveGtu` |
| [SecondGrinderBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/SecondGrinderBlockEntity.java) | `GtBuffer gtu: (long) SecondTierDefs.GRINDER_GTU_CAPACITY` | `receiveGtu` |
| [SecondLumberBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/SecondLumberBlockEntity.java) | `GtBuffer gtu: SecondTierDefs.SECOND_LUMBER_GTU_CAPACITY` | `receiveGtu` |
| [SecondPressBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/SecondPressBlockEntity.java) | `GtBuffer gtu: (long) SecondTierDefs.PRESS_GTU_CAPACITY` | `receiveGtu` |
| [SecondPumpBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/SecondPumpBlockEntity.java) | `GtBuffer gtu: (long) SecondTierDefs.PUMP_GTU_CAPACITY`; `ResourceBuffer water: SecondTierDefs.PUMP_WATER_CAPACITY` | `receiveGtu`, `receiveWater` |
| [SnaketypeCondenserBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/SnaketypeCondenserBlockEntity.java) | Локальные поля / иной layout; см. исходник | `receiveHotWater` |
| [SolarPanelBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/SolarPanelBlockEntity.java) | `GtBuffer gtu: MachineDefs.SOLAR_PANEL_GTU_CAPACITY` | Нет объявленных public receive* |
| [SteamGenCoreBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/SteamGenCoreBlockEntity.java) | `ResourceBuffer water: 0`; `ResourceBuffer steam: 0`; `GtBuffer gth: 0` | `receiveWaterFromPort`, `receiveGthFromPort` |
| [StirlingBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/StirlingBlockEntity.java) | `ResourceBuffer steam: MachineDefs.STIRLING_STEAM_CAPACITY`; `GtBuffer gtu: (long) MachineDefs.STIRLING_GTU_CAPACITY`; `ResourceBuffer water: MachineDefs.STIRLING_WATER_CAPACITY` | `receiveSteam`, `receiveGtu` |
| [TurbineRotorBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/TurbineRotorBlockEntity.java) | `ResourceBuffer steam: 0`; `GtBuffer gtu: 0` | `receiveSteamFromPort` |
| [WortKettleBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/WortKettleBlockEntity.java) | Локальные поля / иной layout; см. исходник | `receiveGth`, `receiveMash` |
| [SiliconFactoryBlockEntity](../src/main/java/com/gonzotech/machines/litho/SiliconFactoryBlockEntity.java) | `GtBuffer gtu: CAPACITY_MILLI` | `receiveGtu` |

При изменении BE обновлять этот реестр и соответствующий маршрут выше, отдельно CAPABILITIES/MULTIBLOCK/JEI/GUI при затрагивании их контрактов. Ресурсные сырые значения, тики и слоты не заменяются ссылкой «всё в HISTORY».

## История

0.3.13–16: химия/препараты/линия жидкостей. 0.3.79–89: носители/ПЦФСОЗ. 0.3.109–110: идентификаторы и гейт III. 0.3.142: замена старого парового баланса. 0.3.145–150: графит/урановый топливный маршрут/пресс. 0.3.250–253: отработка/перенос разделения в ПЦФСОЗ. 0.3.311: адаптеры внешнего переноса радиации. Полный лог — [HISTORY](HISTORY.md).

0.3.311, DOC-002: добавлены контракты BE/буферов, все Sinks и конкретные receive-исключения/реестр BE; runtime и баланс не менялись.

## Проверки 0.3.315 — D-AUD1

Проверен не новый баланс, а актуальность audit: NodeKinds домны соответствует утверждённому heat/universal любого поколения (33 layout checks); real PressRecipes/ProcessingRecipeDisplay/SteamGenScreen остаются в compile-гейте. Inherited menu и новые границы зависимостей восстановлены в compile-only stubs. Вырезания реальных классов из typecheck нет; recipes/resources/runtime не менялись. Это не самостоятельное Mojmap/игровое доказательство — AUDIT.

## III-хранилища — действующий контракт 0.3.316 / ENG-001

Баланс в `ThirdStorageDefs`, точный конечный long milli-GTU и независимые input/output clocks в `TickEnergyStorage`. Это локальное хранилище новых устройств, не замена GtBuffer/баланса старых машин.

| Устройство | Ёмкость GTU | Максимум приёма / выдачи GTU/t | Собственная потеря GTU/t | Предметные слоты |
|---|---:|---:|---:|---|
| `third_accumulator` | 230882.0 | 294 / 294 | 0.032 | 3 обычных, любые предметы; стандартные лимиты предмета/Container; save/extract/drop |
| `third_battery` | 68088.0 | 244 / 188 | 0 | 0; переносимый nonstackable item |

Оба лимита **суммарные за game tick**, не на вызов/грань/ветку; simulation не трогает ни запас, ни clocks. III-потеря раз за загруженный тик, без offline catchup; предмет батарейки пассивен и сам не разряжается. Зарядки предметов в трёх слотах **нет** — только будущее назначение. ThirdAccumulator.setItem хранит CarrierItem буквально, без базового unpack, и заменяет значение; обычные stack limits не объявляются исправлением дюпа.

| BE | Владение / API |
|---|---|
| [ThirdEnergyStorageBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/ThirdEnergyStorageBlockEntity.java) | Общий `receiveGtu`, `TickEnergyStorage`, read-only серверный ContainerData, PipeRouting WIRE, компаратор 0…15, NBT long `EnergyMilli` |
| [ThirdAccumulatorBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/ThirdAccumulatorBlockEntity.java) | 3 сохраняемых slots; обычные ContainerHelper и MachineBlock.onRemove; свой menu |
| [ThirdBatteryBlockEntity](../src/main/java/com/gonzotech/machines/block/entity/ThirdBatteryBlockEntity.java) | 0 slots; loadFromItem/saveToItem; placed network, собственное menu |

Батарейка сохраняет `GonzoBatteryGtuMilli` (long milli) в CUSTOM_DATA, не стирая чужие поля; clamped 0…68088000. `getDrops` берёт настоящий BE из LootContextParams и штампует **уже сформированный** собственный item drop. Нет второго ручного playerWillDestroy/drop-пути; действуют обычные правила loot/инструмента/взрыва, creative не создаёт отдельную гарантированную копию. При setPlacedBy charge восстанавливается точно. Форма/горизонтальная ориентация как у канистры, world liquid не принимает. I/II получили только узкое распознавание нового storage при equalization; старые capacities, loss, формат NBT и per-call intake не менялись.

Sync: три независимых поля (milli remainder, units%1000, thousands), каждое 0…999; decode в меню, без signed-short overflow и без округления server storage. GUI III — X.Y через GtUnits.x1. Физический gate III и Creative-группы — PROGRESSION; точные координаты — SUPER_CRUCIAL_FILE. С 0.3.359 рецепты D-ENG1 реализованы по поручению автора: никелевая батарейка и стальной аккумулятор, полный гейт III. Новая графика остаётся временной с разрешения автора. [Рецепты](PROGRESSION.md#craft359).

Уточнение III-хранилищ / 0.3.319: устранён compileJava blocker TierThreeCrafting — пропущенный импорт machines.registry.ModMachines. Регистрация обоих устройств и их баланс/BE/I/O не менялись; полный gate III сохранён, рецепты всё ещё ждут автора. Production-класс gate включён в56-class boundary typecheck, отсутствие импорта проверяется негативной компиляцией. Это не доказательство полного Minecraft build/игрового I/O; BUILD-001 закрыта по подтверждению автора28.10.2026; нового native build агентом не выполнялось.

## Блочные модели и новые пути текстур — 0.3.320

После авторского731ff19 модели bore_pipe, geophone, miner_drill, plotnick, seismic_source, work_block и third_grinder используют gonzotech:block/third/ вместо удалённых block/second/ (7JSON/18slots). AccumulatorIII/battery уже использовали third/; их6PNG обновлены автором. Геометрия/грани/facing, blockstate/item IDs, GUI, BE/баланс/I/O и рецепты не менялись. Каталог текстур не устанавливает gameplay tier. Проверены существование всех model texture PNG и обе ссылки world/inventory; клиентская визуальная приёмка отдельно. Авторские PNG неизменны агентом; детали графики — AUDIO_VISUAL.

## PERF-001 — исправления аккумуляторов I/II в0.3.321

В321 по PERF-001/7/8 исправлены I→II half-positive-difference и intake I/II суммарно за gameTime. TickIntakeBudget оборачивает прежний GtBuffer.receive: симуляция read-only, счётчик списывается на реально принятый объём; отдача/освобождение места в том же тике не восстанавливает intake, следующий тик сбрасывает его логически. Capacity/intake/output/loss и decimal Gtu NBT/BigInteger прежние, transient budget не миграция и не новый форматIII. Headless:80605assertions/8mutants на настоящих methods и boundary dispatcher. **28.10.2026 автор подтвердил работу аккумуляторов и суммарного BE max input/t в игре;7/8 закрыты и по его распоряжению [архивированы](archive/editions/0.3.322/README.md).** Полный native build/инструментированные сценарии агентом не запускались; авторская приёмка не приписывается headless harness.

**Разные источники ограничений (напоминание автора28.10.2026):** пропускная способность каждого провода/пути и max input/t приёмного BE — разные ограничения. Два независимых провода с разных сторон по38GTU/t могут дать аккумуляторуIII суммарно76GTU/t, если его собственный input/t и свободная ёмкость позволяют. Если оставшийся суммарный лимит приёмника ниже, он принимает только допустимое; второй источник не создаёт второй BE allowance. Это не требование ограничить весь BE скоростью одного провода, не новый баланс и не повод менять исправный runtime. Учитываются также прежние ограничения источника и потери пути.

## Единичный input-слот ≠ лимит контейнера —0.3.323

Плотник реализует SlotCapacity: слоты9/10 (картыA/B) имеют capacity1, прочие Container-индексы сохраняют прежний runtime max. SeismicSource реализует тот же контракт для TNT-slot0=1. GUI уже ограничивал карты/TNT единицей; теперь ItemRouting, vanilla Hopper admission и NeoForge InvWrapper/SidedInvWrapper знают этот предел до переноса. Из подачи64в пустой единичный слот принимается1, возвращается63; занятый принимает0. Simulation handler не меняет ни inventory, ни dirty, ни поданный stack. Полный склад не превращается в maxStack1, GTU input/output/t и источник/проводные лимиты не менялись.

TNT.setItem больше не реализует «выбросить излишек и скопировать1»: штатная вставка приходит уже допустимым количеством. Вместе с A/B стоит проверка raw replacement: недопустимая новая стопка>1 вызывает IllegalArgumentException, не усечение/дроп. Восстановление старого TNT loadSurplus при загрузке NBT не менялось; новая legacy migration не вводилась. Уже лежащие старые переполнения не срезаются, обновление существующей ссылки не считается новой вставкой.

Другие GUI-return1 сверены: физическое топливо реактора имеет containermax1, ghost-фильтр — образец, не материальная стопка. Условия доступа/формирования, топливо/радиация/реакторный runtime не переделывались. Автор30.10.2026 явно подтвердил: карты внеA/B можно хранить как товар, функционал только вA/B; комментарий не повод ограничивать обычные складские слоты.

Пункт2принят автором в игре30.10.2026 и [архивирован](archive/editions/0.3.323/README.md). Локальные354assertions/10mutationkills/84PASS сохраняются как прежние тестовые результаты; native прогон агентом не заявляется. Код admission323и баланс в следующем шаге не меняются.

## Плотник: virtual setItem только заменяет —0.3.324

Виртуальная ветка setItem теперь не распоряжается вытесненным stack: нет скрытого insert/dump прежнего типа, splitoverflow или самопополнения других ячеек. Явное извлечение/возврат/rollback — у вызывающего кода, существующие removeItem/removeItemNoUpdate передают реальную собственность caller. Допустимое новое содержимое сохраняется какпередано; invalidnewreplacement отвергается до любых изменений, старые состояния не мигрируются.

Автоматизация по-прежнему проверяет типы/депо/добытое/грани/лимиты до вставки; обычныйstock, картыA/B, TNT, GTU buffers/caps/NBT/save/load и баланс не меняются. Контракт setter исправлен и **принят автором31.10.2026**, [пункт11архивирован](archive/editions/0.3.324/README.md). Существование доступного игрового дюпа этим не утверждается. Прежние9363assertions/8assertionmutantkills/85PASS — локальные результаты до авторской приёмки, не новый native прогон агентом.
## Предметные трубы,filter и отсеиватель:loaded-only —0.3.325

Ни один из этих путей не загружает чанки источника/приёмника/линии. Если root/source/path/receiver выгружен, недоставленные предметы остаются у источника либо в буфереfilter; нет новыхtickets/probes/known-endpoint loaders или собственного радиуса игрока. Общий lookup двойного сундука ждёт загруженности обеих половин. Filter pass/reject и запитанныйIIиспользуют loadedграницы; выгруженный отсеиватель не может удалить предмет, штатное удаление через загруженныйIIсохранено. Ordinaryserver lifecycle/другие законные chunk loaders не отключены. Вернувшийся игрок/внешняя загрузка восстанавливает перенос через прежниеTTL40иBFSbudget, не новыйSLA. Порядок54слотов/прогревПлотника5×5/throughput/радиация/баланс не менялись.5принят автором по выгрузке/стопу/возобновлению; ordinary→double принят326, игра327 была отрицательной,328 принят автором; 1 закрыт отдельной авторской приёмкой328. Подробности/чек-листы — [CAPABILITIES](CAPABILITIES.md), [CURRENT](CURRENT-STATE.md).

Дополнительнаяграница: уIIсвыгруженнойredstone-окрестностью (консервативные±3блокаX/Zдляvanillaconductor→wire) всёrejectendpointнедоступно, неOFF; ниудаления, нипереносавегоnet. Авторвыбралэтотвариантявно. Iнеqueryитredstoneиостаётсяобычнойпассивнойветкой. Analogуведомлениеуниверсальногоузлаоткладываетсяприunloadedreadокрестности, беззаписи«ужепослано», поэтомупослевнешнейзагрузкиповторяется;самsignal/движениепредметовнеотключены.

## Двойной сундук: владельцы и несколько входов —0.3.327

FreshCompoundContainer может представлять те же27+27слотов: обе текущие физическиеContainerBE проверяются в старой и новой обёртках; обычныйContainer — exactidentity. Replacement любой половины/split/re-pair не разрешаются по одним координатам, source проверяется послеBFS, alias исключается и вfilter.54слота и порядок не менялись.

По выбору автора сняты receiver mutex и blanket запрет выдачи после вставки. Несколько независимых входов принимаются в том же тике, B после получения A→B может передать B→C (если позволяет порядок тиков). Общая per-world/per-tick DAG история успешных переносов pipes/filter запрещает self/reverse/длинный цикл: compound представлен обеими физическими половинами. Повторные прямые edges разрешены, следующий тик очищает историю. Примитивные owner keys/без ссылок на world/inventory; это veto поверх live/loaded checks, не новый loader или исправление cache14. Бюджеты aggregate/per-type, SlotCapacity, режимы, sidecars/NBT/радиация/баланс/PlotnickBlock/PNG не менялись;5 остаётся закрытым.

326 по игре автора исправил ordinary→double, но изначально двойной source отказывает изолированно и при подаче, с правильными направленными концами; warm single→double работает, double→double непоследователен. После BFSисправления328 автор подтвердил штатную работу и разрешил закрыть1.327 добавляет отключаемую item-диагностику существующим `pipeRoutingDiagnostics` раз в20тиков.1 закрыт автором328; игра327 была отрицательной,328 принят автором; model parallel4321/9mutants, double7498/7mutants не заменяют native результат. Подробности/checklist/config — [CAPABILITIES](CAPABILITIES.md), [CURRENT](CURRENT-STATE.md); [происхождение](HISTORY.md#perf-001-transfer-dag), [старый контракт](archive/editions/0.3.326/README.md#before-transfer-dag).

## Независимые item-пути и BFS budget —0.3.328

Автор подтвердил: закрытие одной линии «вентилем» включает другую; это не ошибка настройки. На327 не работают одновременно2sources→1receiver, A→B→C и две **отдельные** линии между одними inventory (не split с общим входом). Native ITEM-DIAG показал: complete обход2труб обнуляет2048budget, последующие source-ready54 получают deferred/fallback0; при доступном budget выход переносит1. Физические BOTH owners в этих записях совпадают.

Исправление 328 устранило ошибочное списание всего бюджета за complete-обход двух труб. В 338 этот механизм заменён сохраняемым поиском: незавершённая очередь продолжается, неполные приёмники не публикуются, глобальный worldVersion и лимит достижимости 2048 удалены. TTL 40 относится к динамическим предметным получателям; identity/DAG/alias и баланс переноса сохраняются. [Действующий контракт](#pipe338), [исходная редакция](archive/editions/0.3.338/README.md).

Независимые линии сохраняют собственные allowance; первый успешный input не блокирует остальные входы/выходы receiver. Разные API GTU/GTH sinks и item Container не смешиваются, новый item interface/фазовый планировщик/virtual batching **не вводятся**: автор отказался от переделки исправного переноса, оценка20–40% осталась идеей без измерения/разрешения. Суммы, вместимость и лимиты прежние; один общий вход/сегмент не превращается в несколько allowance из-за ветвления.

Wholeproduction340assertions/5mutants, exact327negative (Git/hash/bytes), two-node inputs/transit/parallel axes на обоих double контактах иcaps1/2/порядки/cache/budget0–3/partial cache. Старые проверки сохраняются, полныйsuite89PASS.1 принят автором в игре328; в показанных source-ready попытках причина локализована вBFS, **все** отдельные cold-source варианты этим не доказаны. Не native MC/Gradle/GameTests/TPS. Предыдущий раздел327 описывает сохранённую identity/DAG основу; его прежний статус уточнён этим свидетельством. [Текущий статус](CURRENT-STATE.md), [история](HISTORY.md#perf-001-two-node-bfs).

## Авторская приёмка328 и следующий этап

01.11.2026 автор: «окей теперь всё работает штатно», после обсуждения ограничений — «да окей закрываем». **Пункт1 закрыт** по этой игре; не перечислять неописанные автором отдельные restart/compatibility тесты как выполненные. Лимиты,54слота,перенос/sidecars/loaded-only/physical identity/DAG прежние. Отдельная защита отциклов ограничена текущимтиком и inventoryowners, не itemвидом; A→B→C допускается в одномтике, но зависит от порядка вызовов. Межтиковое качание этим не исключается, backpressure/грани сохраняются.

Большие сети/остаток 3 и пункты 13/14 входят в отложенную [D-PIPE2](DEFFERED.md#d-pipe2); снятие лимита поиска не объявляется выполнением всех целей производительности. Пункт 12 остаётся отдельно в D-PERF12. Автор выбрал6и10: FIFO/rowcache329–330, общий budget и ingress приняты автором в игре330;6/10 закрыты в331. В330 добавлены глобальные два цельных расчёта кнопок/GUI и pre-enqueue flooddisconnect; порционность сейчас не требуется по решению автора.9 закрыт решением автора без native-прогона;12 отложен отдельно. [Приёмка/хроника](HISTORY.md#perf-001-item-accepted), [предыдущая редакция](archive/editions/0.3.328/README.md).

## PERF-001/6/10 — admission, FIFO и кэш вычислений,0.3.329–330

Автор выбрал6/10 и уточнил: завершениеjob —расчёт/планирование, не исполнениеочереди; Stopтолькобурение,packUpотменяетрасчёт/очереди;начатаянеудача/отменатожеполучаетКД.Сохраняетсяодинpendingзапрос/BE ссохранениемпервогозаявителя, тихимcoalesce/conflictreject и исполнениемчерезобщуюserverFIFO. Передисполнениемкартывалидируютсяснова; отключённый/сменившиймирrequesterнеисполняется. Stopнемедленный(включаяснятиеpendingStartDrill),packUpсразугаситавтоматикудажеприсвоёмКД; повторныйсканразборкивКДне запускается. Deadline200gameTicksпо типу/режиму операции, TNTнеблокируетразведку, успешный/неудачныйначатыйрасчётставитКДвfinally;ключNBT`CalculationCooldowns`необязательный/старыеотсутствующие=нулевые. Pendingнеимеетресурсныхпобочек/неpersistится.

Pureкэш`scanSurface`: band+токены9чанковданногоLevel, сохраняетпорядокHashSet/List, исходныеchunks/вертикальнаяполосапрежние. Токеныинтересовнечитают/негрузятмир,invalidationsetBlockState/load/unload/levelunload/serverstop/datapack;одинаковыеправкивтомжетикене сливаются. Материалы/карты/приёмник/праваживые, никакогоreplayрасхода/выдачи/marker/импульсаизкэша.

FIFOочередиDequeсremoveFirst;retrybuild/dismantleвtail,TNTвhead/пауза, NBTпозиции/порядок/BuildQueueформатпрежние. Рудныйrowcacheне«однаждыпросмотрено»:толькослойбезpendingруды,стабильныеworldtokensвсехчанков5×5,Yсовпадает. Full/protection/immovable/worldfailоставляютretry;собственныеизмененияпоследобычитребуютдополнительногопроверочногопрохода. Новыеedit/load/unload/tagsне теряются. Энергия/4–8build/3packTNT/40digцикл/лимиты/склад/дропправилапрежние.

**Бюджет330:** два начатых цельных расчёта кнопок/GUI на MinecraftServerтик суммарно для всех BE/игроков/измерений, FIFO безdiscard/reclick; одинticket/BE, дубликат не меняет requester/место. Не более64 preflightchecks/тик, invalid/preflight/новыйCD не списываетheavy-start. Текущаякарта/режим проверяются передстартом, КД отсчитывается от завершения, а не ожидания. SetRemoved/chunkunload отменяютticket/pending, levelunload очищает только своймир, serverstop —всё. GUIпланирование не обходит бюджет. Автоматическая40тиковаяперекличка/добыча/энергиябуров оставлены внеочереди **по отдельному ответу автора**; это не потолок всей работы Плотника/миллисекунд. Counters: `PlotnickServerBudget.snapshot(server)` и DEBUG `[PlotnickBudget] started=…/2 checked=…/64 waiting=… totalStarted=…`.

**Сетевой допуск330:** только PlotnickButtonPayload/Fence C2S перенесены в HandlerThread.NETWORK, общий perconnectionпорог до mainenqueue. Server TOML `floodRequestThreshold = 128`, диапазон1–4096: столько запросов в любойскользящейсекунде и столько outstanding mainзадач; превышение любого —всегда disconnect с RU/EN причиной. Повторы/уникальные/невалидные значения считаются одинаково, begin/endобаучитываются. Принятый Fenceend отдельно не отбрасывается, порядок относительноvanilla inventory сохранён безtickbuffer. Закрытыйbacklog не обращаетсякменю/миру; logout/stop закрываютдопуск, provenancecleanup прежний. Configevents публикуютvolatileint, Netty не читает mutableconfig/world/menu. Это не универсальнаязащитаvanilla/другихмодов/decoding/DDoS и не оптимизацияsnapshotcopies12.

**Приёмка:** автор протестировал330 и подтвердил штатную работу; PERF-001/6/10 закрыты в331 по его прямому разрешению. Не перечислять неназванные отдельные сценарии как пройденные. В331 исправлена только RU/EN подсказка настройки порога, механика330 неизменна. [Хроника приёмки](HISTORY.md#perf-001-accepted331). Разбиение расчётов не требуется по решению автора; budget не hard-msгарантия. PlotnickBlock/election/прогрев5×5/PNG/баланс/radiationlaw/legacy/перенос unchanged.

**Дополнительные ответы автора перед доставкой329:** разные режимы одной кнопки —разные типы задач/КД (оборудование↔руды дляMARK/NETWORK; LINKсамостоятелен). При смене карты доbegin использовать **текущую** карту, а не отменять запрос. Pendingперепривязываетсякновомутипу доbegin и повторнопроходитегоКД; обходаdeadlineпереключениемкарты нет. Невалиднаяактуальнаякартаотсекаетсядоbegin безКД, начатая ошибкапо-прежнемуставитКД.

**Локализация настройки331:** `floodRequestThreshold.tooltip` имеет отдельныеRU/EN тексты; в русском GUI больше не требуется английский TOMLcommentfallback. Лимит128, диапазон1–4096, slidingwindow/outstanding/disconnect неизменны. Будущее отображение сообщений Плотника — только [D-PLOT1](DEFFERED.md#d-plot1), не реализация этого шага.

## Плотник: целевая региональная защита —0.3.332

PERF-001/9 реализован optional WE/WG bridge и закрыт по решению автора; native-прогона не было, отдельной текущей приёмки нет. Перед любой правкой (work/drill/bore pipe с добычей/боковой всос руды/демонтаж/TNT) проверяется только целевая клетка, не корпус и не весь3×3. Оба place/break разрешения: explicit ALLOW либо fallback от build ALLOW на UNSET; любой DENY этих флагов/build запрещает. Pistons обязательно explicit ALLOW. Отдельно разрешён автором global build ALLOW fallback с native priority/group/implicit-build barriers. Известный installed-broken WG/WE/world bridge/data — deny+серверная диагностика, не nearby-player fallback. Без WG прежние NeoForge protection events/cache и механика сохранены; очереди/retry/списания/выдача/energy не переписаны. Детали — [AUTOMINER](AUTOMINER.md#perf-001-wg332), [INTEGRATIONS](INTEGRATIONS.md#perf-001-wg332). 12/13/14 и D-PLOT1 не реализовывались.

**Смена статуса01.11.2026:** №9 закрыт решением автора без нового native-доказательства;13/14 → [D-PIPE2](DEFFERED.md#d-pipe2),12 → [D-PERF12](DEFFERED.md#d-perf12). Реализация deferred не разрешена. [Хроника](HISTORY.md#status-reset332).

<a id="crit-review332"></a>
## CRIT-1/CRIT-2 — реализация333, приёмка334

CRIT-1: поколение панели и точные живые владельцы, clicked/direct quickMove guard до cursor-debit, стандартное закрытие устаревшего GUI по решению автора; не remap/поздний возврат/перестройка реактора. CRIT-2: отдельный зарегистрированный radiation redirect для двух commit-веток SidedInvWrapper, accepted-copy + старый слот до grow; SlotCapacity/обычный InvWrapper/физика/баланс не менялись.

Headless production-regression1692+2566 assertions PASS; exact462183e baseline2/2 и mutants7/7 отклонены по AssertionError. MC/click/close/weaving/storage doubles — не native-сервер. Четыре новых CriticalStateGameTests добавлены, не запущены здесь; автор подтвердил оба теста/применение фиксов и закрыл пункты в334. Нельзя выводить полный счёт native GameTest или подробную save-load матрицу из этой краткой приёмки. [CRIT-1](REACTORS.md#crit-1), [CRIT-2](RAD_ITEMS.md#crit-2), [CURRENT](CURRENT-STATE.md), [AUDIT](AUDIT.md#crit333).

## Единая очередь авторских пакетов 332

Историческое состояние после 334: пакет02/CRIT-1/CRIT-2 принят автором; HUD-NODE1/REACT-VAL1/REACT-VAL2 позже закрыты автором в 335. Трубные A3/A5/13/14/остаток 3 — D-PIPE2; радиационная стоимость 12 — D-PERF12. CONTENT-1/A4 отложен отдельно: у third_grinder keyG=second_grinder не используется в PHP/P P/PSP, native loader по отчёту отвергает рецепт. JSON/регистрация блока/JEI-категория не доказывают наличие crafting recipe. Не удалять G ради зелёного лога и не придумывать другой рисунок без согласования. Рецепт не исправлялся в 333. Старые сметы устройств/JEI/прочие uncategorized пункты к этим пакетам не присоединены. [Полная очередь](DEFFERED.md).


Предыдущая редакция: [до CRIT333](archive/editions/0.3.332/OUTDATED_BEFORE_CRIT333_MACHINES.md); [решение и проверки](HISTORY.md#crit333).


<a id="reactor-review334"></a>
## Новые наблюдения после приёмки334

В CURRENT добавлены **HUD-NODE1** (мигает счётчик у любой сшитой группы), **REACT-VAL1** (режим встроенного порта не должен расформировывать реактор/требовать break-place) и **REACT-VAL2** (после поршневого возврата обшивки formed и реальная доступность GUI/портов должны совпадать). Это зарегистрированные проблемы, не новые выполненные фиксы. Сохраняются ресурсы/температура/топливные владельцы и CRIT-1, потолок реактора16 364GTH/т на вывод и лимиты труб. Не затрагивать standalone-режимы прочих сетей и классический цикл парогенератора/турбины; их авторский положительный контроль не выдаётся за новый агентский тест.

[CURRENT](CURRENT-STATE.md), [решение и доказательства](HISTORY.md#reactor-review334), [предыдущая редакция](archive/editions/0.3.334/OUTDATED_BEFORE_REACTOR_REVIEW334_MACHINES.md). Код в этом документальном шаге не менялся.


<a id="embedded-port335"></a>
## 0.3.335: сетевой индекс, порты и тик панели

`NodeClumpIndex.kindOf` получил отдельный reactor-гвард `if (ReactorStructure.isMember(level, pos)) return null;` при сохранённой дословно строке turbine/steamgen. `NodeClumpIndex.detachPorts(level, ports)` теперь вызывается для **всех** boundary-портов сформированного реактора, а после распада `invalidateController` заново вызывает `onNodeChanged` для бывших портов — индекс не оставляет «призрачных» узлов и не теряет нормальные узлы.

`PipeFlowNetwork` добавлены `AllFlowRequestPayload` (`pipe_flow_all_request`) и `PortInfoPayload` (`pipe_port_info`), `respondAll` (шесть `FlowPayload` одним запросом), `clumpSizeForHud` (сумма `NodeClumpIndex.sizeAt` по внешним соседям порта). `FlowPayload(BlockPos pos, int typeId, long generationMilli, long heatMilli, long waterMilli, long lossMilli, int clumpSize)` и `ByteBufCodecs.VAR_INT, FlowPayload::clumpSize` не изменились. `PipeRouting` получил два закомментированных места вызова `EmbeddedPortMode.resolve(...)`; `PipeMode mode = modeOf(pstate, type);` **`не`** подменялся.

`ReactorControlPanelBlockEntity.serverTick` вызывает `ReactorStructure.tickPistonRevalidation(serverLevel, this)`; `clearAll` панели чистит `invalidateAt` и `panelUnloaded`. `WrenchHud` отделил счётчик клампа от свежести flow и показывает подсказку вшитого порта. После приёмки автора `PipeFlowNetwork.respondAll(..., probe)` присылает `PortInfoPayload(pos, int ownerId)` пачкой по области, а клиент кэширует владельца по `BlockPos` без TTL и не рисует классическую строку до подтверждения; подсказка стала многострочной ГОСТ-формой. Баланс, `REACTOR_GTH_PER_PORT_MILLI`, буферы, `Sinks`, `D-PIPE2` вне этого шага. [REACTORS](REACTORS.md#embedded-port335), [AUDIO_VISUAL](AUDIO_VISUAL.md#embedded-port335), [приёмка](HISTORY.md#v-0-3-335-accept).

## 0.3.336: политика режимов в маршрутизаторе

`EmbeddedPortMode` перестал быть заглушкой: `nodeMode`/`allowsIntake`/`allowsOutput`/`resolve`, потолок `portCap` (структурный, но не ниже лимита трубы) и общий бюджет на сумму приёма и выдачи. `PipeRouting` гейтит выдачу из сборки, режет `effectiveBudget`, списывает факт и оборачивает приёмники портов в `cappedIntake`; `WrenchHud` показывает `nodeMode`. `PipeFlowLedger`, левелинг дорожек, `REACTOR_GTH_PER_PORT_MILLI`, буферы, `Sinks` и `D-PIPE2` вне этого шага. [REACTORS](REACTORS.md), [AUDIO_VISUAL](AUDIO_VISUAL.md), [AUDIT](AUDIT.md#portmode336), [хроника](HISTORY.md#v-0-3-336).

## 0.3.337: сетевой лимит под частоту опроса потока

`PipeFlowNetwork.java`: `FLOW_REQUESTS_PER_WINDOW = 24` вместо `8` для `pipeFlowAll` и `pipeItemFlow`, потому что клиент в `WrenchHud.java` теперь запрашивает поток каждые `FLOW_REQUEST_INTERVAL = 2` тика — прежние 8/20 молча отбрасывали бы часть пакетов. `REQUEST_INTERVAL = 5` для фильтра/вольфрама, `PortInfoPayload(pos,int ownerId)`, `PORT_PROBE_RADIUS = 3`, `PORT_PROBE_LIMIT = 96` и пакетная выдача владельцев не изменились. Политика режимов `EmbeddedPortMode` и `PipeRouting` 0.3.336 не переписывалась: D-PORTMODE1 закрыт по игровой приёмке автора. [AUDIT](AUDIT.md#hud337), [HISTORY](HISTORY.md#v-0-3-337), [правила](RULES.md).

### Приёмочная правка 0.3.337: серверный срез, а не «строка априори»

`PipeFlowNetwork.respond`, кламп-ветка и `respondItemFlow` переведены с мгновенного `FlowTracker.get(...)`/`ItemFlowTracker.get(...)` (окно ≤1 тик) на `getHud(...)` с `HUD_WINDOW_TICKS = 2` — последний подтверждённый срез в ед./тик за интервал обновления цифр. Именно этот срез при 100 % постоянном потоке периодически давал ложный ноль и вызывал багованное «1 сек есть / 1 сек нет». `get()` для компаратора/редстоуна и `FlowTracker.getLoss` (исторический пин 0.3.104) не тронуты; предметы `count <= 0` в HUD не уходят, `FLOW_REQUESTS_PER_WINDOW = 24` сохранён. [HISTORY](HISTORY.md#v-0-3-337-accept), [AUDIT](AUDIT.md#hud337-accept).

**Итог 0.3.337.** Реализация серверного окна `getHud` и фильтра потоков >0 принята автором в игре; задача закрыта, удержание до 0.3.341. [HISTORY](HISTORY.md#v-0-3-337-closed).

<a id="pipe338"></a>
## D-PIPE2 — взаимодействие машин с трубами, 0.3.338

Машины сохраняют прежние публичные вызовы `PipeRouting.drain`/`drainFromMultiblockPort` и списывают только фактический `sourceTaken` (принятое + потери). Ресурсы не резервируются и не изымаются на время PENDING. До готовности полного набора маршрутов затронутая передача ждёт; уже готовые независимые запросы продолжаются. Все entry-параллели, max-min, физические лимиты и потери сохранены. Receiver разрешается живым; перед записью проверяется физический BE. Кэшируются геометрические пути, не захваченный receiver.

Предметный узел делит per-Item allowance между всеми входными гранями на один игровой тик, повторный вызов его не обнуляет; общий throughput тоже учитывает уже переданное. Независимые узлы сохраняют собственные лимиты. Фильтр прекращает работу до поиска, если буфер пуст и ни одна sided-грань не даёт извлекаемый предмет; пустые source-адреса всё равно исключены из получателей. Оба канала фильтра/отсеивателя используют общий поиск, прежний powered-delete/защита отходов/лимиты веток не меняются.

Обычные/двойные сундуки, sided-входы, alias, цикл/возврат за тик и радиационный sidecar сохраняются. Geometry lease отзывается при block/BE/chunk edit; проверка пути не перечитывает все трубы перед каждым предметом. Container identity проверяется непосредственно перед записью. Динамические inventory-entities обнаруживаются отдельным проходом под бюджетом: запуск после 40 тиков, завершение на большой сети может занять дополнительные тики; до него старый полный снимок допускается только с живой проверкой владельца.

[Алгоритм и границы](CAPABILITIES.md#pipe338), [проверки](AUDIT.md#pipe338), [статус](CURRENT-STATE.md#d-pipe2). Сохранение баланса и native-проверки не означают подтверждённый TPS/FPS модпака автора.

<a id="pipe339"></a>
## D-PIPE2 / 0.3.339 — машинные переносы в A/B

Варианты отличаются обслуживанием топологии, не законом распределения. ItemRouting/ItemFilterRouting/PipeRouting получили одинаковые таймеры и счётчики; whole-node per-item лимит, лимиты одноштучных слотов, sidecar, защита циклов, live validation получателей/BE и потери сохранены. B использует до3 коридоров на ячейку-владельца и точные наблюдённые позиции; физический путь для ledger/HUD остаётся полным. Метрика NODE_ITEMS считает только обычные предметные узлы, не фильтры; resourceChargeMilli — списанное с источника, включая потери. Результат A/B зависит от одинакового реального производства, включая наполненность буферов. [Контракт](CAPABILITIES.md#pipe339), [проверки](AUDIT.md#pipe339).

<a id="pipe340"></a>
## 0.3.340 — сшивки и крафт гриндера

Режим труб B выбран автором; потери/бюджеты/распределение не изменены. Сохранение теперь включает универсальные сшивки всех тиров. Утрата их индекса после входа влияла и на серверный учёт сшитых узлов; исправление не является фиктивной цифрой HUD. Потерянные группы восстанавливает первый подходящий scheduled tick, затем данные сохраняются штатным SavedData. Порты сформированных структур остаются отдельными.

Гриндер III: автор утвердил центр G=second_grinder. Новый рисунок PHP/PGP/PSP, прочие ингредиенты и выход1прежние; JSON более не содержит неиспользуемого G. Производственные рецепты гриндера/скорости/гейты не менялись. [Проверки](AUDIT.md#pipe340), [прогрессия](PROGRESSION.md#grinder340).


0.3.341: `/gonzotech validate-03341` фиксирует только наблюдения C2S HUD и состояние загруженности перед существующими чтениями. Не меняет маршрутизацию, поток, доступность или работу Плотника; unloaded-наблюдение не доказывает последующую загрузку чанка. [Формат](AUDIT.md#validate-03341).


Мультиплеер 341: сервис труб общий на сервере, HUD отвечает запросившему игроку; общие GUI/буферы ещё требуют проверки двух клиентов. `SECTOR_PULSE` Плотника использует координаты без измерения; возможный межизмеренческий пересчёт и последствия ещё не измерены. [Матрица](../MULTIPLAYER_CORE_AUDIT.md).

<a id="tungsten342"></a>
## Вольфрамовый абсорбер: активность и сохранность тепла

Уточнение автора 0.3.342: активен и показывает HUD, если подключён тепловой carrier ИЛИ внутренний GTH >0. Неактивен только при обоих условиях: GTH=0 И нет подключения. BE/запас не удаляются при отключении. isActive использует внутренний буфер, не округлённый storedGth; даже остаток <1 GTH ещё активен. HUD получает этот серверный флаг. Тепло сохраняется/загружается и остывает по прежним формулам без подключения; новый приём требует действующего теплового подключения. Прежняя ёмкость 112000 GTH, охлаждение и пороги не ребалансились. По коду прежний дефект этого среза — скрытый HUD, а не очистка буфера при отсоединении.

Проверка подключения и ледяного охлаждения не загружает соседние чанки. HUD/его область и вспомогательный поиск владельца порта используют только загруженные цели. [Серверный контракт](CAPABILITIES.md#sec342), [проверки](AUDIT.md#sec342).

Нативный сценарий вольфрама 342 прошёл: холодный без подключения/с подключением; положительный запас после отключения; save/load; штатное остывание без обнуления; дробный остаток; деактивация при точном нуле и отсутствии трубы. Отрисовку GPU и ручную игру автора этот тест не проверяет.

<a id="factory353"></a>
## Свинцовый ящик: сохраняемый лут фабрики (0.3.353)

ThirdLeadChestBlockEntity сохраняет прежние 9 слотов/GUI/правила автоматизации, дополнительно реализует RandomizableContainer. Только новые фабричные ящики получают `chests/abandoned_factory_lead` и seed. До первого серверного обращения к содержимому NBT хранит LootTable/seed, после — Items; get/remove/set/isEmpty/clear/menu раскрывают таблицу единожды на серверном потоке. Пустой использованный ящик не пополняется после загрузки. Чужой поток не раскрывает лут. Обычные поставленные игроком ящики без таблицы работают как прежде. Радиационная физика и коэффициенты не менялись. [Состав](WORLDGEN.md#factory352), [сохранение](CAPABILITIES.md#factory353).

<a id="water359"></a>
## Водный контур перед обсуждением температуры — срез 0.3.359

Это **разбор текущего кода**, не реализация температурной реформы. Ёмкости — mB, 1000 mB = игровое ведро. Для многоблоков указана формула общей ёмкости контроллера, не ёмкость каждого порта. Приём/выдача воды без температуры не становятся термодинамикой из-за наличия GTH в другом буфере. Источники базовых констант: [MachineDefs](../src/main/java/com/gonzotech/machines/energy/MachineDefs.java), [SecondTierDefs](../src/main/java/com/gonzotech/machines/energy/SecondTierDefs.java).

| Механизм | Описание | Сколько хранит воды | Процессы над водой |
|---|---|---|---|
| [Помпа I](../src/main/java/com/gonzotech/machines/block/entity/PumpBlockEntity.java) | Забор из мира, раздача и наполнение тары | 24 000 | Забирает источник/воду waterlogged-блока: +1000. Отдаёт по трубам. Ведро расходует 1000; пузырёк требует наличие ≥1, но фактически воду не списывает. Внешний receiveWater возвращает 0. Температуры/солёности источника нет |
| [Помпа II](../src/main/java/com/gonzotech/machines/block/entity/SecondPumpBlockEntity.java) | Более быстрый водозабор и выдача | 21 000 | +1000 за убранный источник; выдача до396/тик. Нет собственного наполнения тары. Температуры/солёности нет |
| [Паровой котёл I](../src/main/java/com/gonzotech/machines/block/entity/BoilerBlockEntity.java) | Топка + GTH → пар | 8000 воды +8000 пара | 20 воды →20 пара за рабочий тик, нужна соседняя топка; вход из трубы/ведра. Пассивно 1 пара →1 воды/тик. Температура воды не рассчитывается |
| [Стирлинг](../src/main/java/com/gonzotech/machines/block/entity/StirlingBlockEntity.java) | Пар → GTU, возврат части воды | 2000 конденсата +6000 пара | Тратит40 пара/тик, возвращает6+5×число соседних конденсаторов воды; дополнительно пассивно1 пара→1 воды. Переполнение возврата теряется; заполнение снижает КПД. Температуры нет |
| [Конденсатор I](../src/main/java/com/gonzotech/machines/block/entity/CondenserBlockEntity.java) | Приставка к Стирлингу | 0 | Соседство увеличивает возврат воды у самого Стирлинга на5/тик. Отдельного водного бака/термопроцесса нет |
| [Генератор булыжника I](../src/main/java/com/gonzotech/machines/block/entity/CobbleGeneratorBlockEntity.java) | Производство породы, нужно ведро лавы | 6000 | В начале операции расходует1000 воды; далее GTU/таймер. Лава — условие наличия, температурного смешивания нет |
| [Генератор булыжника II](../src/main/java/com/gonzotech/machines/block/entity/SecondCobbleGeneratorBlockEntity.java) | Следующий тир производства породы | 9000 | Аналогично1000 на начало операции, вода без температурного состояния |
| [Центрифуга II](../src/main/java/com/gonzotech/machines/block/entity/CentrifugeBlockEntity.java) | Горячая промывка сырья | 6000 обычной (скрытый бак) +8000 кипятка | Электрический нагрев16 воды→16 кипятка/тик за1,6GTU. Принятый пар немедленно становится кипятком1:1. Остывание1/тик обратно в воду; переполнение холодного бака теряется. Промывка расходует1000 кипятка за240 оплаченных тиков |
| [ПЦФСОЗ III](../src/main/java/com/gonzotech/machines/block/entity/PcfsozBlockEntity.java) | Горячее разделение шлаков | 8000 обычной (скрытый бак) +9000 кипятка | Нагрев32→32/тик за3,2GTU; входящий пар→кипяток1:1; остывание1/тик. Разделение расходует32 кипятка/рабочий тик |
| [Парогенератор](../src/main/java/com/gonzotech/machines/block/entity/SteamGenCoreBlockEntity.java) | Многоблок GTH + вода → пар | 256×C воды; 512×C пара, C — число ядер; вне сборки0 | За цикл тратит воду/GTH и производит пар по кривой числа/качества теплообменников; это не перевод всей воды при100°C. Пассивная потеря1 пара/тик без возврата воды. Формулы [SteamGenMath](../src/main/java/com/gonzotech/machines/steamgen/SteamGenMath.java) |
| [Турбина](../src/main/java/com/gonzotech/machines/block/entity/TurbineRotorBlockEntity.java) | Пар → GTU | Воды0; пар по [TurbineMath.steamCapacity](../src/main/java/com/gonzotech/machines/turbine/TurbineMath.java), 1000×эффективное число роторов с округлением | Потребляет пар; водного выхода/возврата конденсата сейчас нет. Важна для будущего ПВД, хотя воду напрямую не принимает |
| [Реактор I](../src/main/java/com/gonzotech/machines/reactor/ReactorRuntime.java) | Водяная ванна активной зоны | 1024×L, L — сторона активной зоны2..16: 2048..16 384 | Вода участвует в расчёте состояния/теплоотдачи; уже есть modelWaterTemperature и pressure index. Это показания ванны, не свойство передаваемой жидкости. Обычная работа не списывает воду в пар; клапанный сброс уменьшает запас, аварийная очистка отдельно. Экспортируемого парового продукта нет |
| [Дистиллятор III](../src/main/java/com/gonzotech/machines/block/entity/DistillerBlockEntity.java) | Перегонка браги/сусла с водяным охлаждением | 2048 воды +512 кипятка; сырьё/дистиллят отдельно | Каждый рабочий тик20 холодной→20 кипятка. Для работы нужны запас холодной и место горячей, выход кипятка в сеть. Градусы не рассчитывает |
| [Змеевиковый конденсатор III](../src/main/java/com/gonzotech/machines/block/entity/SnaketypeCondenserBlockEntity.java) | Кипяток → возвратная вода | 8064 кипятка +8064 воды | Перевод1:1, базово2/тик; каждый соседний лёд даёт+1/+3/+7/+12/+29 по типу. При полном холодном баке останавливается. Остывание — смена типа, не уменьшение температуры |
| [Наполнитель III](../src/main/java/com/gonzotech/machines/block/entity/FillerBlockEntity.java) | Тара, смешивание и реакции | Два универсальных бака по9000; суммарно до18 000 воды, либо вода/кипяток/другой ресурс | Приём/выдача тары и жидкости. Кальцит добавляет солёность; из раствора извлекается соль. Вода расходуется в кислоту, хлорид кальция, получение кальцита из костных блоков. Кипяток хранится/переносится отдельным типом, собственной температуры нет. Подробности ниже |
| [Канистра: предмет и блок](../src/main/java/com/gonzotech/core/block/entity/CanisterBlockEntity.java) | Перенос/хранение, не производственный станок | 8000 общего объёма | Хранит water либо hot_water отдельно. Для water есть salt_mb; ручное извлечение сохраняет пропорцию соли. Трубный receiveWater передаёт только объём, без состава и температуры. [Предмет](../src/main/java/com/gonzotech/core/item/CanisterItem.java) сохраняет содержимое в данных |
| [Трубы/узлы](../src/main/java/com/gonzotech/machines/network/PipeType.java) | Доставка между перечисленными баками | Собственного водного резервуара0 | WATER, STEAM и BOILING_WATER — три разных маршрутизируемых типа. [Sinks](../src/main/java/com/gonzotech/machines/energy/Sinks.java) передают amount/simulate, без температуры/солёности; GTH — отдельный канал |

**Отдельно проверенные устройства без самостоятельного водного контура:** химзавод принимает GTU и предметы, водного бака нет; чан создаёт/сбраживает брагу (16 384); сусловарочный котёл работает с брагой/суслом (по12 288); ректификатор с дистиллятом/ректификатом (9984/7168); краник с суслом1024 и дистиллятом256. Топки/нагреватели передают GTH, теплообменные ячейки влияют на парогенератор — отдельные резервуары воды у них не возникают. Эти водосодержащие жидкости не следует автоматически включать в реформу чистой воды. Источники: FermentationVatBlockEntity, WortKettleBlockEntity, RectifierBlockEntity, DispensingTapBlockEntity, ChemicalPlantBlockEntity.

### Что именно есть у наполнителя и солёности сейчас

- Salt_mb хранится у канистры и в двух баках наполнителя. Это не всеобщая шкала ванильной воды/каждой машины. Наполнение через обычные водные Sinks не переносит солевую массу; трубный слив наполнителя также не передаёт её приёмнику. Перенос через канистру отдельно учитывает соль. Нельзя обещать сохранение солёности во всём контуре на текущем API.
- Растворение кальцита добавляет5 salt_mb/тик30 тиков (ограничено количеством воды), объём воды не убывает. «Выпаривание соли» тратит11GTH/тик120 тиков и удаляет128 salt_mb за предмет соли, **не уменьшает water amount и не создаёт пар**. Это действующая игровая абстракция, не реализованное испарение воды.
- Серная кислота:23 воды→17 кислоты за оплаченный шаг, цикл90 тиков. Хлорид кальция:12 воды за шаг. В этих ветках при недостаче воды текущий код может продолжать оплаченный таймер; это надо учитывать отдельно перед ужесточением сохранения массы, а не исправлять попутно.
- Кальцит из костных блоков: константа128 воды на блок,32 тика на блок. Фактическая ветка case9 вычисляет расход за тик как batch×128/32 при общей длительности batch×32; при batch>1 это отличается от линейной заявленной сметы. Отмечено для последующего решения; текущим патчем не исправлялось.
- Ведро воды/рыбы даёт котлу1000, рыхлый снег500 через [WaterProviders](../src/main/java/com/gonzotech/machines/energy/WaterProviders.java), без отдельной температуры/энергии таяния. Вода из world source у помп тоже только объём.

### Граница следующего шага (предложение, не текущий runtime)

Для первого этапа логично дать **новым** механизмам реактора II/ПВД общий контейнер воды с объёмом, солевой массой и тепловым состоянием. Но этого мало для подключения к прежним трубам: понадобится явный способ передавать эти свойства или явно обозначенные переходники между старой и новой системой. Иначе температура исчезнет при первом переливе.

Перед реализацией нужно определить: откуда берётся температура входящей мировой/ведёрной воды; как смешивать и делить порции с сохранением тепла и соли; куда уходит соль при испарении; что означает давление и какой порог превращения применяется; сколько энергии требует переход; как ведут себя полные баки и выгруженные машины; как читать старые сохранения без новых полей. Простое правило «весь объём >100 → пар» само по себе не определяет расход тепла, давление, долю испарения и сохранение примесей. Для ПВД температуру и давление следует проектировать совместно; точные значения автор ещё не выбрал.

Старые котёл/Стирлинг могут первое время сохранить прежние процессы через явно описанную границу совместимости; их перевод на новую физику будет отдельным балансным шагом. Реактор I уже имеет собственную модель ванны: её показания нельзя молча подменять температурой транспортного бака. Реформа ванильной воды во всём мире для такого первого этапа не обязательна.
