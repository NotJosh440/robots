package robots;

import java.util.List;

public record Scout(long[] general, List<List<Integer[]>> periods) {
    public int getMatch() { return Math.toIntExact(general[1]); }
    public int getTeam()  { return Math.toIntExact(general[2]); }
    public List<Integer[]> auto() { return periods.get(0); }
}