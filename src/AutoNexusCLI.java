import java.io.*;
import java.util.*;

class User {
    String username, password, role;

    User(String u, String p, String r) {
        username = u;
        password = p;
        role = r;
    }

    public String toFileString() {
        return username + "," + password + "," + role;
    }
}

class Vehicle {
    int id;
    String brand, model, status, condition;
    double price;

    Vehicle(int id, String brand, String model, double price, String status, String condition) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.price = price;
        this.status = status;
        this.condition = condition;
    }

    public String toFileString() {
        return id + "," + brand + "," + model + "," + price + "," + status + "," + condition;
    }

    public void display() {
        System.out.println(id + " | " + brand + " | " + model + " | " + price + " | " + status + " | " + condition);
    }
}

class Customer {
    int id;
    String name, phone;

    Customer(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public String toFileString() {
        return id + "," + name + "," + phone;
    }

    public void display() {
        System.out.println(id + " | " + name + " | " + phone);
    }
}

public class AutoNexusCLI {

    static Scanner sc = new Scanner(System.in);

static final String USER_FILE = "users.txt";
static final String VEHICLE_FILE = "vehicles.txt";
static final String CUSTOMER_FILE = "customers.txt";
static final String SERVICE_FILE = "services.txt";
static final String PARTS_FILE = "parts.txt";
static final String SALES_FILE = "sales.txt";
    static final String USED_FILE = "used_vehicles.txt";

