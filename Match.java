import java.time.LocalDate;

public class Match {

    // ข้อมูลพื้นฐานของแมตช์
    int week;

    String home;
    String away;

    int homeGoal;
    int awayGoal;

    // สกอร์ครึ่งแรก
    int homeHT;
    int awayHT;

    LocalDate date;

    // ข้อมูลเพิ่มเติม เช่น lineup, stats
    MatchDetail detail;

    public Match(int week, String home, String away, int homeGoal, int awayGoal, LocalDate date) {

        this.week     = week;
        this.home     = home;
        this.away     = away;
        this.homeGoal = homeGoal;
        this.awayGoal = awayGoal;
        this.date     = date;

    }

}
