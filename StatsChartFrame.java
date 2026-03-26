import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * StatsChartFrame.java
 * --------------------------------------------------
 * หน้าต่างแสดงกราฟ Bar Chart สถิติของแต่ละทีม
 * เขียนกราฟเองด้วย Java Graphics2D ไม่ใช้ library ภายนอก
 *
 * วิธีใช้งาน :
 * 1. เลือกทีมที่ต้องการดูจาก dropdown
 * 2. เลือกสถิติที่ต้องการดูจาก dropdown
 * 3. กราฟจะอัปเดตอัตโนมัติ แสดงค่าเฉลี่ยต่อเกม
 *    และเปรียบเทียบกับค่าเฉลี่ยทั้งลีก
 * --------------------------------------------------
 */
public class StatsChartFrame extends JFrame {

    ArrayList<Match> matches;

    JComboBox<String> comboTeam;
    JComboBox<String> comboStat;

    ChartPanel chartPanel;

    public StatsChartFrame(ArrayList<Match> matches) {

        this.matches = matches;

        setTitle("Stats Chart");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== ส่วนบน : เลือกทีมและสถิติ =====
        JPanel topPanel = new JPanel(new FlowLayout());

        JLabel labelTeam = new JLabel("Team:");
        comboTeam = new JComboBox<>();

        ArrayList<String> teamNames = getAllTeamNames();
        for (String name : teamNames) {
            comboTeam.addItem(name);
        }

        JLabel labelStat = new JLabel("Stat:");
        comboStat = new JComboBox<>();

        String[] statOptions = {
            "Total Shots", "Shots On Target", "Big Chances",
            "Corners", "Saves", "Total Passes", "Touches",
            "Tackles Won", "Fouls", "Yellow Cards", "Interceptions", "Clearances"
        };
        for (String stat : statOptions) {
            comboStat.addItem(stat);
        }

        topPanel.add(labelTeam);
        topPanel.add(comboTeam);
        topPanel.add(labelStat);
        topPanel.add(comboStat);

        add(topPanel, BorderLayout.NORTH);

        // ===== ส่วนกลาง : กราฟ =====
        chartPanel = new ChartPanel();
        add(chartPanel, BorderLayout.CENTER);

        // ===== คำอธิบายด้านล่าง =====
        JLabel footerLabel = new JLabel("Blue bar = selected team avg per game  |  Red line = league average");
        add(footerLabel, BorderLayout.SOUTH);

        // ผูก event : เมื่อเปลี่ยน dropdown ให้อัปเดตกราฟ
        comboTeam.addActionListener(e -> updateChart());
        comboStat.addActionListener(e -> updateChart());

        updateChart();

        setVisible(true);
    }

    // ดึงรายชื่อทีมทั้งหมดไม่ซ้ำกัน เรียงตามตัวอักษร
    ArrayList<String> getAllTeamNames() {
        ArrayList<String> teamList = new ArrayList<>();
        for (Match m : matches) {
            if (!teamList.contains(m.home)) teamList.add(m.home);
            if (!teamList.contains(m.away)) teamList.add(m.away);
        }
        Collections.sort(teamList);
        return teamList;
    }

    /**
     * updateChart()
     * --------------------------------------------------
     * คำนวณข้อมูลสถิติทุกทีม แล้วส่งให้ ChartPanel วาดกราฟ
     * --------------------------------------------------
     */
    void updateChart() {

        String selectedStat = (String) comboStat.getSelectedItem();
        String selectedTeam = (String) comboTeam.getSelectedItem();

        if (selectedStat == null || selectedTeam == null) {
            return;
        }

        ArrayList<String> teamNames  = getAllTeamNames();
        ArrayList<Double> teamValues = new ArrayList<>();

        for (String team : teamNames) {
            double avg = calculateTeamAvgStat(team, selectedStat);
            teamValues.add(avg);
        }

        // คำนวณค่าเฉลี่ยทั้งลีก
        double leagueTotal = 0;
        for (double val : teamValues) {
            leagueTotal += val;
        }
        double leagueAvg = leagueTotal / teamValues.size();

        chartPanel.setData(teamNames, teamValues, selectedTeam, selectedStat, leagueAvg);
        chartPanel.repaint();
    }

    /**
     * calculateTeamAvgStat()
     * --------------------------------------------------
     * คำนวณค่าเฉลี่ยสถิติที่ระบุของทีมที่ระบุ
     * --------------------------------------------------
     */
    double calculateTeamAvgStat(String teamName, String statKey) {

        double total = 0;
        int count    = 0;

        for (Match m : matches) {

            if (m.detail == null) continue;

            boolean isHome = m.home.equals(teamName);
            boolean isAway = m.away.equals(teamName);

            if (!isHome && !isAway) continue;

            for (String key : m.detail.stats.keySet()) {

                if (!key.equalsIgnoreCase(statKey)) continue;

                String[] values = m.detail.stats.get(key);
                String rawValue = isHome ? values[0] : values[1];

                // ดึงเฉพาะตัวเลขแรก
                String numPart = rawValue.replaceAll("[^0-9.]", "").trim();
                if (numPart.isEmpty()) continue;

                try {
                    total += Double.parseDouble(numPart);
                    count++;
                } catch (NumberFormatException ex) {
                    // ข้ามถ้า parse ไม่ได้
                }

                break;
            }
        }

        if (count == 0) return 0;
        return total / count;
    }

    // =============================================================
    // ChartPanel - คลาสสำหรับวาดกราฟ (inner class)
    // =============================================================

