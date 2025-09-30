package duancanhan;

import java.io.*;
import java.text.ParseException;
import java.util.*;

public class ParkingManager {
    private final List<Vehicle> vehicles = new ArrayList<>();

    public void addVehicle(Vehicle v) { vehicles.add(v); }

    public boolean removeByLicense(String license) {
        return vehicles.removeIf(v -> v.getLicensePlate().equalsIgnoreCase(license));
    }

    public Vehicle findByLicense(String license) {
        for (Vehicle v : vehicles)
            if (v.getLicensePlate().equalsIgnoreCase(license)) return v;
        return null;
    }

    public List<Vehicle> listAll() { return Collections.unmodifiableList(vehicles); }

    public void saveToFile(File f) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(f))) {
            for (Vehicle v : vehicles) pw.println(v.toCSV());
        }
    }

    public void loadFromFile(File f) throws IOException, ParseException {
        vehicles.clear();
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) vehicles.add(Vehicle.fromCSV(line));
            }
        }
    }

    public long calculateFee(Vehicle v) {
        long minutes = v.getMinutesParked();
        long hours = Math.max(1, (minutes + 59) / 60);
        long rate;
        switch (v.getType().toLowerCase()) {
            case "car": rate = 5000; break;
            case "truck": rate = 8000; break;
            default: rate = 2000;
        }
        return hours * rate;
    }
}
