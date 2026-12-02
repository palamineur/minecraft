package com.noctalis;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Noctalis.MODID);

    public static final Supplier<EntityType<EclipseGuardian>> ECLIPSE_GUARDIAN = ENTITIES.register("eclipse_guardian",
            () -> EntityType.Builder.of(EclipseGuardian::new, MobCategory.MONSTER)
                    .sized(1.2f, 3.4f)
                    .clientTrackingRange(10)
                    .build("eclipse_guardian"));

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ECLIPSE_GUARDIAN.get(), EclipseGuardian.createAttributes().build());
    }
}
