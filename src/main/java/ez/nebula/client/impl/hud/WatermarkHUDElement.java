package ez.nebula.client.impl.hud;

import ez.nebula.client.Nebula;
import ez.nebula.client.api.manager.hud.trait.HUDManifest;
import ez.nebula.client.api.manager.hud.type.TextHUDElement;
import ez.nebula.client.api.manager.theme.Theme;

/**
 * @author xgraza
 * @since 9/6/26
 */
@HUDManifest(value = "Watermark",
        description = "Displays the client watermark",
        defaultX = 2,
        defaultY = 2)
public final class WatermarkHUDElement extends TextHUDElement
{
    @Override
    public String text()
    {
        return "Nebula " + Nebula.VERSION;
    }

    @Override
    public int textColor()
    {
        return Theme.special(10);
    }
}
