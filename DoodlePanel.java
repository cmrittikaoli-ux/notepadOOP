package doodle;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

/**
 * Java Features Used:
 *  - BufferedImage / Graphics2D     → Off-screen pixel canvas for persistent drawing
 *  - RenderingHints                 → Anti-aliasing for smooth lines
 *  - BasicStroke                    → Controls line width and cap style
 *  - MouseAdapter / MouseMotionAdapter → Mouse event listeners (press, drag, release)
 *  - ComponentAdapter               → Detects panel resize to reinitialize canvas
 *  - JColorChooser                  → Color picker dialog
 *  - JSlider + ChangeListener       → Adjustable brush size
 *  - JToolBar                       → Horizontal toolbar with tool buttons
 *  - ButtonGroup + JToggleButton    → Radio-style tool selection (only one active)
 *  - Enum (Tool)                    → Type-safe representation of drawing tools
 *  - Inner class (CanvasPanel)      → Separates canvas painting from toolbar logic
 *  - BorderLayout                   → Places toolbar above canvas
 */
public class DoodlePanel extends JPanel {

    // ── Tool Enum ────────────────────────────────────────────────
    private enum Tool { PEN, ERASER, LINE, RECTANGLE, OVAL, FILL }

    // ── State ────────────────────────────────────────────────────
    private Tool          currentTool  = Tool.PEN;
    private Color         currentColor = Color.BLACK;
    private int           brushSize    = 4;

    private BufferedImage canvas;
    private Graphics2D    g2d;
    private int           startX, startY;

    // Preview overlay (for shape drag previews)
    private BufferedImage preview;

    public DoodlePanel() {
        setLayout(new BorderLayout());
        add(buildToolBar(), BorderLayout.NORTH);
        CanvasPanel cp = new CanvasPanel();
        add(cp, BorderLayout.CENTER);
    }

