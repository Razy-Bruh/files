import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

/**
 * MenuFrame.java
 * --------------------------------------------------
 * หน้าเมนูหลัก จะเปิดขึ้นมาหลังจากโหลดไฟล์ Excel เสร็จ
 * แสดงปุ่มเมนูเรียงจากบนลงล่างตรงกลางหน้าจอ
 * แต่ละปุ่มจะเปิดหน้าต่างฟีเจอร์ต่างๆ
 * --------------------------------------------------
 */
public class MenuFrame extends JFrame {

    ArrayList<Match> matches;

    public MenuFrame(ArrayList<Match> matches) {

        this.matches = matches;

        setTitle("Premier League Data - Main Menu");
        setSize(400, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel titleLabel = new JLabel("Premier League Data");
        titleLabel.setBounds(120, 20, 220, 25);
        add(titleLabel);

        JLabel subLabel = new JLabel("Loaded " + matches.size() + " matches");
        subLabel.setBounds(120, 50, 160, 20);
        add(subLabel);

        // ปุ่ม 1 : ดูผลการแข่งขัน
        JButton btnMatchResult = new JButton("Match Results");
        btnMatchResult.setBounds(100, 90, 200, 35);
        add(btnMatchResult);

        // ปุ่ม 2 : เปรียบเทียบทีม
        JButton btnCompare = new JButton("Team Comparison");
        btnCompare.setBounds(100, 135, 200, 35);
        add(btnCompare);

        // ปุ่ม 3 : กราฟสถิติ
        JButton btnChart = new JButton("Stats Chart");
        btnChart.setBounds(100, 180, 200, 35);
        add(btnChart);



        // กดปุ่ม Match Results -> เปิดหน้าต่าง Gui
        btnMatchResult.addActionListener(e -> {
            Gui gui = new Gui(matches);
            gui.setVisible(true);
        });

        // กดปุ่ม Team Comparison -> เปิดหน้าต่างเปรียบเทียบทีม
        btnCompare.addActionListener(e -> {
            new TeamCompareFrame(matches);
        });

        // กดปุ่ม Stats Chart -> เปิดหน้าต่างกราฟสถิติ
        btnChart.addActionListener(e -> {
            new StatsChartFrame(matches);
        });



        setVisible(true);
    }

}
