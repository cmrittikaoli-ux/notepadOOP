package ui;

import editor.TextEditorPanel;
import doodle.DoodlePanel;
import fileHandling.FileHandler;

import javax.swing.*;
import java.awt.*;

/**
 * Java Features Used:
 *  - JFrame            → Top-level window container
 *  - JTabbedPane       → Switchable panels (Editor / Doodle)
 *  - BorderLayout      → Layout manager for component placement
 *  - BorderFactory     → Creates border styles for status bar
 *  - Inheritance       → MainWindow extends JFrame
 */
public class MainWindow extends JFrame {

    private final TextEditorPanel textEditorPanel;
    private final DoodlePanel     doodlePanel;
    private final FileHandler     fileHandler;
    private final JTabbedPane     tabbedPane;

    public MainWindow() {
        // ── Window Setup ────────────────────────────────────────
        setTitle("Java Notepad");
        setSize(960, 700);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);     // centres window on screen
        setLayout(new BorderLayout());

        // ── Core Panels ─────────────────────────────────────────
        textEditorPanel = new TextEditorPanel();
        doodlePanel     = new DoodlePanel();
        fileHandler     = new FileHandler(this, textEditorPanel);

        // ── Tabbed Pane ─────────────────────────────────────────
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("📝  Text Editor", textEditorPanel);
        tabbedPane.addTab("🎨  Doodle Pad",  doodlePanel);
        add(tabbedPane, BorderLayout.CENTER);

        // ── Menu Bar ────────────────────────────────────────────
        AppMenuBar appMenuBar = new AppMenuBar(fileHandler, textEditorPanel, doodlePanel, tabbedPane);
        setJMenuBar(appMenuBar.createMenuBar());

        // ── Status Bar ──────────────────────────────────────────
        JLabel statusBar = new JLabel("  Ready  |  Line: 1  |  Col: 1  |  Chars: 0");
        statusBar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEtchedBorder(),
            BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));
        add(statusBar, BorderLayout.SOUTH);
        textEditorPanel.setStatusBar(statusBar);
    }
}