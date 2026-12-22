package ez.nebula.client.api.manager.theme;

import ez.nebula.client.api.setting.ColorSetting;
import ez.nebula.client.impl.module.render.HUDModule;
import ez.nebula.client.util.render.ColorUtil;

import java.awt.Color;

/**
 * @author xgraza
 * @since 12/20/26
 */
public final class Theme
{
    public static int primary()
    {
        return hudColor().getValueInt();
    }

    public static int primary(final int alpha)
    {
        return hudColor().getValueInt(alpha);
    }

    public static int special(final int meta)
    {
        switch (hudColorMode())
        {
            case STATIC:
                return primary();

            case WHITE:
                return Color.white.getRGB();

            case RAINBOW:
                return ColorUtil.rainbowCycle(meta,
                        HUDModule.INSTANCE.speedSetting.getValue());

            case GRADIENT_RAINBOW:
                return ColorUtil.gradientRainbow(hudColor().getValue(),
                        HUDModule.INSTANCE.minBrightnessSetting.getValue(), meta);
        }
        return primary();
    }

    private static HUDModule.ColorMode hudColorMode()
    {
        return HUDModule.INSTANCE.colorModeSetting.getValue();
    }

    public static ColorSetting hudColor()
    {
        return HUDModule.INSTANCE.primaryColorSetting;
    }
}
