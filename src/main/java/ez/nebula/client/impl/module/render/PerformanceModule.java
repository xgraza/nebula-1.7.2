package ez.nebula.client.impl.module.render;

import ez.nebula.client.api.manager.module.Module;
import ez.nebula.client.api.manager.module.trait.ModuleCategory;
import ez.nebula.client.api.manager.module.trait.ModuleInstance;
import ez.nebula.client.api.manager.module.trait.ModuleManifest;
import ez.nebula.client.api.setting.Setting;
import ez.nebula.client.util.render.world.EntityCulling;

/**
 * @author xgraza
 * @since 12/22/26
 */
@ModuleManifest(name = "Performance",
        description = "Render related performance modifications",
        category = ModuleCategory.RENDER)
public final class PerformanceModule extends Module
{
    @ModuleInstance
    public static PerformanceModule INSTANCE;

    private final Setting<Boolean> entityCullingSetting = builder("Entity Culling", true)
            .setDescription("If to stop rendering objects when not in camera view or you cannot see them through blocks")
            .onValueChanged((val) -> EntityCulling.reset())
            .build();
    private final Setting<Boolean> unfocusedFPSSetting = builder("Unfocused FPS", true)
            .setDescription("If to limit your FPS when not focused on the game")
            .build();

    @Override
    public void onDisable()
    {
        super.onDisable();
        EntityCulling.reset();
    }

    public boolean isUnfocusedFPS()
    {
        return isToggled() && unfocusedFPSSetting.getValue();
    }

    public boolean isEntityCulling()
    {
        return isToggled() && entityCullingSetting.getValue();
    }
}
