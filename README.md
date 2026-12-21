# Create: Mekanic

**Mekanism의 단일 블록 처리 기계를 Create의 회전력으로 다시 만든 애드온.**

Minecraft 1.21.1 · NeoForge 21.1.219 이상 ·
[Create](https://github.com/Creators-of-Create/Create) 6.0.10 이상 ·
[Mekanism](https://github.com/mekanism/Mekanism) 10.7.19 이상 필요 ·
[JEI](https://github.com/mezz/JustEnoughItems) 선택

---

## 한눈에 보기

- **겉은 Create, 속은 Mekanism.** 기계는 톱니바퀴와 축으로 돌고, Basin·Depot·벨트·Funnel로 주고받습니다.
  처리하는 레시피는 Mekanism 것을 그대로 씁니다.
- **전력(FE)을 쓰지 않습니다.** Mekanism 기계의 전력 소모는 Create의 응력(SU)으로, 속도 업그레이드는 RPM으로
  바뀌었습니다.
- **새 가공 레시피·화학물질이 없습니다.** 이 모드가 등록하는 것은 기계 블록과 Reinforced Steel Casing뿐입니다.
  재료와 화학물질은 모두 `mekanism:` 것을 쓰므로, 데이터팩이나 다른 모드가 Mekanism 레시피를 바꾸면 이 모드
  기계에도 그대로 적용됩니다.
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
| Mechanical Chargepad | Chargepad | 낮은 발판. 위에 올라선 플레이어와 Robit을 충전 | 8 |
| Mechanical Nucleosynthesizer | Antiprotonic Nucleosynthesizer | Basin 위의 Vat. 반물질 탱크 내장 | 16 |

이름이 Mekanism 블록과 겹치는 기계는 `Mechanical`을 붙이거나 이름을 바꿨습니다.

### 기계별 참고 사항

- **Solar Neutron Collector**: Mekanism 원본도 전력 없이 햇빛으로만 돌기 때문에 이 기계만 회전력을 받지 않습니다.
  처리 속도 계산(바이옴 온도·습도, 해의 밝기, 비)도 원본과 같습니다.
- **Mechanical Crusher**: 입력 칸에 한 종류를 쌓아 둡니다. Mekanism 레시피 중 한 번에 여러 개를 먹는 것(나뭇잎
  10개 등)은 그만큼 모이면 처리합니다. 4배 광석 처리의 Clump → Dirty Dust도 여기서 합니다.
- **Mechanical Sawmill**: Create 톱과 달리 나무를 베지 않습니다. 부산물(톱밥 등)은 Mekanism 레시피의 확률대로
  나옵니다. 한 번에 여러 개를 먹는 레시피(횃불 4개 등)는 같은 아이템을 그만큼 모은 뒤 시작합니다.
- **Mechanical Chargepad**: 아래에서 축으로 돌립니다. 위에 올라선 플레이어의 인벤토리·갑옷·Curios 슬롯에 있는
  전력 아이템과, Robit처럼 자체 배터리가 있는 개체를 충전합니다. Mekanism 아이템과 다른 모드의 FE 아이템을 모두
  충전합니다. 충전 속도는 회전 속도에 비례해 1 RPM마다 틱당 64 FE(256 RPM에서 틱당 16,384 FE)이고, 여럿이
  올라서면 나눠 받습니다. 서버 설정 `chargepadEnergyPerRpm`으로 바꿀 수 있습니다.
- **Mechanical Nucleosynthesizer**: Mechanical Injection Chamber와 같은 방식입니다. 아래 Basin의 아이템에 탱크의
  반물질을 써서 가공하고, 반물질은 가압 튜브로 넣습니다. 가공 시간은 Mekanism 레시피마다 정해진 시간을 따르며
  회전이 빠를수록 짧아집니다.

---

## Reinforced Steel Casing

Steel Casing의 테두리와 X자 보강재에 나무를 댄 케이싱입니다. 대부분의 기계 제작법에서 Mekanism Steel Casing
대신 들어갑니다.

- **만드는 법:** Create Andesite Casing과 같습니다. 설치한 껍질 벗긴 원목이나 껍질 벗긴 나무 블록에 Mekanism
  Steel Casing을 들고 우클릭합니다.
- Create 케이싱처럼 여러 개를 붙여 놓으면 테두리가 이어집니다.
- 도끼와 곡괭이로 캘 수 있고, Create가 케이싱(`create:casing` 태그)으로 인식합니다.

---

## 제작법

기계 제작법은 대응하는 Mekanism 기계의 제작법을 바탕으로, 일부 재료를 Create 쪽 재료로 바꾼 것입니다. 칸 배치는
Mekanism 원본과 같고, 아래 표의 재료만 다릅니다. 모든 제작법이 원본과 한 칸 이상 다르므로 Mekanism 기계와
제작법이 겹치지 않습니다.

| 기계 | Mekanism 원본에서 바뀐 재료 |
|---|---|
| Mechanical Enricher | Steel Casing → Reinforced Steel Casing |
| Mechanical Compressor | Steel Casing → Reinforced Steel Casing |
| Mechanical Combiner | Steel Casing → Reinforced Steel Casing |
| Mechanical Metallurgic Infuser | 가운데 오스뮴 → Andesite Alloy |
| Purification Vibrator | Enrichment Chamber → Mechanical Enricher |
| Mechanical Injection Chamber | Purification Chamber → Purification Vibrator |
| Mechanical Reaction Chamber | Enrichment Chamber → Mechanical Enricher |
| Mechanical Crystallizer | Steel Casing → Reinforced Steel Casing |
| Mechanical Dissolution Chamber | Steel Casing → Reinforced Steel Casing |
| Mechanical Chemistry Infuser | Steel Casing → Reinforced Steel Casing |
| Mechanical Oxidizer | Basic 회로 2개 → Precision Mechanism |
| Mechanical Washer | Steel Casing → Reinforced Steel Casing |
| Mechanical Condensentrator | Basic 회로 2개 → Precision Mechanism |
| Mechanical Electrolyzer | 아랫줄 철 2개 → Andesite Alloy |
| Nutritional Liquid Mixer | Steel Casing → Reinforced Steel Casing |
| Mechanical Isotopic Centrifuge | 아랫줄 가운데 납 → Andesite Alloy |
| Solar Neutron Collector | Steel Casing → Reinforced Steel Casing |
| Mechanical Crusher | Steel Casing → Reinforced Steel Casing |
| Mechanical Sawmill | Steel Casing → Reinforced Steel Casing |
| Mechanical Chargepad | 아랫줄 강철 2개 → Andesite Alloy |
| Mechanical Nucleosynthesizer | Steel Casing → Reinforced Steel Casing |

Mekanism 원본처럼 Mechanical Enricher → Purification Vibrator → Mechanical Injection Chamber 순서로, 앞 단계
기계를 재료로 넣어 다음 기계를 만듭니다. Mechanical Reaction Chamber에도 Mechanical Enricher가 들어갑니다.

---

## 만들지 않은 Mekanism 기계

| Mekanism 기계 | 이유 |
|---|---|
| Energized Smelter | 바닐라 제련 레시피만 쓰므로 Create Encased Fan의 Bulk Blasting·Bulk Smoking으로 대체 |
| Formulaic Assemblicator | Create Mechanical Crafter로 대체 |
| Electric Pump, Fluidic Plenisher | Create Mechanical Pump와 Hose Pulley로 대체 |
| Pigment Extractor, Pigment Mixer, Painting Machine | 대상에서 제외 |
| Energy Cube, Radioactive Waste Barrel | 처리 기계가 아님 |
| Digital Miner, Seismic Vibrator, Laser 계열, Teleporter | 이 모드의 개념과 맞지 않음 |
| 멀티블록 전체 (Thermal Evaporation Plant, Induction Matrix, Boiler, Fission Reactor, SPS 등) | Mekanism 원본을 그대로 쓰면 됨 |

---

## 빌드

```
./gradlew build
```

결과물은 `build/libs/`에 생깁니다. Java 21이 필요합니다.

---

## 라이선스

[MIT](LICENSE). 다른 모드에서 가져온 코드와 리소스의 고지는
[LICENSE-THIRD-PARTY.md](LICENSE-THIRD-PARTY.md)에 있습니다.
