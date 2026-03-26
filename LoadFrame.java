import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class LoadFrame extends JFrame {

    Control control;

    public LoadFrame() {

        control = new Control();

        setTitle("Premier League");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel titleLabel = new JLabel("Premier League Data");
        titleLabel.setBounds(130, 20, 250, 25);
        add(titleLabel);

        JLabel instructionLabel = new JLabel("Select an Excel file to load match data");
        instructionLabel.setBounds(90, 55, 260, 20);
        add(instructionLabel);

        JButton btnLoad = new JButton("Load Excel");
        btnLoad.setBounds(140, 90, 120, 35);
        add(btnLoad);

        btnLoad.addActionListener(e -> {
            control.loadExcel();
            dispose();
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new LoadFrame();
    }

}
