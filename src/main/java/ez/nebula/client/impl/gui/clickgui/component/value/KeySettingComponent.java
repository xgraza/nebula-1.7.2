package ez.nebula.client.impl.gui.clickgui.component.value;

import ez.nebula.client.api.manager.key.Key;
import ez.nebula.client.api.setting.Setting;
import ez.nebula.client.impl.gui.clickgui.component.ComponentWithSetting;
import ez.nebula.client.impl.gui.clickgui.component.IComponentDescription;
import ez.nebula.client.util.io.SoundUtil;
import ez.nebula.client.util.render.font.Fonts;
import ez.nebula.client.util.render.gui.Render2D;
import ez.nebula.client.util.render.gui.trait.GUIComponent;
import ez.nebula.client.util.render.gui.trait.IGUIInputListener;

import java.awt.Color;

import static ez.nebula.client.api.manager.key.Key.DEFAULT_UNBOUND_KEY;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL11.glPopMatrix;

/**
 * @author xgraza
 * @since 03/20/25
 */
public final class KeySettingComponent extends GUIComponent implements IGUIInputListener, ComponentWithSetting, IComponentDescription
{
    private static final double PADDING = 1.0;

    private static final int KEY_BACKGROUND_COLOR = new Color(33, 33, 33).getRGB();

    private final Setting<Key> setting;
    private final String name;
    private final Key key;
    
    private boolean listeningForKey;

    public KeySettingComponent(final String name, final Key key, final Setting<Key> setting)
    {
        this.name = name;
        this.key = key;
        this.setting = setting;
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTicks)
    {
        final double middle = Fonts.getMiddlePoint(height, Fonts.textHeight());
        Fonts.shadow(name, x + (PADDING * 2), y + middle, -1);
        renderBindBox(middle);
    }

    private void renderBindBox(final double middlePoint)
    {
        final String text = listeningForKey ? "Listening..." : key.toString();
        final double boxWidth = (Fonts.isCustomFont() ? Fonts.POPPINS_SMALL.getStringWidth(text) : Fonts.textWidth(text) * 0.5) + (PADDING * 4);
        final double boxHeight = (Fonts.isCustomFont() ? Fonts.POPPINS_SMALL.getFontHeight() : Fonts.textHeight() * 0.5) + (PADDING * 2);

        final double boxPosX = (x + width) - boxWidth - (PADDING * 2);
        final double boxPosY = y + middlePoint + PADDING;

        Render2D.roundedRectangle(boxPosX, boxPosY, boxWidth, boxHeight, 2.5f, KEY_BACKGROUND_COLOR);

        if (Fonts.isCustomFont())
        {
            Fonts.POPPINS_SMALL.drawStringShadow(text, boxPosX + (PADDING * 2), boxPosY + PADDING, -1);
        } else
        {
            glPushMatrix();

            glTranslated(boxPosX + (PADDING * 2), boxPosY + PADDING, 0);
            glScaled(0.5, 0.5, 0.5);

            Fonts.shadow(text, 0, 0, -1);

            glPopMatrix();
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
        if (isMouseIn(mouseX, mouseY))
        {
            if (mouseButton == 0)
            {
                SoundUtil.playClickSound();
                listeningForKey = !listeningForKey;
            } else if (mouseButton == 2)
            {
                listeningForKey = false;
                key.setMouseBind(false);
                key.setKeyCode(DEFAULT_UNBOUND_KEY);
            }
            return;
        }
        if (listeningForKey)
        {
            listeningForKey = false;
            key.setMouseBind(true);
            key.setKeyCode(mouseButton);
        }
    }

    @Override
    public void keyTyped(char typedChar, int keyCode)
    {
        if (listeningForKey)
        {
            listeningForKey = false;
            key.setMouseBind(false);
            key.setKeyCode(keyCode);
        }
    }

    @Override
    public boolean isVisible()
    {
        return setting == null || setting.isVisible();
    }

    @Override
    public Setting<Key> getSetting()
    {
        return setting;
    }

    @Override
    public String getDescription()
    {
        return setting == null ? "" : setting.getDescription();
    }
}
