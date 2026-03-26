import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

/**
 * Gui.java
 * --------------------------------------------------
 * หน้าต่างแสดงผลการแข่งขันและตารางคะแนน
 * เปิดขึ้นมาจาก MenuFrame เมื่อกดปุ่ม Match Results หรือ League Standings
 *
 * ฟีเจอร์ :
 * - เลือก Matchweek จาก dropdown
 * - กด Show Match Result เพื่อดูผลแต่ละสัปดาห์
 * - กด Show Table เพื่อดูตารางคะแนน ณ สัปดาห์นั้น
 * - คลิกที่แมตช์ในตารางเพื่อดูรายละเอียด
 * --------------------------------------------------
 */
public class Gui extends JFrame {

    JTable table;
    DefaultTableModel model;

    JButton btnResult;
    JButton btnTable;

    JComboBox<Integer> cbWeek;

    // เก็บข้อมูลแมตช์ทั้งหมด
    ArrayList<Match> matches;

    // Control จัดการ logic การแสดงผล
    Control control;

    public Gui(ArrayList<Match> matchData) {

        this.matches = matchData;

        // สร้าง Control และส่ง matches กับ gui ให้
        control = new Control(this, matchData);

        // ตั้งค่าหน้าต่าง
        setTitle("Premier League - Match Results & Standings");
        setSize(900, 520);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // ปิดแค่หน้านี้ ไม่ออกโปรแกรม
        setLocationRelativeTo(null);

        // ===== ส่วนบน : ปุ่มและ dropdown =====
        JPanel topPanel = new JPanel(new FlowLayout());

        btnResult = new JButton("Show Match Result");
        btnTable  = new JButton("Show Table");
        cbWeek    = new JComboBox<>();

        // เพิ่ม week ลง dropdown จาก matches ที่โหลดมา
        ArrayList<Integer> weeks = new ArrayList<>();
        for (Match m : matches) {
            if (!weeks.contains(m.week)) {
                weeks.add(m.week);
            }
        }
        java.util.Collections.sort(weeks);
        for (int w : weeks) {
            cbWeek.addItem(w);
        }

        topPanel.add(new JLabel("Matchweek :"));
        topPanel.add(cbWeek);
        topPanel.add(btnResult);
        topPanel.add(btnTable);

        add(topPanel, BorderLayout.NORTH);

        // ===== ส่วนกลาง : table =====
        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // ไม่ให้แก้ไขข้อมูลใน table
            }
        };

        table = new JTable(model);

        // จัดข้อความให้อยู่กึ่งกลาง
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== ผูก event กับปุ่ม =====
        btnResult.addActionListener(e -> control.showMatchWeek());
        btnTable.addActionListener(e -> control.showTable());

        // คลิก row ในตารางเพื่อดูรายละเอียดแมตช์
        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                int clickedRow = table.getSelectedRow();

                if (clickedRow < 0) {
                    return;
                }

                int selectedWeek = (Integer) cbWeek.getSelectedItem();

                // หา Match ที่ตรงกับ row ที่คลิก
                Match selectedMatch = null;
                int matchCount = -1;

                for (Match m : matches) {

                    if (m.week == selectedWeek) {
                        matchCount++;
                    }

                    if (matchCount == clickedRow) {
                        selectedMatch = m;
                        break;
                    }

                }

                // เปิดหน้าต่างรายละเอียดแมตช์
                if (selectedMatch != null) {
                    new MatchDetailFrame(selectedMatch);
                }

            }

        });

    }

    public DefaultTableModel getModel() {
        return model;
    }

    public JComboBox<Integer> getWeekBox() {
        return cbWeek;
    }

}
