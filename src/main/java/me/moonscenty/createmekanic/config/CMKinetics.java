package me.moonscenty.createmekanic.config;

import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigInt;

/** 회전력 관련 설정을 Create처럼 한 묶음으로 둔다. */
public class CMKinetics extends ConfigBase {

    /** 256 RPM에서 틱당 16,384 FE. Mekanism Chargepad(틱당 최대 약 409,600 FE)보다 느리다. */
    public final ConfigInt chargepadEnergyPerRpm = this.i(64, 0, "chargepadEnergyPerRpm",
            "How much FE the Mechanical Chargepad puts in per tick for each RPM it spins at.");

    public final CMStress stressValues = this.nested(1, CMStress::new, "Fine tune the kinetic stats of individual components");

    @Override
    public String getName() {
        return "kinetics";
    }
}
