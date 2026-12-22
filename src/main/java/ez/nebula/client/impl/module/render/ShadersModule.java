package ez.nebula.client.impl.module.render;

import ez.nebula.client.api.listener.EventListener;
import ez.nebula.client.api.listener.IEventPriorities;
import ez.nebula.client.api.listener.Subscribe;
import ez.nebula.client.api.listener.event.game.EventUpdate;
import ez.nebula.client.api.listener.event.render.EventRender3D;
import ez.nebula.client.api.manager.module.Module;
import ez.nebula.client.api.manager.module.trait.ModuleCategory;
import ez.nebula.client.api.manager.module.trait.ModuleInstance;
import ez.nebula.client.api.manager.module.trait.ModuleManifest;
import ez.nebula.client.api.manager.theme.Theme;
import ez.nebula.client.api.setting.NumberSetting;
import ez.nebula.client.api.setting.Setting;
import ez.nebula.client.impl.module.player.FreecamModule;
import ez.nebula.client.util.minecraft.player.EntityUtil;
import ez.nebula.client.util.render.RenderUtil;
import ez.nebula.client.util.render.gui.Render2D;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.*;

import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL11.GL_ALPHA_TEST;
import static org.lwjgl.opengl.GL11.GL_BLEND;
import static org.lwjgl.opengl.GL11.GL_CULL_FACE;
import static org.lwjgl.opengl.GL11.GL_ONE;
import static org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA;
import static org.lwjgl.opengl.GL11.GL_QUADS;
import static org.lwjgl.opengl.GL11.GL_SRC_ALPHA;
import static org.lwjgl.opengl.GL11.GL_TEXTURE_2D;
import static org.lwjgl.opengl.GL11.glBegin;
import static org.lwjgl.opengl.GL11.glBindTexture;
import static org.lwjgl.opengl.GL11.glDepthMask;
import static org.lwjgl.opengl.GL11.glDisable;
import static org.lwjgl.opengl.GL11.glEnable;
import static org.lwjgl.opengl.GL11.glEnd;
import static org.lwjgl.opengl.GL11.glPopAttrib;
import static org.lwjgl.opengl.GL11.glPopMatrix;
import static org.lwjgl.opengl.GL11.glTexCoord2d;
import static org.lwjgl.opengl.GL11.glVertex2d;

/**
 * @author xgraza
 * @since 12/22/26
 */
@ModuleManifest(name = "Shaders",
        description = "Renders shaders on objects",
        category = ModuleCategory.RENDER)
public final class ShadersModule extends Module
{
    @ModuleInstance
    public static ShadersModule INSTANCE;

    private final NumberSetting<Float> lineWidthSetting = numberBuilder("Line Width", 1.5f)
            .setMin(0.5f)
            .setMax(5.0f)
            .setScale(0.1f)
            .setDescription("The width of the render line")
            .build();
    private final NumberSetting<Float> opacitySetting = numberBuilder("Opacity", 0.0f)
            .setMin(0.0f)
            .setMax(1.0f)
            .setScale(0.05f)
            .setDescription("The transparency of the render")
            .build();

    // entities
    private final Setting<Boolean> playersSetting = builder("Players", true)
            .setDescription("If to render player entities")
            .build();
    private final Setting<Boolean> hostileSetting = builder("Hostile", true)
            .setDescription("If to render hostile mobs")
            .build();
    private final Setting<Boolean> passiveSetting = builder("Passive", true)
            .setDescription("If to render passive mobs")
            .build();

    // static entities
    private final Setting<Boolean> itemFramesSetting = builder("Item Frames", false)
            .setDescription("If to render item frames")
            .build();
    private final Setting<Boolean> droppedItemsSetting = builder("Dropped Items", false)
            .setDescription("If to render dropped items")
            .build();

    // tile entities
    private final Setting<Boolean> chestsSetting = builder("Chests", true)
            .setDescription("If to render chests")
            .build();
    private final Setting<Boolean> endPortalsSetting = builder("End Portals", false)
            .setDescription("If to render end portal blocks")
            .build();
    private final Setting<Boolean> skullsSetting = builder("Skulls", false)
            .setDescription("If to render heads")
            .build();
    private final Setting<Boolean> redstoneSetting = builder(
            "Redstone Materials", false)
            .setDescription("If to render redstone materials (i.e. comparators, repeaters)")
            .build();
    private final Setting<Boolean> signsSetting = builder("Signs", false)
            .setDescription("If to render signs")
            .build();
    public final Setting<Boolean> heldItemsSetting = builder("Held Items", false)
            .setDescription("If to render over held items")
            .build();

    private final List<Object> renderTargetList = new CopyOnWriteArrayList<>();
    private Framebuffer fb;
    private int fbHeight, fbWidth, fbScale;

    @Override
    public void onDisable()
    {
        super.onDisable();

        renderTargetList.clear();
        if (fb != null)
        {
            fb.framebufferClear();
        }
        fb = null;
    }

