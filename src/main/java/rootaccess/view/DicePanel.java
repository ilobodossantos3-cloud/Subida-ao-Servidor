// Módulo: rootaccess.view.DicePanel
// Propósito: Apresenta e anima o dado.
// Aluno: D - Gonçalo Veríssimo
// Revisor: equipa

package rootaccess.view;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.concurrent.ThreadLocalRandom;

public class DicePanel extends JPanel {

    private static final int SPIN_TICKS = 16;
    private static final int SPIN_TICK_MS = 65;
    private static final int REVEAL_PAUSE_MS = 480;

    private static final Color DIE_DARK = new Color(9, 17, 24);
    private static final Color DIE_LIGHT = new Color(22, 47, 61);
    private static final Color DIE_BORDER = new Color(0, 210, 170);
    private static final Color DIE_BORDER_IDLE = new Color(28, 92, 110);
    private static final Color PIP_COLOR = new Color(226, 245, 240);
    private static final Color TEXT_GREEN = new Color(0, 230, 140);
    private static final Color TEXT_CYAN = new Color(90, 200, 220);

    private final Runnable onRollRequested;
    private Runnable onShown;
    private int targetFace;
    private String idleCaption = "CLICA NO DADO";
    private final Timer spinTimer;
    private final Timer revealTimer;

    private int face;
    private int spinTick;
    private boolean spinning;
    private boolean busy;
    private boolean interactionEnabled = true;

