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

    private static PartialModel block(String path) {
        return PartialModel.of(CreateMekanic.asResource("block/" + path));
    }

    /** 클래스를 건드리기만 하면 필드가 스스로 등록된다. */
    public static void init() {
    }
}
