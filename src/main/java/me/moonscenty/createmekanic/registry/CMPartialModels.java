package me.moonscenty.createmekanic.registry;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

import me.moonscenty.createmekanic.CreateMekanic;

/** 블록 모델과 따로 애니메이션되는 부분 모델. */
public class CMPartialModels {

    /** Mechanical Enricher의 헤드와 기둥. */
    public static final PartialModel MECHANICAL_ENRICHER_HEAD = block("mechanical_enricher/head");

    /** Mechanical Compressor의 앞쪽 축과 움직이는 헤드. */
    public static final PartialModel MECHANICAL_COMPRESSOR_SHAFT = block("mechanical_compressor/shaft");
    public static final PartialModel MECHANICAL_COMPRESSOR_HEAD = block("mechanical_compressor/head");

    /** Mechanical Combiner의 헤드·막대·톱니바퀴. Mixer 것을 복사해 따로 손볼 수 있게 했다. */
    public static final PartialModel MECHANICAL_COMBINER_HEAD = block("mechanical_combiner/head");
    public static final PartialModel MECHANICAL_COMBINER_POLE = block("mechanical_combiner/pole");
    public static final PartialModel MECHANICAL_COMBINER_COGWHEEL = block("mechanical_combiner/cogwheel");

    /** Mechanical Metallurgic Infuser의 노즐 세 마디(작동 중 벌어진다)와 톱니바퀴. */
    public static final PartialModel MECHANICAL_METALLURGIC_INFUSER_TOP = block("mechanical_metallurgic_infuser/top");
    public static final PartialModel MECHANICAL_METALLURGIC_INFUSER_MIDDLE = block("mechanical_metallurgic_infuser/middle");
    public static final PartialModel MECHANICAL_METALLURGIC_INFUSER_BOTTOM = block("mechanical_metallurgic_infuser/bottom");
    public static final PartialModel MECHANICAL_METALLURGIC_INFUSER_COGWHEEL = block("mechanical_metallurgic_infuser/cogwheel");

    /** Purification Vibrator의 흔들리는 윗부분(고정된 받침 위 전부). */
    public static final PartialModel PURIFICATION_VIBRATOR_HEAD = block("purification_vibrator/head");

    /**
     * Basin을 품는 기계에 끼운 Basin의 모습. 끼우는 것은 Create의 Basin 아이템 그대로이고, 이것은 그리는
     * 방식일 뿐이다. 다른 기계가 서 있는 Basin을 바꾸지 않고 닫힌 용기로 보이게 한다.
     */
    public static final PartialModel CLOSED_BASIN = block("closed_basin/block");

    /** Mechanical Crusher 안쪽의 도는 톱니바퀴와 축. Create Millstone 것에 텍스처만 바꿨다. */
    public static final PartialModel MECHANICAL_CRUSHER_COG = block("mechanical_crusher/inner");

    /** Mechanical Injection Chamber의 톱니바퀴, 내려찍는 헤드, 몸체의 화살표. */
    public static final PartialModel MECHANICAL_INJECTION_CHAMBER_COG = block("mechanical_injection_chamber/cog");
    public static final PartialModel MECHANICAL_INJECTION_CHAMBER_HEAD = block("mechanical_injection_chamber/head");
    public static final PartialModel MECHANICAL_INJECTION_CHAMBER_ARROWS = block("mechanical_injection_chamber/arrows");

    /** Mechanical Nucleosynthesizer의 톱니바퀴, 헤드, 화살표. Injection Chamber와 모양이 같고 헤드 판 테두리만 다르다. */
    public static final PartialModel MECHANICAL_NUCLEOSYNTHESIZER_COG = block("mechanical_nucleosynthesizer/cog");
    public static final PartialModel MECHANICAL_NUCLEOSYNTHESIZER_HEAD = block("mechanical_nucleosynthesizer/head");
    public static final PartialModel MECHANICAL_NUCLEOSYNTHESIZER_ARROWS = block("mechanical_nucleosynthesizer/arrows");

