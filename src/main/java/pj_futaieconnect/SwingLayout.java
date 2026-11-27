package pj_futaieconnect;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;

/** Harmonise les espacements et les dimensions sans modifier le style Swing. */
final class SwingLayout {
    private static final int PAD = 20;
    private static final int GAP = 12;

    private SwingLayout() {}

    static void login(JFrame window, JPanel form, JLabel loginLabel, JComponent login,
                      JLabel passwordLabel, JComponent password, JButton submit, JLabel feedback) {
        form.removeAll();
        form.setLayout(new GridBagLayout());
        Dimension fieldSize = new Dimension(285, Math.max(login.getPreferredSize().height, password.getPreferredSize().height));
        login.setPreferredSize(fieldSize);
        password.setPreferredSize(fieldSize);
        JComponent[] fields = {loginLabel, login, passwordLabel, password, submit};
        for (int i = 0; i < fields.length; i++) {
            GridBagConstraints cell = new GridBagConstraints();
            cell.gridx = 0;
            cell.gridy = i;
            cell.fill = i == 1 || i == 3 ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
            cell.anchor = i == 4 ? GridBagConstraints.CENTER : GridBagConstraints.LINE_START;
            cell.insets = new Insets(i == 2 || i == 4 ? GAP : 4, PAD, 0, PAD);
            form.add(fields[i], cell);
        }

        var center = new JPanel(new GridBagLayout());
        var content = new JPanel(new BorderLayout(0, GAP));
        content.add(form, BorderLayout.CENTER);
        feedback.setHorizontalAlignment(SwingConstants.CENTER);
        feedback.setPreferredSize(new Dimension(460, 22));
        content.add(feedback, BorderLayout.SOUTH);
        center.add(content);
        window.setContentPane(center);
        window.getRootPane().setDefaultButton(submit);
        window.setTitle("Futaie’Connect");
        fit(window, 560, 320);
    }

    static void stack(JDialog window, int normalWidth, boolean showTogether, JComponent... blocks) {
        int contentWidth = 0;
        int height = 0;
        var panel = new StackPanel();
        panel.setBorder(BorderFactory.createEmptyBorder(PAD, PAD, PAD, PAD));
        for (int i = 0; i < blocks.length; i++) {
            var block = blocks[i];
            Dimension natural = block.getPreferredSize();
            contentWidth = Math.max(contentWidth, natural.width);
            height = showTogether ? height + natural.height + GAP : Math.max(height, natural.height);
            GridBagConstraints cell = new GridBagConstraints();
            cell.gridx = 0;
            cell.gridy = i;
            cell.weightx = 1;
            cell.fill = GridBagConstraints.HORIZONTAL;
            cell.insets = new Insets(0, 0, GAP, 0);
            panel.add(block, cell);
        }
        GridBagConstraints spacer = new GridBagConstraints();
        spacer.gridx = 0;
        spacer.gridy = blocks.length;
        spacer.weighty = 1;
        panel.add(new JPanel(), spacer);

        var scroll = new JScrollPane(panel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        window.setContentPane(scroll);
        // Leave room for the window edges, side padding and vertical scrollbar.
        int minimumWidth = contentWidth + 2 * PAD + scroll.getVerticalScrollBar().getPreferredSize().width
                + window.getInsets().left + window.getInsets().right;
        fit(window, Math.max(normalWidth, minimumWidth), Math.max(340, height + 2 * PAD + 60), minimumWidth);
    }

    static void fit(Window window, int wantedWidth, int wantedHeight) {
        fit(window, wantedWidth, wantedHeight, 360);
    }

    private static void fit(Window window, int wantedWidth, int wantedHeight, int minimumWidth) {
        var screen = window.getGraphicsConfiguration();
        Rectangle bounds = screen.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(screen);
        int maxWidth = bounds.width - insets.left - insets.right - 24;
        int maxHeight = bounds.height - insets.top - insets.bottom - 24;
        window.setMinimumSize(new Dimension(Math.min(maxWidth, minimumWidth), Math.min(maxHeight, 250)));
        window.setSize(Math.min(wantedWidth, maxWidth), Math.min(wantedHeight, maxHeight));
        window.setLocationRelativeTo(window.getOwner());
    }

    static void open(JDialog window) {
        if (!window.isShowing()) window.setLocationRelativeTo(window.getOwner());
        window.setVisible(true);
    }

    static void equalButtons(JButton... buttons) {
        int width = 0;
        int height = 0;
        for (var button : buttons) {
            Dimension natural = button.getPreferredSize();
            width = Math.max(width, natural.width);
            height = Math.max(height, natural.height);
        }
        for (var button : buttons) button.setPreferredSize(new Dimension(width, height));
        var parent = buttons[0].getParent();
        if (parent != null && parent.getLayout() instanceof javax.swing.GroupLayout group
                && java.util.Arrays.stream(buttons).allMatch(button -> button.getParent() == parent)) {
            group.linkSize(SwingConstants.HORIZONTAL, buttons);
        }
    }

    private static final class StackPanel extends JPanel implements Scrollable {
        StackPanel() { super(new GridBagLayout()); }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle area, int orientation, int direction) { return 16; }
        public int getScrollableBlockIncrement(Rectangle area, int orientation, int direction) {
            return Math.max(16, (orientation == SwingConstants.HORIZONTAL ? area.width : area.height) - 16);
        }
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }
        public boolean getScrollableTracksViewportHeight() {
            return getParent() != null && getParent().getHeight() >= getPreferredSize().height;
        }
    }
}
