package ez.nebula.client.api.manager.toast;

import ez.nebula.client.api.manager.theme.Theme;
import ez.nebula.client.api.manager.toast.trait.ToastType;
import ez.nebula.client.impl.module.player.NameProtectModule;
import ez.nebula.client.util.render.animation.Animation;
import ez.nebula.client.util.render.animation.AnimationEasing;
import ez.nebula.client.util.render.font.Fonts;
import ez.nebula.client.util.render.gui.Render2D;
import net.minecraft.client.gui.ScaledResolution;

import java.awt.Color;
import java.util.List;

/**
 * @author xgraza
 * @since 03/03/25
 */
public final class Toast
{
    private static final double ANIMATION_TIME = 300;
    private static final double MAX_TEXT_WIDTH = 245;
    private static final double PADDING = 3.0;

    private static final int TOAST_BACKGROUND_COLOR = new Color(33, 33, 33).getRGB();

    private final ToastType toastType;
    private String title, details;
    private long deathTimeMS;
    private final long lifeMS;
    private final int id;

    private final Animation animation = new Animation(
            AnimationEasing.CUBIC_IN_OUT, ANIMATION_TIME);

    public Toast(final int id,
                 final ToastType toastType,
                 final String title,
                 final String details,
                 final long lifeMS)
    {
        this.id = id;
        this.toastType = toastType;
        this.title = title;
        this.details = details;
        this.lifeMS = lifeMS;
        deathTimeMS = System.currentTimeMillis() + lifeMS + (long)ANIMATION_TIME;
    }

    public double render(final double posY, final ScaledResolution resolution)
    {
        String t = NameProtectModule.INSTANCE.protect(title);
        final List<String> wrappedText = Fonts.POPPINS.wrapText(details, MAX_TEXT_WIDTH, true);

        final double screenWidth = resolution.getScaledWidth_double();
        final double toastWidth = MAX_TEXT_WIDTH + (PADDING * 3);
        final double toastHeight = ((Fonts.POPPINS.getFontHeight() * wrappedText.size()) + 1.0) * 1.25;
        double posX = screenWidth - (PADDING * 2) - (toastWidth * (animation.getEasedFactor()));

        animation.setState(deathTimeMS - ANIMATION_TIME > System.currentTimeMillis());

        final double headerHeight = Fonts.POPPINS.getFontHeight();
        Render2D.roundedRectangle(posX, posY, toastWidth, toastHeight + headerHeight, 3.5f, TOAST_BACKGROUND_COLOR);
        Render2D.roundedRectangle(posX, posY, toastWidth, headerHeight, 3.5f, Theme.primary());

        final double progressBar = toastWidth * ((((deathTimeMS - ANIMATION_TIME) - System.currentTimeMillis()) / (double) lifeMS));
        Render2D.roundedRectangle(posX, posY + toastHeight + headerHeight - PADDING, progressBar, PADDING, 3.5f, Theme.primary());

        Fonts.ICONFACE.drawString(toastType.getIconChar(), posX + 1, posY + 2.5, 0xAAAAAA, false);
        Fonts.POPPINS.drawStringShadow(t, posX + 11, posY, -1);

        double textY = posY + headerHeight + (PADDING * 0.5);
        for (final String line : wrappedText)
        {
            Fonts.POPPINS.drawStringShadow(line, posX + PADDING + 0.5, textY, -1);
            textY += Fonts.POPPINS.getFontHeight() + 1;
        }

        return (toastHeight + headerHeight) * animation.getFactor();
    }

    public int getId()
    {
        return id;
    }

    public ToastType getToastType()
    {
        return toastType;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getTitle()
    {
        return title;
    }

    public void setDetails(String details)
    {
        this.details = details;
    }

    public String getDetails()
    {
        return details;
    }

    public void resetTime()
    {
        deathTimeMS = System.currentTimeMillis() + lifeMS + 300;
    }

    public boolean isDead()
    {
        return System.currentTimeMillis() > deathTimeMS;
    }
}
