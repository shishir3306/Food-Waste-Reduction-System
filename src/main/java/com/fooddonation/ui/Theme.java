package com.fooddonation.ui;

import java.awt.Color;
import java.awt.Font;

public final class Theme {
    public static final Color BACKGROUND = new Color(18, 24, 32);
    public static final Color SURFACE = new Color(28, 37, 49);
    public static final Color SURFACE_ALT = new Color(35, 46, 60);
    public static final Color BORDER = new Color(55, 70, 90);
    public static final Color TEXT = new Color(235, 241, 247);
    public static final Color MUTED = new Color(151, 164, 181);
    public static final Color PRIMARY = new Color(26, 188, 156);
    public static final Color PRIMARY_DARK = new Color(18, 137, 113);
    public static final Color WARNING = new Color(245, 166, 35);
    public static final Color DANGER = new Color(231, 76, 60);
    public static final Color SUCCESS = new Color(46, 204, 113);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 24);
    public static final Font SUBTITLE = new Font("SansSerif", Font.BOLD, 17);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);

    private Theme() {
    }
}
