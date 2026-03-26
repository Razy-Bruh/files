import java.util.ArrayList;
import java.util.HashMap;

public class MatchDetail {

    // ข้อมูลทั่วไปของแมตช์
    String kickoff;
    String stadium;
    String attendance;

    // รายชื่อผู้เล่นตัวจริง
    ArrayList<String> homeLineup = new ArrayList<>();
    ArrayList<String> awayLineup = new ArrayList<>();

    // สถิติแมตช์ เช่น "Total Shots" -> ["14", "10"]
    // key = ชื่อ stat, value = [home value, away value]
    HashMap<String, String[]> stats = new HashMap<>();

}
