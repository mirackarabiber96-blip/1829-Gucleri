package com.bilgicom.gucleri;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class PowerBookScreen extends Screen {
    private static final String[] POWERS = {
            "Kayboluş — rastgele konum atlaması",
            "Glitch Küpü — hedefini avlayan küp",
            "Kopya Klon — savaşta sana yardım eder",
            "Zaman Atılması — çevrendekileri yavaşlatır",
            "Free Less — havada süzülme",
            "HEAS Yıldırım Halkası — yıldırım çemberi",
            "Ametist Kristal Asası — ses darbesi",
            "Faz Atılımı — kısa faz sıçrayışı",
            "Şok Dalgası — yakındakileri savurur",
            "Hiçlik Bariyeri — güçlü savunma",
            "Güneş Patlaması — yakındakileri yakar",
            "Rüzgâr Sıçrayışı — ileri fırlatır",
            "Gerçeklik Takası — hedefle yer değiştirir",
            "Boyutsal Çatlak — çevreye yarık enerjisi salar",
            "Piksel Çöküşü — hedefleri çevrene çeker",
            "Yarık Yürüyüşü — ileri mesafe kat eder",
            "Yerçekimi Kuyusu — düşmanları kendine çeker"
    };

    public PowerBookScreen() {
        super(Text.literal("1829 Güç Kitabı"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int left = this.width / 2 - 145;
        int top = this.height / 2 - 105;
        int right = this.width / 2 + 145;
        int bottom = this.height / 2 + 105;
        context.fill(left, top, right, bottom, 0xEE170D25);
        context.fill(left + 2, top + 2, right - 2, bottom - 2, 0xEE28143E);
        context.fill(left + 5, top + 5, right - 5, top + 7, 0xFFB45CFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "1829 GÜÇ KİTABI", this.width / 2, top + 13, 0xFFE7B7FF);
        for (int i = 0; i < POWERS.length; i++) {
            int column = i / 9;
            int row = i % 9;
            int x = left + 13 + column * 143;
            int y = top + 34 + row * 17;
            context.drawTextWithShadow(this.textRenderer, (i + 1) + ". " + POWERS[i], x, y, 0xFFF4E9FF);
        }
        context.drawCenteredTextWithShadow(this.textRenderer, "Kapatmak için ESC", this.width / 2, bottom - 16, 0xFFBFA8D8);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
