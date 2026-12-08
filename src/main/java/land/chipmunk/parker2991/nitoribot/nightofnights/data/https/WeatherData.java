package land.chipmunk.parker2991.nitoribot.nightofnights.data.https;

public final class WeatherData {
    public final Location location = new Location();
    public final Current current = new Current();

    public static final class Location {
        public String name;
        public String region;
        public String country;
        public String lat;
        public String lon;
        public String tz_id;
    }

    public static final class Condition {
        public String text;
    }

    public static final class Current {
        public String temp_c;
        public String temp_f;
        public final Condition condition = new Condition();
        public String wind_kph;
        public String wind_dir;
        public String wind_mph;
        public String humidity;
    }
}