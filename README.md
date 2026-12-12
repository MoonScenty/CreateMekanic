# Create: Mekanic

**Mekanism의 단일 블록 처리 기계를 Create의 회전력으로 다시 만든 애드온.**

Minecraft 1.21.1 · NeoForge 21.1.268 ·
[Create](https://github.com/Creators-of-Create/Create) 6.0.11 이상 ·
[Mekanism](https://github.com/mekanism/Mekanism) 10.7.19 이상 필요 ·
[JEI](https://github.com/mezz/JustEnoughItems) 선택

---

## 한눈에 보기

- **겉은 Create, 속은 Mekanism.** 기계는 톱니바퀴와 축으로 돌고, Basin·Depot·벨트·Funnel로 주고받습니다.
  처리하는 레시피는 Mekanism 것을 그대로 씁니다.
- **전력(FE)을 쓰지 않습니다.** Mekanism 기계의 전력 소모는 Create의 응력(SU)으로, 속도 업그레이드는 RPM으로
  바뀌었습니다.
- **새 레시피·아이템·화학물질이 없습니다.** 이 모드가 등록하는 것은 기계 블록뿐입니다. 재료와 화학물질은 모두
  `mekanism:` 것을 쓰므로, 데이터팩이나 다른 모드가 Mekanism 레시피를 바꾸면 이 모드 기계에도 그대로 적용됩니다.
- **커스텀 GUI가 없습니다.** 아이템·유체·기체는 모두 Basin, Depot, 벨트, Funnel, 파이프로 주고받습니다.
- **JEI 지원.** 기계마다 Create 스타일의 레시피 화면이 있고, Mekanism 레시피로 채워집니다.

---

## 기계 목록

| 기계 | Mekanism 원본 | 형태 | 응력 (SU/RPM) |
|---|---|---|---|
| Mechanical Enricher | Enrichment Chamber | 프레스. 아래 Depot·벨트·바닥의 아이템을 찍어 가공 | 4 |
| Mechanical Compressor | Osmium Compressor | 두 칸 깊이 기계. 뒤쪽 받침대는 본체가 직접 놓음 | 8 |
| Mechanical Combiner | Combiner | Basin 위의 Vat | 8 |
| Mechanical Metallurgic Infuser | Metallurgic Infuser | 회전으로 움직이는 Spout. 아래 아이템에 주입 물질을 떨어뜨림 | 8 |
| Purification Vibrator | Purification Chamber | Basin을 품고 함께 떠는 진동 테이블 | 8 |
| Mechanical Injection Chamber | Chemical Injection Chamber | Basin 위의 Vat. 기체 탱크 내장 | 8 |
| Mechanical Reaction Chamber | Pressurized Reaction Chamber | Basin 바로 위에 앉는 Vat. 기체 탱크 내장 | 8 |
| Mechanical Crystallizer | Chemical Crystallizer | Basin 위의 Vat. 화학 탱크 내장 | 8 |
| Mechanical Dissolution Chamber | Chemical Dissolution Chamber | Basin을 품고 천천히 기울어지는 테이블 | 16 |
| Mechanical Chemistry Infuser | Chemical Infuser | 세 칸짜리 기계. 양옆 탱크로 기체 둘을 받아 가운데에서 하나를 냄 | 8 |
| Mechanical Oxidizer | Chemical Oxidizer | Basin 위의 Vat. Basin의 아이템을 기체로 | 8 |
| Mechanical Washer | Chemical Washer | 스크루가 도는 밀폐 용기. 물을 직접 담음 | 8 |
| Mechanical Condensentrator | Rotary Condensentrator | Basin을 아래에 단 기계. Packed Ice 위에서 응축, 가열된 Blaze Burner 위에서 기화 | 16 |
| Mechanical Electrolyzer | Electrolytic Separator | 옆면 축으로 도는 Vat. Basin의 유체를 두 기체로 갈라 축 좌우 면에 따로 담음 | 16 |
| Nutritional Liquid Mixer | Nutritional Liquifier | Mixer 모양의 Vat. Basin의 음식을 Nutritional Paste로 | 8 |
| Mechanical Isotopic Centrifuge | Isotopic Centrifuge | Basin을 품고 수직축으로 흔드는 기계. 기체 → 기체 | 16 |
| Solar Neutron Collector | Solar Neutron Activator | 두 칸 높이. **축 없이 햇빛만으로** 작동 | 없음 |
| Mechanical Crusher | Crusher | Create Millstone을 옮긴 것 | 4 |
| Mechanical Sawmill | Precision Sawmill | Create Mechanical Saw를 옮긴 것. 항상 위를 보고 가공만 함 | 4 |

이름이 Mekanism 블록과 겹치는 기계는 `Mechanical`을 붙이거나 이름을 바꿨습니다.

### 기계별 참고 사항

- **Solar Neutron Collector**: Mekanism 원본도 전력 없이 햇빛으로만 돌기 때문에 이 기계만 회전력을 받지 않습니다.
  처리 속도 계산(바이옴 온도·습도, 해의 밝기, 비)도 원본과 같습니다.
- **Mechanical Crusher**: 입력 칸에 한 종류를 쌓아 둡니다. Mekanism 레시피 중 한 번에 여러 개를 먹는 것(나뭇잎
  10개 등)은 그만큼 모이면 처리합니다. 4배 광석 처리의 Clump → Dirty Dust도 여기서 합니다.
- **Mechanical Sawmill**: Create 톱과 달리 나무를 베지 않습니다. 부산물(톱밥 등)은 Mekanism 레시피의 확률대로
  나옵니다. 한 번에 여러 개를 먹는 레시피(횃불 4개 등)는 같은 아이템을 그만큼 모은 뒤 시작합니다.

---

## 만들지 않은 Mekanism 기계

| Mekanism 기계 | 이유 |
|---|---|
| Energized Smelter | 바닐라 제련 레시피만 쓰므로 Create Encased Fan의 Bulk Blasting·Bulk Smoking으로 대체 |
| Formulaic Assemblicator | Create Mechanical Crafter로 대체 |
| Electric Pump, Fluidic Plenisher | Create Mechanical Pump와 Hose Pulley로 대체 |
| Antiprotonic Nucleosynthesizer | 회전력으로 돌리는 것이 이 기계의 개념과 맞지 않음 |
| Pigment Extractor, Pigment Mixer, Painting Machine | 대상에서 제외 |
| Energy Cube, Radioactive Waste Barrel | 처리 기계가 아님 |
| Digital Miner, Seismic Vibrator, Chargepad, Laser 계열, Teleporter | 이 모드의 개념과 맞지 않음 |
| 멀티블록 전체 (Thermal Evaporation Plant, Induction Matrix, Boiler, Fission Reactor, SPS 등) | Mekanism 원본을 그대로 쓰면 됨 |

---

## 빌드

```
./gradlew build
```

결과물은 `build/libs/`에 생깁니다. Java 21이 필요합니다.

---

## 라이선스

[MIT](LICENSE). Create에서 가져와 고친 코드의 고지는 [LICENSE-THIRD-PARTY.md](LICENSE-THIRD-PARTY.md)에 있습니다.
