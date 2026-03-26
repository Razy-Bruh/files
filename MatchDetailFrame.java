import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class MatchDetailFrame extends JFrame {

    public MatchDetailFrame(Match m) {

        // ตั้งชื่อหน้าต่างเป็น "ทีมเหย้า สกอร์ ทีมเยือน"
        setTitle(m.home + " " + m.homeGoal + " - " + m.awayGoal + " " + m.away);

        setSize(1000, 600);

        // แบ่งหน้าต่างเป็น 4 ส่วนเท่าๆ กัน
        setLayout(new GridLayout(1, 4));

        add(createOverviewPanel(m));
        add(createLineupPanel(m));
        add(createInfoPanel(m));
        add(createStatsPanel(m));

        setLocationRelativeTo(null);
        setVisible(true);

    }

    // สร้าง panel แสดงภาพรวมแมตช์
    JPanel createOverviewPanel(Match m) {

        String[] columns = {"", ""};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.addRow(new Object[]{"Home", m.home});
        model.addRow(new Object[]{"Away", m.away});
        model.addRow(new Object[]{"FT",   m.homeGoal + "-" + m.awayGoal});
        model.addRow(new Object[]{"HT",   m.homeHT   + "-" + m.awayHT});
        model.addRow(new Object[]{"Date", m.date});

        JTable table = new JTable(model);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Overview"));
        panel.add(new JScrollPane(table));

        return panel;
    }

    // สร้าง panel แสดง lineup ของทั้งสองทีม
    JPanel createLineupPanel(Match m) {

        String[] columns = {"Home", "Away"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if (m.detail != null) {

            // นับว่าทีมไหนมีผู้เล่นมากกว่า เอาตัวนั้นเป็นตัวกำหนดจำนวน row
            int totalRows = Math.max(m.detail.homeLineup.size(), m.detail.awayLineup.size());

            for (int i = 0; i < totalRows; i++) {

                String homePlayer = "";
                String awayPlayer = "";

                if (i < m.detail.homeLineup.size()) {
                    homePlayer = m.detail.homeLineup.get(i);
                }

                if (i < m.detail.awayLineup.size()) {
                    awayPlayer = m.detail.awayLineup.get(i);
                }

                model.addRow(new Object[]{homePlayer, awayPlayer});

            }

        }

        JTable table = new JTable(model);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Lineups"));
        panel.add(new JScrollPane(table));

        return panel;
    }

    // สร้าง panel แสดงข้อมูลแมตช์ เช่น สนาม, เวลาแข่ง, จำนวนคนดู
    JPanel createInfoPanel(Match m) {

        String[] columns = {"", ""};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if (m.detail != null) {
            model.addRow(new Object[]{"Kickoff",    m.detail.kickoff});
            model.addRow(new Object[]{"Stadium",    m.detail.stadium});
            model.addRow(new Object[]{"Attendance", m.detail.attendance});
        }

        JTable table = new JTable(model);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Match Info"));
        panel.add(new JScrollPane(table));

        return panel;
    }

    // สร้าง panel แสดงสถิติแมตช์
    JPanel createStatsPanel(Match m) {

        String[] columns = {"Home", "Stat", "Away"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if (m.detail != null) {

            for (String statName : m.detail.stats.keySet()) {

                String[] values = m.detail.stats.get(statName);

                // values[0] = home value, values[1] = away value
                model.addRow(new Object[]{values[0], statName, values[1]});

            }

        }

        JTable table = new JTable(model);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Stats"));
        panel.add(new JScrollPane(table));

        return panel;
    }

}