    /**
     * ChartPanel
     * --------------------------------------------------
     * JPanel พิเศษที่ override paintComponent เพื่อวาดกราฟเอง
     * ใช้ Graphics2D ของ Java
     * --------------------------------------------------
     */
    class ChartPanel extends JPanel {

        ArrayList<String> labels;   // ชื่อทีม
        ArrayList<Double> values;   // ค่าของแต่ละทีม
        String highlightTeam;       // ทีมที่เลือกจะแสดงสีต่างออกมา
        String statName;            // ชื่อสถิติที่แสดง
        double leagueAverage;       // เส้นค่าเฉลี่ยลีก

        // รับข้อมูลที่จะใช้วาดกราฟ
        void setData(ArrayList<String> labels, ArrayList<Double> values,
                     String highlightTeam, String statName, double leagueAverage) {
            this.labels        = labels;
            this.values        = values;
            this.highlightTeam = highlightTeam;
            this.statName      = statName;
            this.leagueAverage = leagueAverage;
        }

        /**
         * paintComponent()
         * --------------------------------------------------
         * เรียกอัตโนมัติทุกครั้งที่ต้อง render หน้าจอ
         * นี่คือที่ที่วาดกราฟทั้งหมด
         * --------------------------------------------------
         */
        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (labels == null || values == null) return;

            Graphics2D g2 = (Graphics2D) g;

            // พื้นหลังสีขาว
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());

            // ===== กำหนด margin ของกราฟ =====
            int marginLeft   = 60;
            int marginRight  = 20;
            int marginTop    = 50;
            int marginBottom = 80;

            int chartWidth  = getWidth()  - marginLeft - marginRight;
            int chartHeight = getHeight() - marginTop  - marginBottom;

            int numBars = labels.size();

            // หาค่าสูงสุดเพื่อกำหนดสเกลแกน Y
            double maxValue = 0;
            for (double val : values) {
                if (val > maxValue) maxValue = val;
            }
            maxValue = maxValue * 1.1;
            if (maxValue == 0) maxValue = 1;

            // ===== วาด title =====
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            FontMetrics fm = g2.getFontMetrics();
            String title = statName + " (avg per game)";
            int titleX = marginLeft + (chartWidth - fm.stringWidth(title)) / 2;
            g2.drawString(title, titleX, 30);

            // ===== วาดเส้นกริดแนวนอนและ label แกน Y =====
            int numGridLines = 5;
            g2.setFont(new Font("Arial", Font.PLAIN, 10));

            for (int i = 0; i <= numGridLines; i++) {

                double gridValue = maxValue * i / numGridLines;
                int y = marginTop + chartHeight - (int)(chartHeight * i / numGridLines);

                // เส้นกริดสีเทาอ่อน
                g2.setColor(new Color(220, 220, 220));
                g2.drawLine(marginLeft, y, marginLeft + chartWidth, y);

                // label ค่าแกน Y
                g2.setColor(Color.DARK_GRAY);
                String label = String.format("%.1f", gridValue);
                g2.drawString(label, marginLeft - 35, y + 4);
            }

            // ===== วาดแท่ง Bar =====
            int barWidth = chartWidth / numBars;

            for (int i = 0; i < numBars; i++) {

                String teamName = labels.get(i);
                double value    = values.get(i);

                int barX           = marginLeft + i * barWidth + barWidth / 6;
                int barActualWidth = barWidth * 2 / 3;
                int barHeight      = (int)(chartHeight * value / maxValue);
                int barY           = marginTop + chartHeight - barHeight;

                // ทีมที่เลือกแสดงสีส้ม ทีมอื่นแสดงสีน้ำเงิน
                if (teamName.equals(highlightTeam)) {
                    g2.setColor(new Color(200, 100, 0));
                } else {
                    g2.setColor(new Color(70, 130, 180));
                }

                g2.fillRect(barX, barY, barActualWidth, barHeight);

                // วาดขอบแท่ง
                g2.setColor(Color.DARK_GRAY);
                g2.drawRect(barX, barY, barActualWidth, barHeight);

                // แสดงค่าบนแท่ง
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.PLAIN, 9));
                String valueLabel = String.format("%.1f", value);
                FontMetrics fmBar = g2.getFontMetrics();
                int labelX = barX + (barActualWidth - fmBar.stringWidth(valueLabel)) / 2;
                g2.drawString(valueLabel, labelX, barY - 3);

                // ===== ชื่อทีมใต้แท่ง (หมุน 45 องศา) =====
                g2.setColor(Color.DARK_GRAY);
                g2.setFont(new Font("Arial", Font.PLAIN, 9));

                int textX = barX + barActualWidth / 2;
                int textY = marginTop + chartHeight + 10;

                g2.translate(textX, textY);
                g2.rotate(Math.toRadians(45));
                g2.drawString(teamName, 0, 0);
                g2.rotate(-Math.toRadians(45));
                g2.translate(-textX, -textY);
            }

            // ===== วาดเส้นค่าเฉลี่ยลีก =====
            int avgY = marginTop + chartHeight - (int)(chartHeight * leagueAverage / maxValue);

            g2.setColor(Color.RED);
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0, new float[]{8, 5}, 0));
            g2.drawLine(marginLeft, avgY, marginLeft + chartWidth, avgY);

            g2.setStroke(new BasicStroke(1));
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            String avgLabel = String.format("League avg: %.2f", leagueAverage);
            g2.drawString(avgLabel, marginLeft + chartWidth - 100, avgY - 5);

            // ===== วาดแกน X และ Y =====
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1));
            g2.drawLine(marginLeft, marginTop, marginLeft, marginTop + chartHeight);
            g2.drawLine(marginLeft, marginTop + chartHeight,
                        marginLeft + chartWidth, marginTop + chartHeight);
        }
    }
}
