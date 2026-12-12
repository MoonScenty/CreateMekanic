package me.moonscenty.createmekanic.content.vat;

import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;

/**
 * Create의 Mechanical Mixer처럼 위쪽 톱니바퀴로, Y축을 중심으로 돌리는 Vat.
 *
 * <p>{@link ICogWheel}이 있어야 옆 톱니바퀴가 이 기계를 돌릴 수 있다. 축으로 돌리는 Vat이 생길 수 있으므로
 * 공통 몸체에는 붙이지 않고 따로 둔다.</p>
 */
public abstract class CogVatBlock extends VatBlock implements ICogWheel {

    public CogVatBlock(Properties properties) {
        super(properties);
    }
}
