public class TeamStat {

    // ชื่อสโมสร
    String club;

    // สถิติการแข่งขัน
    int mp;    // matches played  - จำนวนเกมที่แข่ง
    int win;   // wins            - จำนวนเกมที่ชนะ
    int draw;  // draws           - จำนวนเกมที่เสมอ
    int loss;  // losses          - จำนวนเกมที่แพ้

    // สถิติประตู
    int gs;    // goals scored    - ประตูที่ทำได้
    int ga;    // goals against   - ประตูที่เสีย

    // คะแนนสะสม
    int pts;

    public TeamStat(String clubName) {
        club = clubName;
    }

    // คำนวณ goal difference
    public int getGoalDiff() {
        return gs - ga;
    }

}
