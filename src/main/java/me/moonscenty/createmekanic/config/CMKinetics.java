package me.moonscenty.createmekanic.config;

import net.createmod.catnip.config.ConfigBase;

/** 회전력 관련 설정을 Create처럼 한 묶음으로 둔다. */
public class CMKinetics extends ConfigBase {

    public final CMStress stressValues = this.nested(1, CMStress::new, "Fine tune the kinetic stats of individual components");

    @Override
    public String getName() {
        return "kinetics";
    }
}
