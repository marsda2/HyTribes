package net.hytribes.config;

import com.hypixel.hytale.api.config.BuilderCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.KeyedCodec;
import java.util.List;

public class TribeConfig {
    // Simplificado para el ejemplo, en prod usaríamos un Map complejo de rangos
    public static final BuilderCodec<TribeConfig> CODEC = BuilderCodec.builder(TribeConfig.class, TribeConfig::new)
        .append(new KeyedCodec<List<String>>("DefaultPermissions", Codec.list(Codec.STRING)),
                (c, v, i) -> c.DefaultPermissions = v, (c, i) -> c.DefaultPermissions)
        .add().build();

    public List<String> DefaultPermissions = List.of("DOOR_ACCESS");
    public TribeConfig() {}
}
