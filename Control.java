import java.io.File;
import java.io.FileInputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Control.java
 * --------------------------------------------------
 * คลาสนี้ทำหน้าที่เป็น "ตัวควบคุม" ของโปรแกรม
 * รับผิดชอบ 2 ส่วนหลัก :
 *
 * 1. loadExcel()  - โหลดและแปลงข้อมูลจากไฟล์ Excel
 *                   เก็บผลลัพธ์ใน ArrayList<Match>
 *                   เมื่อโหลดเสร็จจะเปิด MenuFrame ขึ้นมา
 *
 * 2. showMatchWeek() / showTable()
 *                 - แสดงข้อมูลใน JTable ของหน้า Gui
 * --------------------------------------------------
 */
public class Control {

    // อ้างอิงถึงหน้าต่าง Gui เพื่อเข้าถึง table และ dropdown
    Gui gui;

    // เก็บข้อมูลแมตช์ทั้งหมดที่โหลดมาจาก Excel
    ArrayList<Match> matches;

    /**
     * Constructor สำหรับสร้างจาก Gui (ใช้ใน Gui.java)
     */
    public Control(Gui g, ArrayList<Match> existingMatches) {
        gui     = g;
        matches = existingMatches;
    }

    /**
     * Constructor สำหรับหน้า LoadFrame (โหลดไฟล์ครั้งแรก)
     */
    public Control() {
        matches = new ArrayList<>();
    }

    // =============================================
    // ฟังก์ชันช่วย : อ่านค่าจาก Cell
    // =============================================

    /**
     * getCellText()
     * --------------------------------------------------
     * ดึงค่าจาก cell เป็น String
     * รองรับทั้ง cell ที่เป็นตัวเลขและตัวอักษร
     * ถ้าเป็นตัวเลขจะแปลงเป็น int ก่อน เพื่อกันได้ "1.0" แทน "1"
     * --------------------------------------------------
     */
    public String getCellText(Row row, int colIndex) {

        if (row == null) {
            return "";
        }

        Cell cell = row.getCell(colIndex);

        if (cell == null) {
            return "";
        }

        // ถ้า cell เป็นตัวเลข ต้องแปลงแบบพิเศษ
        if (cell.getCellType() == CellType.NUMERIC) {
            int value = (int) cell.getNumericCellValue();
            return String.valueOf(value);
        }

        return cell.toString().trim();
    }

    /**
     * getCellNumber()
     * --------------------------------------------------
     * ดึงค่าจาก cell เป็น int
     * --------------------------------------------------
     */
    public int getCellNumber(Row row, int colIndex) {

        if (row == null) {
            return 0;
        }

        Cell cell = row.getCell(colIndex);

        if (cell == null) {
            return 0;
        }

        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        }

