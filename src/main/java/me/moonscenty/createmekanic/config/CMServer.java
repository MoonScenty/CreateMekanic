package me.moonscenty.createmekanic.config;

import net.createmod.catnip.config.ConfigBase;

/** 서버 설정 루트. Stress 값은 멀티플레이에서 모두 같아야 하므로 서버 설정에 둔다. */
public class CMServer extends ConfigBase {

    public final CMKinetics kinetics =
            this.nested(0, CMKinetics::new, "Parameters and abilities of Create: Mekanic's machines");

    @Override
    public String getName() {
        return "server";
    }
}
