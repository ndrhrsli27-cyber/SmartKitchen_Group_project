package com.smartkitchen.view;

import com.smartkitchen.model.Urgency;
import java.awt.Color;
import java.awt.Font;

/** Colours and fonts shared by all screens. */
public final class UiTheme {
    public static final Color GREEN = new Color(0x1F, 0x7A, 0x45);
    public static final Color DARK_GREEN = new Color(0x14, 0x53, 0x2D);
    public static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    public static final Font BOLD_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 14);

    private UiTheme() {
    }

    /** Strong colour for group headings. */
    public static Color strongColor(Urgency urgency) {
        switch (urgency) {
            case EXPIRED:
                return new Color(0xF4, 0xB6, 0xBC);
            case WITHIN_3_DAYS:
                return new Color(0xFB, 0xCF, 0xA0);
            case WITHIN_7_DAYS:
                return new Color(0xFF, 0xE9, 0x8A);
            default:
                return new Color(0xBF, 0xE3, 0xC9);
        }
    }

    /** Light colour for table rows. */
    public static Color softColor(Urgency urgency) {
        switch (urgency) {
            case EXPIRED:
                return new Color(0xFB, 0xE0, 0xE2);
            case WITHIN_3_DAYS:
                return new Color(0xFD, 0xE9, 0xD0);
            case WITHIN_7_DAYS:
                return new Color(0xFF, 0xF5, 0xC4);
            default:
                return Color.WHITE;
        }
    }
}
