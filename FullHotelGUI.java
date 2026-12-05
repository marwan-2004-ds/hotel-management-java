// FullHotelGUI.java - يحتوي على جميع التابات Add / Update / Delete
// + Reservation Tab مع حفظ إلى reservation.txt

// جميع الكلاسات في نفس الملف لتسهيل التشغيل
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.function.Function;
import java.io.*;

// ===== Models =====
class Customer {
    private String name, email, phone, checkIn, checkOut;
    public Customer(String name, String email, String phone, String checkIn, String checkOut) {
        this.name = name; this.email = email; this.phone = phone;
        this.checkIn = checkIn; this.checkOut = checkOut;
    }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getCheckIn() { return checkIn; }
    public String getCheckOut() { return checkOut; }
}

class Employee {
    private String name, email, phone, position, department;
    public Employee(String name, String email, String phone, String position, String department) {
        this.name = name; this.email = email; this.phone = phone;
        this.position = position; this.department = department;
    }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPosition() { return position; }
    public String getDepartment() { return department; }
}

class Room {
    private int number;
    private String type;
    private double price;
    public Room(int number, String type, double price) {
        this.number = number; this.type = type; this.price = price;
    }
    public int getNumber() { return number; }
    public String getType() { return type; }
    public double getPrice() { return price; }
}

class Service {
    private int id;
    private String name, description;
    private double price;
    public Service(int id, String name, String description, double price) {
        this.id = id; this.name = name; this.description = description; this.price = price;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
}

class Reservation {
    private Customer customer;
    private Room room;
    private String checkInDate;
    private String checkOutDate;
    public Reservation(Customer customer, Room room, String checkInDate, String checkOutDate) {
        this.customer = customer; this.room = room;
        this.checkInDate = checkInDate; this.checkOutDate = checkOutDate;
    }
    public Customer getCustomer() { return customer; }
    public Room getRoom() { return room; }
    public String getCheckInDate() { return checkInDate; }
    public String getCheckOutDate() { return checkOutDate; }
}

public class FullHotelGUI extends JFrame {
    private ArrayList<Customer> customers = new ArrayList<>();
    private ArrayList<Employee> employees = new ArrayList<>();
    private ArrayList<Room> rooms = new ArrayList<>();
    private ArrayList<Service> services = new ArrayList<>();
    private ArrayList<Reservation> reservations = new ArrayList<>();

    private DefaultTableModel customerModel, employeeModel, roomModel, serviceModel, reservationModel;

    public FullHotelGUI() {
        setTitle("Hotel Management");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Customers", customerTab());
        tabs.add("Employees", employeeTab());
        tabs.add("Rooms", roomTab());
        tabs.add("Services", serviceTab());
        tabs.add("Reservations", reservationTab());

        add(tabs);
        setVisible(true);
    }

