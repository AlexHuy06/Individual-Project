package duancanhan;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Vehicle {
    private String licensePlate;
    private String type;
    private String ownerName;
    private Date checkin;
    private Date checkout;
    private String fuelType;

    public static final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public Vehicle(String licensePlate, String type, String ownerName, Date checkin, Date checkout, String fuelType) {
        this.licensePlate = licensePlate;
        this.type = type;
        this.ownerName = ownerName;
        this.checkin = checkin;
        this.checkout = checkout;
        this.fuelType = fuelType;
    }

    public long getMinutesParked() {
        Date end = (checkout == null) ? new Date() : checkout;
        long diff = end.getTime() - checkin.getTime();
        return Math.max(0, diff / (60 * 1000));
    }

    public String toCSV() {
        return String.join(",",
                escape(licensePlate),
                escape(type),
                escape(ownerName),
                escape(fmt.format(checkin)),
                escape(checkout == null ? "" : fmt.format(checkout)),
                escape(fuelType)
        );
    }

    public static Vehicle fromCSV(String line) throws ParseException {
        String[] parts = line.split(",");
        Date ci = fmt.parse(parts[3]);
        Date co = parts[4].isEmpty() ? null : fmt.parse(parts[4]);
        return new Vehicle(parts[0], parts[1], parts[2], ci, co, parts[5]);
    }

    private static String escape(String s) {
        return s.replace("\n", " ").replace(",", ";");
    }

    public String getLicensePlate() { return licensePlate; }
    public String getType() { return type; }
    public String getOwnerName() { return ownerName; }
    public Date getCheckin() { return checkin; }
    public Date getCheckout() { return checkout; }
    public String getFuelType() { return fuelType; }
    public void setCheckout(Date checkout) { this.checkout = checkout; }
}
