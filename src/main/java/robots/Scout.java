package robots;

import java.util.List;

public record Scout(long[] general, List<List<Integer[]>> periods) {
    public int getMatch() { return Math.toIntExact(general[1]); }
    public int getTeam()  { return Math.toIntExact(general[2]); }

    public List<Integer[]> getPeriod(int period){ return periods.get(period); }
    public List<Integer[]> auto() { return periods.get(0); }
    public List<Integer[]> tele() { return periods.get(1); }
    public List<Integer[]> per1() { return periods.get(2); }
    public List<Integer[]> per2() { return periods.get(3); }
    public List<Integer[]> endg() { return periods.get(4); }
}