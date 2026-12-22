package ez.nebula.client.impl.module.render;

import ez.nebula.client.Nebula;
import ez.nebula.client.api.listener.EventListener;
import ez.nebula.client.api.listener.Subscribe;
import ez.nebula.client.api.listener.event.render.EventRender2D;
import ez.nebula.client.api.manager.hud.HUDElement;
import ez.nebula.client.api.manager.module.Module;
import ez.nebula.client.api.manager.module.trait.ModuleCategory;
import ez.nebula.client.api.manager.module.trait.ModuleInstance;
import ez.nebula.client.api.manager.module.trait.ModuleManifest;
import ez.nebula.client.api.setting.ColorSetting;
import ez.nebula.client.api.setting.EnumSetting;
import ez.nebula.client.api.setting.NumberSetting;
import ez.nebula.client.api.setting.Setting;
import ez.nebula.client.impl.gui.hud.HUDEditorScreen;
import ez.nebula.client.util.render.font.AWTFontRenderer;
import ez.nebula.client.util.render.gui.Render2D;
import net.minecraft.client.gui.GuiChat;

import java.awt.Color;

import static org.lwjgl.opengl.GL11.*;

/**
 * @author xgraza
 * @since 12/20/26
 */
@ModuleManifest(name = "HUD",
        description = "Displays client information and manages the look & feel",
        category = ModuleCategory.RENDER)
public final class HUDModule extends Module
{
    @ModuleInstance
    public static HUDModule INSTANCE;

    public final ColorSetting primaryColorSetting = colorBuilder("Primary Color", new Color(112, 82, 143))
            .setExemptClientSync(true)
            .setAllowTransparency(false)
            .setDescription("The primary client color")
            .build();
    public final EnumSetting<ColorMode> colorModeSetting = enumBuilder("Color Mode", ColorMode.STATIC)
            .setDescription("The client color mode")
            .build();
    public final NumberSetting<Float> minBrightnessSetting = numberBuilder("Minimum Brightness", 0.65f)
            .setMin(0.05f)
            .setMax(0.95f)
            .setScale(0.05f)
            .setDescription("The minimum brightness for the gradient rainbow")
            .setVisibility((value) -> colorModeSetting.getValue() == ColorMode.GRADIENT_RAINBOW)
            .build();
    public final NumberSetting<Double> speedSetting = numberBuilder("Speed", 2.5)
            .setMin(1.0)
            .setMax(10.0)
            .setScale(0.5)
            .setDescription("The speed at which the rainbow should go")
            .setVisibility((value) -> colorModeSetting.getValue() == ColorMode.RAINBOW)
            .build();
    public final Setting<Boolean> customFontSetting = builder("Custom Font", true)
            .setDescription("If to use the custom font")
            .build();
    private final Setting<Boolean> showGUISetting = builder("Open HUD Editor...", false)
            .setDescription("Click this to open the HUD editor")
            .onValueChanged(this::handleGUI)
            .build();

    private void handleGUI(final boolean value)
    {
        if (MC.thePlayer == null || MC.theWorld == null || !value)
        {
            return;
        }
        if (showGUISetting != null)
        {
            showGUISetting.setValue(false);
        }
        MC.displayGuiScreen(new HUDEditorScreen(MC.currentScreen));
    }

    @Subscribe
    private final EventListener<EventRender2D> render2DEventListener = event ->
    {
        if (MC.currentScreen instanceof HUDEditorScreen || MC.gameSettings.showDebugInfo)
        {
            return;
        }

        MC.mcProfiler.startSection("nebulaHud");

        glPushMatrix();
        glScaled(Render2D.getGUIScaleFactor(), Render2D.getGUIScaleFactor(), Render2D.getGUIScaleFactor());

        double maxPosY = event.getResolution().getScaledHeight_double();
        if (MC.currentScreen instanceof GuiChat)
        {
            maxPosY -= 15;
        }

        AWTFontRenderer.DYNAMIC_FONT_RESIZING = false;

        for (final HUDElement element : Nebula.HUD.getAll())
        {
            if (!element.isToggled())
            {
                continue;
            }

            final double translateY = ((element.getY() + element.getHeight()) - maxPosY);
            if (translateY >= 1)
            {
                glTranslated(0, -translateY, 0);
            }

            element.render(event.getResolution());

            if (translateY >= 1)
            {
                glTranslated(0, translateY, 0);
            }
        }

        AWTFontRenderer.DYNAMIC_FONT_RESIZING = true;

        glPopMatrix();

        MC.mcProfiler.endSection();
    };

    public enum ColorMode
    {
        STATIC, WHITE, RAINBOW, GRADIENT_RAINBOW
    }
}
