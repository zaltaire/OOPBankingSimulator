package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.GameModel;
import model.GameState;

/**
 * Top dashboard panel displaying the current quarter/year, cash, total assets,
 * customer satisfaction percentage, and remaining moves in large bold labels.
 */
public class StatusPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel dateLabel;
    private final JLabel cashLabel;
    private final JLabel assetsLabel;
    private final JLabel satisfactionLabel;
    private final JLabel movesLabel;

    /**
     * Constructs a {@code StatusPanel} with a 5-column {@link GridLayout}.
     */
    public StatusPanel() {
        setLayout(new GridLayout(1, 5, 12, 0));
        setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        setBackground(new Color(242, 245, 250));

        Font labelFont = new Font(Font.SANS_SERIF, Font.BOLD, 16);
        dateLabel = createMetricLabel(labelFont);
        cashLabel = createMetricLabel(labelFont);
        assetsLabel = createMetricLabel(labelFont);
        satisfactionLabel = createMetricLabel(labelFont);
        movesLabel = createMetricLabel(labelFont);

        add(dateLabel);
        add(cashLabel);
        add(assetsLabel);
        add(satisfactionLabel);
        add(movesLabel);
    }

    private JLabel createMetricLabel(Font font) {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(new Color(30, 35, 45));
        return label;
    }

    /**
     * Refreshes all status labels from the given {@link GameModel}.
     *
     * @param m the current game model
     */
    public void update(GameModel m) {
        if (m == null) {
            return;
        }
        GameState s = m.getState();
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
        currency.setMaximumFractionDigits(0);

        dateLabel.setText("Q" + s.getCurrentQuarter() + " Year " + s.getCurrentYear());
        cashLabel.setText("Cash: " + currency.format(s.getCash()));
        assetsLabel.setText("Assets: " + currency.format(s.getTotalAssets()));

        double sat = s.getCustomerSatisfaction();
        satisfactionLabel.setText(String.format(Locale.US, "Satisfaction: %.1f%%", sat));
        if (sat >= 70.0) {
            satisfactionLabel.setForeground(new Color(22, 130, 65));
        } else if (sat >= 40.0) {
            satisfactionLabel.setForeground(new Color(180, 110, 10));
        } else {
            satisfactionLabel.setForeground(new Color(185, 35, 35));
        }

        movesLabel.setText("Moves Left: " + s.getMovesRemaining());
    }
}
