import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * TeamCompareFrame.java
 * --------------------------------------------------
 * หน้าต่างเปรียบเทียบสถิติระหว่างสองทีม
 *
 * วิธีใช้งาน :
 * 1. เลือกทีม A จาก dropdown ซ้าย
 * 2. เลือกทีม B จาก dropdown ขวา
 * 3. ระบบจะแสดงสถิติรวมทั้งฤดูกาลของทั้งสองทีม
 *    พร้อมไฮไลต์สีเขียวให้ทีมที่ดีกว่าในแต่ละสถิติ
 *
 * สถิติที่แสดง :
 * - ผลการแข่งขัน (MP, W, D, L, GS, GA, GD, Pts)
 * - สถิติรุก (Total Shots, Shots on Target, Big Chances, XG)
 * - สถิติรับ (Saves, Clearances, Blocks, Interceptions)
 * - สถิติทั่วไป (Possession, Total Passes, Corners, Fouls)
 * --------------------------------------------------
 */
public class TeamCompareFrame extends JFrame {

    ArrayList<Match> matches;

    JComboBox<String> comboTeamA;
    JComboBox<String> comboTeamB;

    JTable compareTable;
    DefaultTableModel tableModel;

    public TeamCompareFrame(ArrayList<Match> matches) {

        this.matches = matches;

        setTitle("Team Comparison");
        setSize(750, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== ส่วนบน : เลือกทีม =====
        JPanel topPanel = new JPanel(new FlowLayout());

        ArrayList<String> teamNames = getAllTeamNames();

        JLabel labelA = new JLabel("Team A:");
        comboTeamA = new JComboBox<>();
        for (String name : teamNames) {
            comboTeamA.addItem(name);
        }

        JLabel labelB = new JLabel("  VS  Team B:");
        comboTeamB = new JComboBox<>();
        for (String name : teamNames) {
            comboTeamB.addItem(name);
        }

        // เลือกทีม B เป็นทีมที่สองเริ่มต้น (ไม่ซ้ำกับทีม A)
        if (comboTeamB.getItemCount() > 1) {
            comboTeamB.setSelectedIndex(1);
        }

        topPanel.add(labelA);
        topPanel.add(comboTeamA);
        topPanel.add(labelB);
        topPanel.add(comboTeamB);

        add(topPanel, BorderLayout.NORTH);

        // ===== ส่วนกลาง : ตารางเปรียบเทียบ =====
        String[] columns = {"Stat", "Team A", "Team B"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        compareTable = new JTable(tableModel);
        compareTable.setRowHeight(25);

        add(new JScrollPane(compareTable), BorderLayout.CENTER);

        comboTeamA.addActionListener(e -> updateCompareTable());
        comboTeamB.addActionListener(e -> updateCompareTable());

        updateCompareTable();

        setVisible(true);
    }

    /**
     * getAllTeamNames()
     * --------------------------------------------------
     * ดึงรายชื่อทีมทั้งหมดที่มีในข้อมูลโดยไม่ซ้ำกัน
     * --------------------------------------------------
     */
    ArrayList<String> getAllTeamNames() {

        ArrayList<String> teamList = new ArrayList<>();

        for (Match m : matches) {

            if (!teamList.contains(m.home)) {
                teamList.add(m.home);
            }

            if (!teamList.contains(m.away)) {
                teamList.add(m.away);
            }

        }

        java.util.Collections.sort(teamList);

        return teamList;
    }

    /**
     * updateCompareTable()
     * --------------------------------------------------
     * คำนวณและแสดงสถิติเปรียบเทียบของทั้งสองทีม
     * เรียกทุกครั้งที่มีการเปลี่ยน dropdown
     * --------------------------------------------------
     */
    void updateCompareTable() {

        String teamA = (String) comboTeamA.getSelectedItem();
        String teamB = (String) comboTeamB.getSelectedItem();

        if (teamA == null || teamB == null) {
            return;
        }

        // อัปเดตชื่อ column ให้ตรงกับทีมที่เลือก
        compareTable.getColumnModel().getColumn(1).setHeaderValue(teamA);
        compareTable.getColumnModel().getColumn(2).setHeaderValue(teamB);
        compareTable.getTableHeader().repaint();

        tableModel.setRowCount(0);

        // ===== คำนวณสถิติการแข่งขัน =====
        TeamStat statA = calculateTeamStat(teamA);
        TeamStat statB = calculateTeamStat(teamB);

        // ===== คำนวณสถิติจาก match detail =====
        HashMap<String, Double> avgA = calculateAverageStats(teamA);
        HashMap<String, Double> avgB = calculateAverageStats(teamB);

        // ===== เพิ่มข้อมูลลงตาราง =====

        // หัวข้อ : ผลการแข่งขัน
        addSectionHeader("-- Match Results --");
        addRow("Matches Played",  statA.mp,   statB.mp,   true);
        addRow("Wins",            statA.win,  statB.win,  true);
        addRow("Draws",           statA.draw, statB.draw, false);
        addRow("Losses",          statA.loss, statB.loss, false);
        addRow("Goals Scored",    statA.gs,   statB.gs,   true);
        addRow("Goals Against",   statA.ga,   statB.ga,   false);
        addRow("Goal Difference", statA.gs - statA.ga, statB.gs - statB.ga, true);
        addRow("Points",          statA.pts,  statB.pts,  true);

        // หัวข้อ : สถิติรุก (เฉลี่ยต่อเกม)
        addSectionHeader("-- Attack (avg per game) --");
        addRowDouble("Total Shots",     avgA, avgB, "Total Shots",     true);
        addRowDouble("Shots on Target", avgA, avgB, "Shots On Target", true);
        addRowDouble("Big Chances",     avgA, avgB, "Big Chances",     true);
        addRowDouble("XG",              avgA, avgB, "XG",              true);
        addRowDouble("Corners",         avgA, avgB, "Corners",         true);

        // หัวข้อ : สถิติรับ (เฉลี่ยต่อเกม)
        addSectionHeader("-- Defence (avg per game) --");
        addRowDouble("Saves",         avgA, avgB, "Saves",         true);
        addRowDouble("Clearances",    avgA, avgB, "Clearances",    true);
        addRowDouble("Blocks",        avgA, avgB, "Blocks",        true);
        addRowDouble("Interceptions", avgA, avgB, "Interceptions", true);
        addRowDouble("Tackles Won",   avgA, avgB, "Tackles Won",   true);

        // หัวข้อ : ทั่วไป (เฉลี่ยต่อเกม)
        addSectionHeader("-- General (avg per game) --");
        addRowDouble("Total Passes",  avgA, avgB, "Total Passes",  true);
        addRowDouble("Touches",       avgA, avgB, "Touches",       true);
        addRowDouble("Fouls",         avgA, avgB, "Fouls",         false);
        addRowDouble("Yellow Cards",  avgA, avgB, "Yellow Cards",  false);

        applyHighlight(teamA, teamB);
    }

    /**
     * calculateTeamStat()
     * --------------------------------------------------
     * คำนวณสถิติผลการแข่งขันทั้งฤดูกาลของทีมที่ระบุ
     * --------------------------------------------------
     */
    TeamStat calculateTeamStat(String teamName) {

        TeamStat stat = new TeamStat(teamName);

        for (Match m : matches) {

            boolean isHome = m.home.equals(teamName);
            boolean isAway = m.away.equals(teamName);

            if (!isHome && !isAway) {
                continue;
            }

            stat.mp++;

            if (isHome) {
                stat.gs += m.homeGoal;
                stat.ga += m.awayGoal;

                if (m.homeGoal > m.awayGoal)      { stat.win++;  stat.pts += 3; }
                else if (m.homeGoal < m.awayGoal) { stat.loss++;               }
                else                               { stat.draw++; stat.pts++;   }

            } else {
                stat.gs += m.awayGoal;
                stat.ga += m.homeGoal;

                if (m.awayGoal > m.homeGoal)      { stat.win++;  stat.pts += 3; }
                else if (m.awayGoal < m.homeGoal) { stat.loss++;               }
                else                               { stat.draw++; stat.pts++;   }
            }
        }

        return stat;
    }

    /**
     * calculateAverageStats()
     * --------------------------------------------------
     * คำนวณค่าเฉลี่ยสถิติต่อเกมของทีมที่ระบุ
     * โดยดึงข้อมูลจาก MatchDetail.stats ของแต่ละแมตช์
     * --------------------------------------------------
     */
    HashMap<String, Double> calculateAverageStats(String teamName) {

        HashMap<String, Double> totalStats = new HashMap<>();
        HashMap<String, Integer> countStats = new HashMap<>();

        for (Match m : matches) {

            if (m.detail == null) {
                continue;
            }

            boolean isHome = m.home.equals(teamName);
            boolean isAway = m.away.equals(teamName);

            if (!isHome && !isAway) {
                continue;
            }

            for (String statName : m.detail.stats.keySet()) {

                String[] values = m.detail.stats.get(statName);

                // เลือกค่าของทีมนี้ (index 0 = home, index 1 = away)
                String rawValue = isHome ? values[0] : values[1];

                // บางค่ามีหน่วยหรือ % เช่น "55.4%" หรือ "408 (84%)"
                // ดึงเฉพาะตัวเลขแรก
                String numericPart = rawValue.replaceAll("[^0-9.]", "").trim();
                if (numericPart.isEmpty()) {
                    continue;
                }

                try {
                    double value = Double.parseDouble(numericPart);

                    totalStats.put(statName, totalStats.getOrDefault(statName, 0.0) + value);
                    countStats.put(statName, countStats.getOrDefault(statName, 0) + 1);

                } catch (NumberFormatException ex) {
                    // ถ้า parse ไม่ได้ก็ข้ามไป
                }
            }
        }

        // คำนวณค่าเฉลี่ย
        HashMap<String, Double> avgStats = new HashMap<>();

        for (String statName : totalStats.keySet()) {
            double total = totalStats.get(statName);
            int count    = countStats.get(statName);
            avgStats.put(statName, total / count);
        }

        return avgStats;
    }

    // เพิ่มแถว header คั่นระหว่างหมวดหมู่ในตาราง
    void addSectionHeader(String title) {
        tableModel.addRow(new Object[]{title, "", ""});
    }

    /**
     * addRow() สำหรับค่า int
     * --------------------------------------------------
     * เพิ่มแถวข้อมูลที่เป็นตัวเลขจำนวนเต็ม
     * higherIsBetter = true  หมายความว่าค่ายิ่งสูงยิ่งดี
     * higherIsBetter = false หมายความว่าค่ายิ่งต่ำยิ่งดี
     * --------------------------------------------------
     */
    void addRow(String statName, int valueA, int valueB, boolean higherIsBetter) {
        tableModel.addRow(new Object[]{statName, valueA, valueB});
    }

    /**
     * addRowDouble() สำหรับค่า double จาก HashMap
     * --------------------------------------------------
     * เพิ่มแถวข้อมูลที่เป็นทศนิยม ดึงจาก HashMap ของ avg stats
     * --------------------------------------------------
     */
    void addRowDouble(String displayName, HashMap<String, Double> avgA,
                      HashMap<String, Double> avgB, String key, boolean higherIsBetter) {

        double valA = avgA.getOrDefault(key, 0.0);
        double valB = avgB.getOrDefault(key, 0.0);

        String displayA = String.format("%.2f", valA);
        String displayB = String.format("%.2f", valB);

        tableModel.addRow(new Object[]{displayName, displayA, displayB});
    }

    /**
     * applyHighlight()
     * --------------------------------------------------
     * ไฮไลต์สีเขียวให้ทีมที่มีค่าดีกว่าในแต่ละแถว
     * ใช้ custom cell renderer เพื่อกำหนดสีพื้นหลัง
     * --------------------------------------------------
     */
    void applyHighlight(String teamA, String teamB) {

        DefaultTableCellRenderer highlightRenderer = new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                Component comp = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                Object rawA = table.getModel().getValueAt(row, 1);
                Object rawB = table.getModel().getValueAt(row, 2);

                comp.setBackground(Color.WHITE);
                comp.setForeground(Color.BLACK);

                // ถ้าแถวนี้เป็น section header ให้แสดงสีเทาอ่อน
                Object statCell = table.getModel().getValueAt(row, 0);
                if (statCell.toString().startsWith("--")) {
                    comp.setBackground(new Color(220, 220, 220));
                    setHorizontalAlignment(SwingConstants.CENTER);
                    return comp;
                }

                setHorizontalAlignment(SwingConstants.CENTER);

                // พยายาม parse ค่าเป็นตัวเลขเพื่อเปรียบเทียบ
                try {
                    double valA = Double.parseDouble(rawA.toString().replaceAll("[^0-9.]", ""));
                    double valB = Double.parseDouble(rawB.toString().replaceAll("[^0-9.]", ""));

                    // ไฮไลต์สีเขียวให้ทีมที่ดีกว่า (ค่ามากกว่า)
                    if (column == 1 && valA > valB) {
                        comp.setBackground(new Color(180, 230, 180));
                    } else if (column == 2 && valB > valA) {
                        comp.setBackground(new Color(180, 230, 180));
                    }

                } catch (NumberFormatException ex) {
                    // ถ้า parse ไม่ได้ก็ไม่ต้องไฮไลต์
                }

                return comp;
            }
        };

        compareTable.getColumnModel().getColumn(0).setCellRenderer(highlightRenderer);
        compareTable.getColumnModel().getColumn(1).setCellRenderer(highlightRenderer);
        compareTable.getColumnModel().getColumn(2).setCellRenderer(highlightRenderer);
    }

}
