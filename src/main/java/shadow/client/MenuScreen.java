package shadow.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** The black and white menu. */
public class MenuScreen extends Screen {
    private static final int BLACK = 0xF0000000, WHITE = 0xFFFFFFFF, GREY = 0xFF222222;
    private static final int WIDE = 300, HIGH = 208;
    private static int tab = 0;

    public MenuScreen() {
        super(Text.literal("Shadow Client"));
    }

    @Override
    public boolean shouldPause() {
        return false; // the world keeps running so switches act at once
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = (width - WIDE) / 2, top = (height - HIGH) / 2;
        context.fill(left - 1, top - 1, left + WIDE + 1, top + HIGH + 1, WHITE);
        context.fill(left, top, left + WIDE, top + HIGH, BLACK);
        context.drawCenteredTextWithShadow(textRenderer, "SHADOW CLIENT", width / 2, top + 6, WHITE);
        for (int i = 0; i < Feature.TABS.length; i++) {
            box(context, left + 5 + i * 58, top + 20, 56, Feature.TABS[i], tab == i);
        }
        int n = 0;
        for (Feature f : Feature.ALL) {
            if (!f.tab.equals(Feature.TABS[tab])) continue;
            box(context, left + 5 + (n % 2) * 146, top + 40 + (n / 2) * 20, 144, f.name, f.on);
            n++;
        }
        super.render(context, mouseX, mouseY, delta);
    }

    /** White with black text when on, dark with white text when off. */
    private void box(DrawContext context, int x, int y, int w, String label, boolean on) {
        context.fill(x, y, x + w, y + 18, on ? WHITE : GREY);
        context.drawText(textRenderer, label, x + (w - textRenderer.getWidth(label)) / 2, y + 5,
                on ? 0xFF000000 : WHITE, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int left = (width - WIDE) / 2, top = (height - HIGH) / 2;
        double x = click.x(), y = click.y();
        for (int i = 0; i < Feature.TABS.length; i++) {
            if (inside(x, y, left + 5 + i * 58, top + 20, 56)) {
                tab = i;
                return true;
            }
        }
        int n = 0;
        for (Feature f : Feature.ALL) {
            if (!f.tab.equals(Feature.TABS[tab])) continue;
            if (inside(x, y, left + 5 + (n % 2) * 146, top + 40 + (n / 2) * 20, 144)) {
                ShadowClient.toggle(f);
                return true;
            }
            n++;
        }
        return super.mouseClicked(click, doubled);
    }

    private boolean inside(double x, double y, int bx, int by, int w) {
        return x >= bx && x < bx + w && y >= by && y < by + 18;
    }
}
