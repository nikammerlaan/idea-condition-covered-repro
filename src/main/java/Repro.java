import java.util.Map;

public class Repro {

    static boolean absentOr(String key, boolean flag) {
        var map = Map.of("a", "b");
        var value = map.get(key);
        return value == null || flag;
    }

}