    /** Mechanical Reaction Chamber를 가로지르는 축. X축 기준으로 그려져 있다. */
    public static final PartialModel MECHANICAL_REACTION_CHAMBER_SHAFT = block("mechanical_reaction_chamber/shaft");

    /** Mechanical Crystallizer의 톱니바퀴, 내려찍는 헤드, 몸체의 화살표. Injection Chamber 것을 따로 복사했다. */
    public static final PartialModel MECHANICAL_CRYSTALLIZER_COG = block("mechanical_crystallizer/cog");
    public static final PartialModel MECHANICAL_CRYSTALLIZER_HEAD = block("mechanical_crystallizer/head");
    public static final PartialModel MECHANICAL_CRYSTALLIZER_ARROWS = block("mechanical_crystallizer/arrows");

    /** Mechanical Dissolution Chamber의 기울어지는 테이블. 피스톤 위 전부다. */
    public static final PartialModel MECHANICAL_DISSOLUTION_CHAMBER_HEAD = block("mechanical_dissolution_chamber/head");

    /** Mechanical Chemistry Infuser 뚜껑 위의 축과, 옆 탱크로 밀려 나가는 두 파이프. */
    public static final PartialModel MECHANICAL_CHEMISTRY_INFUSER_AXIS = block("mechanical_chemistry_infuser/axis");
    public static final PartialModel MECHANICAL_CHEMISTRY_INFUSER_LEFT_PIPE = block("mechanical_chemistry_infuser/left_pipe");
    public static final PartialModel MECHANICAL_CHEMISTRY_INFUSER_RIGHT_PIPE = block("mechanical_chemistry_infuser/right_pipe");

    /** Mechanical Oxidizer의 톱니바퀴, 내려찍는 헤드, 몸체의 화살표. Injection Chamber 것을 따로 복사했다. */
    public static final PartialModel MECHANICAL_OXIDIZER_COG = block("mechanical_oxidizer/cog");
    public static final PartialModel MECHANICAL_OXIDIZER_HEAD = block("mechanical_oxidizer/head");
    public static final PartialModel MECHANICAL_OXIDIZER_ARROWS = block("mechanical_oxidizer/arrows");

    /** Mechanical Washer의 스크루: 가운데 축에 날개 여섯 장, Y축으로 돈다. */
    public static final PartialModel MECHANICAL_WASHER_PROPELLER = block("mechanical_washer/propeller");

    /** Mechanical Condensentrator의 테이블 - Dissolution Chamber의 것을 뒤집었다. */
    public static final PartialModel MECHANICAL_CONDENSENTRATOR_HEAD = block("mechanical_condensentrator/head");

    /** Mechanical Electrolyzer의 막대와 헤드. Create Mixer의 것을 따로 복사해 고쳤다. */
    public static final PartialModel MECHANICAL_ELECTROLYZER_POLE = block("mechanical_electrolyzer/pole");
    public static final PartialModel MECHANICAL_ELECTROLYZER_HEAD = block("mechanical_electrolyzer/head");

    /**
     * Nutritional Liquid Mixer의 톱니바퀴, 막대, 헤드. 톱니바퀴는 Create의 축 없는 톱니바퀴를 이 기계 모델 위에
     * 맞게 7픽셀 올린 것이다.
     */
    public static final PartialModel NUTRITIONAL_LIQUID_MIXER_COGWHEEL = block("nutritional_liquid_mixer/cogwheel");
    public static final PartialModel NUTRITIONAL_LIQUID_MIXER_POLE = block("nutritional_liquid_mixer/pole");
    public static final PartialModel NUTRITIONAL_LIQUID_MIXER_HEAD = block("nutritional_liquid_mixer/head");

    /** Mechanical Isotopic Centrifuge의 흔들리는 테이블 - Dissolution Chamber의 것을 따로 복사했다. */
    public static final PartialModel MECHANICAL_ISOTOPIC_CENTRIFUGE_HEAD = block("mechanical_isotopic_centrifuge/head");

    private static PartialModel block(String path) {
        return PartialModel.of(CreateMekanic.asResource("block/" + path));
    }

    /** 클래스를 건드리기만 하면 필드가 스스로 등록된다. */
    public static void init() {
    }
}