    private JPanel customerTab() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0, 4));
        JTextField name = new JTextField(), email = new JTextField(), phone = new JTextField();
        JTextField checkIn = new JTextField(), checkOut = new JTextField();
        JButton add = new JButton("Add"), update = new JButton("Update"), delete = new JButton("Delete");

        form.add(new JLabel("Name")); form.add(name);
        form.add(new JLabel("Email")); form.add(email);
        form.add(new JLabel("Phone")); form.add(phone);
        form.add(new JLabel("Check-in")); form.add(checkIn);
        form.add(new JLabel("Check-out")); form.add(checkOut);
        form.add(add); form.add(update); form.add(delete);

        customerModel = new DefaultTableModel(new Object[]{"Name", "Email", "Phone", "Check-in", "Check-out"}, 0);
        JTable table = new JTable(customerModel);
        panel.add(form, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER);

        add.addActionListener(e -> {
            Customer c = new Customer(name.getText(), email.getText(), phone.getText(), checkIn.getText(), checkOut.getText());
            customers.add(c);
            customerModel.addRow(new Object[]{c.getName(), c.getEmail(), c.getPhone(), c.getCheckIn(), c.getCheckOut()});
        });

        update.addActionListener(e -> {
            int i = table.getSelectedRow();
            if (i >= 0) {
                Customer c = new Customer(name.getText(), email.getText(), phone.getText(), checkIn.getText(), checkOut.getText());
                customers.set(i, c);
                customerModel.setValueAt(c.getName(), i, 0);
                customerModel.setValueAt(c.getEmail(), i, 1);
                customerModel.setValueAt(c.getPhone(), i, 2);
                customerModel.setValueAt(c.getCheckIn(), i, 3);
                customerModel.setValueAt(c.getCheckOut(), i, 4);
            }
        });

        delete.addActionListener(e -> {
            int i = table.getSelectedRow();
            if (i >= 0) {
                customers.remove(i);
                customerModel.removeRow(i);
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int i = table.getSelectedRow();
            if (i >= 0) {
                name.setText((String) customerModel.getValueAt(i, 0));
                email.setText((String) customerModel.getValueAt(i, 1));
                phone.setText((String) customerModel.getValueAt(i, 2));
                checkIn.setText((String) customerModel.getValueAt(i, 3));
                checkOut.setText((String) customerModel.getValueAt(i, 4));
            }
        });

        return panel;
    }

    private JPanel employeeTab() {
        employeeModel = new DefaultTableModel(new Object[]{"Name", "Email", "Phone", "Position", "Department"}, 0);
        return crudTab(employeeModel, employees,
            v -> new Employee(required(v[0], "Name"), v[1], v[2], v[3], v[4]),
            e -> new Object[]{e.getName(), e.getEmail(), e.getPhone(), e.getPosition(), e.getDepartment()});
    }

    private JPanel roomTab() {
        roomModel = new DefaultTableModel(new Object[]{"Number", "Type", "Price"}, 0);
        return crudTab(roomModel, rooms,
            v -> new Room(wholeNumber(v[0], "Number"), required(v[1], "Type"), price(v[2])),
            r -> new Object[]{r.getNumber(), r.getType(), r.getPrice()});
    }

    private JPanel serviceTab() {
        serviceModel = new DefaultTableModel(new Object[]{"ID", "Name", "Description", "Price"}, 0);
        return crudTab(serviceModel, services,
            v -> new Service(wholeNumber(v[0], "ID"), required(v[1], "Name"), v[2], price(v[3])),
            x -> new Object[]{x.getId(), x.getName(), x.getDescription(), x.getPrice()});
    }

    // Builds a tab with a form, a table and Add / Update / Delete buttons
    private <T> JPanel crudTab(DefaultTableModel model, ArrayList<T> items,
                               Function<String[], T> create, Function<T, Object[]> toRow) {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0, 4));
        JTextField[] fields = new JTextField[model.getColumnCount()];
        for (int i = 0; i < fields.length; i++) {
            fields[i] = new JTextField();
            form.add(new JLabel(model.getColumnName(i)));
            form.add(fields[i]);
        }
        JButton add = new JButton("Add"), update = new JButton("Update"), delete = new JButton("Delete");
        JPanel buttons = new JPanel();
        buttons.add(add); buttons.add(update); buttons.add(delete);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER); top.add(buttons, BorderLayout.SOUTH);
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(top, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER);

        add.addActionListener(e -> {
            try {
                T item = create.apply(read(fields));
                items.add(item);
                model.addRow(toRow.apply(item));
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        update.addActionListener(e -> {
            int i = table.getSelectedRow();
            if (i < 0) return;
            try {
                T item = create.apply(read(fields));
                items.set(i, item);
                Object[] row = toRow.apply(item);
                for (int c = 0; c < row.length; c++) model.setValueAt(row[c], i, c);
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        delete.addActionListener(e -> {
            int i = table.getSelectedRow();
            if (i >= 0) {
                items.remove(i);
                model.removeRow(i);
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int i = table.getSelectedRow();
            if (i >= 0) {
                for (int c = 0; c < fields.length; c++) fields[c].setText(String.valueOf(model.getValueAt(i, c)));
            }
        });

        return panel;
    }

    private static String[] read(JTextField[] fields) {
        return Arrays.stream(fields).map(f -> f.getText().trim()).toArray(String[]::new);
    }

    private static String required(String value, String label) {
        if (value.trim().isEmpty()) throw new IllegalArgumentException(label + " is required.");
        return value.trim();
    }

    private static int wholeNumber(String value, String label) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a whole number.");
        }
    }

    private static double price(String value) {
        try {
            double p = Double.parseDouble(value.trim());
            if (p >= 0 && !Double.isInfinite(p)) return p;
        } catch (NumberFormatException ex) {
            // handled below
        }
        throw new IllegalArgumentException("Price must be a positive number.");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.ERROR_MESSAGE);
    }

    private JPanel reservationTab() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(2, 5));
        JTextField name = new JTextField(), room = new JTextField();
        JTextField in = new JTextField(), out = new JTextField();
        JButton add = new JButton("Add"), update = new JButton("Update"), delete = new JButton("Delete"), save = new JButton("Save");

        form.add(new JLabel("Customer")); form.add(name);
        form.add(new JLabel("Room")); form.add(room);
        form.add(new JLabel("Check-in")); form.add(in);
        form.add(new JLabel("Check-out")); form.add(out);
        form.add(add); form.add(update); form.add(delete); form.add(save);

        reservationModel = new DefaultTableModel(new Object[]{"Customer", "Room", "Check-in", "Check-out"}, 0);
        JTable table = new JTable(reservationModel);
        panel.add(form, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER);

        add.addActionListener(e -> {
            try {
                Customer c = new Customer(required(name.getText(), "Customer"), "", "", in.getText(), out.getText());
                Room r = new Room(wholeNumber(room.getText(), "Room"), "", 0);
                Reservation res = new Reservation(c, r, in.getText(), out.getText());
                reservations.add(res);
                reservationModel.addRow(new Object[]{c.getName(), r.getNumber(), res.getCheckInDate(), res.getCheckOutDate()});
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        update.addActionListener(e -> {
            int i = table.getSelectedRow();
            if (i >= 0) {
                try {
                    Customer c = new Customer(required(name.getText(), "Customer"), "", "", in.getText(), out.getText());
                    Room r = new Room(wholeNumber(room.getText(), "Room"), "", 0);
                    Reservation res = new Reservation(c, r, in.getText(), out.getText());
                    reservations.set(i, res);
                    reservationModel.setValueAt(c.getName(), i, 0);
                    reservationModel.setValueAt(r.getNumber(), i, 1);
                    reservationModel.setValueAt(res.getCheckInDate(), i, 2);
                    reservationModel.setValueAt(res.getCheckOutDate(), i, 3);
                } catch (IllegalArgumentException ex) {
                    showError(ex.getMessage());
                }
            }
        });

        delete.addActionListener(e -> {
            int i = table.getSelectedRow();
            if (i >= 0) {
                reservations.remove(i);
                reservationModel.removeRow(i);
            }
        });

        save.addActionListener(e -> {
            try (PrintWriter writer = new PrintWriter("reservation.txt")) {
                for (Reservation r : reservations) {
                    writer.println(r.getCustomer().getName() + " | " + r.getRoom().getNumber() + " | " + r.getCheckInDate() + " | " + r.getCheckOutDate());
                }
                JOptionPane.showMessageDialog(this, "Saved to reservation.txt");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving file.");
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int i = table.getSelectedRow();
            if (i >= 0) {
                name.setText((String) reservationModel.getValueAt(i, 0));
                room.setText(reservationModel.getValueAt(i, 1).toString());
                in.setText((String) reservationModel.getValueAt(i, 2));
                out.setText((String) reservationModel.getValueAt(i, 3));
            }
        });

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FullHotelGUI());
    }
}
