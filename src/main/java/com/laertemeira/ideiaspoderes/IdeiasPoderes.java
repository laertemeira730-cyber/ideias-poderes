package com.laertemeira.ideiaspoderes;

import com.laertemeira.ideiaspoderes.config.ModConfig;
import com.laertemeira.ideiaspoderes.network.ModNetwork;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;

@Mod(IdeiasPoderes.MODID)
public class IdeiasPoderes {

    public static final String MODID = "ideiaspoderes";

    public IdeiasPoderes() {
        ModNetwork.init();
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(Type.COMMON, ModConfig.SPEC);
    }
}