    @Subscribe
    private final EventListener<EventUpdate> updateEventListener = event ->
    {
        renderTargetList.clear();
        for (final Entity bEntity : MC.theWorld.loadedEntityList)
        {
            if (bEntity == null
                    || bEntity.isDead
                    || bEntity.equals(MC.thePlayer)
                    || bEntity.getEntityId() == FreecamModule.CAMERA_ENTITY_ID)
            {
                continue;
            }

            if ((playersSetting.getValue() && bEntity instanceof EntityPlayer)
                    || (hostileSetting.getValue() && EntityUtil.isEntityHostile(bEntity))
                    || (passiveSetting.getValue() && EntityUtil.isEntityPassive(bEntity))
                    || (bEntity instanceof EntityItemFrame && itemFramesSetting.getValue())
                    || (bEntity instanceof EntityItem && droppedItemsSetting.getValue()))
            {
                renderTargetList.add(bEntity);
            }
        }

        for (final TileEntity entity : MC.theWorld.loadedTileEntityList)
        {
            if (((entity instanceof TileEntityChest
                    || entity instanceof TileEntityEnderChest)
                    && chestsSetting.getValue())
                    || (entity instanceof TileEntityEndPortal && endPortalsSetting.getValue())
                    || (entity instanceof TileEntitySkull && skullsSetting.getValue())
                    || (redstoneSetting.getValue()
                    && (entity instanceof TileEntityDispenser
                    || entity instanceof TileEntityComparator
                    || entity instanceof TileEntityDaylightDetector
                    || entity instanceof TileEntityPiston
                    || entity instanceof TileEntityHopper))
                    || (entity instanceof TileEntitySign && signsSetting.getValue()))
            {
                renderTargetList.add(entity);
            }
        }
    };

    @Subscribe(priority = IEventPriorities.LOW)
    private final EventListener<EventRender3D> render3DEventListener = event ->
    {
        renderShader(() ->
        {
            for (final Object renderTarget : renderTargetList)
            {
                if (renderTarget instanceof Entity)
                {
                    RenderManager.instance.renderEntityStatic((Entity) renderTarget, event.getPartialTicks(), true);
                } else if (renderTarget instanceof TileEntity)
                {
                    TileEntityRendererDispatcher.instance.renderTileEntity((TileEntity) renderTarget, event.getPartialTicks());
                }
            }
        });
    };

    public void renderShader(final Runnable runnable)
    {
        final ScaledResolution r = Render2D.RESOLUTION;
        if (r == null)
        {
            return;
        }
        glPushMatrix();
        glPushAttrib(GL_ALPHA_BITS);

        glDisable(GL_CULL_FACE);

        final boolean renderShadows = Render.renderShadow;
        Render.renderShadow = false;

        if (fb != null)
        {
            fb.framebufferClear();

            if (r.getScaledHeight() != fbHeight || r.getScaledWidth() != fbWidth || r.getScaleFactor() != fbScale)
            {
                fbHeight = r.getScaledHeight();
                fbWidth = r.getScaledWidth();
                fbScale = r.getScaleFactor();

                fb.deleteFramebuffer();
                fb = new Framebuffer(MC.displayWidth, MC.displayWidth, true);
            }
        } else
        {
            fb = new Framebuffer(MC.displayWidth, MC.displayWidth, true);
        }
        fb.bindFramebuffer(false);

        runnable.run();

        glEnable(GL_BLEND);
        OpenGlHelper.glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ONE, GL_ONE);
        glEnable(GL_ALPHA_TEST);
        glDepthMask(false);

        fb.unbindFramebuffer();
        MC.getFramebuffer().bindFramebuffer(true);

        RenderUtil.ESP_SHADER.use();
        RenderUtil.ESP_SHADER.set("texture", 0);
        RenderUtil.ESP_SHADER.set("texelSize", 1.0f / r.getScaledWidth(), 1.0f / r.getScaledHeight());
        Color c = new Color(Theme.special(10));
        RenderUtil.ESP_SHADER.set("color", c.getRed() / 255.0f, c.getGreen() / 255.0f, c.getBlue() / 255.0f, 1);
        RenderUtil.ESP_SHADER.set("radius", lineWidthSetting.getValue());
        RenderUtil.ESP_SHADER.set("opacity", opacitySetting.getValue());

        //MC.entityRenderer.disableLightmap(0.0);
        //RenderHelper.disableStandardItemLighting();

        MC.entityRenderer.setupOverlayRendering();
        glEnable(GL_TEXTURE_2D);

        glBindTexture(GL_TEXTURE_2D, fb.framebufferTexture);
        glBegin(GL_QUADS);
        {
            glTexCoord2d(0, 1);
            glVertex2d(0, 0);
            glTexCoord2d(0, 0);
            glVertex2d(0, r.getScaledHeight());
            glTexCoord2d(1, 0);
            glVertex2d(r.getScaledWidth(), r.getScaledHeight());
            glTexCoord2d(1, 1);
            glVertex2d(r.getScaledWidth(), 0);
        }
        glEnd();

        RenderUtil.ESP_SHADER.stop();

        //MC.entityRenderer.enableLightmap(0);

        Render.renderShadow = renderShadows;

        glDepthMask(true);
        glEnable(GL_CULL_FACE);
        glPopAttrib();
        glPopMatrix();

        MC.entityRenderer.setupOverlayRendering();
    }
}