    // ════════════════════════════════════════════════════════════
    //  TOOLBAR
    // ════════════════════════════════════════════════════════════
    private JToolBar buildToolBar() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        bar.setBackground(new Color(248, 249, 252));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 230)));

        ButtonGroup group = new ButtonGroup();

        bar.add(toolBtn("✏  Pen",   Tool.PEN,       group));
        bar.add(toolBtn("⬜  Eraser",Tool.ERASER,    group));
        bar.addSeparator();
        bar.add(toolBtn("╱  Line",  Tool.LINE,      group));
        bar.add(toolBtn("▭  Rect",  Tool.RECTANGLE, group));
        bar.add(toolBtn("○  Oval",  Tool.OVAL,      group));
        bar.addSeparator();

        // Brush size slider
        bar.add(new JLabel("  Size: "));
        JSlider sizeSlider = new JSlider(1, 40, brushSize);
        sizeSlider.setPreferredSize(new Dimension(120, 26));
        sizeSlider.setMaximumSize(new Dimension(120, 26));
        sizeSlider.setToolTipText("Brush size");
        sizeSlider.addChangeListener(e -> brushSize = sizeSlider.getValue());
        bar.add(sizeSlider);
        bar.addSeparator();

        // Color swatch button
        JButton colorBtn = new JButton("  🎨  Color  ");
        colorBtn.setToolTipText("Pick brush color");
        colorBtn.setBackground(currentColor);
        colorBtn.setForeground(Color.WHITE);
        colorBtn.setOpaque(true);
        colorBtn.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(this, "Choose Brush Color", currentColor);
            if (chosen != null) {
                currentColor = chosen;
                // Compute perceived brightness for label contrast
                int brightness = (chosen.getRed() * 299 + chosen.getGreen() * 587 + chosen.getBlue() * 114) / 1000;
                colorBtn.setBackground(chosen);
                colorBtn.setForeground(brightness > 128 ? Color.BLACK : Color.WHITE);
            }
        });
        bar.add(colorBtn);
        bar.addSeparator();

        // Clear button
        JButton clearBtn = new JButton("  🗑  Clear  ");
        clearBtn.setForeground(new Color(180, 30, 30));
        clearBtn.setToolTipText("Clear entire canvas");
        clearBtn.addActionListener(e -> clearCanvas());
        bar.add(clearBtn);

        return bar;
    }

    private JToggleButton toolBtn(String label, Tool tool, ButtonGroup group) {
        JToggleButton btn = new JToggleButton(label);
        btn.setSelected(tool == Tool.PEN);
        btn.addActionListener(e -> currentTool = tool);
        group.add(btn);
        return btn;
    }

    // ════════════════════════════════════════════════════════════
    //  INNER CANVAS PANEL
    // ════════════════════════════════════════════════════════════
    private class CanvasPanel extends JPanel {

        CanvasPanel() {
            setBackground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

            // Resize → reinitialize the BufferedImage to new size
            addComponentListener(new ComponentAdapter() {
                @Override public void componentResized(ComponentEvent e) {
                    initCanvas(getWidth(), getHeight());
                    repaint();
                }
            });

            // ── Mouse Press ──────────────────────────────────────
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    startX = e.getX();
                    startY = e.getY();
                    if (currentTool == Tool.PEN || currentTool == Tool.ERASER) {
                        applyPen(e.getX(), e.getY(), e.getX(), e.getY());
                        repaint();
                    }
                }

                // ── Mouse Release (finalise shapes) ──────────────
                @Override public void mouseReleased(MouseEvent e) {
                    if (g2d == null) return;
                    setupGraphics(g2d);
                    switch (currentTool) {
                        case LINE:
                            g2d.drawLine(startX, startY, e.getX(), e.getY());
                            break;
                        case RECTANGLE:
                            drawRectFromPoints(g2d, startX, startY, e.getX(), e.getY(), false);
                            break;
                        case OVAL:
                            drawOvalFromPoints(g2d, startX, startY, e.getX(), e.getY(), false);
                            break;
                        default:
                            break;
                    }
                    preview = null; // clear preview overlay
                    repaint();
                }
            });

            // ── Mouse Drag ───────────────────────────────────────
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override public void mouseDragged(MouseEvent e) {
                    if (g2d == null) return;
                    switch (currentTool) {
                        case PEN:
                        case ERASER:
                            applyPen(startX, startY, e.getX(), e.getY());
                            startX = e.getX(); startY = e.getY();
                            break;
                        case LINE:
                        case RECTANGLE:
                        case OVAL:
                            buildPreview(e.getX(), e.getY());
                            break;
                        default:
                            break;
                    }
                    repaint();
                }
            });
        }

        // Paint: committed canvas + live preview on top
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (canvas  != null) g.drawImage(canvas,  0, 0, null);
            if (preview != null) g.drawImage(preview, 0, 0, null);
        }
    }

    // ════════════════════════════════════════════════════════════
    //  DRAWING HELPERS
    // ════════════════════════════════════════════════════════════

    /** Initialises (or resizes) the off-screen BufferedImage. */
    private void initCanvas(int w, int h) {
        if (w <= 0 || h <= 0) return;
        BufferedImage fresh = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D    ng    = fresh.createGraphics();
        ng.setColor(Color.WHITE);
        ng.fillRect(0, 0, w, h);
        if (canvas != null) ng.drawImage(canvas, 0, 0, null); // preserve old content
        ng.dispose();

        if (g2d != null) g2d.dispose();
        canvas = fresh;
        g2d    = canvas.createGraphics();
        setupGraphics(g2d);
    }

    /** Applies anti-aliasing and round stroke caps. */
    private void setupGraphics(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(brushSize, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    }

    /** Pen / eraser: draws a line segment between two drag points. */
    private void applyPen(int x1, int y1, int x2, int y2) {
        if (g2d == null) return;
        setupGraphics(g2d);
        g2d.setColor(currentTool == Tool.ERASER ? Color.WHITE : currentColor);
        g2d.drawLine(x1, y1, x2, y2);
    }

    /** Builds a temporary preview image for shape tools. */
    private void buildPreview(int ex, int ey) {
        if (canvas == null) return;
        preview = new BufferedImage(canvas.getWidth(), canvas.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D pg = preview.createGraphics();
        setupGraphics(pg);
        pg.setColor(currentColor);
        switch (currentTool) {
            case LINE:
                pg.drawLine(startX, startY, ex, ey);
                break;
            case RECTANGLE:
                drawRectFromPoints(pg, startX, startY, ex, ey, false);
                break;
            case OVAL:
                drawOvalFromPoints(pg, startX, startY, ex, ey, false);
                break;
            default:
                break;
        }
        pg.dispose();
    }

    private void drawRectFromPoints(Graphics2D g, int x1, int y1, int x2, int y2, boolean filled) {
        int x = Math.min(x1, x2), y = Math.min(y1, y2);
        int w = Math.abs(x2 - x1),  h = Math.abs(y2 - y1);
        if (filled) g.fillRect(x, y, w, h); else g.drawRect(x, y, w, h);
    }

    private void drawOvalFromPoints(Graphics2D g, int x1, int y1, int x2, int y2, boolean filled) {
        int x = Math.min(x1, x2), y = Math.min(y1, y2);
        int w = Math.abs(x2 - x1),  h = Math.abs(y2 - y1);
        if (filled) g.fillOval(x, y, w, h); else g.drawOval(x, y, w, h);
    }

    // ── Public API ───────────────────────────────────────────────
    public void clearCanvas() {
        if (g2d == null || canvas == null) return;
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        preview = null;
        repaint();
    }

    public Color getCurrentColor()          { return currentColor; }
    public void  setCurrentColor(Color c)   { this.currentColor = c; }
}