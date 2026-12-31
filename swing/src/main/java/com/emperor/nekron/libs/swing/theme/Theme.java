package com.emperor.nekron.libs.swing.theme;

import lombok.AllArgsConstructor;
import lombok.Data;

import javax.swing.*;
import java.awt.*;


/**
 * Represents a Swing theme that defines the foreground and selection colors
 * applied to various Swing components through the UI manager.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @since 25
 * @version 1.0
 */
@Data
@AllArgsConstructor
public class Theme {
    private Color themeColor;
    private Color selectionColor;


    /**
     * Applies this theme's colors to the Swing UI manager so that the configured
     * foreground and selection colors take effect for the supported components.
     */
    public void setup() {
        UIManager.put("Label.foreground", themeColor);       // JLabel
        UIManager.put("Button.foreground", themeColor);      // JButton
        UIManager.put("TextField.foreground", themeColor);   // JTextField
        UIManager.put("TextArea.foreground", themeColor);    // JTextArea
        UIManager.put("Table.foreground", themeColor);       // JTable
        UIManager.put("Menu.foreground", themeColor);        // JMenu
        UIManager.put("MenuItem.foreground", themeColor);    // JMenuItem
        UIManager.put("CheckBox.foreground", themeColor);    // JCheckBox
        UIManager.put("RadioButton.foreground", themeColor); // JRadioButton
        UIManager.put("List.foreground", themeColor);        // JList
        UIManager.put("Tree.foreground", themeColor);        // JTree
        UIManager.put("ComboBox.foreground", themeColor);    // JComboBox
        UIManager.put("TextPane.foreground", themeColor);    // JTextPane

        /* UIManager.put("MenuItem.background", themeColor); */

        UIManager.put("ComboBox.selectionBackground", selectionColor);
        UIManager.put("Menu.selectionBackground", selectionColor);
        UIManager.put("MenuItem.selectionBackground", selectionColor);
        UIManager.put("TextField.selectionBackground", selectionColor);
        UIManager.put("Table.selectionBackground", selectionColor);
    }
}