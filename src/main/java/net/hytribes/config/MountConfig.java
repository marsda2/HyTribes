package net.hytribes.config;

import com.hypixel.hytale.api.config.BuilderCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.KeyedCodec;
import java.util.HashMap;
import java.util.Map;

public class MountConfig {
    public static final BuilderCodec<MountConfig> CODEC = BuilderCodec.builder(MountConfig.class, MountConfig::new)
        .append(new KeyedCodec<Map<String, Double>>("MountCapacities", Codec.unboundedMap(Codec.STRING, Codec.DOUBLE)),
                (c, v, i) -> c.MountCapacities = v, (c, i) -> c.MountCapacities)
        .add().build();

    public Map<String, Double> MountCapacities = new HashMap<>();
    public MountConfig() {
        MountCapacities.put("hytale:triceratops", 800.0);
        MountCapacities.put("hytale:pteranodon", 150.0);
    }
}
