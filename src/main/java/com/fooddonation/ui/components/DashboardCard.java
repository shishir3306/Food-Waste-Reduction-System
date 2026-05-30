package com.fooddonation.ui.components;

import com.fooddonation.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

public class DashboardCard extends JPanel {
    private final JLabel valueLabel;

    public DashboardCard(String title, String value) {
        setLayout(new BorderLayout(8, 8));
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(16, 16, 16, 16)));
        setPreferredSize(new Dimension(180, 96));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Theme.MUTED);
        titleLabel.setFont(Theme.SMALL);
        valueLabel = new JLabel(value);
        valueLabel.setForeground(Theme.TEXT);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
