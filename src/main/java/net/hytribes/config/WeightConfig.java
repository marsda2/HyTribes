package net.hytribes.config;

import com.hypixel.hytale.api.config.BuilderCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.KeyedCodec;
import java.util.HashMap;
import java.util.Map;

public class WeightConfig {
    public static final BuilderCodec<WeightConfig> CODEC = BuilderCodec.builder(WeightConfig.class, WeightConfig::new)
        .append(new KeyedCodec<Map<String, Double>>("ItemWeights", Codec.unboundedMap(Codec.STRING, Codec.DOUBLE)),
                (c, v, i) -> c.ItemWeights = v, (c, i) -> c.ItemWeights)
        .append(new KeyedCodec<Double>("MaxCarryWeight", Codec.DOUBLE),
                (c, v, i) -> c.MaxCarryWeight = v, (c, i) -> c.MaxCarryWeight)
        .add().build();

    public Map<String, Double> ItemWeights = new HashMap<>();
    public double MaxCarryWeight = 100.0;
    public WeightConfig() {
        ItemWeights.put("hytale:stone", 0.2);
        ItemWeights.put("hytale:plate_armor", 25.0);
    }
}
