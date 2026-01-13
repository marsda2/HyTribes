package net.hytribes.config;

import com.hypixel.hytale.api.config.BuilderCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.KeyedCodec;

public class CombatConfig {
    public static final BuilderCodec<CombatConfig> CODEC = BuilderCodec.builder(CombatConfig.class, CombatConfig::new)
        .append(new KeyedCodec<Integer>("CombatTagDuration", Codec.INT),
                (c, v, i) -> c.CombatTagDuration = v, (c, i) -> c.CombatTagDuration)
        .append(new KeyedCodec<Integer>("TpChannelTime", Codec.INT),
                (c, v, i) -> c.TpChannelTime = v, (c, i) -> c.TpChannelTime)
        .add().build();

    public int CombatTagDuration = 30;
    public int TpChannelTime = 5;
    public CombatConfig() {}
}
