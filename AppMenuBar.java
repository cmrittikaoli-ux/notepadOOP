package ui;

import editor.TextEditorPanel;
import doodle.DoodlePanel;
import fileHandling.FileHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * Java Features Used:
 *  - JMenuBar / JMenu / JMenuItem   → Menu structure
 *  - JCheckBoxMenuItem              → Toggleable menu items (Word Wrap)
 *  - KeyStroke / accelerators       → Keyboard shortcuts (Ctrl+S, etc.)
 *  - JColorChooser                  → Built-in color picker dialog
 *  - JOptionPane                    → Simple dialogs (font picker)
 *  - GraphicsEnvironment            → Lists all system fonts
 *  - Lambda expressions             → ActionListeners as one-liners
 *  - Mnemonic keys                  → Alt+F opens File menu, etc.
 */
public class AppMenuBar {

    private final FileHandler       fileHandler;
    private final TextEditorPanel   textEditorPanel;
    private final DoodlePanel       doodlePanel;
    private final JTabbedPane       tabbedPane;

    public AppMenuBar(FileHandler fh, TextEditorPanel tep, DoodlePanel dp, JTabbedPane tp) {
        this.fileHandler      = fh;
        this.textEditorPanel  = tep;
        this.doodlePanel      = dp;
        this.tabbedPane       = tp;
    }

    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(buildFileMenu());
        menuBar.add(buildEditMenu());
        menuBar.add(buildFormatMenu());
        menuBar.add(buildDoodleMenu());
        return menuBar;
    }

    // ── FILE MENU ───────────────────────────────────────────────────────────
    private JMenu buildFileMenu() {
        JMenu file = new JMenu("File");
        file.setMnemonic(KeyEvent.VK_F);

        JMenuItem newItem    = item("New",      KeyEvent.VK_N, 0,                e -> fileHandler.newFile());
        JMenuItem openItem   = item("Open…",    KeyEvent.VK_O, 0,                e -> fileHandler.openFile());
        JMenuItem saveItem   = item("Save",     KeyEvent.VK_S, 0,                e -> fileHandler.saveFile());
        JMenuItem saveAsItem = item("Save As…", KeyEvent.VK_S, KeyEvent.SHIFT_DOWN_MASK, e -> fileHandler.saveFileAs());
        JMenuItem exitItem   = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));

        file.add(newItem);
        file.add(openItem);
        file.addSeparator();
        file.add(saveItem);
        file.add(saveAsItem);
        file.addSeparator();
        file.add(exitItem);
        return file;
    }

    // ── EDIT MENU ───────────────────────────────────────────────────────────
    private JMenu buildEditMenu() {
        JMenu edit = new JMenu("Edit");
        edit.setMnemonic(KeyEvent.VK_E);

        edit.add(item("Cut",        KeyEvent.VK_X, 0, e -> textEditorPanel.getTextArea().cut()));
        edit.add(item("Copy",       KeyEvent.VK_C, 0, e -> textEditorPanel.getTextArea().copy()));
        edit.add(item("Paste",      KeyEvent.VK_V, 0, e -> textEditorPanel.getTextArea().paste()));
        edit.addSeparator();
        edit.add(item("Select All", KeyEvent.VK_A, 0, e -> textEditorPanel.getTextArea().selectAll()));
        edit.addSeparator();
        edit.add(item("Undo",       KeyEvent.VK_Z, 0, e -> textEditorPanel.undo()));
        edit.add(item("Redo",       KeyEvent.VK_Y, 0, e -> textEditorPanel.redo()));
        return edit;
    }

    // ── FORMAT MENU ─────────────────────────────────────────────────────────
    private JMenu buildFormatMenu() {
        JMenu format = new JMenu("Format");
        format.setMnemonic(KeyEvent.VK_O);

        JMenuItem fontItem = new JMenuItem("Font…");
        fontItem.addActionListener(e -> showFontDialog());
        format.add(fontItem);

        JCheckBoxMenuItem wordWrap = new JCheckBoxMenuItem("Word Wrap", true);
        wordWrap.addActionListener(e -> textEditorPanel.toggleWordWrap(wordWrap.isSelected()));
        format.add(wordWrap);

        // Font size submenu
        JMenu fontSizeMenu = new JMenu("Font Size");
        int[] sizes = {10, 12, 14, 16, 18, 20, 24, 28, 32};
        for (int size : sizes) {
            JMenuItem sizeItem = new JMenuItem(size + "pt");
            sizeItem.addActionListener(e -> {
                Font f = textEditorPanel.getTextArea().getFont();
                textEditorPanel.getTextArea().setFont(f.deriveFont((float) size));
            });
            fontSizeMenu.add(sizeItem);
        }
        format.add(fontSizeMenu);

        return format;
    }

    // ── DOODLE MENU ─────────────────────────────────────────────────────────
    private JMenu buildDoodleMenu() {
        JMenu doodle = new JMenu("Doodle");
        doodle.setMnemonic(KeyEvent.VK_D);

        JMenuItem colorItem = new JMenuItem("Pick Color…");
        colorItem.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(null, "Choose Brush Color", doodlePanel.getCurrentColor());
            if (chosen != null) doodlePanel.setCurrentColor(chosen);
            tabbedPane.setSelectedIndex(1);
        });

        JMenuItem clearItem = new JMenuItem("Clear Canvas");
        clearItem.addActionListener(e -> {
            doodlePanel.clearCanvas();
            tabbedPane.setSelectedIndex(1);
        });

        doodle.add(colorItem);
        doodle.addSeparator();
        doodle.add(clearItem);
        return doodle;
    }

    // ── FONT DIALOG ─────────────────────────────────────────────────────────
    private void showFontDialog() {
        String[] fonts = GraphicsEnvironment
            .getLocalGraphicsEnvironment()
            .getAvailableFontFamilyNames();

        String current = textEditorPanel.getTextArea().getFont().getFamily();
        String selected = (String) JOptionPane.showInputDialog(
            null,
            "Choose font family:",
            "Font Selector",
            JOptionPane.PLAIN_MESSAGE,
            null,
            fonts,
            current
        );
        if (selected != null) {
            Font oldFont = textEditorPanel.getTextArea().getFont();
            textEditorPanel.getTextArea().setFont(
                new Font(selected, oldFont.getStyle(), oldFont.getSize())
            );
        }
    }

    // ── HELPER: create menu item with keyboard shortcut ──────────────────────
    private JMenuItem item(String label, int key, int extraMask,
                           java.awt.event.ActionListener listener) {
        JMenuItem mi = new JMenuItem(label);
        mi.setAccelerator(KeyStroke.getKeyStroke(key, KeyEvent.CTRL_DOWN_MASK | extraMask));
        mi.addActionListener(listener);
        return mi;
    }
}