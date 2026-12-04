interface WeatherDisplay {
    double getTemperatureCelsius();
    double getWindSpeedKmh();
}

class FahrenheitWeatherStation {
    public double getTempFahrenheit() { return 77.0; }
    public double getWindMph() { return 10.0; }
}

class LegacySensorAdapter implements WeatherDisplay {
    private FahrenheitWeatherStation station;

    public LegacySensorAdapter(FahrenheitWeatherStation station) {
        this.station = station;
    }

    public double getTemperatureCelsius() {
        return (station.getTempFahrenheit() - 32) * 5.0 / 9.0;
    }

    public double getWindSpeedKmh() {
        return station.getWindMph() * 1.60934;
    }
}

public class Task08 {
    public static void main(String[] args) {
        WeatherDisplay display = new LegacySensorAdapter(new FahrenheitWeatherStation());
        System.out.printf("Temp: %.1f C, Wind: %.1f km/h%n",
                display.getTemperatureCelsius(), display.getWindSpeedKmh());
    }
}