        // ถ้าเป็น String ลอง parse ดู
        try {
            return Integer.parseInt(cell.toString().trim());
        } catch (Exception e) {
            return 0;
        }
    }

    // =============================================
    // โหลดข้อมูลจาก Excel
    // =============================================

    /**
     * loadExcel()
     * --------------------------------------------------
     * ขั้นตอนการทำงาน :
     * 1. เปิด dialog ให้ผู้ใช้เลือกไฟล์ Excel
     * 2. วน loop ทุก sheet ที่ชื่อขึ้นต้นด้วย "MW"
     * 3. ในแต่ละ sheet หา row ที่เป็น match header
     *    (เช่น "Arsenal 2 - 0 Chelsea")
     * 4. อ่านข้อมูล FT, HT, Kickoff, Stadium, Lineup, Stats
     * 5. สร้าง Match object และเพิ่มลง ArrayList
     * 6. เมื่อโหลดเสร็จ เปิด MenuFrame
     * --------------------------------------------------
     */
    public void loadExcel() {

        try {

            // เปิด dialog ให้เลือกไฟล์
            JFileChooser chooser = new JFileChooser();

            int result = chooser.showOpenDialog(null);

            if (result != JFileChooser.APPROVE_OPTION) {
                return; // ผู้ใช้กด Cancel
            }

            File file = chooser.getSelectedFile();

            Workbook wb = new XSSFWorkbook(new FileInputStream(file));

            // เคลียร์ข้อมูลเก่า
            matches.clear();

            // ===== วน loop ทุก sheet ในไฟล์ =====
            for (int s = 0; s < wb.getNumberOfSheets(); s++) {

                Sheet sheet    = wb.getSheetAt(s);
                String sheetName = sheet.getSheetName();

                // เอาแค่ sheet ที่ชื่อขึ้นต้นด้วย MW เช่น MW1, MW2, ...
                if (!sheetName.startsWith("MW")) {
                    continue;
                }

                // แปลง "MW1" -> 1, "MW38" -> 38
                int week = Integer.parseInt(sheetName.replace("MW", ""));

                // ===== วน loop ทุก row ใน sheet =====
                // เพื่อหา row ที่เป็น match header
                for (Row row : sheet) {

                    Cell firstCell = row.getCell(0);

                    if (firstCell == null) {
                        continue;
                    }

                    String cellText = firstCell.toString().trim();

                    // match header ต้องมี " - " เช่น "Arsenal 2 - 0 Chelsea"
                    if (!cellText.contains(" - ")) {
                        continue;
                    }

                    // ข้าม row ที่ไม่ใช่ match header
                    if (cellText.equals("Overview"))       continue;
                    if (cellText.equals("Home"))           continue;
                    if (cellText.equals("Scorer - Assist")) continue;
                    if (cellText.equals("Match Info"))     continue;

                    // ===== Parse ข้อมูลจาก match header =====
                    try {

                        // แยกคำออกมาเป็น array
                        // เช่น "Arsenal 2 - 0 Chelsea" -> ["Arsenal", "2", "-", "0", "Chelsea"]
                        String[] parts = cellText.split("\\s+");

                        // หาตำแหน่งของเครื่องหมาย "-"
                        int dashIndex = -1;

                        for (int i = 0; i < parts.length; i++) {
                            if (parts[i].equals("-")) {
                                dashIndex = i;
                                break;
                            }
                        }

                        if (dashIndex < 1) {
                            continue; // ไม่พบ "-" ให้ข้ามไป
                        }

                        // ดึงสกอร์ FT จากตำแหน่งก่อนและหลัง "-"
                        int homeGoal = Integer.parseInt(parts[dashIndex - 1]);
                        int awayGoal = Integer.parseInt(parts[dashIndex + 1]);

                        // ดึงชื่อทีม home (คำทั้งหมดก่อนตัวเลข)
                        String homeName = "";
                        for (int i = 0; i < dashIndex - 1; i++) {
                            homeName = homeName + parts[i] + " ";
                        }
                        homeName = homeName.trim();

                        // ดึงชื่อทีม away (คำทั้งหมดหลังตัวเลข)
                        String awayName = "";
                        for (int i = dashIndex + 2; i < parts.length; i++) {
                            awayName = awayName + parts[i] + " ";
                        }
                        awayName = awayName.trim();

                        // ===== หา row ที่มีข้อมูลต่างๆ =====
                        // โครงสร้างใน Excel (นับจาก match header row) :
                        //
                        //  +0  match header  "Arsenal 2 - 0 Chelsea"
                        //  +1  ว่าง
                        //  +2  "Overview | Lineups | Match Info | Stats"  <- base
                        //  +3  "Home | Away | [formation] | Match Details"
                        //  +4  ชื่อทีม(col0/2), Kickoff(col9), lineup เริ่ม(col5/6), stats เริ่ม(col13-15)
                        //  +5  "Score (FT)", Stadium(col9)
                        //  +6  ประตู FT(col0/2), Attendance(col9)
                        //  +7  "Score (HT)"
                        //  +8  ประตู HT(col0/2)

                        int baseRow = row.getRowNum() + 2;

                        Row rowWithKickoff   = sheet.getRow(baseRow + 2); // col9 = kickoff
                        Row rowWithStadium   = sheet.getRow(baseRow + 3); // col9 = stadium
                        Row rowWithAttendance = sheet.getRow(baseRow + 4); // col9 = attendance
                        Row rowWithHTgoals   = sheet.getRow(baseRow + 6); // col0/2 = ประตู HT

                        // ดึงข้อมูลแมตช์
                        String kickoff   = getCellText(rowWithKickoff,    9);
                        String stadium   = getCellText(rowWithStadium,    9);
                        String attendance = getCellText(rowWithAttendance, 9);
                        int homeHT       = getCellNumber(rowWithHTgoals,  0);
                        int awayHT       = getCellNumber(rowWithHTgoals,  2);

                        // แปลงวันที่
                        LocalDate matchDate = parseDate(kickoff);

                        // สร้าง Match object
                        Match m = new Match(week, homeName, awayName, homeGoal, awayGoal, matchDate);
                        m.homeHT = homeHT;
                        m.awayHT = awayHT;

                        // ===== สร้าง MatchDetail =====
                        MatchDetail detail = new MatchDetail();
                        detail.kickoff    = kickoff;
                        detail.stadium    = stadium;
                        detail.attendance = attendance;

                        // ===== อ่าน Lineup =====
                        // col 5 = home player, col 6 = away player
                        // เริ่มที่ baseRow+2 หยุดเมื่อเจอ "Managers" หรือ "Substitutes"
                        for (int r = baseRow + 2; r < baseRow + 30; r++) {

                            Row lineupRow = sheet.getRow(r);

                            if (lineupRow == null) {
                                continue;
                            }

                            String homePlayer = getCellText(lineupRow, 5);
                            String awayPlayer = getCellText(lineupRow, 6);

                            // หยุดเมื่อเจอ section ถัดไป
                            if (homePlayer.equalsIgnoreCase("Managers"))    break;
                            if (homePlayer.equalsIgnoreCase("Substitutes")) break;

                            // ข้าม row formation header เช่น "[4-3-3]"
                            if (homePlayer.startsWith("[")) {
                                continue;
                            }

                            if (!homePlayer.isEmpty()) {
                                detail.homeLineup.add(homePlayer);
                            }

                            if (!awayPlayer.isEmpty() && !awayPlayer.startsWith("[")) {
                                detail.awayLineup.add(awayPlayer);
                            }
                        }

                        // ===== อ่าน Stats =====
                        // col 13 = home value, col 14 = ชื่อ stat, col 15 = away value
                        // ข้าม row ที่เป็นหัวหมวดหมู่
                        String[] categoryHeaders = {
                            "Top Stats", "Attack", "Defence",
                            "Physical", "Discipline", "Possession"
                        };

                        for (int r = baseRow + 2; r < baseRow + 50; r++) {

                            Row statRow = sheet.getRow(r);

                            if (statRow == null) {
                                continue;
                            }

                            String statName = getCellText(statRow, 14);

                            if (statName.isEmpty()) {
                                continue;
                            }

                            // เช็คว่าเป็น category header หรือเปล่า
                            boolean isCategoryHeader = false;

                            for (String header : categoryHeaders) {
                                if (statName.equalsIgnoreCase(header)) {
                                    isCategoryHeader = true;
                                    break;
                                }
                            }

                            if (isCategoryHeader) {
                                continue;
                            }

                            String homeValue = getCellText(statRow, 13);
                            String awayValue = getCellText(statRow, 15);

                            if (!homeValue.isEmpty() && !awayValue.isEmpty()) {
                                detail.stats.put(statName, new String[]{homeValue, awayValue});
                            }
                        }

                        m.detail = detail;
                        matches.add(m);

                    } catch (Exception e) {
                        // row นี้ parse ไม่ได้ก็ข้ามไปเลย ไม่ต้องหยุดโปรแกรม
                    }

                } // end for row

            } // end for sheet

            wb.close();

            System.out.println("โหลดแมตช์ทั้งหมด : " + matches.size() + " แมตช์");

            // ===== โหลดเสร็จ -> เปิด MenuFrame =====
            new MenuFrame(matches);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "เกิดข้อผิดพลาดในการโหลดไฟล์ :\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }

    }

    /**
     * parseDate()
     * --------------------------------------------------
     * แปลงวันที่จาก String เป็น LocalDate
     * รูปแบบที่รับ : "Fri 16 Aug 2024, 20:00 BST"
     * ผลลัพธ์      : LocalDate(2024, 8, 16)
     * --------------------------------------------------
     */
    public LocalDate parseDate(String kickoffText) {

        if (kickoffText == null || kickoffText.isEmpty()) {
            return LocalDate.now();
        }

        try {
            // แยกออกเป็น token โดยตัดที่ space และ comma
            // ผลลัพธ์ : ["Fri", "16", "Aug", "2024", "20:00", "BST"]
            String[] tokens = kickoffText.split("[,\\s]+");

            // เอาแค่ส่วนวันที่ : "16 Aug 2024"
            String datePart = tokens[1] + " " + tokens[2] + " " + tokens[3];

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

            return LocalDate.parse(datePart, formatter);

        } catch (Exception e) {
            return LocalDate.now();
        }
    }

    // =============================================
    // แสดงผลใน Gui
    // =============================================

    /**
     * showMatchWeek()
     * --------------------------------------------------
     * แสดงผลการแข่งขันของสัปดาห์ที่เลือกใน table
     * คอลัมน์ : Date | Home | Score | Away
     * --------------------------------------------------
     */
    public void showMatchWeek() {

        DefaultTableModel model = gui.getModel();

        // เคลียร์ข้อมูลเก่า
        model.setRowCount(0);
        model.setColumnCount(0);

        // สร้างคอลัมน์
        model.addColumn("Date");
        model.addColumn("Home");
        model.addColumn("Score");
        model.addColumn("Away");

        int selectedWeek = (int) gui.getWeekBox().getSelectedItem();

        // เพิ่มเฉพาะแมตช์ที่ตรงกับ week ที่เลือก
        for (Match m : matches) {

            if (m.week == selectedWeek) {

                String score = m.homeGoal + "-" + m.awayGoal;

                model.addRow(new Object[]{m.date, m.home, score, m.away});
            }
        }
    }

    /**
     * showTable()
     * --------------------------------------------------
     * คำนวณและแสดงตารางคะแนน ณ สิ้นสุด week ที่เลือก
     * รวมทุกแมตช์ตั้งแต่ week 1 จนถึง week ที่เลือก
     *
     * เรียงตาม : คะแนน > Goal Difference > Goals Scored
     * --------------------------------------------------
     */
    public void showTable() {

        DefaultTableModel model = gui.getModel();

        // เคลียร์ข้อมูลเก่า
        model.setRowCount(0);
        model.setColumnCount(0);

        // สร้างคอลัมน์
        model.addColumn("Rank");
        model.addColumn("Club");
        model.addColumn("MP");
        model.addColumn("W");
        model.addColumn("D");
        model.addColumn("L");
        model.addColumn("GS");
        model.addColumn("GA");
        model.addColumn("GD");
        model.addColumn("Pts");

        int selectedWeek = (int) gui.getWeekBox().getSelectedItem();

        // เก็บสถิติแต่ละทีมใน HashMap
        // key = ชื่อทีม, value = TeamStat object
        HashMap<String, TeamStat> teamMap = new HashMap<>();

        for (Match m : matches) {

            // เอาแค่แมตช์ที่ไม่เกิน week ที่เลือก
            if (m.week > selectedWeek) {
                continue;
            }

            // ถ้ายังไม่มีทีมนี้ ให้สร้างใหม่
            if (!teamMap.containsKey(m.home)) {
                teamMap.put(m.home, new TeamStat(m.home));
            }

            if (!teamMap.containsKey(m.away)) {
                teamMap.put(m.away, new TeamStat(m.away));
            }

            TeamStat homeTeam = teamMap.get(m.home);
            TeamStat awayTeam = teamMap.get(m.away);

            // นับจำนวนเกม
            homeTeam.mp++;
            awayTeam.mp++;

            // นับประตู
            homeTeam.gs += m.homeGoal;
            homeTeam.ga += m.awayGoal;

            awayTeam.gs += m.awayGoal;
            awayTeam.ga += m.homeGoal;

            // ตัดสินผลการแข่งขัน
            if (m.homeGoal > m.awayGoal) {

                // ทีมเหย้าชนะ
                homeTeam.win++;
                awayTeam.loss++;
                homeTeam.pts += 3;

            } else if (m.homeGoal < m.awayGoal) {

                // ทีมเยือนชนะ
                awayTeam.win++;
                homeTeam.loss++;
                awayTeam.pts += 3;

            } else {

                // เสมอ ได้ฝ่ายละ 1 คะแนน
                homeTeam.draw++;
                awayTeam.draw++;
                homeTeam.pts++;
                awayTeam.pts++;
            }
        }

        // แปลง HashMap เป็น ArrayList เพื่อ sort
        ArrayList<TeamStat> teamList = new ArrayList<>(teamMap.values());

        // เรียงอันดับ : คะแนน > GD > GS
        teamList.sort((teamA, teamB) -> {

            // เรียงตามคะแนนก่อน (มากไปน้อย)
            if (teamB.pts != teamA.pts) {
                return teamB.pts - teamA.pts;
            }

            // ถ้าคะแนนเท่ากัน เรียงตาม goal difference
            int gdA = teamA.gs - teamA.ga;
            int gdB = teamB.gs - teamB.ga;

            if (gdB != gdA) {
                return gdB - gdA;
            }

            // ถ้า GD เท่ากันอีก เรียงตาม goals scored
            return teamB.gs - teamA.gs;
        });

        // ใส่ข้อมูลลงใน table
        int rank = 1;

        for (TeamStat t : teamList) {

            int goalDiff = t.gs - t.ga;

            model.addRow(new Object[]{
                rank,
                t.club,
                t.mp,
                t.win,
                t.draw,
                t.loss,
                t.gs,
                t.ga,
                goalDiff,
                t.pts
            });

            rank++;
        }
    }
}
