package editor;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.undo.UndoManager;
import java.awt.*;

/**
 * Java Features Used:
 *  - JTextArea          → Multi-line text input component
 *  - JScrollPane        → Adds scroll bars around JTextArea
 *  - UndoManager        → Built-in undo/redo support
 *  - DocumentListener   → Fires on every text change (insert/remove/update)
 *  - CaretListener      → Fires when cursor position changes → updates status
 *  - Insets             → Adds inner padding to text area
 *  - Composition        → TextEditorPanel "has-a" JTextArea (composition over inheritance)
 */
public class TextEditorPanel extends JPanel {

    private final JTextArea   textArea;
    private final UndoManager undoManager;
    private       JLabel      statusBar;
    private       boolean     modified = false;

    public TextEditorPanel() {
        setLayout(new BorderLayout());

        // ── Text Area ────────────────────────────────────────────
        textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setTabSize(4);
        textArea.setMargin(new Insets(6, 8, 6, 8));
        textArea.setBackground(new Color(253, 253, 253));
        textArea.setCaretColor(new Color(30, 30, 30));

        // ── Undo / Redo ──────────────────────────────────────────
        undoManager = new UndoManager();
        undoManager.setLimit(200);
        textArea.getDocument().addUndoableEditListener(undoManager);

        // ── Document Change Listener → update status + modified flag ─
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { modified = true; updateStatus(); }
            public void removeUpdate(DocumentEvent e)  { modified = true; updateStatus(); }
            public void changedUpdate(DocumentEvent e) { updateStatus(); }
        });

        // ── Caret Listener → update line/col in real time ────────
        textArea.addCaretListener(e -> updateStatus());

        // ── Scroll Pane with Line Numbers ────────────────────────
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setRowHeaderView(new LineNumberPanel(textArea));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        add(scrollPane, BorderLayout.CENTER);
    }

    // ── Public API ───────────────────────────────────────────────
    public JTextArea getTextArea()  { return textArea; }
    public boolean   isModified()   { return modified; }

    public void setModified(boolean m) {
        this.modified = m;
    }

    public void setStatusBar(JLabel bar) {
        this.statusBar = bar;
        updateStatus();
    }

    public void toggleWordWrap(boolean wrap) {
        textArea.setLineWrap(wrap);
        textArea.setWrapStyleWord(wrap);
    }

    public void undo() {
        if (undoManager.canUndo()) undoManager.undo();
    }

    public void redo() {
        if (undoManager.canRedo()) undoManager.redo();
    }

    // ── Status Bar Update ────────────────────────────────────────
    private void updateStatus() {
        if (statusBar == null) return;
        try {
            int pos  = textArea.getCaretPosition();
            int line = textArea.getLineOfOffset(pos) + 1;
            int col  = pos - textArea.getLineStartOffset(line - 1) + 1;
            int chars = textArea.getText().length();
            statusBar.setText(String.format(
                "  Line: %d  |  Col: %d  |  Chars: %d  %s",
                line, col, chars, modified ? "  ●  Unsaved" : ""
            ));
        } catch (Exception ignored) {}
    }
}