    static void ensureUserFile() {
        File file = new File(USER_FILE);
        if (!file.exists()) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(USER_FILE))) {
                // default admin user
                bw.write("admin,admin123,Admin");
                bw.newLine();
                System.out.println("users.txt created with default admin (admin/admin123)");
            } catch (IOException e) {
                System.out.println("Error creating user file");
            }
        }
    }

    static void ensureFile(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            try {
                file.createNewFile();
                System.out.println(fileName + " created.");
            } catch (IOException e) {
                System.out.println("Error creating " + fileName);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== AutoNexus CLI ===");
        ensureUserFile();
        ensureFile(VEHICLE_FILE);
        ensureFile(CUSTOMER_FILE);
        ensureFile(SERVICE_FILE);
        ensureFile(PARTS_FILE);
        ensureFile(SALES_FILE);
        ensureFile(USED_FILE);

        User loggedIn = login();

        if (loggedIn == null) {
            System.out.println("Invalid login!");
            return;
        }

        System.out.println("Welcome " + loggedIn.username + " (" + loggedIn.role + ")");

        if (loggedIn.role.equals("Admin")) adminMenu();
        else if (loggedIn.role.equals("Sales")) salesMenu();
        else if (loggedIn.role.equals("Technician")) technicianMenu();
        else if (loggedIn.role.equals("Customer")) customerMenu();
        else System.out.println("No access assigned.");
    }

    // LOGIN
    static User login() {
        System.out.print("Username: ");
        String u = sc.nextLine();

        System.out.print("Password: ");
        String p = sc.nextLine();

        ensureUserFile();
        try (BufferedReader br = new BufferedReader(new FileReader(USER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data[0].equals(u) && data[1].equals(p)) {
                    return new User(data[0], data[1], data[2]);
                }
            }
        } catch (IOException e) {
            System.out.println("User file missing.");
        }

        return null;
    }

    //  ADMIN MENU
    static void adminMenu() {
        while (true) {
            System.out.println("\n1. Add Vehicle\n2. View Vehicles\n3. Add User\n4. Delete Vehicle\n5. Search Vehicle\n6. View Customers\n7. View Services\n8. Manage Spare Parts\n9. View Sales\n10. View Used Vehicle History\n11. Exit");
            int ch = sc.nextInt(); sc.nextLine();

            switch (ch) {
                case 1 -> addVehicle();
                case 2 -> viewVehicles();
                case 3 -> addUser();
                case 4 -> deleteVehicle();
                case 5 -> searchVehicle();
                case 6 -> viewCustomers();
                case 7 -> viewServices();
                case 8 -> partsMenu();
                case 9 -> viewSales();
                case 10 -> viewUsedVehicleHistory();
                case 11 -> System.exit(0);
                default -> System.out.println("Invalid choice");
            }
        }
    }

    //  SALES MENU
    static void salesMenu() {
        while (true) {
            System.out.println("\n1. View Vehicles\n2. Add Customer\n3. Sell Vehicle\n4. Search Vehicle\n5. View Sales\n6. Exit");
            int ch = sc.nextInt(); sc.nextLine();

            switch (ch) {
                case 1 -> viewVehicles();
                case 2 -> addCustomer();
                case 3 -> sellVehicle();
                case 4 -> searchVehicle();
                case 5 -> viewSales();
                case 6 -> System.exit(0);
                default -> System.out.println("Invalid choice");
            }
        }
    }

    // 🔧 TECHNICIAN MENU
    static void technicianMenu() {
        while (true) {
            System.out.println("\n1. View Vehicles\n2. Add Service Record\n3. View Service Records\n4. Update Service Status\n5. Exit");
            int ch = sc.nextInt(); sc.nextLine();

            switch (ch) {
                case 1 -> viewVehicles();
                case 2 -> addService();
                case 3 -> viewServices();
                case 4 -> updateServiceStatus();
                case 5 -> System.exit(0);
                default -> System.out.println("Invalid choice");
            }
        }
    }

    // 🚗 VEHICLE METHODS
    static void addVehicle() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(VEHICLE_FILE, true))) {

            System.out.print("ID: ");
            int id = sc.nextInt(); sc.nextLine();

            System.out.print("Brand: ");
            String brand = sc.nextLine();

            System.out.print("Model: ");
            String model = sc.nextLine();

            System.out.print("Price: ");
            double price = sc.nextDouble(); sc.nextLine();

            System.out.print("Condition (New/Used): ");
            String condition = sc.nextLine();

            Vehicle v = new Vehicle(id, brand, model, price, "Available", condition);

            bw.write(v.toFileString());
            bw.newLine();

            if (condition.equalsIgnoreCase("Used")) {
                try (BufferedWriter bw2 = new BufferedWriter(new FileWriter(USED_FILE, true))) {
                    System.out.print("Previous Owners Count: ");
                    int owners = sc.nextInt(); sc.nextLine();

                    System.out.print("Service History Notes: ");
                    String history = sc.nextLine();

                    bw2.write(id + "," + owners + "," + history);
                    bw2.newLine();
                }
            }

            System.out.println("Vehicle added!");

        } catch (IOException e) {
            System.out.println("Error");
        }
    }

    static void viewVehicles() {
        try (BufferedReader br = new BufferedReader(new FileReader(VEHICLE_FILE))) {
            String line;
            System.out.println("\nID | Brand | Model | Price | Status | Condition");

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                Vehicle v = new Vehicle(
                        Integer.parseInt(d[0]), d[1], d[2],
                        Double.parseDouble(d[3]), d[4], d[5]
                );
                v.display();
            }

        } catch (IOException e) {
            System.out.println("No vehicles found.");
        }
    }

    static void viewUsedVehicleHistory() {
        try (BufferedReader br = new BufferedReader(new FileReader(USED_FILE))) {
            String line;
            System.out.println("\nVehicleID | Owners | History");

            while ((line = br.readLine()) != null) {
                System.out.println(line.replace(",", " | "));
            }

        } catch (IOException e) {
            System.out.println("No used vehicle history found.");
        }
    }

    static void sellVehicle() {
        System.out.print("Enter Vehicle ID to sell: ");
        int vid = sc.nextInt(); sc.nextLine();
        System.out.print("Enter Customer ID: ");
        int cid = sc.nextInt(); sc.nextLine();
        System.out.print("Enter Salesperson Name: ");
        String sp = sc.nextLine();

        List<String> updated = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(VEHICLE_FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");

                if (Integer.parseInt(d[0]) == vid) {
                    d[4] = "Sold";
                }

                updated.add(String.join(",", d));
            }

        } catch (IOException e) {
            System.out.println("Error");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(VEHICLE_FILE))) {
            for (String s : updated) {
                bw.write(s);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Write error");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SALES_FILE, true))) {
            String record = vid + "," + cid + "," + sp + "," + new Date();
            bw.write(record);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Sales log error");
        }

        System.out.println("Vehicle sold!");
    }

    static void deleteVehicle() {
        System.out.print("Enter Vehicle ID to delete: ");
        int vid = sc.nextInt(); sc.nextLine();

        List<String> updated = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(VEHICLE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (Integer.parseInt(d[0]) != vid) {
                    updated.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(VEHICLE_FILE))) {
            for (String s : updated) {
                bw.write(s);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Write error");
        }

        System.out.println("Vehicle deleted!");
    }

    static void searchVehicle() {
        System.out.print("Enter brand or model to search: ");
        String keyword = sc.nextLine().toLowerCase();

        try (BufferedReader br = new BufferedReader(new FileReader(VEHICLE_FILE))) {
            String line;
            System.out.println("\nSearch Results:");

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d[1].toLowerCase().contains(keyword) || d[2].toLowerCase().contains(keyword)) {
                    Vehicle v = new Vehicle(
                            Integer.parseInt(d[0]), d[1], d[2],
                            Double.parseDouble(d[3]), d[4], d[5]
                    );
                    v.display();
                }
            }
        } catch (IOException e) {
            System.out.println("Error");
        }
    }

    static void viewCustomers() {
        try (BufferedReader br = new BufferedReader(new FileReader(CUSTOMER_FILE))) {
            String line;
            System.out.println("\nID | Name | Phone");

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                Customer c = new Customer(
                        Integer.parseInt(d[0]), d[1], d[2]
                );
                c.display();
            }
        } catch (IOException e) {
            System.out.println("No customers found.");
        }
    }

    // 🔧 SERVICE METHODS

    static void addService() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SERVICE_FILE, true))) {

            System.out.print("Service ID: ");
            int id = sc.nextInt(); sc.nextLine();

            System.out.print("Vehicle ID: ");
            int vid = sc.nextInt(); sc.nextLine();

            System.out.print("Description: ");
            String desc = sc.nextLine();

            System.out.print("Technician Name: ");
            String tech = sc.nextLine();

            ServiceRecord sr = new ServiceRecord(id, vid, desc, "Pending", tech);

            bw.write(sr.toFileString());
            bw.newLine();

            System.out.println("Service record added!");

        } catch (IOException e) {
            System.out.println("Error");
        }
    }

    static void viewServices() {
        try (BufferedReader br = new BufferedReader(new FileReader(SERVICE_FILE))) {
            String line;
            System.out.println("\nService Records:");

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                ServiceRecord sr = new ServiceRecord(
                        Integer.parseInt(d[0]),
                        Integer.parseInt(d[1]),
                        d[2], d[3], d[4]
                );
                sr.display();
            }

        } catch (IOException e) {
            System.out.println("No service records found.");
        }
    }

    static void viewSales() {
        try (BufferedReader br = new BufferedReader(new FileReader(SALES_FILE))) {
            String line;
            System.out.println("\nVehicleID | CustomerID | SalesPerson | Date");

            while ((line = br.readLine()) != null) {
                System.out.println(line.replace(",", " | "));
            }

        } catch (IOException e) {
            System.out.println("No sales records found.");
        }
    }

    static void updateServiceStatus() {
        System.out.print("Enter Service ID to update: ");
        int sid = sc.nextInt(); sc.nextLine();

        List<String> updated = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(SERVICE_FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");

                if (Integer.parseInt(d[0]) == sid) {
                    System.out.print("Enter new status (Pending/Completed): ");
                    String newStatus = sc.nextLine();
                    d[3] = newStatus;
                }

                updated.add(String.join(",", d));
            }

        } catch (IOException e) {
            System.out.println("Error");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SERVICE_FILE))) {
            for (String s : updated) {
                bw.write(s);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Write error");
        }

        System.out.println("Service updated!");
    }

    // 👤 CUSTOMER
    static void addCustomer() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CUSTOMER_FILE, true))) {

            System.out.print("ID: ");
            int id = sc.nextInt(); sc.nextLine();

            System.out.print("Name: ");
            String name = sc.nextLine();

            System.out.print("Phone: ");
            String phone = sc.nextLine();

            Customer c = new Customer(id, name, phone);

            bw.write(c.toFileString());
            bw.newLine();

            System.out.println("Customer added!");

        } catch (IOException e) {
            System.out.println("Error");
        }
    }

    // 👥 USER
    static void addUser() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USER_FILE, true))) {

            System.out.print("Username: ");
            String u = sc.nextLine();

            System.out.print("Password: ");
            String p = sc.nextLine();

            System.out.print("Role (Admin/Sales/Technician/Customer): ");
            String r = sc.nextLine();

            User user = new User(u, p, r);

            bw.write(user.toFileString());
            bw.newLine();

            System.out.println("User added!");

        } catch (IOException e) {
            System.out.println("Error");
        }
    }

    static void viewAvailableVehicles() {
        try (BufferedReader br = new BufferedReader(new FileReader(VEHICLE_FILE))) {
            String line;
            System.out.println("\nID | Brand | Model | Price | Status | Condition");

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");

                if (d[4].equals("Available")) {
                    Vehicle v = new Vehicle(
                            Integer.parseInt(d[0]), d[1], d[2],
                            Double.parseDouble(d[3]), d[4], d[5]
                    );
                    v.display();
                }
            }

        } catch (IOException e) {
            System.out.println("No vehicles found.");
        }
    }

    static void customerMenu() {
    while (true) {
        System.out.println("\n1. View Available Vehicles\n2. Exit");
        int ch = sc.nextInt();

        if (ch == 1) viewAvailableVehicles();
        else if (ch == 2) System.exit(0);
        else System.out.println("Invalid choice");
    }
}

    // 🔩 SPARE PARTS MENU
    static void partsMenu() {
        while (true) {
            System.out.println("\n1. Add Part\n2. View Parts\n3. Update Quantity\n4. Delete Part\n5. Exit");
            int ch = sc.nextInt(); sc.nextLine();

            switch (ch) {
                case 1 -> addPart();
                case 2 -> viewParts();
                case 3 -> updatePartQty();
                case 4 -> deletePart();
                case 5 -> { return; }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    static void addPart() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(PARTS_FILE, true))) {
            System.out.print("Part ID: ");
            int id = sc.nextInt(); sc.nextLine();

            System.out.print("Name: ");
            String name = sc.nextLine();

            System.out.print("Quantity: ");
            int qty = sc.nextInt();

            System.out.print("Price: ");
            double price = sc.nextDouble(); sc.nextLine();

            SparePart p = new SparePart(id, name, qty, price);
            bw.write(p.toFileString());
            bw.newLine();

            System.out.println("Part added!");
        } catch (IOException e) {
            System.out.println("Error");
        }
    }

    static void viewParts() {
        try (BufferedReader br = new BufferedReader(new FileReader(PARTS_FILE))) {
            String line;
            System.out.println("\nID | Name | Quantity | Price");

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                SparePart p = new SparePart(
                        Integer.parseInt(d[0]), d[1],
                        Integer.parseInt(d[2]),
                        Double.parseDouble(d[3])
                );
                p.display();
            }
        } catch (IOException e) {
            System.out.println("No parts found.");
        }
    }

    static void updatePartQty() {
        System.out.print("Enter Part ID: ");
        int pid = sc.nextInt(); sc.nextLine();

        List<String> updated = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(PARTS_FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");

                if (Integer.parseInt(d[0]) == pid) {
                    System.out.print("Enter new quantity: ");
                    int newQty = sc.nextInt(); sc.nextLine();
                    d[2] = String.valueOf(newQty);
                }

                updated.add(String.join(",", d));
            }
        } catch (IOException e) {
            System.out.println("Error");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(PARTS_FILE))) {
            for (String s : updated) {
                bw.write(s);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Write error");
        }

        System.out.println("Quantity updated!");
    }

    static void deletePart() {
        System.out.print("Enter Part ID: ");
        int pid = sc.nextInt(); sc.nextLine();

        List<String> updated = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(PARTS_FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (Integer.parseInt(d[0]) != pid) {
                    updated.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(PARTS_FILE))) {
            for (String s : updated) {
                bw.write(s);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Write error");
        }

        System.out.println("Part deleted!");
    }
}
// ServiceRecord class
class ServiceRecord {
    int id;
    int vehicleId;
    String description;
    String status;
    String technician;

    ServiceRecord(int id, int vehicleId, String description, String status, String technician) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.description = description;
        this.status = status;
        this.technician = technician;
    }

    public String toFileString() {
        return id + "," + vehicleId + "," + description + "," + status + "," + technician;
    }

    public void display() {
        System.out.println(id + " | Vehicle:" + vehicleId + " | " + description + " | " + status + " | " + technician);
    }
}

class SparePart {
    int id;
    String name;
    int quantity;
    double price;

    SparePart(int id, String name, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public String toFileString() {
        return id + "," + name + "," + quantity + "," + price;
    }

    public void display() {
        System.out.println(id + " | " + name + " | Qty: " + quantity + " | Price: " + price);
    }
}
