import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class MainFrame extends JFrame {
    private ProductManager manager = new ProductManager();

    // Theme
    private Color bgColor        = new Color(245, 245, 243);
    private Color panelColor     = Color.WHITE;
    private Color accentColor    = new Color(30, 30, 30);
    private Color textColor      = new Color(30, 30, 30);
    private Color mutedColor     = new Color(120, 120, 120);
    private Color borderColor    = new Color(220, 220, 215);
    private Color selectionColor = new Color(230, 240, 255);
    private Color sidebarBg      = new Color(24, 24, 26);
    private Color sidebarText    = new Color(180, 180, 180);
    private Color sidebarActive  = Color.WHITE;

    // Stats labels (shared across dashboard + topbar)
    private JLabel statTotal = new JLabel("0");
    private JLabel statStock = new JLabel("0");
    private JLabel statValue = new JLabel("₹0");

    // Dashboard big cards
    private JLabel dashTotal = new JLabel("0");
    private JLabel dashStock = new JLabel("0");
    private JLabel dashValue = new JLabel("₹0");

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField = new JTextField(15);
    private JComboBox<String> filterBox = new JComboBox<>(
        new String[]{"All","Electronics","Clothing","Food","Furniture","Books","Other"});

    private List<String> recentActivity = new ArrayList<>();
    private JPanel activityListPanel    = new JPanel();
    private JPanel alertListPanel       = new JPanel();
    private JPanel alertListPanel2      = new JPanel();

    private String activeNav = "Dashboard";
    private Map<String, JButton> navButtons = new LinkedHashMap<>();
    private JPanel mainContent = new JPanel(new CardLayout());
    private JLabel topBarTitle = new JLabel("Dashboard");

    private String[] salesDays = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};

    private int[] getSalesData() {
        return manager.getWeeklySales();
    }

    public MainFrame() {
        setTitle("Product Management System");
        setSize(1150, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        addActivity("System started");
        buildUI();
        // Start on Dashboard
        navigate("Dashboard");
        setVisible(true);
    }

    private void buildUI() {
        getContentPane().removeAll();
        getContentPane().setBackground(bgColor);
        add(buildSidebar(),   BorderLayout.WEST);
        add(buildMainArea(),  BorderLayout.CENTER);
        revalidate();
        repaint();
        refreshAll();
    }

    private void refreshAll() {
        refreshTable();
        refreshDashStats();
        refreshAlerts();
        refreshActivityUI();
    }

    // ── SIDEBAR ──────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel s = new JPanel();
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setBackground(sidebarBg);
        s.setPreferredSize(new Dimension(210, 0));

        // Logo area
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 20));
        logo.setBackground(sidebarBg);
        logo.setMaximumSize(new Dimension(210, 70));
        JLabel logoIcon = new JLabel("📦");
        logoIcon.setFont(new Font("SansSerif", Font.PLAIN, 26));
        JPanel logoText = new JPanel(new BorderLayout());
        logoText.setOpaque(false);
        JLabel logoMain = new JLabel("PMS");
        logoMain.setFont(new Font("SansSerif", Font.BOLD, 18));
        logoMain.setForeground(Color.WHITE);
        JLabel logoSub = new JLabel("Product Manager");
        logoSub.setFont(new Font("SansSerif", Font.PLAIN, 10));
        logoSub.setForeground(new Color(100,100,105));
        logoText.add(logoMain, BorderLayout.CENTER);
        logoText.add(logoSub,  BorderLayout.SOUTH);
        logo.add(logoIcon);
        logo.add(logoText);
        s.add(logo);
        s.add(makeSep());

        // Nav section label
        s.add(sidebarSectionLabel("MENU"));

        String[][] nav = {
            {"Dashboard","🏠"},
            {"Products","📦"},
            {"Alerts","🔔"},
            {"Activity","📋"},
        };
        for (String[] n : nav) {
            JButton b = makeNavBtn(n[1], n[0]);
            navButtons.put(n[0], b);
            s.add(b);
        }

        s.add(Box.createRigidArea(new Dimension(0,16)));
        s.add(makeSep());
        s.add(sidebarSectionLabel("SYSTEM"));

        JButton settBtn = makeNavBtn("⚙", "Settings");
        navButtons.put("Settings", settBtn);
        s.add(settBtn);

        s.add(Box.createVerticalGlue());
        s.add(makeSep());

        JLabel ver = new JLabel("  OOP Project  •  v1.0");
        ver.setFont(new Font("SansSerif", Font.PLAIN, 10));
        ver.setForeground(new Color(70,70,75));
        ver.setBorder(BorderFactory.createEmptyBorder(10,14,14,0));
        s.add(ver);
        return s;
    }

    private JLabel sidebarSectionLabel(String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(new Font("SansSerif", Font.BOLD, 10));
        l.setForeground(new Color(80,80,85));
        l.setBorder(BorderFactory.createEmptyBorder(12,6,4,0));
        l.setMaximumSize(new Dimension(210,28));
        return l;
    }

    private JButton makeNavBtn(String icon, String page) {
        boolean active = page.equals(activeNav);
        JButton b = new JButton(icon + "   " + page);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setForeground(active ? sidebarActive : sidebarText);
        b.setBackground(active ? new Color(45,45,50) : sidebarBg);
        b.setBorder(BorderFactory.createEmptyBorder(11,20,11,20));
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(210,44));
        b.setMinimumSize(new Dimension(210,44));
        b.setPreferredSize(new Dimension(210,44));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> navigate(page));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!page.equals(activeNav)) b.setBackground(new Color(38,38,42));
            }
            public void mouseExited(MouseEvent e) {
                if (!page.equals(activeNav)) b.setBackground(sidebarBg);
            }
        });
        return b;
    }

    private JSeparator makeSep() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(42,42,46));
        s.setBackground(new Color(42,42,46));
        s.setMaximumSize(new Dimension(210,1));
        return s;
    }

    private void navigate(String page) {
        activeNav = page;
        topBarTitle.setText(page);
        navButtons.forEach((k,v) -> {
            boolean a = k.equals(page);
            v.setForeground(a ? sidebarActive : sidebarText);
            v.setBackground(a ? new Color(45,45,50) : sidebarBg);
        });
        CardLayout cl = (CardLayout) mainContent.getLayout();
        cl.show(mainContent, page);
        refreshAll();
    }

    // ── MAIN AREA ────────────────────────────────────────────────
    private JPanel buildMainArea() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(bgColor);
        area.add(buildTopBar(), BorderLayout.NORTH);

        mainContent.setBackground(bgColor);
        mainContent.add(buildDashboard(),    "Dashboard");
        mainContent.add(buildProductsPage(), "Products");
        mainContent.add(buildAlertsPage(),   "Alerts");
        mainContent.add(buildActivityPage(), "Activity");
        mainContent.add(buildSettingsPage(), "Settings");
        area.add(mainContent, BorderLayout.CENTER);
        return area;
    }

    // ── TOP BAR ──────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(accentColor);
        bar.setBorder(BorderFactory.createEmptyBorder(13,20,13,20));

        topBarTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        topBarTitle.setForeground(Color.WHITE);
        bar.add(topBarTitle, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        right.setOpaque(false);
        right.add(topChip("Products", statTotal));
        right.add(topChip("Stock",    statStock));
        right.add(topChip("Value",    statValue));
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel topChip(String lbl, JLabel val) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
        p.setOpaque(false);
        JLabel l = new JLabel(lbl+":");
        l.setFont(new Font("SansSerif",Font.PLAIN,12));
        l.setForeground(new Color(170,170,170));
        val.setFont(new Font("SansSerif",Font.BOLD,14));
        val.setForeground(Color.WHITE);
        p.add(l); p.add(val);
        return p;
    }

    // ── DASHBOARD ────────────────────────────────────────────────
    private JPanel buildDashboard() {
        JPanel page = new JPanel(new BorderLayout(14,14));
        page.setBackground(bgColor);
        page.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));

        // Big summary cards
        JPanel cards = new JPanel(new GridLayout(1,3,14,0));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JPanel c1 = bigStatCard("Total Products", dashTotal, "📦",
            new Color(255,248,230), new Color(180,110,0));
        JPanel c2 = bigStatCard("Total Stock",    dashStock, "🏷",
            new Color(230,248,235), new Color(30,120,70));
        JPanel c3 = bigStatCard("Inventory Value",dashValue, "💰",
            new Color(230,238,255), new Color(30,70,180));
        cards.add(c1); cards.add(c2); cards.add(c3);
        page.add(cards, BorderLayout.NORTH);

        // Middle: chart + activity
        JPanel middle = new JPanel(new GridLayout(1,1,14,0));
        middle.setOpaque(false);
        middle.add(buildSalesChartCard());
        //middle.add(buildActivityCard());
        page.add(middle, BorderLayout.CENTER);

        // Bottom: alerts
        JPanel alertWrap = sectionCard("🔔  Low Stock Alerts");
        alertListPanel.setLayout(new BoxLayout(alertListPanel, BoxLayout.Y_AXIS));
        alertListPanel.setBackground(panelColor);
        alertWrap.add(alertListPanel, BorderLayout.CENTER);
        page.add(alertWrap, BorderLayout.SOUTH);

        return page;
    }

    private JPanel bigStatCard(String label, JLabel valLbl, String icon,
                                Color bg, Color fg) {
        JPanel c = new JPanel(new BorderLayout(12,0));
        c.setBackground(bg);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(fg.getRed(),
                fg.getGreen(),fg.getBlue(),60)),
            BorderFactory.createEmptyBorder(18,20,18,20)));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("SansSerif",Font.PLAIN,32));
        iconLbl.setVerticalAlignment(SwingConstants.CENTER);

        JPanel right = new JPanel(new BorderLayout(0,4));
        right.setOpaque(false);
        valLbl.setFont(new Font("SansSerif",Font.BOLD,28));
        valLbl.setForeground(fg);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif",Font.PLAIN,12));
        lbl.setForeground(new Color(fg.getRed(),fg.getGreen(),fg.getBlue(),160));
        right.add(valLbl, BorderLayout.CENTER);
        right.add(lbl,    BorderLayout.SOUTH);

        c.add(iconLbl, BorderLayout.WEST);
        c.add(right,   BorderLayout.CENTER);
        return c;
    }

    private void refreshDashStats() {
        int total = manager.getTotalProducts();
        int stock = manager.getTotalStock();
        double val = manager.getTotalValue();
        dashTotal.setText(String.valueOf(total));
        dashStock.setText(String.valueOf(stock));
        dashValue.setText(String.format("₹%.0f", val));
        statTotal.setText(String.valueOf(total));
        statStock.setText(String.valueOf(stock));
        statValue.setText(String.format("₹%.0f", val));
    }

    // ── SALES CHART ──────────────────────────────────────────────
    private JPanel buildSalesChartCard() {
        JPanel wrap = sectionCard("📈  Sales Over Time — Last 7 Days");
        wrap.add(new SalesChartPanel(), BorderLayout.CENTER);
        return wrap;
    }

    class SalesChartPanel extends JPanel {
        SalesChartPanel() {
            setBackground(panelColor);
            setPreferredSize(new Dimension(0,200));
        }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight();
            int pL=42,pB=28,pT=24,pR=16;
            int cW=w-pL-pR, cH=h-pB-pT;
            int[] salesData = getSalesData();
            int max = Arrays.stream(salesData).max().orElse(1);
            int n=salesData.length, bW=cW/n;

            // Grid
            for (int i=0;i<=4;i++) {
                int y=pT+(cH*i/4);
                g2.setColor(new Color(235,235,232));
                g2.setStroke(new BasicStroke(0.8f,BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER,10,new float[]{4},0));
                g2.drawLine(pL,y,w-pR,y);
                g2.setColor(mutedColor);
                g2.setFont(new Font("SansSerif",Font.PLAIN,9));
                g2.drawString(String.valueOf(max-(max*i/4)),2,y+4);
            }

            // Bars
            for (int i=0;i<n;i++) {
                int bH=(int)((double)salesData[i]/max*cH);
                int x=pL+i*bW+bW/6;
                int y=pT+cH-bH;
                int bw=bW*2/3;

                // Shadow feel
                g2.setColor(new Color(accentColor.getRed(),
                    accentColor.getGreen(),accentColor.getBlue(),30));
                g2.fillRoundRect(x+2,y+3,bw,bH,5,5);

                // Bar
                g2.setColor(accentColor);
                g2.setStroke(new BasicStroke(1));
                g2.fillRoundRect(x,y,bw,bH,5,5);

                // Value
                g2.setColor(textColor);
                g2.setFont(new Font("SansSerif",Font.BOLD,10));
                String val=String.valueOf(salesData[i]);
                int sw=g2.getFontMetrics().stringWidth(val);
                g2.drawString(val,x+bw/2-sw/2,y-5);

                // Day
                g2.setColor(mutedColor);
                g2.setFont(new Font("SansSerif",Font.PLAIN,10));
                sw=g2.getFontMetrics().stringWidth(salesDays[i]);
                g2.drawString(salesDays[i],x+bw/2-sw/2,h-6);
            }
        }
    }

    // ── ACTIVITY CARD ────────────────────────────────────────────
    private JPanel buildActivityCard() {
        activityListPanel.setLayout(new BoxLayout(activityListPanel,BoxLayout.Y_AXIS));
        activityListPanel.setBackground(panelColor);
        JPanel wrap = sectionCard("📋  Recent Activity");
        JScrollPane sc = new JScrollPane(activityListPanel);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.getViewport().setBackground(panelColor);
        sc.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        wrap.add(sc, BorderLayout.CENTER);
        return wrap;
    }

    private void addActivity(String msg) {
        String time = new java.text.SimpleDateFormat("HH:mm:ss")
                          .format(new Date());
        recentActivity.add("[" + time + "]  " + msg);
        refreshActivityUI();
    }

    private void refreshActivityUI() {
        activityListPanel.removeAll();
        int size = recentActivity.size();
        int start = Math.max(0, size-10);
        for (int i = size-1; i >= start; i--) {
            String a = recentActivity.get(i);
            JPanel row = new JPanel(new BorderLayout(8,0));
            row.setBackground((size-1-i)%2==0 ? panelColor : new Color(248,248,246));
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,3,0,0,accentColor),
                BorderFactory.createEmptyBorder(8,10,8,10)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));

            JLabel lbl = new JLabel(a);
            lbl.setFont(new Font("SansSerif",Font.PLAIN,12));
            lbl.setForeground(textColor);
            row.add(lbl, BorderLayout.CENTER);
            activityListPanel.add(row);
            activityListPanel.add(Box.createRigidArea(new Dimension(0,2)));
        }
        activityListPanel.revalidate();
        activityListPanel.repaint();
    }

    // ── ALERTS ───────────────────────────────────────────────────
    private void refreshAlerts() {
        refreshAlertPanel(alertListPanel);
        refreshAlertPanel(alertListPanel2);
    }

    private void refreshAlertPanel(JPanel panel) {
        if (panel == null) return;
        panel.removeAll();
        List<Product> low = manager.search("","All").stream()
            .filter(p -> p.getStock()<=5).toList();

        if (low.isEmpty()) {
            JLabel ok = new JLabel("  ✅  All products are well stocked!");
            ok.setFont(new Font("SansSerif",Font.PLAIN,13));
            ok.setForeground(new Color(30,140,70));
            ok.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            panel.add(ok);
        } else {
            for (Product p : low) {
                boolean out = p.getStock()==0;
                JPanel row = new JPanel(new BorderLayout(10,0));
                row.setBackground(out ? new Color(255,238,238) : new Color(255,250,230));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
                row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,4,0,0,
                        out ? new Color(210,40,40) : new Color(210,140,0)),
                    BorderFactory.createEmptyBorder(8,12,8,12)));

                JLabel icon = new JLabel(out ? "🔴" : "🟡");
                icon.setFont(new Font("SansSerif",Font.PLAIN,14));

                JLabel info = new JLabel(p.getName()
                    + "  —  Stock: " + p.getStock()
                    + (out ? "  ⚠ OUT OF STOCK" : "  ⚠ LOW STOCK"));
                info.setFont(new Font("SansSerif",Font.PLAIN,12));
                info.setForeground(out ? new Color(160,20,20) : new Color(140,80,0));

                row.add(icon, BorderLayout.WEST);
                row.add(info, BorderLayout.CENTER);
                panel.add(row);
                panel.add(Box.createRigidArea(new Dimension(0,3)));
            }
        }
        panel.revalidate();
        panel.repaint();
    }

    // ── PRODUCTS PAGE ────────────────────────────────────────────
    private JPanel buildProductsPage() {
        JPanel page = new JPanel(new BorderLayout(0,12));
        page.setBackground(bgColor);
        page.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        searchRow.setBackground(bgColor);
        JLabel sl = new JLabel("Search:");
        sl.setForeground(mutedColor);
        searchRow.add(sl);
        searchField.setPreferredSize(new Dimension(180,32));
        searchField.setFont(new Font("SansSerif",Font.PLAIN,13));
        searchRow.add(searchField);
        JLabel cl = new JLabel("Category:");
        cl.setForeground(mutedColor);
        searchRow.add(cl);
        filterBox.setPreferredSize(new Dimension(130,32));
        searchRow.add(filterBox);
        JButton sb = styledBtn("Search", accentColor, Color.WHITE);
        sb.addActionListener(e -> refreshTable());
        searchRow.add(sb);
        page.add(searchRow, BorderLayout.NORTH);

        String[] cols = {"#","Name","Category","Price","Stock","Status"};
        tableModel = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(tableModel) {
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col);
                if (!isRowSelected(row))
                    c.setBackground(row%2==0?panelColor:new Color(250,250,248));
                return c;
            }
        };
        table.setRowHeight(34);
        table.setFont(new Font("SansSerif",Font.PLAIN,13));
        table.setGridColor(borderColor);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(selectionColor);
        table.setSelectionForeground(textColor);
        table.setIntercellSpacing(new Dimension(0,1));

        JTableHeader h = table.getTableHeader();
        h.setFont(new Font("SansSerif",Font.BOLD,12));
        h.setBackground(new Color(240,240,238));
        h.setForeground(mutedColor);
        h.setReorderingAllowed(false);

        table.getColumnModel().getColumn(5).setCellRenderer(
            new DefaultTableCellRenderer(){
                public Component getTableCellRendererComponent(JTable t,Object val,
                        boolean sel,boolean foc,int row,int col){
                    JLabel l=(JLabel)super.getTableCellRendererComponent(
                        t,val,sel,foc,row,col);
                    String s=val.toString();
                    l.setForeground(s.equals("In Stock")  ?new Color(34,139,34)
                                   :s.equals("Low Stock")?new Color(200,100,0)
                                   :new Color(180,30,30));
                    l.setFont(new Font("SansSerif",Font.BOLD,12));
                    return l;
                }
            });

        JScrollPane sc = new JScrollPane(table);
        sc.setBorder(BorderFactory.createLineBorder(borderColor));
        sc.getViewport().setBackground(panelColor);
        page.add(sc, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        btnRow.setBackground(bgColor);
        JButton addBtn    = styledBtn("+ Add Product", accentColor, Color.WHITE);
        JButton editBtn   = styledBtn("✏  Edit",   panelColor, textColor);
        JButton deleteBtn = styledBtn("🗑  Delete", panelColor, new Color(180,30,30));
        JButton sellBtn = styledBtn("💸 Sell", panelColor, new Color(30,120,70));
        addBtn.addActionListener(e    -> addProduct());
        editBtn.addActionListener(e   -> editProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        sellBtn.addActionListener(e -> sellProduct());
        btnRow.add(deleteBtn);
        btnRow.add(editBtn);
        btnRow.add(sellBtn);
        btnRow.add(addBtn);
        page.add(btnRow, BorderLayout.SOUTH);
        return page;
    }

    // ── ALERTS PAGE ──────────────────────────────────────────────
    private JPanel buildAlertsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(bgColor);
        page.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        alertListPanel2 = new JPanel();
        alertListPanel2.setLayout(new BoxLayout(alertListPanel2,BoxLayout.Y_AXIS));
        alertListPanel2.setBackground(panelColor);
        JPanel wrap = sectionCard("🔔  Stock Alerts — All Products");
        JScrollPane sc = new JScrollPane(alertListPanel2);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.getViewport().setBackground(panelColor);
        wrap.add(sc, BorderLayout.CENTER);
        page.add(wrap, BorderLayout.CENTER);
        return page;
    }

    // ── ACTIVITY PAGE ────────────────────────────────────────────
    private JPanel buildActivityPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(bgColor);
        page.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        JPanel wrap = sectionCard("📋  Full Activity Log");
        JScrollPane sc = new JScrollPane(activityListPanel);
        sc.setBorder(BorderFactory.createEmptyBorder());
        sc.getViewport().setBackground(panelColor);
        wrap.add(sc, BorderLayout.CENTER);
        page.add(wrap, BorderLayout.CENTER);
        return page;
    }

    // ── SETTINGS PAGE ────────────────────────────────────────────
    private JPanel buildSettingsPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(bgColor);
        page.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        JPanel wrap = sectionCard("⚙  Appearance Settings");
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner,BoxLayout.Y_AXIS));
        inner.setBackground(panelColor);

        JLabel lbl = new JLabel("Select Theme:");
        lbl.setFont(new Font("SansSerif",Font.PLAIN,13));
        lbl.setForeground(textColor);
        lbl.setBorder(BorderFactory.createEmptyBorder(8,0,8,0));
        lbl.setAlignmentX(LEFT_ALIGNMENT);

        String[] themes={"Light (Default)","Dark","Blue","Green","Purple"};
        JComboBox<String> themeBox=new JComboBox<>(themes);
        themeBox.setFont(new Font("SansSerif",Font.PLAIN,13));
        themeBox.setMaximumSize(new Dimension(240,34));
        themeBox.setAlignmentX(LEFT_ALIGNMENT);

        JButton applyBtn=styledBtn("Apply Theme",accentColor,Color.WHITE);
        applyBtn.setAlignmentX(LEFT_ALIGNMENT);
        applyBtn.addActionListener(e -> {
            applyTheme(themeBox.getSelectedIndex());
            addActivity("Theme changed: "+themes[themeBox.getSelectedIndex()]);
        });

        inner.add(lbl);
        inner.add(themeBox);
        inner.add(Box.createRigidArea(new Dimension(0,12)));
        inner.add(applyBtn);
        wrap.add(inner,BorderLayout.CENTER);
        page.add(wrap,BorderLayout.NORTH);
        return page;
    }

    // ── CRUD ─────────────────────────────────────────────────────
    private void addProduct() {
        ProductForm form = new ProductForm(this,"Add Product",null);
        form.setVisible(true);
        if (form.isConfirmed()) {
            manager.addProduct(form.getProductName(),form.getCategory(),
                               form.getPrice(),form.getStock());
            addActivity("Added: "+form.getProductName());
            refreshAll();
        }
    }
    private void sellProduct() {
    if (table == null || table.getSelectedRow() < 0) {
        JOptionPane.showMessageDialog(this, "Select a product first.");
        return;
    }

    Product p = manager.getById(getSelectedId());

    String input = JOptionPane.showInputDialog(this, "Enter quantity to sell:");
    if (input == null) return;

    try {
        int qty = Integer.parseInt(input);

        if (qty <= 0 || qty > p.getStock()) {
            JOptionPane.showMessageDialog(this, "Invalid quantity.");
            return;
        }

        p.setStock(p.getStock() - qty);

        // 🔥 THIS LINE MAKES CHART UPDATE
        manager.recordSale(qty);

        addActivity("Sold " + qty + " of " + p.getName());

        refreshAll();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Invalid input.");
    }
}

    private void editProduct() {
        if (table==null||table.getSelectedRow()<0){
            JOptionPane.showMessageDialog(this,"Select a product first."); return;}
        Product p=manager.getById(getSelectedId());
        ProductForm form=new ProductForm(this,"Edit Product",p);
        form.setVisible(true);
        if (form.isConfirmed()){
            p.setName(form.getProductName()); p.setCategory(form.getCategory());
            p.setPrice(form.getPrice());      p.setStock(form.getStock());
            addActivity("Edited: "+p.getName());
            refreshAll();
        }
    }

    private void deleteProduct() {
        if (table==null||table.getSelectedRow()<0){
            JOptionPane.showMessageDialog(this,"Select a product first."); return;}
        int c=JOptionPane.showConfirmDialog(this,"Delete this product?",
            "Confirm",JOptionPane.YES_NO_OPTION);
        if (c==JOptionPane.YES_OPTION){
            Product p=manager.getById(getSelectedId());
            addActivity("Deleted: "+p.getName());
            manager.deleteProduct(getSelectedId());
            refreshAll();
        }
    }

    private int getSelectedId(){
        List<Product> r=manager.search(searchField.getText(),
            (String)filterBox.getSelectedItem());
        return r.get(table.getSelectedRow()).getId();
    }

    private void refreshTable(){
        if (tableModel==null) return;
        tableModel.setRowCount(0);
        List<Product> r=manager.search(searchField.getText(),
            (String)filterBox.getSelectedItem());
        for (int i=0;i<r.size();i++) tableModel.addRow(r.get(i).toTableRow(i+1));
    }

    // ── THEME ────────────────────────────────────────────────────
    private void applyTheme(int idx) {
        switch(idx){
            case 0->{bgColor=new Color(245,245,243);panelColor=Color.WHITE;
                accentColor=new Color(30,30,30);textColor=new Color(30,30,30);
                mutedColor=new Color(120,120,120);borderColor=new Color(220,220,215);
                selectionColor=new Color(230,240,255);sidebarBg=new Color(24,24,26);}
            case 1->{bgColor=new Color(28,28,30);panelColor=new Color(44,44,46);
                accentColor=new Color(58,58,60);textColor=new Color(230,230,230);
                mutedColor=new Color(160,160,160);borderColor=new Color(60,60,62);
                selectionColor=new Color(60,80,100);sidebarBg=new Color(18,18,20);}
            case 2->{bgColor=new Color(235,242,255);panelColor=Color.WHITE;
                accentColor=new Color(25,80,180);textColor=new Color(20,40,80);
                mutedColor=new Color(100,130,180);borderColor=new Color(190,210,240);
                selectionColor=new Color(200,220,255);sidebarBg=new Color(15,40,100);}
            case 3->{bgColor=new Color(236,245,236);panelColor=Color.WHITE;
                accentColor=new Color(30,110,60);textColor=new Color(20,60,30);
                mutedColor=new Color(80,140,90);borderColor=new Color(180,220,185);
                selectionColor=new Color(200,240,205);sidebarBg=new Color(15,60,30);}
            case 4->{bgColor=new Color(242,238,252);panelColor=Color.WHITE;
                accentColor=new Color(90,50,160);textColor=new Color(50,20,100);
                mutedColor=new Color(130,100,180);borderColor=new Color(210,195,240);
                selectionColor=new Color(225,210,255);sidebarBg=new Color(40,20,80);}
        }
        buildUI();
        navigate("Dashboard");
    }

    // ── HELPERS ──────────────────────────────────────────────────
    private JPanel sectionCard(String title) {
        JPanel c=new JPanel(new BorderLayout(0,10));
        c.setBackground(panelColor);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor),
            BorderFactory.createEmptyBorder(14,14,14,14)));
        JLabel t=new JLabel(title);
        t.setFont(new Font("SansSerif",Font.BOLD,13));
        t.setForeground(textColor);
        t.setBorder(BorderFactory.createEmptyBorder(0,0,8,0));
        c.add(t,BorderLayout.NORTH);
        return c;
    }

    private JButton styledBtn(String text,Color bg,Color fg){
        JButton b=new JButton(text);
        b.setBackground(bg); b.setForeground(fg);
        b.setFont(new Font("SansSerif",Font.PLAIN,13));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor),
            BorderFactory.createEmptyBorder(7,16,7,16)));
        return b;
    }
}