    public DicePanel(Runnable onRollRequested) {
        if (onRollRequested == null) {
            throw new IllegalArgumentException("O dado precisa de um recetor para o pedido");
        }
        this.onRollRequested = onRollRequested;
        setOpaque(false);
        setPreferredSize(new Dimension(210, 205));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusable(true);
        setToolTipText("Clica no dado para o lançar");
        getAccessibleContext().setAccessibleName("Dado de seis faces");

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    requestFocusInWindow();
                    requestRoll();
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                if (event.getKeyCode() == KeyEvent.VK_SPACE
                        || event.getKeyCode() == KeyEvent.VK_ENTER) {
                    requestRoll();
                }
            }
        });

        this.spinTimer = new Timer(SPIN_TICK_MS, event -> onSpinTick());
        this.revealTimer = new Timer(REVEAL_PAUSE_MS, event -> finishReveal());
        this.revealTimer.setRepeats(false);
    }

    public void setInteractionEnabled(boolean enabled) {
        this.interactionEnabled = enabled;
        setCursor(Cursor.getPredefinedCursor(
                enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }

    public void reset() {
        spinTimer.stop();
        revealTimer.stop();
        spinning = false;
        busy = false;
        spinTick = 0;
        face = 0;
        targetFace = 0;
        onShown = null;
        repaint();
    }

    public void setIdleCaption(String caption) {
        this.idleCaption = caption == null ? "" : caption;
        repaint();
    }

    private void requestRoll() {
        if (!interactionEnabled || busy) {
            return;
        }
        onRollRequested.run();
    }

    /** Apresenta o resultado, anima o lançamento quando pedido e chama a continuação. */
    public void showResult(int value, boolean spin, Runnable onShown) {
        if (value < 1 || value > 6) {
            throw new IllegalArgumentException("Face inválida: " + value);
        }
        spinTimer.stop();
        revealTimer.stop();
        this.targetFace = value;
        this.onShown = onShown;
        busy = true;
        spinning = spin;
        spinTick = 0;
        if (spin) {
            face = randomFace(face);
            SoundEffects.playClick();
            spinTimer.start();
        } else {
            face = targetFace;
            revealTimer.restart();
        }
        repaint();
    }

    /** Atualiza a face durante a animação e inicia a pausa de revelação no fim. */
    private void onSpinTick() {
        spinTick++;
        if (spinTick >= SPIN_TICKS) {
            face = targetFace;
            spinning = false;
            spinTimer.stop();
            revealTimer.restart();
        } else {
            face = randomFace(face);
        }
        repaint();
    }

    private void finishReveal() {
        spinning = false;
        busy = false;
        SoundEffects.playDiceReveal();
        repaint();
        Runnable next = onShown;
        onShown = null;
        if (next != null) {
            next.run();
        }
    }

    private int randomFace(int previous) {
        int next = ThreadLocalRandom.current().nextInt(1, 7);
        while (next == previous) {
            next = ThreadLocalRandom.current().nextInt(1, 7);
        }
        return next;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth() - 46, getHeight() - 62);
        size = Math.max(96, size);
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - 30 - size) / 2;

        AffineTransform original = g2.getTransform();
        if (spinning) {
            double centerX = x + size / 2.0;
            double centerY = y + size / 2.0;
            double angle = Math.sin(spinTick * 0.75) * 0.10;
            g2.rotate(angle, centerX, centerY);
        }

        g2.setColor(new Color(0, 0, 0, 110));
        g2.fillRoundRect(x + 5, y + 7, size, size, 26, 26);

        g2.setPaint(new GradientPaint(x, y, DIE_LIGHT, x + size, y + size, DIE_DARK));
        g2.fillRoundRect(x, y, size, size, 26, 26);

        Color border = (spinning || face > 0) ? DIE_BORDER : DIE_BORDER_IDLE;
        g2.setColor(border);
        g2.setStroke(new BasicStroke(2.4f));
        g2.drawRoundRect(x, y, size, size, 26, 26);

        if (face == 0) {
            drawQuestionMark(g2, x, y, size);
        } else {
            drawPips(g2, x, y, size, face);
        }

        g2.setTransform(original);
        drawCaption(g2);
        g2.dispose();
    }

    private void drawPips(Graphics2D g2, int x, int y, int size, int value) {
        int radius = Math.max(6, size / 11);
        int left = x + size / 4;
        int middle = x + size / 2;
        int right = x + 3 * size / 4;
        int top = y + size / 4;
        int center = y + size / 2;
        int bottom = y + 3 * size / 4;

        switch (value) {
            case 1 -> {
                g2.setColor(PIP_COLOR);
                g2.fillOval(middle - radius, center - radius, radius * 2, radius * 2);
            }
            case 2 -> {
                paintPip(g2, left, top, radius);
                paintPip(g2, right, bottom, radius);
            }
            case 3 -> {
                paintPip(g2, left, top, radius);
                paintPip(g2, middle, center, radius);
                paintPip(g2, right, bottom, radius);
            }
            case 4 -> {
                paintPip(g2, left, top, radius);
                paintPip(g2, right, top, radius);
                paintPip(g2, left, bottom, radius);
                paintPip(g2, right, bottom, radius);
            }
            case 5 -> {
                paintPip(g2, left, top, radius);
                paintPip(g2, right, top, radius);
                paintPip(g2, middle, center, radius);
                paintPip(g2, left, bottom, radius);
                paintPip(g2, right, bottom, radius);
            }
            case 6 -> {
                paintPip(g2, left, top, radius);
                paintPip(g2, right, top, radius);
                paintPip(g2, left, center, radius);
                paintPip(g2, right, center, radius);
                paintPip(g2, left, bottom, radius);
                paintPip(g2, right, bottom, radius);
            }
        }
    }

    private void paintPip(Graphics2D g2, int centerX, int centerY, int radius) {
        g2.setColor(PIP_COLOR);
        g2.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
    }

    private void drawQuestionMark(Graphics2D g2, int x, int y, int size) {
        g2.setFont(new Font("Monospaced", Font.BOLD, Math.max(34, size / 3)));
        g2.setColor(TEXT_CYAN);
        FontMetrics metrics = g2.getFontMetrics();
        g2.drawString("?", x + (size - metrics.stringWidth("?")) / 2,
                y + (size - metrics.getHeight()) / 2 + metrics.getAscent());
    }

    private void drawCaption(Graphics2D g2) {
        String caption;
        if (spinning) {
            caption = "A RODAR...";
            g2.setColor(TEXT_CYAN);
        } else if (face == 0) {
            caption = idleCaption;
            g2.setColor(TEXT_CYAN);
        } else {
            caption = "SAIU " + face;
            g2.setColor(TEXT_GREEN);
        }
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        FontMetrics metrics = g2.getFontMetrics();
        g2.drawString(caption, (getWidth() - metrics.stringWidth(caption)) / 2,
                getHeight() - 16);
    }
}