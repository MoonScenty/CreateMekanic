package me.moonscenty.createmekanic.content.chemistry;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mechanical Chemistry Infuser 세 칸의 히트박스. 모두 {@code facing=north} 기준으로 쓰고
 * {@link VoxelShaper}가 나머지 방향으로 돌린다.
 */
final class ChemistryInfuserShapes {

    private ChemistryInfuserShapes() {}

    /** 가운데: 받침, 그 위의 탱크. 일부러 꽉 찬 블록이 아니다 - {@link MechanicalChemistryInfuserBlock#getShape} 참고. */
    static final VoxelShaper MIDDLE = shape(
            Block.box(2, 0, 2, 14, 2, 14),
            Block.box(0, 2, 0, 16, 16, 16));

    /** 왼쪽 칸(북향일 때 가운데의 동쪽): 가운데의 옆판, 파이프, 받침 위의 왼쪽 탱크. */
    static final VoxelShaper LEFT = shape(
            Block.box(0, 0, 0, 4, 16, 16),
            Block.box(4, 3, 3, 10, 13, 13),
            Block.box(10, 2, 0, 16, 16, 16),
            Block.box(10, 0, 2, 14, 2, 14));

    /** 오른쪽 칸. 왼쪽을 좌우로 뒤집은 것. */
    static final VoxelShaper RIGHT = shape(
            Block.box(12, 0, 0, 16, 16, 16),
            Block.box(6, 3, 3, 12, 13, 13),
            Block.box(0, 2, 0, 6, 16, 16),
            Block.box(2, 0, 2, 6, 2, 14));

    private static VoxelShaper shape(VoxelShape first, VoxelShape... rest) {
        return VoxelShaper.forDirectional(Shapes.or(first, rest), Direction.NORTH);
    }
}
