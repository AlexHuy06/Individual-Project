package duancanhan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.util.Date;
import java.io.File;

public class MainFrame extends JFrame {
    private final ParkingManager manager = new ParkingManager();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"License", "Type", "Owner", "Check-in", "Check-out", "Fuel"}, 0
    ) {
        public boolean isCellEditable(int row, int column) { return false; }
    };

    private final JTable table = new JTable(tableModel);
    private final File dataFile = new File("parking_data.csv");

    public MainFrame() {
        super("Parking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Add Vehicle");
        JButton btnRemove = new JButton("Remove");
        JButton btnFind = new JButton("Find");
        JButton btnCalc = new JButton("Calculate Fee");
        JButton btnSave = new JButton("Save");
        JButton btnLoad = new JButton("Load");
        JButton btnRefresh = new JButton("Refresh");

        top.add(btnAdd); top.add(btnRemove); top.add(btnFind);
        top.add(btnCalc); top.add(btnSave); top.add(btnLoad); top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout());
        JTextField tfLicense = new JTextField(7);
        JTextField tfOwner = new JTextField(7);
        JComboBox<String> cbType = new JComboBox<>(new String[]{"Car","Motorbike","Truck"});
        JComboBox<String> cbFuel = new JComboBox<>(new String[]{"Petrol","Diesel","Electric","Other"});
        JButton btnQuickAdd = new JButton("Quick Add");

        bottom.add(new JLabel("License:")); bottom.add(tfLicense);
        bottom.add(new JLabel("Type:")); bottom.add(cbType);
        bottom.add(new JLabel("Owner:")); bottom.add(tfOwner);
        bottom.add(new JLabel("Fuel:")); bottom.add(cbFuel);
        bottom.add(btnQuickAdd);
        add(bottom, BorderLayout.SOUTH);

        btnQuickAdd.addActionListener(e -> {
            Vehicle v = new Vehicle(
                    tfLicense.getText(),
                    cbType.getSelectedItem().toString(),
                    tfOwner.getText(),
                    new Date(), null,
                    cbFuel.getSelectedItem().toString()
            );
            manager.addVehicle(v);
            refreshTable();
        });

        btnAdd.addActionListener(e -> showAddDialog());
        btnRemove.addActionListener(e -> {
            String lic = JOptionPane.showInputDialog(this, "Enter license:");
            if (manager.removeByLicense(lic)) refreshTable();
            else JOptionPane.showMessageDialog(this, "Not found!");
        });

        btnFind.addActionListener(e -> {
            String lic = JOptionPane.showInputDialog(this, "Enter license:");
            Vehicle v = manager.findByLicense(lic);
            if (v == null) JOptionPane.showMessageDialog(this, "Not found!");
            else JOptionPane.showMessageDialog(this, formatVehicle(v));
        });

        btnCalc.addActionListener(e -> {
            String lic = JOptionPane.showInputDialog(this, "Enter license:");
            Vehicle v = manager.findByLicense(lic);
            if (v == null) JOptionPane.showMessageDialog(this, "Not found!");
            else {
                long fee = manager.calculateFee(v);
                JOptionPane.showMessageDialog(this,
                        "Fee = " + fee + " VND\nMinutes = " + v.getMinutesParked());
                v.setCheckout(new Date());
                refreshTable();
            }
        });

        btnSave.addActionListener(e -> {
            try { manager.saveToFile(dataFile); }
            catch (Exception ex) { ex.printStackTrace(); }
        });
        btnLoad.addActionListener(e -> {
            try { manager.loadFromFile(dataFile); refreshTable(); }
            catch (Exception ex) { ex.printStackTrace(); }
        });
        btnRefresh.addActionListener(e -> refreshTable());

        refreshTable();
    }

    private void showAddDialog() {
        JTextField tfLicense = new JTextField();
        JTextField tfOwner = new JTextField();
        JTextField tfCheckin = new JTextField(Vehicle.fmt.format(new Date()));
        JComboBox<String> cbType = new JComboBox<>(new String[]{"Car","Motorbike","Truck"});
        JComboBox<String> cbFuel = new JComboBox<>(new String[]{"Petrol","Diesel","Electric","Other"});

        JPanel p = new JPanel(new GridLayout(0,2));
        p.add(new JLabel("License:")); p.add(tfLicense);
        p.add(new JLabel("Type:")); p.add(cbType);
        p.add(new JLabel("Owner:")); p.add(tfOwner);
        p.add(new JLabel("Check-in:")); p.add(tfCheckin);
        p.add(new JLabel("Fuel:")); p.add(cbFuel);

        if (JOptionPane.showConfirmDialog(this, p, "Add Vehicle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Date ci = Vehicle.fmt.parse(tfCheckin.getText().trim());
                Vehicle v = new Vehicle(tfLicense.getText(), cbType.getSelectedItem().toString(),
                        tfOwner.getText(), ci, null, cbFuel.getSelectedItem().toString());
                manager.addVehicle(v);
                refreshTable();
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this, "Invalid date!");
            }
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Vehicle v : manager.listAll()) {
            tableModel.addRow(new Object[]{
                    v.getLicensePlate(), v.getType(), v.getOwnerName(),
                    Vehicle.fmt.format(v.getCheckin()),
                    v.getCheckout() == null ? "" : Vehicle.fmt.format(v.getCheckout()),
                    v.getFuelType()
            });
        }
    }

    private String formatVehicle(Vehicle v) {
        return "License: " + v.getLicensePlate() +
                "\nType: " + v.getType() +
                "\nOwner: " + v.getOwnerName() +
                "\nCheck-in: " + Vehicle.fmt.format(v.getCheckin()) +
                "\nCheck-out: " + (v.getCheckout() == null ? "Still parked" : Vehicle.fmt.format(v.getCheckout())) +
                "\nFuel: " + v.getFuelType();
    }
}
