package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import model.QuarterReport;

/**
 * Modal dialog displaying the financial results, macroeconomic event,
 * and state changes at the end of a quarter.
 */
public class QuarterReportDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a modal {@code QuarterReportDialog} for the given {@link QuarterReport}.
     *
     * @param owner  the parent frame
     * @param report the completed quarter report
     */
    public QuarterReportDialog(JFrame owner, QuarterReport report) {
        super(owner, "Quarter Report — Q" + report.getQuarter() + " Year " + report.getYear(), true);
        setLayout(new BorderLayout(10, 10));

        JTextArea area = new JTextArea(buildReportText(report));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        area.setRows(16);
        area.setColumns(48);

        add(new JScrollPane(area), BorderLayout.CENTER);

        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(okButton);
        add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(okButton);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /**
     * Convenience helper to create and display a {@code QuarterReportDialog}.
     *
     * @param owner  the parent frame
     * @param report the completed quarter report
     */
    public static void show(JFrame owner, QuarterReport report) {
        new QuarterReportDialog(owner, report).setVisible(true);
    }

    private String buildReportText(QuarterReport r) {
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
        currency.setMaximumFractionDigits(0);

        StringBuilder sb = new StringBuilder();
        sb.append("=== Q").append(r.getQuarter()).append(" Year ").append(r.getYear()).append(" Report ===\n\n");

        if (r.getEvent() != null) {
            sb.append("Event: ").append(r.getEvent().getEffectText()).append("\n");
            sb.append("  ").append(r.getEvent().getDescription()).append("\n\n");
        }

        sb.append("Revenue:       ").append(currency.format(r.getRevenue())).append("\n");
        sb.append("Op. Costs:     ").append(currency.format(r.getOpCost())).append("\n");
        sb.append("Risk Losses:   ").append(currency.format(r.getRiskLoss())).append("\n");
        sb.append("Net Profit:    ").append(formatSignedCurrency(currency, r.getNetProfit())).append("\n\n");

        sb.append("Cash:          ").append(currency.format(r.getCashAfter()))
                .append(" (").append(formatSignedCurrency(currency, r.getCashChange())).append(")\n");
        sb.append("Total Assets:  ").append(currency.format(r.getAssetsAfter()))
                .append(" (").append(formatSignedCurrency(currency, r.getAssetChange())).append(")\n");
        sb.append(String.format(Locale.US, "Satisfaction:  %.1f%% (%+.1f%%)\n",
                r.getSatisfactionAfter(), r.getSatisfactionChange()));

        if (r.isBailoutTriggered()) {
            sb.append("\n[!] EMERGENCY BAILOUT TRIGGERED!\n");
            sb.append("    Cash dropped below $0. A one-time bailout (60% of peak cash)\n");
            sb.append("    has been injected. Another shortfall will end the game.\n");
        }

        return sb.toString();
    }

    private String formatSignedCurrency(NumberFormat currency, double value) {
        String formatted = currency.format(Math.abs(value));
        return value >= 0 ? "+" + formatted : "-" + formatted;
    }
}
