package com.mypit.hud;

import java.util.List;
import java.util.function.Function;

/** 글자 여러 줄로 된 칸. */
public class TextHud extends Hud {
    private static final int LINE = 10;
    private final Function<Boolean, List<String>> lines;

    /** lines에는 "예시를 보여 줄지"가 전달된다. */
    public TextHud(String id, String title, boolean onlyInPit, float relX, float relY,
                   Function<Boolean, List<String>> lines) {
        super(id, title, onlyInPit, relX, relY);
        this.lines = lines;
    }

    @Override
    protected void draw(boolean preview) {
        int widest = 0;
        int y = 0;
        for (String line : lines.apply(preview)) {
            mc.fontRendererObj.drawStringWithShadow(line, 0, y, 0xFFFFFF);
            widest = Math.max(widest, mc.fontRendererObj.getStringWidth(line));
            y += LINE;
        }
        width = widest;
        height = y;
    }
}
