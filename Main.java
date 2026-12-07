import javax.swing.*;

import javax.swing.table.DefaultTableModel;

import java.awt.*;

import java.math.BigDecimal;

import java.sql.*;

import java.time.LocalDate;

public class Main {

    private static final String URL = "jdbc:mysql://localhost:3306/school_events";

    private static final String USER = "root";

    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    static Connection connect() throws SQLException {

        return DriverManager.getConnection(URL, USER, PASSWORD);

    }

    static int getCount(String table) {

        String[] allowed = { "student", "event", "registration", "feedback" };

        boolean valid = false;

        for (String name : allowed)
            if (name.equals(table))
                valid = true;

        if (!valid)
            return -1;

        try (Connection c = connect();
                Statement s = c.createStatement();

                ResultSet r = s.executeQuery("SELECT COUNT(*) FROM " + table)) {

            r.next();

            return r.getInt(1);

        } catch (SQLException e) {
            System.err.println("Could not count rows in table '" + table + "': " + e.getMessage());
            return -1;
        }

    }

    static void error(Component parent, Exception e) {

        JOptionPane.showMessageDialog(parent, e.getMessage(), "Database / Input Error",

                JOptionPane.ERROR_MESSAGE);

    }

    static DefaultTableModel model(String... columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

        };

    }

    static JTable table(DefaultTableModel m) {

        JTable t = new JTable(m);

        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        t.setAutoCreateRowSorter(true);

        return t;

    }

    static JPanel pageWithTable(JTable t, JPanel buttons) {

        JPanel p = new JPanel(new BorderLayout(8, 8));

        p.setBorder(BorderFactory.createEmptyBorder(18, 22, 20, 22));
        p.setBackground(PANEL);

        p.add(new JScrollPane(t), BorderLayout.CENTER);

        p.add(buttons, BorderLayout.SOUTH);

        return p;

    }

    static void showPage(JPanel pages, String name) {

        ((CardLayout) pages.getLayout()).show(pages, name);

    }

    // ---------------- MODERN DARK THEME ----------------

    private static Color BG = new Color(16, 19, 19);
    private static Color PANEL = new Color(25, 31, 30);
    private static Color PANEL_ALT = new Color(35, 44, 42);
    private static Color TEXT = new Color(239, 246, 243);
    private static Color MUTED = new Color(160, 177, 171);
    private static Color ACCENT = new Color(91, 224, 207);
    private static Color BORDER = new Color(53, 67, 63);
    private static Color LIME = new Color(163, 255, 99);

    private static boolean darkTheme = true;
    private static JButton activeNavButton;

    static void setThemePalette(boolean dark) {
        darkTheme = dark;
        if (dark) {
            BG = new Color(16, 19, 19);
            PANEL = new Color(25, 31, 30);
            PANEL_ALT = new Color(35, 44, 42);
            TEXT = new Color(239, 246, 243);
            MUTED = new Color(160, 177, 171);
            ACCENT = new Color(91, 224, 207);
            BORDER = new Color(53, 67, 63);
            LIME = new Color(163, 255, 99);
        } else {
            BG = new Color(244, 248, 246);
            PANEL = Color.WHITE;
            PANEL_ALT = new Color(232, 241, 237);
            TEXT = new Color(27, 39, 36);
            MUTED = new Color(91, 111, 104);
            ACCENT = new Color(0, 126, 115);
            BORDER = new Color(207, 222, 216);
            LIME = new Color(71, 126, 34);
        }
        installDarkTheme();
    }

    // Subtle technical grid inspired by the Gravitas landing page.
    static class GridPanel extends JPanel {
        GridPanel(LayoutManager layout) {
            super(layout);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(darkTheme ? new Color(255, 255, 255, 11) : new Color(20, 70, 60, 13));
            for (int x = 0; x < getWidth(); x += 28)
                g.drawLine(x, 0, x, getHeight());
            for (int y = 0; y < getHeight(); y += 28)
                g.drawLine(0, y, getWidth(), y);
            g.dispose();
        }
    }

    static void refreshThemeTree(Component component) {
        if (component instanceof JPanel) {
            JPanel panel = (JPanel) component;
            String role = panel.getName();
            if ("appHeader".equals(role) || "appSidebar".equals(role) || "dashboardRoot".equals(role)) {
                panel.setBackground(BG);
            } else if ("dashboardCard".equals(role) || "dashboardWelcome".equals(role)
                    || "dashboardHero".equals(role)) {
                panel.setBackground(PANEL);
                panel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(18, 20, 18, 20)));
            } else if ("dashboardIcon".equals(role)) {
                panel.setBackground(PANEL_ALT);
            } else if ("dashboardColorBlock".equals(role)) {
                Object blockColor = panel.getClientProperty("blockColor");
                if (blockColor instanceof Color)
                    panel.setBackground((Color) blockColor);
            } else if (panel.isOpaque()) {
                panel.setBackground(PANEL);
            }
        }
        if (component instanceof JLabel) {
            JLabel label = (JLabel) component;
            if ("dashboardEyebrow".equals(label.getName()))
                label.setForeground(ACCENT);
            else if ("dashboardMuted".equals(label.getName()))
                label.setForeground(MUTED);
            else if ("dashboardAccent".equals(label.getName()))
                label.setForeground(label.getClientProperty("accentColor") instanceof Color
                        ? (Color) label.getClientProperty("accentColor")
                        : ACCENT);
            else if ("dashboardLime".equals(label.getName()))
                label.setForeground(LIME);
            else
                label.setForeground(TEXT);
        }
        if (component instanceof JTextField) {
            JTextField field = (JTextField) component;
            field.setBackground(PANEL_ALT);
            field.setForeground(TEXT);
            field.setCaretColor(TEXT);
            field.setSelectionColor(ACCENT);
            field.setSelectedTextColor(darkTheme ? Color.BLACK : Color.WHITE);
            field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                    BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        }
        if (component instanceof JComboBox<?>) {
            component.setBackground(PANEL_ALT);
            component.setForeground(TEXT);
        }
        if (component instanceof JCheckBox) {
            component.setBackground(PANEL);
            component.setForeground(TEXT);
        }
        if (component instanceof JButton) {
            JButton button = (JButton) component;
            button.setFocusPainted(false);
            button.setOpaque(true);
            String label = button.getText();
            boolean primary = label != null && (label.startsWith("Add") || label.startsWith("Register")
                    || label.startsWith("Submit") || label.startsWith("Refresh"));
            boolean navigation = label != null
                    && (label.equals("Dashboard") || label.equals("Manage Students") || label.equals("Manage Events")
                            || label.equals("Registrations") || label.equals("Reports & Feedback"));
            boolean selected = navigation && button == activeNavButton;
            button.setBackground(selected ? ACCENT : (primary ? ACCENT : PANEL_ALT));
            button.setForeground((primary || selected) ? (darkTheme ? new Color(10, 25, 22) : Color.WHITE) : TEXT);
            button.setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 13));
            if (navigation) {
                button.setHorizontalAlignment(SwingConstants.LEFT);
                button.setPreferredSize(new Dimension(202, 44));
                button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
                button.setBorder(BorderFactory.createCompoundBorder(
                        selected ? BorderFactory.createMatteBorder(0, 4, 0, 0, LIME)
                                : BorderFactory.createEmptyBorder(0, 4, 0, 0),
                        BorderFactory.createEmptyBorder(0, 14, 0, 12)));
            } else
                button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(8, 13, 8, 13)));
        }
        if (component instanceof JTable) {
            JTable table = (JTable) component;
            table.setBackground(PANEL);
            table.setForeground(TEXT);
            table.setGridColor(BORDER);
            table.setSelectionBackground(darkTheme ? new Color(37, 83, 76) : new Color(204, 235, 225));
            table.setSelectionForeground(TEXT);
            table.setRowHeight(32);
            table.setShowVerticalLines(false);
            table.setFillsViewportHeight(true);
            table.setIntercellSpacing(new Dimension(0, 1));
            table.getTableHeader().setBackground(PANEL_ALT);
            table.getTableHeader().setForeground(TEXT);
            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
            table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        }
        if (component instanceof JScrollPane) {
            JScrollPane scroll = (JScrollPane) component;
            scroll.setBackground(PANEL);
            scroll.getViewport().setBackground(PANEL);
            scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        }
        if (component instanceof JTabbedPane) {
            component.setBackground(BG);
            component.setForeground(TEXT);
        }
        if (component instanceof Container)
            for (Component child : ((Container) component).getComponents())
                refreshThemeTree(child);
    }

    static void installDarkTheme() {

        UIManager.put("Panel.background", BG);

        UIManager.put("OptionPane.background", PANEL);

        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 14));

        UIManager.put("OptionPane.buttonFont", new Font("Segoe UI", Font.BOLD, 13));

        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 13));

        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));

        UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 13));

        UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 13));

        UIManager.put("TabbedPane.font", new Font("Segoe UI", Font.BOLD, 13));

        UIManager.put("Label.foreground", TEXT);

        UIManager.put("Button.background", PANEL_ALT);

        UIManager.put("Button.foreground", TEXT);

        UIManager.put("Button.focus", new Color(45, 60, 84));

        UIManager.put("TextField.background", PANEL_ALT);

        UIManager.put("TextField.foreground", TEXT);

        UIManager.put("TextField.caretForeground", TEXT);

        UIManager.put("TextField.selectionBackground", ACCENT);

        UIManager.put("TextField.selectionForeground", Color.WHITE);

        UIManager.put("ComboBox.background", PANEL_ALT);

        UIManager.put("ComboBox.foreground", TEXT);

        UIManager.put("ComboBox.selectionBackground", ACCENT);

        UIManager.put("ComboBox.selectionForeground", Color.WHITE);

        UIManager.put("CheckBox.background", PANEL);

        UIManager.put("CheckBox.foreground", TEXT);

        UIManager.put("Table.background", PANEL);

        UIManager.put("Table.foreground", TEXT);

        UIManager.put("Table.selectionBackground", new Color(37, 79, 139));

        UIManager.put("Table.selectionForeground", Color.WHITE);

        UIManager.put("Table.gridColor", BORDER);

        UIManager.put("TableHeader.background", PANEL_ALT);

        UIManager.put("TableHeader.foreground", TEXT);

        UIManager.put("TabbedPane.background", BG);

        UIManager.put("TabbedPane.foreground", TEXT);

        UIManager.put("TabbedPane.selected", PANEL_ALT);

        UIManager.put("OptionPane.background", PANEL);

        UIManager.put("OptionPane.messageForeground", TEXT);

        UIManager.put("OptionPane.foreground", TEXT);

        UIManager.put("OptionPane.buttonAreaBackground", PANEL);

        UIManager.put("ScrollPane.background", BG);

        UIManager.put("Viewport.background", PANEL);

        UIManager.put("ToolTip.background", PANEL_ALT);

        UIManager.put("ToolTip.foreground", TEXT);

        UIManager.put("Separator.background", BORDER);

        UIManager.put("Separator.foreground", BORDER);

    }

    static void styleTree(Component component) {
        refreshThemeTree(component);
    }

    public static void main(String[] args) {

        setThemePalette(true);

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("School Event Registration System");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.setSize(1280, 800);

            frame.setLocationRelativeTo(null);

            frame.setLayout(new BorderLayout());

            JLabel heading = new JLabel("School Event Registration System");
            heading.setFont(new Font("Segoe UI", Font.BOLD, 21));

            heading.setForeground(TEXT);

            heading.setOpaque(true);

            heading.setBackground(BG);

            heading.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 12));

            JPanel sidebar = new JPanel();
            sidebar.setName("appSidebar");
            sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
            sidebar.setBackground(BG);
            sidebar.setBorder(BorderFactory.createEmptyBorder(24, 14, 20, 12));
            sidebar.setPreferredSize(new Dimension(232, 0));

            JLabel navBrand = new JLabel("CAMPUS  /  CONTROL DESK");
            navBrand.setFont(new Font("Segoe UI", Font.BOLD, 11));
            navBrand.setForeground(MUTED);
            navBrand.setBorder(BorderFactory.createEmptyBorder(4, 10, 22, 0));
            navBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(navBrand);

            JButton dbBtn = new JButton("Dashboard");

            JButton stuBtn = new JButton("Manage Students");

            JButton evtBtn = new JButton("Manage Events");

            JButton regBtn = new JButton("Registrations");

            JButton repBtn = new JButton("Reports & Feedback");

            JButton[] navButtons = { dbBtn, stuBtn, evtBtn, regBtn, repBtn };
            activeNavButton = dbBtn;
            for (JButton navButton : navButtons) {
                navButton.setAlignmentX(Component.LEFT_ALIGNMENT);
                navButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
                sidebar.add(navButton);
                sidebar.add(Box.createVerticalStrut(7));
            }
            sidebar.add(Box.createVerticalGlue());

            JPanel pages = new JPanel(new CardLayout());

            pages.add(createDashboard(), "Dashboard");

            pages.add(createStudentPage(), "Students");

            pages.add(createEventPage(), "Events");

            pages.add(createRegistrationPage(), "Registrations");

            pages.add(createReportsPage(), "Reports");

            dbBtn.addActionListener(e -> {
                showPage(pages, "Dashboard");
                setActiveNavigation(dbBtn, frame);
            });
            stuBtn.addActionListener(e -> {
                showPage(pages, "Students");
                setActiveNavigation(stuBtn, frame);
            });
            evtBtn.addActionListener(e -> {
                showPage(pages, "Events");
                setActiveNavigation(evtBtn, frame);
            });
            regBtn.addActionListener(e -> {
                showPage(pages, "Registrations");
                setActiveNavigation(regBtn, frame);
            });
            repBtn.addActionListener(e -> {
                showPage(pages, "Reports");
                setActiveNavigation(repBtn, frame);
            });

            JPanel header = new JPanel(new BorderLayout(16, 0));
            header.setName("appHeader");
            header.setBorder(BorderFactory.createEmptyBorder(14, 26, 14, 26));
            header.setBackground(BG);
            header.add(heading, BorderLayout.CENTER);
            JButton themeBtn = new JButton("Switch to Light Mode");
            themeBtn.setToolTipText("Switch between light and dark appearance");
            themeBtn.addActionListener(e -> {
                setThemePalette(!darkTheme);
                themeBtn.setText(darkTheme ? "Switch to Light Mode" : "Switch to Dark Mode");
                refreshThemeTree(frame);
                header.setBackground(BG);
                heading.setBackground(BG);
                heading.setForeground(TEXT);
                sidebar.setBackground(BG);
                frame.getContentPane().setBackground(BG);
                frame.repaint();
            });
            themeBtn.setMargin(new Insets(10, 16, 10, 16));
            header.add(themeBtn, BorderLayout.EAST);
            frame.add(header, BorderLayout.NORTH);

            frame.add(sidebar, BorderLayout.WEST);

            frame.add(pages, BorderLayout.CENTER);

            // Apply visual styling only; database queries and event handlers remain
            // unchanged.*

            styleTree(frame);

            frame.getContentPane().setBackground(BG);

            frame.setMinimumSize(new Dimension(1080, 680));

            frame.setVisible(true);

        });

    }

    static JPanel createDashboard() {
        JPanel root = new GridPanel(new BorderLayout(0, 20));
        root.setName("dashboardRoot");
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        root.setBackground(BG);

        JPanel hero = new JPanel(new BorderLayout(20, 0));
        hero.setName("dashboardHero");
        hero.setBackground(PANEL);
        hero.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(22, 24, 22, 24)));

        JPanel heroCopy = new JPanel();
        heroCopy.setOpaque(false);
        heroCopy.setLayout(new BoxLayout(heroCopy, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("CAMPUS OPERATIONS   /   OVERVIEW 01");
        eyebrow.setName("dashboardEyebrow");
        eyebrow.setFont(new Font("Consolas", Font.BOLD, 11));
        JLabel title = new JLabel("Your campus, in motion.");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Manage people, events and participation from one place.");
        subtitle.setName("dashboardMuted");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        heroCopy.add(eyebrow);
        heroCopy.add(Box.createVerticalStrut(12));
        heroCopy.add(title);
        heroCopy.add(Box.createVerticalStrut(7));
        heroCopy.add(subtitle);
        hero.add(heroCopy, BorderLayout.CENTER);

        JPanel heroMark = new JPanel(new GridLayout(2, 2, 5, 5));
        heroMark.setOpaque(false);
        heroMark.setPreferredSize(new Dimension(92, 72));
        Color[] markColors = { ACCENT, LIME, darkTheme ? new Color(72, 133, 235) : new Color(50, 105, 195), BORDER };
        for (Color c : markColors) {
            JPanel square = new JPanel();
            square.setName("dashboardColorBlock");
            square.putClientProperty("blockColor", c);
            square.setBackground(c);
            heroMark.add(square);
        }
        hero.add(heroMark, BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        addCard(cards, "Students", "ST", getCount("student"), ACCENT);
        addCard(cards, "Events", "EV", getCount("event"), LIME);
        addCard(cards, "Registrations", "RG", getCount("registration"), new Color(91, 156, 245));
        addCard(cards, "Feedback", "FB", getCount("feedback"), new Color(190, 145, 255));

        JPanel welcome = new JPanel(new BorderLayout(14, 0));
        welcome.setName("dashboardWelcome");
        welcome.setBackground(PANEL);
        welcome.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        JPanel stripe = new JPanel();
        stripe.setName("dashboardColorBlock");
        stripe.putClientProperty("blockColor", LIME);
        stripe.setBackground(LIME);
        stripe.setPreferredSize(new Dimension(4, 48));
        JPanel welcomeText = new JPanel();
        welcomeText.setOpaque(false);
        welcomeText.setLayout(new BoxLayout(welcomeText, BoxLayout.Y_AXIS));
        JLabel welcomeTitle = new JLabel("Everything in one place");
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel welcomeDesc = new JLabel(
                "Choose a section from the left to update records, manage events or review feedback.");
        welcomeDesc.setName("dashboardMuted");
        welcomeDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        welcomeText.add(welcomeTitle);
        welcomeText.add(Box.createVerticalStrut(6));
        welcomeText.add(welcomeDesc);
        JLabel tag = new JLabel("SYSTEM  /  READY");
        tag.setName("dashboardEyebrow");
        tag.setFont(new Font("Consolas", Font.BOLD, 11));
        welcome.add(stripe, BorderLayout.WEST);
        welcome.add(welcomeText, BorderLayout.CENTER);
        welcome.add(tag, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.add(cards, BorderLayout.NORTH);
        content.add(welcome, BorderLayout.CENTER);
        root.add(hero, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        return root;
    }

    static void addCard(JPanel p, String name, String initials, int count, Color marker) {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setName("dashboardCard");
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JLabel heading = new JLabel(name.toUpperCase());
        heading.setName("dashboardMuted");
        heading.setFont(new Font("Consolas", Font.BOLD, 11));
        JLabel initialsLabel = new JLabel(initials, SwingConstants.CENTER);
        initialsLabel.setFont(new Font("Consolas", Font.BOLD, 11));
        initialsLabel.setForeground(darkTheme ? new Color(15, 25, 23) : Color.WHITE);
        initialsLabel.setOpaque(true);
        initialsLabel.setBackground(marker);
        initialsLabel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        top.add(heading, BorderLayout.WEST);
        top.add(initialsLabel, BorderLayout.EAST);

        JLabel value = new JLabel(count < 0 ? "—" : String.valueOf(count));
        value.setFont(new Font("Segoe UI", Font.BOLD, 34));
        value.setForeground(TEXT);
        if (count < 0)
            value.setToolTipText("Could not read this count. Check the database connection and table names.");
        JLabel caption = new JLabel(count < 0 ? "DATABASE CHECK" : "TOTAL RECORDS");
        caption.setName("dashboardMuted");
        caption.setFont(new Font("Consolas", Font.PLAIN, 10));
        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(value);
        details.add(Box.createVerticalStrut(3));
        details.add(caption);

        JPanel bottomRule = new JPanel();
        bottomRule.setName("dashboardColorBlock");
        bottomRule.putClientProperty("blockColor", marker);
        bottomRule.setBackground(marker);
        bottomRule.setPreferredSize(new Dimension(0, 3));
        card.add(top, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);
        card.add(bottomRule, BorderLayout.SOUTH);
        card.setPreferredSize(new Dimension(180, 154));
        p.add(card);
    }

    static void setActiveNavigation(JButton selected, JFrame frame) {
        activeNavButton = selected;
        refreshThemeTree(frame);
        frame.repaint();
    }

    // ---------------- STUDENT MANAGEMENT ----------------

    static JPanel createStudentPage() {

        DefaultTableModel m = model("ID", "Reg No", "First Name", "Last Name",

                "Email", "Phone", "Grade", "Section");

        JTable t = table(m);

        JTextField reg = new JTextField(), first = new JTextField(), last = new JTextField(),

                email = new JTextField(), phone = new JTextField(), grade = new JTextField();

        JComboBox<String> section = new JComboBox<>(new String[] { "A", "B", "C", "D" });

        JButton add = new JButton("Add"), update = new JButton("Update Selected"),

                delete = new JButton("Delete Selected"), refresh = new JButton("Refresh");

        JPanel fields = new JPanel(new GridLayout(0, 4, 6, 6));

        fields.add(new JLabel("Registration No*"));
        fields.add(reg);

        fields.add(new JLabel("First Name*"));
        fields.add(first);

        fields.add(new JLabel("Last Name*"));
        fields.add(last);

        fields.add(new JLabel("Email*"));
        fields.add(email);

        fields.add(new JLabel("Phone (10 digits)"));
        fields.add(phone);

        fields.add(new JLabel("Grade (1-12)*"));
        fields.add(grade);

        fields.add(new JLabel("Section*"));
        fields.add(section);

        JPanel controls = new JPanel(new BorderLayout(5, 5));

        controls.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(refresh);

        controls.add(buttons, BorderLayout.SOUTH);

        JPanel page = pageWithTable(t, controls);

        Runnable load = () -> {

            m.setRowCount(0);

            try (Connection c = connect();
                    Statement s = c.createStatement();

                    ResultSet r = s.executeQuery(
                            "SELECT student_id,reg_no,first_name,last_name,email,phone,grade,section FROM student ORDER BY student_id")) {

                while (r.next())
                    m.addRow(new Object[] { r.getInt(1), r.getString(2), r.getString(3),

                            r.getString(4), r.getString(5), r.getString(6), r.getObject(7), r.getString(8) });

            } catch (Exception ex) {
                error(page, ex);
            }

        };

        t.getSelectionModel().addListSelectionListener(e -> {

            if (e.getValueIsAdjusting() || t.getSelectedRow() < 0)
                return;

            int row = t.convertRowIndexToModel(t.getSelectedRow());

            reg.setText(String.valueOf(m.getValueAt(row, 1)));

            first.setText(String.valueOf(m.getValueAt(row, 2)));

            last.setText(String.valueOf(m.getValueAt(row, 3)));

            email.setText(String.valueOf(m.getValueAt(row, 4)));

            phone.setText(m.getValueAt(row, 5) == null ? "" : String.valueOf(m.getValueAt(row, 5)));

            grade.setText(String.valueOf(m.getValueAt(row, 6)));

            section.setSelectedItem(String.valueOf(m.getValueAt(row, 7)));

        });

        java.util.function.BooleanSupplier valid = () -> {

            if (reg.getText().trim().isEmpty() || first.getText().trim().isEmpty()

                    || last.getText().trim().isEmpty() || email.getText().trim().isEmpty()

                    || grade.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(page, "Fill all required fields.");
                return false;

            }

            if (!phone.getText().trim().isEmpty() && !phone.getText().trim().matches("\\d{10}")) {

                JOptionPane.showMessageDialog(page, "Phone must contain exactly 10 digits.");
                return false;

            }

            try {

                int g = Integer.parseInt(grade.getText().trim());

                if (g < 1 || g > 12)
                    throw new NumberFormatException();

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(page, "Grade must be a number from 1 to 12.");
                return false;

            }

            return true;

        };

        add.addActionListener(e -> {

            if (!valid.getAsBoolean())
                return;

            String sql = "INSERT INTO student(reg_no,first_name,last_name,email,phone,grade,section) VALUES(?,?,?,?,?,?,?)";

            try (Connection c = connect(); PreparedStatement s = c.prepareStatement(sql)) {

                fillStudent(s, reg, first, last, email, phone, grade, section);

                s.executeUpdate();
                JOptionPane.showMessageDialog(page, "Student added.");

                load.run();

            } catch (Exception ex) {
                error(page, ex);
            }

        });

        update.addActionListener(e -> {

            if (t.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(page, "Select a student first.");
                return;
            }

            if (!valid.getAsBoolean())
                return;

            int row = t.convertRowIndexToModel(t.getSelectedRow());

            int id = Integer.parseInt(String.valueOf(m.getValueAt(row, 0)));

            String sql = "UPDATE student SET reg_no=?,first_name=?,last_name=?,email=?,phone=?,grade=?,section=? WHERE student_id=?";

            try (Connection c = connect(); PreparedStatement s = c.prepareStatement(sql)) {

                fillStudent(s, reg, first, last, email, phone, grade, section);
                s.setInt(8, id);

                s.executeUpdate();
                JOptionPane.showMessageDialog(page, "Student updated.");
                load.run();

            } catch (Exception ex) {
                error(page, ex);
            }

        });

        delete.addActionListener(e -> {

            if (t.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(page, "Select a student first.");
                return;
            }

            int row = t.convertRowIndexToModel(t.getSelectedRow());

            int id = Integer.parseInt(String.valueOf(m.getValueAt(row, 0)));

            if (JOptionPane.showConfirmDialog(page,
                    "Delete selected student? Related registrations may prevent deletion.",

                    "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
                return;

            try (Connection c = connect();
                    PreparedStatement s = c.prepareStatement("DELETE FROM student WHERE student_id=?")) {

                s.setInt(1, id);
                s.executeUpdate();
                JOptionPane.showMessageDialog(page, "Student deleted.");
                load.run();

            } catch (Exception ex) {
                error(page, ex);
            }

        });

        refresh.addActionListener(e -> load.run());

        load.run();

        return page;

    }

    static void fillStudent(PreparedStatement s, JTextField reg, JTextField first, JTextField last,

            JTextField email, JTextField phone, JTextField grade, JComboBox<String> section)

            throws SQLException {

        s.setString(1, reg.getText().trim());
        s.setString(2, first.getText().trim());

        s.setString(3, last.getText().trim());
        s.setString(4, email.getText().trim());

        if (phone.getText().trim().isEmpty())
            s.setNull(5, Types.CHAR);
        else
            s.setString(5, phone.getText().trim());

        s.setInt(6, Integer.parseInt(grade.getText().trim()));
        s.setString(7, (String) section.getSelectedItem());

    }

    // ---------------- EVENT MANAGEMENT ----------------

    static JPanel createEventPage() {

        DefaultTableModel m = model("Event ID", "Title", "Description", "Category", "Event Type",

                "Club ID", "Status", "Deadline", "Max Participants", "Fee", "Min Grade", "Max Grade", "Team Event");

        JTable t = table(m);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        String[] widths = { "Event ID", "Title", "Description", "Category", "Event Type", "Club ID", "Status",
                "Deadline",

                "Max Participants", "Fee", "Min Grade", "Max Grade", "Team Event" };

        for (int i = 0; i < widths.length; i++)
            t.getColumnModel().getColumn(i).setPreferredWidth(i == 2 ? 220 : (i == 1 ? 160 : 110));

        JButton add = new JButton("Add Event"), update = new JButton("Update Selected"),

                delete = new JButton("Delete Selected"), refresh = new JButton("Refresh Events");

        JPanel b = new JPanel();
        b.add(add);
        b.add(update);
        b.add(delete);
        b.add(refresh);

        JPanel page = pageWithTable(t, b);

        Runnable load = () -> {

            m.setRowCount(0);

            String sql = "SELECT event_id,title,description,category,event_type,club_id,status,registration_deadline,max_participants,fee,min_grade,max_grade,is_team_event FROM event ORDER BY event_id";

            try (Connection c = connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {

                while (r.next())
                    m.addRow(new Object[] { r.getInt("event_id"), r.getString("title"), r.getString("description"),

                            r.getString("category"), r.getString("event_type"), r.getObject("club_id"),
                            r.getString("status"),

                            r.getDate("registration_deadline"), r.getObject("max_participants"), r.getBigDecimal("fee"),

                            r.getObject("min_grade"), r.getObject("max_grade"), r.getBoolean("is_team_event") });

            } catch (Exception ex) {
                error(page, ex);
            }

        };

        add.addActionListener(e -> eventForm(page, null, null, load));

        update.addActionListener(e -> {

            if (t.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(page, "Select an event first.");
                return;
            }

            int row = t.convertRowIndexToModel(t.getSelectedRow());

            Object[] data = new Object[m.getColumnCount()];

            for (int i = 0; i < data.length; i++)
                data[i] = m.getValueAt(row, i);

            eventForm(page, (int) data[0], data, load);

        });

        delete.addActionListener(e -> {

            if (t.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(page, "Select an event first.");
                return;
            }

            int row = t.convertRowIndexToModel(t.getSelectedRow());

            int id = Integer.parseInt(String.valueOf(m.getValueAt(row, 0)));

            if (JOptionPane.showConfirmDialog(page,
                    "Delete selected event? Existing registrations may prevent deletion.",

                    "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
                return;

            try (Connection c = connect();
                    PreparedStatement s = c.prepareStatement("DELETE FROM event WHERE event_id=?")) {

                s.setInt(1, id);
                s.executeUpdate();
                load.run();

            } catch (Exception ex) {
                error(page, ex);
            }

        });

        refresh.addActionListener(e -> load.run());
        load.run();
        return page;

    }

    static void eventForm(Component parent, Integer id, Object[] old, Runnable load) {

        JTextField title = new JTextField(old == null ? "" : str(old[1]));

        JTextField desc = new JTextField(old == null ? "" : str(old[2]));

        JComboBox<String> category = new JComboBox<>(
                new String[] { "Academic", "Technical", "Sports", "Cultural", "Other" });

        JComboBox<String> type = new JComboBox<>(
                new String[] { "Competition", "Hackathon", "Workshop", "Guest Lecture", "Seminar", "Other" });

        JTextField club = new JTextField(old == null ? "" : str(old[5]));

        JComboBox<String> status = new JComboBox<>(new String[] { "Open", "Closed", "Completed", "Cancelled" });

        JTextField deadline = new JTextField(old == null ? LocalDate.now().plusDays(7).toString() : str(old[7]));

        JTextField max = new JTextField(old == null ? "50" : str(old[8]));

        JTextField fee = new JTextField(old == null ? "0.00" : str(old[9]));

        JTextField minGrade = new JTextField(old == null ? "1" : str(old[10]));

        JTextField maxGrade = new JTextField(old == null ? "12" : str(old[11]));

        JCheckBox team = new JCheckBox("Team event", old != null && Boolean.parseBoolean(str(old[12])));

        if (old != null) {
            category.setSelectedItem(str(old[3]));
            type.setSelectedItem(str(old[4]));
            status.setSelectedItem(str(old[6]));
        }

        JPanel f = new JPanel(new GridLayout(0, 2, 5, 5));

        f.add(new JLabel("Title*"));
        f.add(title);
        f.add(new JLabel("Description"));
        f.add(desc);

        f.add(new JLabel("Category*"));
        f.add(category);
        f.add(new JLabel("Event Type*"));
        f.add(type);

        f.add(new JLabel("Club ID (optional)"));
        f.add(club);
        f.add(new JLabel("Status"));
        f.add(status);

        f.add(new JLabel("Deadline (YYYY-MM-DD)"));
        f.add(deadline);
        f.add(new JLabel("Max participants"));
        f.add(max);

        f.add(new JLabel("Fee"));
        f.add(fee);
        f.add(new JLabel("Minimum grade"));
        f.add(minGrade);

        f.add(new JLabel("Maximum grade"));
        f.add(maxGrade);
        f.add(new JLabel("Team event"));
        f.add(team);

        if (JOptionPane.showConfirmDialog(parent, f, id == null ? "Add Event" : "Update Event",

                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION)
            return;

        if (title.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Title is required.");
            return;
        }

        try {

            Date d = Date.valueOf(deadline.getText().trim());

            int n = Integer.parseInt(max.getText().trim());

            BigDecimal cost = new BigDecimal(fee.getText().trim());

            Integer min = Integer.valueOf(minGrade.getText().trim()), maxG = Integer.valueOf(maxGrade.getText().trim());

            if (n < 1 || cost.compareTo(BigDecimal.ZERO) < 0 || min < 1 || maxG < min || maxG > 12)
                throw new IllegalArgumentException("Check participants, fee and grade range.");

            Integer clubId = club.getText().trim().isEmpty() ? null : Integer.valueOf(club.getText().trim());

            String sql;

            try (Connection c = connect()) {

                if (id == null)
                    sql = "INSERT INTO event(title,description,category,event_type,club_id,status,registration_deadline,max_participants,fee,min_grade,max_grade,is_team_event) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";

                else
                    sql = "UPDATE event SET title=?,description=?,category=?,event_type=?,club_id=?,status=?,registration_deadline=?,max_participants=?,fee=?,min_grade=?,max_grade=?,is_team_event=? WHERE event_id=?";

                try (PreparedStatement s = c.prepareStatement(sql)) {

                    s.setString(1, title.getText().trim());
                    s.setString(2, desc.getText().trim());

                    s.setString(3, str(category.getSelectedItem()));
                    s.setString(4, str(type.getSelectedItem()));

                    if (clubId == null)
                        s.setNull(5, Types.INTEGER);
                    else
                        s.setInt(5, clubId);

                    s.setString(6, str(status.getSelectedItem()));
                    s.setDate(7, d);
                    s.setInt(8, n);
                    s.setBigDecimal(9, cost);

                    s.setInt(10, min);
                    s.setInt(11, maxG);
                    s.setBoolean(12, team.isSelected());
                    if (id != null)
                        s.setInt(13, id);

                    s.executeUpdate();

                }

            }

            JOptionPane.showMessageDialog(parent, id == null ? "Event added." : "Event updated.");
            load.run();

        } catch (Exception ex) {
            error(parent, ex);
        }

    }

    static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    // ---------------- REGISTRATIONS ----------------

    static JPanel createRegistrationPage() {

        DefaultTableModel m = model("Registration ID", "Student ID", "Student", "Event ID", "Event",

                "Team ID", "Registration Date", "Status", "Amount Paid", "Payment Mode", "Payment Date", "Attended On");

        JTable t = table(m);

        JTextField studentId = new JTextField(), eventId = new JTextField(), teamId = new JTextField(),

                amount = new JTextField("0.00"), paymentMode = new JTextField("Cash"), paymentDate = new JTextField(),

                attended = new JTextField();

        JComboBox<String> status = new JComboBox<>(new String[] { "Registered", "Cancelled", "Attended", "Absent" });

        JButton register = new JButton("Register Student"), update = new JButton("Update Selected"),

                cancel = new JButton("Cancel/Delete Selected"), refresh = new JButton("Refresh");

        JPanel fields = new JPanel(new GridLayout(0, 4, 5, 5));

        fields.add(new JLabel("Student ID*"));
        fields.add(studentId);
        fields.add(new JLabel("Event ID*"));
        fields.add(eventId);

        fields.add(new JLabel("Team ID (optional)"));
        fields.add(teamId);
        fields.add(new JLabel("Amount paid"));
        fields.add(amount);

        fields.add(new JLabel("Payment mode"));
        fields.add(paymentMode);
        fields.add(new JLabel("Payment date YYYY-MM-DD"));
        fields.add(paymentDate);

        fields.add(new JLabel("Status"));
        fields.add(status);
        fields.add(new JLabel("Attended on YYYY-MM-DD"));
        fields.add(attended);

        JPanel controls = new JPanel(new BorderLayout());
        controls.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.add(register);
        buttons.add(update);
        buttons.add(cancel);
        buttons.add(refresh);

        controls.add(buttons, BorderLayout.SOUTH);
        JPanel page = pageWithTable(t, controls);

        Runnable load = () -> {

            m.setRowCount(0);

            String sql = "SELECT r.registration_id,r.student_id,CONCAT(s.first_name,' ',s.last_name) student_name,r.event_id,e.title,r.team_id,r.registration_date,r.status,r.amount_paid,r.payment_mode,r.payment_date,r.attended_on FROM registration r JOIN student s ON r.student_id=s.student_id JOIN event e ON r.event_id=e.event_id ORDER BY r.registration_id";

            try (Connection c = connect(); Statement st = c.createStatement(); ResultSet r = st.executeQuery(sql)) {

                while (r.next())
                    m.addRow(new Object[] { r.getInt(1), r.getInt(2), r.getString(3), r.getInt(4), r.getString(5),

                            r.getObject(6), r.getDate(7), r.getString(8), r.getBigDecimal(9), r.getString(10),
                            r.getDate(11), r.getDate(12) });

            } catch (Exception ex) {
                error(page, ex);
            }

        };

        t.getSelectionModel().addListSelectionListener(e -> {

            if (e.getValueIsAdjusting() || t.getSelectedRow() < 0)
                return;

            int row = t.convertRowIndexToModel(t.getSelectedRow());

            studentId.setText(str(m.getValueAt(row, 1)));
            eventId.setText(str(m.getValueAt(row, 3)));

            teamId.setText(str(m.getValueAt(row, 5)));
            amount.setText(str(m.getValueAt(row, 8)));

            paymentMode.setText(str(m.getValueAt(row, 9)));
            paymentDate.setText(str(m.getValueAt(row, 10)));

            status.setSelectedItem(str(m.getValueAt(row, 7)));
            attended.setText(str(m.getValueAt(row, 11)));

        });

        register.addActionListener(e -> {

            try {

                int sid = Integer.parseInt(studentId.getText().trim()),
                        eid = Integer.parseInt(eventId.getText().trim());

                Integer tid = teamId.getText().trim().isEmpty() ? null : Integer.valueOf(teamId.getText().trim());

                BigDecimal paid = new BigDecimal(amount.getText().trim());

                if (paid.compareTo(BigDecimal.ZERO) < 0)
                    throw new IllegalArgumentException("Amount paid cannot be negative.");

                String sql = "INSERT INTO registration(student_id,event_id,team_id,registration_date,status,amount_paid,payment_mode,payment_date,attended_on) VALUES(?,?,?,?,?,?,?,?,?)";

                try (Connection c = connect(); PreparedStatement s = c.prepareStatement(sql)) {

                    s.setInt(1, sid);
                    s.setInt(2, eid);
                    if (tid == null)
                        s.setNull(3, Types.INTEGER);
                    else
                        s.setInt(3, tid);

                    s.setDate(4, Date.valueOf(LocalDate.now()));
                    s.setString(5, "Registered");
                    s.setBigDecimal(6, paid);

                    nullable(s, 7, paymentMode.getText());
                    setDateOrNull(s, 8, paymentDate.getText());
                    setDateOrNull(s, 9, attended.getText());
                    s.executeUpdate();

                }

                JOptionPane.showMessageDialog(page, "Registration created.");
                load.run();

            } catch (Exception ex) {
                error(page, ex);
            }

        });

        update.addActionListener(e -> {

            if (t.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(page, "Select a registration.");
                return;
            }

            int row = t.convertRowIndexToModel(t.getSelectedRow());
            int id = Integer.parseInt(str(m.getValueAt(row, 0)));

            try {

                BigDecimal paid = new BigDecimal(amount.getText().trim());
                if (paid.compareTo(BigDecimal.ZERO) < 0)
                    throw new IllegalArgumentException("Amount paid cannot be negative.");

                String sql = "UPDATE registration SET status=?,amount_paid=?,payment_mode=?,payment_date=?,attended_on=?,team_id=? WHERE registration_id=?";

                try (Connection c = connect(); PreparedStatement s = c.prepareStatement(sql)) {

                    s.setString(1, str(status.getSelectedItem()));
                    s.setBigDecimal(2, paid);
                    nullable(s, 3, paymentMode.getText());

                    setDateOrNull(s, 4, paymentDate.getText());
                    setDateOrNull(s, 5, attended.getText());

                    if (teamId.getText().trim().isEmpty())
                        s.setNull(6, Types.INTEGER);
                    else
                        s.setInt(6, Integer.parseInt(teamId.getText().trim()));

                    s.setInt(7, id);
                    s.executeUpdate();

                }

                JOptionPane.showMessageDialog(page, "Registration updated.");
                load.run();

            } catch (Exception ex) {
                error(page, ex);
            }

        });

        cancel.addActionListener(e -> {

            if (t.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(page, "Select a registration.");
                return;
            }

            int row = t.convertRowIndexToModel(t.getSelectedRow());
            int id = Integer.parseInt(str(m.getValueAt(row, 0)));

            if (JOptionPane.showConfirmDialog(page,
                    "Delete this registration? Its feedback may need to be deleted first.",

                    "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
                return;

            try (Connection c = connect();
                    PreparedStatement s = c.prepareStatement("DELETE FROM registration WHERE registration_id=?")) {

                s.setInt(1, id);
                s.executeUpdate();
                load.run();

            } catch (Exception ex) {
                error(page, ex);
            }

        });

        refresh.addActionListener(e -> load.run());
        load.run();
        return page;

    }

    static void nullable(PreparedStatement s, int i, String value) throws SQLException {

        if (value == null || value.trim().isEmpty())
            s.setNull(i, Types.VARCHAR);
        else
            s.setString(i, value.trim());

    }

    static void setDateOrNull(PreparedStatement s, int i, String value) throws SQLException {

        if (value == null || value.trim().isEmpty())
            s.setNull(i, Types.DATE);
        else
            s.setDate(i, Date.valueOf(value.trim()));

    }

    // ---------------- REPORTS AND FEEDBACK ----------------

    static JPanel createReportsPage() {

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JTabbedPane tabs = new JTabbedPane();

        DefaultTableModel feedbackModel = model("Feedback ID", "Registration ID", "Rating", "Comments", "Submitted On");

        JTable feedbackTable = table(feedbackModel);

        JTextField regId = new JTextField(), rating = new JTextField(), comments = new JTextField();

        JButton submit = new JButton("Submit Feedback"), refreshFeedback = new JButton("Refresh Feedback");

        JPanel feedbackForm = new JPanel(new GridLayout(0, 4, 5, 5));

        feedbackForm.add(new JLabel("Registration ID*"));
        feedbackForm.add(regId);

        feedbackForm.add(new JLabel("Rating (1-5)*"));
        feedbackForm.add(rating);

        feedbackForm.add(new JLabel("Comments (optional)"));
        feedbackForm.add(comments);

        JPanel feedbackBottom = new JPanel(new BorderLayout());
        feedbackBottom.add(feedbackForm, BorderLayout.CENTER);

        JPanel fbButtons = new JPanel();
        fbButtons.add(submit);
        fbButtons.add(refreshFeedback);
        feedbackBottom.add(fbButtons, BorderLayout.SOUTH);

        JPanel feedbackPage = new JPanel(new BorderLayout(5, 5));
        feedbackPage.add(new JScrollPane(feedbackTable), BorderLayout.CENTER);
        feedbackPage.add(feedbackBottom, BorderLayout.SOUTH);

        Runnable loadFeedback = () -> {

            feedbackModel.setRowCount(0);

            try (Connection c = connect();
                    Statement s = c.createStatement();
                    ResultSet r = s.executeQuery(
                            "SELECT feedback_id,registration_id,rating,comments,submitted_on FROM feedback ORDER BY feedback_id DESC")) {

                while (r.next())
                    feedbackModel.addRow(
                            new Object[] { r.getInt(1), r.getInt(2), r.getInt(3), r.getString(4), r.getDate(5) });

            } catch (Exception ex) {
                error(feedbackPage, ex);
            }

        };

        submit.addActionListener(e -> {

            try {

                int rid = Integer.parseInt(regId.getText().trim()), rate = Integer.parseInt(rating.getText().trim());

                if (rate < 1 || rate > 5)
                    throw new IllegalArgumentException("Rating must be from 1 to 5.");

                String sql = "INSERT INTO feedback(registration_id,rating,comments,submitted_on) VALUES(?,?,?,?)";

                try (Connection c = connect(); PreparedStatement s = c.prepareStatement(sql)) {

                    s.setInt(1, rid);
                    s.setInt(2, rate);
                    nullable(s, 3, comments.getText());
                    s.setDate(4, Date.valueOf(LocalDate.now()));
                    s.executeUpdate();

                }

                JOptionPane.showMessageDialog(feedbackPage, "Feedback submitted.");
                comments.setText("");
                loadFeedback.run();

            } catch (Exception ex) {
                error(feedbackPage, ex);
            }

        });

        refreshFeedback.addActionListener(e -> loadFeedback.run());
        loadFeedback.run();

        DefaultTableModel reportModel = model("Event ID", "Event Title", "Registrations", "Average Rating");

        JTable reportTable = table(reportModel);
        JButton refreshReport = new JButton("Refresh Reports");

        JPanel reportPage = new JPanel(new BorderLayout(5, 5));
        reportPage.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        JPanel reportButtons = new JPanel();
        reportButtons.add(refreshReport);
        reportPage.add(reportButtons, BorderLayout.SOUTH);

        Runnable loadReports = () -> {

            reportModel.setRowCount(0);

            String sql = "SELECT e.event_id,e.title,COUNT(DISTINCT r.registration_id) registrations,ROUND(AVG(f.rating),2) avg_rating FROM event e LEFT JOIN registration r ON r.event_id=e.event_id LEFT JOIN feedback f ON f.registration_id=r.registration_id GROUP BY e.event_id,e.title ORDER BY e.event_id";

            try (Connection c = connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {

                while (r.next())
                    reportModel.addRow(new Object[] { r.getInt(1), r.getString(2), r.getInt(3), r.getObject(4) });

            } catch (Exception ex) {
                error(reportPage, ex);
            }

        };

        refreshReport.addActionListener(e -> loadReports.run());
        loadReports.run();

        tabs.addTab("Feedback", feedbackPage);
        tabs.addTab("Event Reports", reportPage);
        root.add(tabs, BorderLayout.CENTER);

        return root;

    }

}
