import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Main extends JFrame {

    // Data Models
    static class Category {
        String id, name;

        Category(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    static class User {
        String id, username, password, role;

        User(String id, String u, String p, String r) {
            this.id = id;
            this.username = u;
            this.password = p;
            this.role = r;
        }
    }

    static class Shoe {
        String shoeId, model, brand, size, color, supplier;
        double price, promoPrice;
        int stockQuantity, reorderThreshold;
        Category category;

        Shoe(String id, String model, String brand, String size, String color, double price, int stock,
                Category category) {
            this.shoeId = id;
            this.model = model;
            this.brand = brand;
            this.size = size;
            this.color = color;
            this.price = price;
            this.stockQuantity = stock;
            this.category = category;
            this.promoPrice = price;
            this.reorderThreshold = 5;
            this.supplier = "Default Supplier";
        }

        double getEffectivePrice() {
            return (promoPrice > 0 && promoPrice < price) ? promoPrice : price;
        }
    }

    static class Brand {
        String id, name;

        Brand(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    static class Supplier {
        String id, name, contact, email, leadTimeDays;
        String procurementHistory;

        Supplier(String id, String name, String contact, String email, String leadTime) {
            this.id = id;
            this.name = name;
            this.contact = contact;
            this.email = email;
            this.leadTimeDays = leadTime;
            this.procurementHistory = "No history yet.";
        }
    }

    static class CartItem {
        Shoe shoe;
        int quantity;

        CartItem(Shoe shoe, int quantity) {
            this.shoe = shoe;
            this.quantity = quantity;
        }

        double getTotal() {
            return shoe.getEffectivePrice() * quantity;
        }
    }

    static class Order {
        String id;
        User user;
        List<CartItem> items;
        double totalAmount, discountAmount, overriddenAmount;
        String paymentMethod;
        Date date;
        boolean returned;

        Order(String id, User u, List<CartItem> items, double total, double discount, String method) {
            this.id = id;
            this.user = u;
            this.items = items;
            this.totalAmount = total;
            this.discountAmount = discount;
            this.paymentMethod = method;
            this.date = new Date();
            this.returned = false;
            this.overriddenAmount = 0;
        }

        String getDetails() {
            String stat = returned ? "[RETURNED]" : "[COMPLETED]";
            return String.format("%s Order ID: %s | Cashier: %s | Date: %s | Total: $%.2f",
                    stat, id, user.username, date.toString(), totalAmount);
        }

        @Override
        public String toString() {
            return getDetails();
        }
    }

    // App State
    private List<User> users = new ArrayList<>();
    private List<Shoe> inventory = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();
    private List<Brand> brands = new ArrayList<>();
    private List<Supplier> suppliers = new ArrayList<>();
    private User currentUser = null;

    // UI Structure
    private JPanel mainPanel;
    private CardLayout cardLayout;

    public Main() {
        initData();
        setupFrame();
        mainPanel.add(createLoginPanel(), "Login");
        add(mainPanel);
    }

    // -- INIT
    private void initData() {
        users.add(new User("M1", "admin", "admin", "Manager"));
        users.add(new User("C1", "cashier", "cashier", "Cashier"));

        String[] catNames = { "Sneakers", "Loafers", "Heels", "Sandals", "Boots", "Kids" };
        for (int i = 0; i < catNames.length; i++) {
            categories.add(new Category("C" + (i + 1), catNames[i]));
        }

        String[] brandNames = { "Nike", "Vans", "DrMartens", "Crocs", "Adidas", "Puma" };
        for (int i = 0; i < brandNames.length; i++)
            brands.add(new Brand("B" + (i + 1), brandNames[i]));

        suppliers.add(new Supplier("SUP1", "FastFoot Imports", "+1-800-222-3333", "fastfoot@supply.com", "7"));
        suppliers.add(new Supplier("SUP2", "SoleSource Ltd", "+1-800-444-5555", "solesource@supply.com", "14"));
        suppliers.add(new Supplier("SUP3", "QuickStep Co.", "+1-800-666-7777", "quickstep@supply.com", "5"));

        inventory.add(new Shoe("S1", "Air Max", "Nike", "10", "Red", 120.0, 20, categories.get(0)));
        inventory.add(new Shoe("S2", "Classic", "Vans", "9", "Black", 60.0, 15, categories.get(0)));
        inventory.add(new Shoe("S3", "Chelsea", "DrMartens", "11", "Brown", 150.0, 2, categories.get(4)));
        inventory.add(new Shoe("S4", "Summer Sandal", "Crocs", "8", "Yellow", 40.0, 30, categories.get(3)));
        inventory.get(2).reorderThreshold = 5;
    }

    private void setupFrame() {
        setTitle("CityStyle - Role Based System");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
    }

    // -- HELPERS
    private void styleBtn(JButton btn, Color c) {
        btn.setBackground(c);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
    }

    // -- LOGIN
    private JPanel createLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        JLabel t = new JLabel("CityStyle Login");
        t.setFont(new Font("Segoe UI", Font.BOLD, 28));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        p.add(t, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        p.add(new JLabel("Username:"), gbc);
        JTextField uF = new JTextField(15);
        gbc.gridx = 1;
        p.add(uF, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        p.add(new JLabel("Password:"), gbc);
        JPasswordField pF = new JPasswordField(15);
        gbc.gridx = 1;
        p.add(pF, gbc);

        JButton lBtn = new JButton("Login");
        styleBtn(lBtn, new Color(75, 113, 186));
        lBtn.setPreferredSize(new Dimension(150, 40));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        p.add(lBtn, gbc);

        lBtn.addActionListener(e -> {
            String uname = uF.getText();
            String pass = new String(pF.getPassword());
            for (User u : users) {
                if (u.username.equals(uname) && u.password.equals(pass)) {
                    currentUser = u;
                    mainPanel.add(createMainDashboard(), "Dashboard");
                    cardLayout.show(mainPanel, "Dashboard");
                    uF.setText("");
                    pF.setText("");
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "Invalid credentials");
        });
        return p;
    }

    // -- DASHBOARD
    private JPanel createMainDashboard() {
        JPanel dash = new JPanel(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 27, 30));
        header.setPreferredSize(new Dimension(0, 50));
        JLabel w = new JLabel("  CityStyle | " + currentUser.role + " View");
        w.setForeground(Color.WHITE);
        w.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(w, BorderLayout.WEST);

        JPanel rt = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rt.setOpaque(false);
        JLabel currU = new JLabel(currentUser.username + " ");
        currU.setForeground(Color.WHITE);
        JButton lo = new JButton("Logout");
        styleBtn(lo, new Color(172, 33, 33));
        lo.addActionListener(e -> {
            currentUser = null;
            cardLayout.show(mainPanel, "Login");
        });
        rt.add(currU);
        rt.add(lo);
        header.add(rt, BorderLayout.EAST);
        dash.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabs.addTab("Sales & Checkout", createCashierTab());
        tabs.addTab("Search Inventory", createSearchTab());

        if (currentUser.role.equals("Manager")) {
            tabs.addTab("Manage Categories", createCategoryTab());
            tabs.addTab("Inventory Controls", createInventoryTab());
            tabs.addTab("Approvals & Returns", createReturnsTab());
            tabs.addTab("User Accounts", createUsersTab());
        }

        dash.add(tabs, BorderLayout.CENTER);
        return dash;
    }

    // -- OVERRIDE/RETURN/APPROVALS (Manager)
    private JPanel createReturnsTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Use a table instead of JList for better dark theme support
        String[] cols = { "Order ID", "Cashier", "Items", "Total ($)", "Payment", "Status", "Date" };
        DefaultTableModel tm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable jt = new JTable(tm);
        jt.setFont(new Font("Monospaced", Font.PLAIN, 13));
        jt.setRowHeight(24);
        jt.setBackground(new Color(60, 63, 65));
        jt.setForeground(new Color(220, 220, 220));
        jt.setGridColor(new Color(80, 80, 80));
        jt.setSelectionBackground(new Color(75, 110, 175));
        jt.setSelectionForeground(Color.WHITE);
        jt.getTableHeader().setBackground(new Color(50, 53, 55));
        jt.getTableHeader().setForeground(new Color(220, 220, 220));

        // Renderer to highlight returned rows in red
        jt.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean isS, boolean hasF, int r,
                    int c) {
                Component comp = super.getTableCellRendererComponent(t, v, isS, hasF, r, c);
                String status = (String) tm.getValueAt(r, 5);
                if ("RETURNED".equals(status) && !isS)
                    comp.setBackground(new Color(100, 30, 30));
                else if (!isS)
                    comp.setBackground(new Color(60, 63, 65));
                return comp;
            }
        });

        Runnable loadOrders = () -> {
            tm.setRowCount(0);
            for (Order o : orders) {
                int itemCount = o.items.size();
                String status = o.returned ? "RETURNED" : "COMPLETED";
                tm.addRow(new Object[] {
                        o.id,
                        o.user.username,
                        itemCount + " item(s)",
                        String.format("%.2f", o.totalAmount),
                        o.paymentMethod,
                        status,
                        o.date.toString()
                });
            }
        };

        JScrollPane scrollPane = new JScrollPane(jt);
        scrollPane.getViewport().setBackground(new Color(60, 63, 65));

        // Label shown when no orders yet
        JLabel emptyLabel = new JLabel("  No orders have been placed yet. Complete a checkout to see records here.",
                JLabel.CENTER);
        emptyLabel.setForeground(new Color(160, 160, 160));
        emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(emptyLabel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        p.add(centerPanel, BorderLayout.CENTER);

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));

        JButton refBtn = new JButton("Refresh List");
        styleBtn(refBtn, new Color(80, 80, 100));
        refBtn.setPreferredSize(new Dimension(150, 40));
        refBtn.addActionListener(e -> loadOrders.run());

        JButton retBtn = new JButton("Authorize Return / Restock Selected");
        styleBtn(retBtn, new Color(172, 33, 33));
        retBtn.setPreferredSize(new Dimension(280, 40));
        retBtn.addActionListener(e -> {
            int row = jt.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select an order from the list.");
                return;
            }
            Order sel = orders.get(jt.convertRowIndexToModel(row));
            if (!sel.returned) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Authorize return for Order " + sel.id + "?\nStock will be restored.",
                        "Confirm Return", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    sel.returned = true;
                    for (CartItem ci : sel.items)
                        ci.shoe.stockQuantity += ci.quantity;
                    JOptionPane.showMessageDialog(this, "Return processed! Stock restored.");
                    loadOrders.run();
                }
            } else {
                JOptionPane.showMessageDialog(this, "This order has already been returned.");
            }
        });

        acts.add(refBtn);
        acts.add(retBtn);
        p.add(acts, BorderLayout.SOUTH);

        // Auto-refresh whenever this tab is shown
        p.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadOrders.run();
            }
        });

        return p;
    }

    // -- USER ACCOUNTS (Manager)
    private JPanel createUsersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        String[] cols = { "ID", "Username", "Role" };
        DefaultTableModel tm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (User u : users)
            tm.addRow(new Object[] { u.id, u.username, u.role });
        JTable jt = new JTable(tm);
        p.add(new JScrollPane(jt), BorderLayout.CENTER);

        JPanel bot = new JPanel(new GridLayout(2, 4, 10, 10));
        bot.setBorder(new TitledBorder(new EtchedBorder(), "Create Cashier/Manager"));

        JTextField un = new JTextField();
        bot.add(new JLabel("Username:"));
        bot.add(un);
        JTextField pw = new JTextField();
        bot.add(new JLabel("Password:"));
        bot.add(pw);
        JComboBox<String> rl = new JComboBox<>(new String[] { "Cashier", "Manager" });
        bot.add(new JLabel("Role:"));
        bot.add(rl);

        JButton addU = new JButton("Create User");
        styleBtn(addU, new Color(40, 163, 68));
        bot.add(new JLabel(""));
        bot.add(addU);

        addU.addActionListener(e -> {
            if (un.getText().isEmpty() || pw.getText().isEmpty())
                return;
            User nU = new User("U" + (users.size() + 1), un.getText(), pw.getText(), (String) rl.getSelectedItem());
            users.add(nU);
            tm.addRow(new Object[] { nU.id, nU.username, nU.role });
            un.setText("");
            pw.setText("");
            JOptionPane.showMessageDialog(this, "User Created: " + nU.username);
        });

        p.add(bot, BorderLayout.SOUTH);
        return p;
    }

    // -- MANAGER INVENTORY CONTROLS & RULES
    private JPanel createInventoryTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        String[] cols = { "shoeId", "Model", "Supplier", "Stock", "Threshold", "Price", "Promo" };
        DefaultTableModel tm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable jt = new JTable(tm);

        Runnable loadData = () -> {
            tm.setRowCount(0);
            for (Shoe s : inventory)
                tm.addRow(new Object[] { s.shoeId, s.model, s.supplier, s.stockQuantity, s.reorderThreshold, s.price,
                        s.promoPrice });
        };
        loadData.run();

        jt.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean isS, boolean hasF, int r,
                    int c) {
                Component comp = super.getTableCellRendererComponent(t, v, isS, hasF, r, c);
                int stock = (int) t.getValueAt(r, 3);
                int thres = (int) t.getValueAt(r, 4);
                if (stock <= thres && !isS)
                    comp.setBackground(new Color(150, 40, 40));
                else if (!isS)
                    comp.setBackground(new Color(60, 63, 65)); // Ensure default dark background
                return comp;
            }
        });
        p.add(new JScrollPane(jt), BorderLayout.CENTER);

        p.addComponentListener(new ComponentAdapter() {
            public void componentShown(ComponentEvent e) {
                loadData.run();
            }
        });

        JPanel bot = new JPanel(new GridLayout(3, 4, 10, 10));
        bot.setBorder(new TitledBorder(new EtchedBorder(), "Manage Inventory & Pricing (Select row above)"));

        JTextField nStock = new JTextField();
        bot.add(new JLabel("Add to Stock (Qty):"));
        bot.add(nStock);
        JTextField nThres = new JTextField();
        bot.add(new JLabel("New Reorder Threshold:"));
        bot.add(nThres);
        JTextField nSuppl = new JTextField();
        bot.add(new JLabel("New Supplier:"));
        bot.add(nSuppl);
        JTextField nPromo = new JTextField();
        bot.add(new JLabel("Set Promo Price:"));
        bot.add(nPromo);

        JButton updBtn = new JButton("Apply Updates");
        styleBtn(updBtn, new Color(40, 163, 68));
        bot.add(new JLabel(""));
        bot.add(updBtn);

        updBtn.addActionListener(e -> {
            int row = jt.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a shoe from the table.");
                return;
            }
            int mRow = jt.convertRowIndexToModel(row);
            String sid = (String) tm.getValueAt(mRow, 0);
            Shoe s = inventory.stream().filter(x -> x.shoeId.equals(sid)).findFirst().orElse(null);
            if (s != null) {
                try {
                    if (!nStock.getText().isEmpty())
                        s.stockQuantity += Integer.parseInt(nStock.getText());
                } catch (Exception ex) {
                }
                try {
                    if (!nThres.getText().isEmpty())
                        s.reorderThreshold = Integer.parseInt(nThres.getText());
                } catch (Exception ex) {
                }
                if (!nSuppl.getText().trim().isEmpty())
                    s.supplier = nSuppl.getText().trim();
                try {
                    if (!nPromo.getText().isEmpty())
                        s.promoPrice = Double.parseDouble(nPromo.getText());
                } catch (Exception ex) {
                }
                loadData.run();
                nStock.setText("");
                nThres.setText("");
                nSuppl.setText("");
                nPromo.setText("");
                JOptionPane.showMessageDialog(this, "Shoe updated successfully.");
            }
        });

        p.add(bot, BorderLayout.SOUTH);
        return p;
    }

    // -- CATEGORY MGT (Manager)
    private JPanel createCategoryTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        DefaultListModel<Category> lm = new DefaultListModel<>();
        for (Category c : categories)
            lm.addElement(c);
        JList<Category> list = new JList<>(lm);
        list.setFont(new Font("Monospaced", Font.PLAIN, 16));
        p.add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.setBorder(new TitledBorder(new EtchedBorder(), "Add New Category"));
        JTextField nCat = new JTextField(20);
        b.add(new JLabel("Category Name:"));
        b.add(nCat);
        JButton nBtn = new JButton("Add Category");
        styleBtn(nBtn, new Color(75, 113, 186));
        nBtn.setPreferredSize(new Dimension(150, 30));
        nBtn.addActionListener(e -> {
            if (!nCat.getText().trim().isEmpty()) {
                Category c = new Category("C" + (categories.size() + 1), nCat.getText().trim());
                categories.add(c);
                lm.addElement(c);
                nCat.setText("");
                JOptionPane.showMessageDialog(this, "Category created.");
            }
        });
        b.add(nBtn);
        p.add(b, BorderLayout.SOUTH);
        return p;
    }

    // -- SEARCH TAB
    private JPanel createSearchTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Search & Filter
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        top.setBorder(new TitledBorder(new EtchedBorder(), "Advanced Search Filters"));

        JTextField sMod = new JTextField(12);
        JComboBox<String> sCat = new JComboBox<>();
        sCat.addItem("All Categories");
        for (Category c : categories)
            sCat.addItem(c.name);
        JTextField sBrand = new JTextField(8);
        JTextField sSz = new JTextField(4);
        JTextField sCol = new JTextField(6);
        JTextField sMinP = new JTextField(4);
        JTextField sMaxP = new JTextField(4);

        top.add(new JLabel("Model:"));
        top.add(sMod);
        top.add(new JLabel("Category:"));
        top.add(sCat);
        top.add(new JLabel("Brand:"));
        top.add(sBrand);
        top.add(new JLabel("Size:"));
        top.add(sSz);
        top.add(new JLabel("Color:"));
        top.add(sCol);
        top.add(new JLabel("Min $:"));
        top.add(sMinP);
        top.add(new JLabel("Max $:"));
        top.add(sMaxP);

        p.add(top, BorderLayout.NORTH);

        // Table
        String[] cols = { "shoeId", "Model", "Brand", "Category", "Size", "Color", "Stock", "Price", "Promo Price" };
        DefaultTableModel tm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable jt = new JTable(tm);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tm);
        jt.setRowSorter(sorter);

        Runnable loadShoe = () -> {
            tm.setRowCount(0);
            for (Shoe s : inventory) {
                tm.addRow(new Object[] { s.shoeId, s.model, s.brand, s.category.name, s.size, s.color, s.stockQuantity,
                        String.format("%.2f", s.price), String.format("%.2f", s.promoPrice) });
            }
        };
        loadShoe.run();

        jt.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean isS, boolean hasF, int r,
                    int c) {
                Component comp = super.getTableCellRendererComponent(t, v, isS, hasF, r, c);
                try {
                    int stock = Integer.parseInt(t.getValueAt(r, 6).toString());
                    if (stock <= 0 && !isS)
                        comp.setBackground(new Color(150, 40, 40));
                    else if (stock <= 5 && !isS)
                        comp.setBackground(new Color(120, 100, 30));
                    else if (!isS)
                        comp.setBackground(new Color(60, 63, 65));
                } catch (Exception e) {
                }
                return comp;
            }
        });

        p.add(new JScrollPane(jt), BorderLayout.CENTER);

        // Filter Logic
        Runnable applyFilter = () -> {
            List<RowFilter<Object, Object>> fs = new ArrayList<>();
            if (!sMod.getText().isEmpty())
                fs.add(RowFilter.regexFilter("(?i)" + sMod.getText(), 1));
            if (!sBrand.getText().isEmpty())
                fs.add(RowFilter.regexFilter("(?i)" + sBrand.getText(), 2));
            if (sCat.getSelectedIndex() > 0)
                fs.add(RowFilter.regexFilter("(?i)" + sCat.getSelectedItem(), 3));
            if (!sSz.getText().isEmpty())
                fs.add(RowFilter.regexFilter("(?i)" + sSz.getText(), 4));
            if (!sCol.getText().isEmpty())
                fs.add(RowFilter.regexFilter("(?i)" + sCol.getText(), 5));

            // Price range filter
            try {
                if (!sMinP.getText().isEmpty()) {
                    double min = Double.parseDouble(sMinP.getText());
                    fs.add(new RowFilter<Object, Object>() {
                        public boolean include(Entry<?, ?> entry) {
                            return Double.parseDouble(entry.getStringValue(8)) >= min;
                        }
                    });
                }
                if (!sMaxP.getText().isEmpty()) {
                    double max = Double.parseDouble(sMaxP.getText());
                    fs.add(new RowFilter<Object, Object>() {
                        public boolean include(Entry<?, ?> entry) {
                            return Double.parseDouble(entry.getStringValue(8)) <= max;
                        }
                    });
                }
            } catch (Exception ex) {
                // Ignore parse errors while typing
            }

            sorter.setRowFilter(RowFilter.andFilter(fs));
        };
        sMod.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                applyFilter.run();
            }
        });
        sBrand.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                applyFilter.run();
            }
        });
        sSz.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                applyFilter.run();
            }
        });
        sCol.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                applyFilter.run();
            }
        });
        sMinP.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                applyFilter.run();
            }
        });
        sMaxP.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                applyFilter.run();
            }
        });
        sCat.addActionListener(e -> applyFilter.run());

        p.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                Object sel = sCat.getSelectedItem();
                sCat.removeAllItems();
                sCat.addItem("All Categories");
                for (Category c : categories)
                    sCat.addItem(c.name);
                if (sel != null)
                    sCat.setSelectedItem(sel);
                loadShoe.run();
            }
        });

        return p;
    }

    // -- CASHIER TAB (Add Shoes & Checkout WITHOUT ADVANCED SEARCH)
    private JPanel createCashierTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Table
        String[] cols = { "shoeId", "Model", "Brand", "Category", "Size", "Color", "Stock", "Price", "Promo" };
        DefaultTableModel tm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable jt = new JTable(tm);
        jt.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        Runnable loadShoe = () -> {
            tm.setRowCount(0);
            for (Shoe s : inventory) {
                tm.addRow(new Object[] { s.shoeId, s.model, s.brand, s.category.name, s.size, s.color, s.stockQuantity,
                        String.format("%.2f", s.price), String.format("%.2f", s.promoPrice) });
            }
        };
        loadShoe.run();

        jt.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean isS, boolean hasF, int r,
                    int c) {
                Component comp = super.getTableCellRendererComponent(t, v, isS, hasF, r, c);
                try {
                    int stock = Integer.parseInt(t.getValueAt(r, 6).toString());
                    if (stock <= 0 && !isS)
                        comp.setBackground(new Color(150, 40, 40));
                    else if (stock <= 5 && !isS)
                        comp.setBackground(new Color(120, 100, 30));
                    else if (!isS)
                        comp.setBackground(new Color(60, 63, 65));
                } catch (Exception e) {
                }
                return comp;
            }
        });

        p.add(new JScrollPane(jt), BorderLayout.CENTER);

        // Actions
        JPanel bot = new JPanel(new BorderLayout(0, 10));

        JPanel addF = new JPanel(new GridLayout(4, 6, 10, 10));
        addF.setBorder(new TitledBorder(new EtchedBorder(), "Add New Shoe / Variant"));
        JTextField aMod = new JTextField();
        addF.add(new JLabel("Model:"));
        addF.add(aMod);
        JTextField aBrn = new JTextField();
        addF.add(new JLabel("Brand:"));
        addF.add(aBrn);

        JPanel catPanel = new JPanel(new BorderLayout(5, 0));
        JComboBox<Category> aCat = new JComboBox<>(categories.toArray(new Category[0]));
        JButton smallCatBtn = new JButton("+");
        styleBtn(smallCatBtn, new Color(75, 113, 186));
        smallCatBtn.addActionListener(e -> {
            if (!currentUser.role.equals("Manager")) {
                JOptionPane.showMessageDialog(this, "Only Managers can add categories.", "Access Denied",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            String nc = JOptionPane.showInputDialog(this, "New Category Name:");
            if (nc != null && !nc.trim().isEmpty()) {
                Category c = new Category("C" + (categories.size() + 1), nc.trim());
                categories.add(c);
                aCat.addItem(c);
                aCat.setSelectedItem(c);
                JOptionPane.showMessageDialog(this, "Category created.");
            }
        });
        catPanel.add(aCat, BorderLayout.CENTER);
        catPanel.add(smallCatBtn, BorderLayout.EAST);

        addF.add(new JLabel("Category:"));
        addF.add(catPanel);
        JTextField aSz = new JTextField();
        addF.add(new JLabel("Size:"));
        addF.add(aSz);
        JTextField aCol = new JTextField();
        addF.add(new JLabel("Color:"));
        addF.add(aCol);
        JTextField aPrc = new JTextField();
        addF.add(new JLabel("Price ($):"));
        addF.add(aPrc);
        JTextField aStk = new JTextField();
        addF.add(new JLabel("Init Stock:"));
        addF.add(aStk);

        JButton addBtn = new JButton("Add Shoe Variant");
        styleBtn(addBtn, new Color(40, 163, 68));
        addBtn.addActionListener(e -> {
            // Only Managers can add new shoes
            if (!currentUser.role.equals("Manager")) {
                JOptionPane.showMessageDialog(this, "Only Managers can add new shoe items.", "Access Denied",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                if (aMod.getText().isEmpty() || aPrc.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Model and Price are required.");
                    return;
                }
                Shoe ns = new Shoe("S" + (inventory.size() + 1), aMod.getText(), aBrn.getText(), aSz.getText(),
                        aCol.getText(),
                        Double.parseDouble(aPrc.getText()), Integer.parseInt(aStk.getText()),
                        (Category) aCat.getSelectedItem());
                inventory.add(ns);
                loadShoe.run();
                aMod.setText("");
                aBrn.setText("");
                aSz.setText("");
                aCol.setText("");
                aPrc.setText("");
                aStk.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid number format for price/stock.");
            }
        });
        addF.add(new JLabel(""));
        addF.add(addBtn);

        // Hide the add form for Cashiers — only Managers can add items
        addF.setVisible(currentUser.role.equals("Manager"));
        if (!currentUser.role.equals("Manager")) {
            JLabel noAccess = new JLabel("  ⚠  Item management is restricted to Managers only.", JLabel.LEFT);
            noAccess.setForeground(new Color(200, 150, 50));
            noAccess.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            noAccess.setBorder(new EmptyBorder(6, 6, 6, 6));
            bot.add(noAccess, BorderLayout.NORTH);
        }

        bot.add(addF, BorderLayout.CENTER);

        JButton chkBtn = new JButton("CHECKOUT SELECTED ITEMS");
        styleBtn(chkBtn, new Color(110, 80, 200));
        chkBtn.setPreferredSize(new Dimension(0, 50));
        chkBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        chkBtn.addActionListener(e -> {
            int[] rows = jt.getSelectedRows();
            if (rows.length == 0) {
                JOptionPane.showMessageDialog(this, "Please select items first.");
                return;
            }
            List<CartItem> cart = new ArrayList<>();
            double sub = 0;
            for (int r : rows) {
                int mr = jt.convertRowIndexToModel(r);
                String id = (String) tm.getValueAt(mr, 0);
                Shoe s = inventory.stream().filter(x -> x.shoeId.equals(id)).findFirst().orElse(null);
                if (s != null && s.stockQuantity > 0) {
                    String qStr = JOptionPane.showInputDialog("Qty for " + s.model + " (" + s.size + "/" + s.color
                            + ") [Stock: " + s.stockQuantity + "]:");
                    if (qStr == null)
                        return;
                    try {
                        int qty = Integer.parseInt(qStr);
                        if (qty > 0 && qty <= s.stockQuantity) {
                            cart.add(new CartItem(s, qty));
                            sub += s.getEffectivePrice() * qty;
                        } else {
                            JOptionPane.showMessageDialog(this, "Invalid quantity for " + s.model);
                            return;
                        }
                    } catch (Exception ex) {
                        return;
                    }
                } else if (s != null && s.stockQuantity <= 0) {
                    JOptionPane.showMessageDialog(this, "Item out of stock: " + s.model);
                }
            }
            if (!cart.isEmpty()) {
                double dis = 0;
                if (currentUser.role.equals("Manager")) {
                    String ovr = JOptionPane.showInputDialog("Manager: Override discount amount ($)?", "0");
                    if (ovr != null) {
                        try {
                            dis = Double.parseDouble(ovr);
                        } catch (Exception ex) {
                        }
                    }
                }

                String[] ms = { "Cash", "Credit Card", "Debit Card" };
                String pm = (String) JOptionPane.showInputDialog(this,
                        "Select Payment Method ($" + String.format("%.2f", sub - dis) + "):", "Pay", -1, null, ms,
                        ms[0]);
                if (pm != null) {
                    for (CartItem ci : cart)
                        ci.shoe.stockQuantity -= ci.quantity;
                    orders.add(new Order("ORD" + System.currentTimeMillis(), currentUser, cart, sub - dis, dis, pm));
                    loadShoe.run();
                    JOptionPane.showMessageDialog(this,
                            "Transaction completed successfully.\nTotal Paid: $" + String.format("%.2f", sub - dis));
                }
            }
        });

        bot.add(chkBtn, BorderLayout.SOUTH);
        p.add(bot, BorderLayout.SOUTH);

        p.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadShoe.run();
            }
        });

        return p;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}