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

    private static PartialModel block(String path) {
        return PartialModel.of(CreateMekanic.asResource("block/" + path));
    }

    /** 클래스를 건드리기만 하면 필드가 스스로 등록된다. */
    public static void init() {
    }
}
