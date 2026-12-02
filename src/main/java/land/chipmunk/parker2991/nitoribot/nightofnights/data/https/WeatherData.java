package land.chipmunk.parker2991.nitoribot.nightofnights.data.https;

public class WeatherData {
    public final Location location = new Location();
    public final Current current = new Current();
    public final class Location {
        public String name;
        public String region;
        public String country;
        public String lat;
        public String lon;
        public String tz_id;
    }

    public final class Condition {
        public String text;
    }

    public final class Current {
        public String temp_c;
        public String temp_f;
        public final Condition condition = new Condition();
        public String wind_kph;
        public String wind_dir;
        public String wind_mph;
        public String humidity;
    }
}