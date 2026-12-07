package restaurant;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RestaurantAppGui extends JFrame {
    private static final Color BG_DARK = new Color(15, 23, 42);
    private static final Color BG_SURFACE = new Color(30, 41, 59);
    private static final Color BG_ELEVATED = new Color(51, 65, 85);
    private static final Color BORDER_SUBTLE = new Color(71, 85, 105);

    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);

    private static final Color ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color ACCENT_EMERALD = new Color(16, 185, 129);
    private static final Color ACCENT_RED = new Color(239, 68, 68);
    private static final Color ACCENT_AMBER = new Color(245, 158, 11);

    private static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 18);
    private static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 12);
    private static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    private final RestaurantCatalogService catalogService = new RestaurantCatalogService();
    private final OrderRepository orderRepository = new OrderRepository();
    private final UserRepository userRepository = new UserRepository();

    private final DefaultTableModel menuTableModel;
    private final DefaultTableModel ordersTableModel;
    private final JTextArea logArea = new JTextArea(10, 60);

    private final JLabel statsMenuLabel = new JLabel();
    private final JLabel statsOrdersLabel = new JLabel();
    private final JLabel statsWorkerLabel = new JLabel("Кухня: LIVE");

    private final List<Order> createdOrders = new ArrayList<>();
    private final List<Table> tables = new ArrayList<>();
    private KitchenStatusWorker kitchenWorker;
    private Thread kitchenThread;
    private int orderCounter = 100;

    public RestaurantAppGui() {
        super("Система ресторана — Tema17");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 680);
        setMinimumSize(new Dimension(920, 580));
        setLocationRelativeTo(null);

        try {
            tables.add(new Table(1, 2));
            tables.add(new Table(2, 4));
            tables.add(new Table(3, 6));
        } catch (RestaurantException e) {
            showError("Ошибка инициализации столов: " + e.getMessage());
        }

        menuTableModel = new DefaultTableModel(new Object[]{"ID", "Название", "Цена (тг)", "Доступно"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ordersTableModel = new DefaultTableModel(
                new Object[]{"Код заказа", "Стол", "Гость", "Официант", "Статус", "Сумма (тг)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        root.add(buildHeaderPanel(), BorderLayout.NORTH);

        JTabbedPane tabs = createDarkTabbedPane();
        tabs.addTab("  Меню и Factory  ", buildMenuPanel());
        tabs.addTab("  Заказы и CRUD  ", buildOrdersCrudPanel());
        tabs.addTab("  БД и Поток кухни  ", buildDbAndThreadPanel());

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        refreshMenuTable();
        refreshOrdersTable();
        updateStats();
        startBackgroundWorker();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (kitchenWorker != null) {
                    kitchenWorker.stopWorker();
                }
                if (kitchenThread != null) {
                    kitchenThread.interrupt();
                }
            }
        });
    }

    private JTabbedPane createDarkTabbedPane() {
        JTabbedPane pane = new JTabbedPane();
        pane.setFont(FONT_BOLD);
        pane.setBackground(BG_SURFACE);
        pane.setForeground(TEXT_PRIMARY);
        pane.setOpaque(true);
        return pane;
    }

    private JPanel buildHeaderPanel() {
        JPanel header = createCardPanel(new BorderLayout(12, 4));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("RESTAURANT STUDIO // DASHBOARD");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("PostgreSQL • Set, Map, List • Factory & Strategy • Kitchen Thread");
        subtitle.setFont(FONT_SUBTITLE);
        subtitle.setForeground(TEXT_SECONDARY);

        titles.add(title);
        titles.add(Box.createVerticalStrut(2));
        titles.add(subtitle);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        badges.setOpaque(false);
        badges.add(createBadge(statsMenuLabel, ACCENT_BLUE));
        badges.add(createBadge(statsOrdersLabel, ACCENT_EMERALD));
        badges.add(createBadge(statsWorkerLabel, ACCENT_AMBER));

        header.add(titles, BorderLayout.WEST);
        header.add(badges, BorderLayout.EAST);
        return header;
    }

    private JPanel createBadge(JLabel label, Color accent) {
        label.setFont(FONT_BOLD);
        label.setForeground(TEXT_PRIMARY);
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        badge.setBackground(BG_ELEVATED);
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1, true),
                new EmptyBorder(3, 10, 3, 10)
        ));
        badge.add(label);
        return badge;
    }

    private JPanel buildMenuPanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setOpaque(false);
        container.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel tableCard = createCardPanel(new BorderLayout(8, 8));
        JLabel sectionTitle = new JLabel("Каталог блюд и напитков (Map + Set)");
        sectionTitle.setFont(FONT_BOLD);
        sectionTitle.setForeground(TEXT_PRIMARY);
        tableCard.add(sectionTitle, BorderLayout.NORTH);

        JTable table = new JTable(menuTableModel);
        styleDarkTable(table);
        tableCard.add(createDarkScrollPane(table), BorderLayout.CENTER);

        JPanel addCard = createCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JTextField idField = createDarkField("M-6", 6);
        JTextField nameField = createDarkField("Паста Карбонара", 18);
        JTextField priceField = createDarkField("2600", 8);
        JButton addBtn = createDarkButton("+ Добавить (Factory)", ACCENT_BLUE);

        addBtn.addActionListener(e -> {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                if (id.isEmpty() || name.isEmpty() || price <= 0) {
                    throw new RestaurantException("Проверь ID, название и цену.");
                }
                if (catalogService.isItemNameTaken(name)) {
                    throw new RestaurantException("Позиция с таким названием уже есть в Set.");
                }
                MenuItemFactory factory = new MenuItemFactory();
                catalogService.addMenuItem(factory.createDish(id, name, price, true, 15, false));
                refreshMenuTable();
                updateStats();
                appendLog("[MENU] Добавлена позиция: " + name + " (" + price + " тг)");
            } catch (NumberFormatException ex) {
                showError("Цена должна быть числом.");
            } catch (RestaurantException ex) {
                showError(ex.getMessage());
            }
        });

        addCard.add(createDarkLabel("ID:"));
        addCard.add(idField);
        addCard.add(createDarkLabel("Название:"));
        addCard.add(nameField);
        addCard.add(createDarkLabel("Цена (тг):"));
        addCard.add(priceField);
        addCard.add(addBtn);

        container.add(tableCard, BorderLayout.CENTER);
        container.add(addCard, BorderLayout.SOUTH);
        return container;
    }

    private JPanel buildOrdersCrudPanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setOpaque(false);
        container.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel createCard = createCardPanel(new GridLayout(2, 1, 6, 8));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row1.setOpaque(false);
        row2.setOpaque(false);

        JComboBox<Integer> tableBox = createDarkCombo(new Integer[]{1, 2, 3});
        JComboBox<MenuItem> itemBox = createDarkCombo(catalogService.getAllMenuItems().toArray(new MenuItem[0]));
        itemBox.setPreferredSize(new Dimension(280, 28));

        JComboBox<String> payBox = createDarkCombo(new String[]{"Карта", "Наличные"});
        JButton createBtn = createDarkButton("CREATE  Создать заказ", ACCENT_EMERALD);

        row1.add(createDarkLabel("Стол:"));
        row1.add(tableBox);
        row1.add(createDarkLabel("Позиция:"));
        row1.add(itemBox);

        row2.add(createDarkLabel("Оплата:"));
        row2.add(payBox);
        row2.add(createBtn);

        createCard.add(row1);
        createCard.add(row2);

        JPanel tableCard = createCardPanel(new BorderLayout(8, 8));
        JLabel tableTitle = new JLabel("READ // Активные и оформленные заказы");
        tableTitle.setFont(FONT_BOLD);
        tableTitle.setForeground(TEXT_PRIMARY);

        JTable ordersTable = new JTable(ordersTableModel);
        styleDarkTable(ordersTable);

        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(createDarkScrollPane(ordersTable), BorderLayout.CENTER);

        JPanel actionsCard = createCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton payBtn = createDarkButton("UPDATE  Оплатить (Strategy)", ACCENT_BLUE);
        JButton cleanupBtn = createDarkButton("ITERATOR  Убрать закрытые", BG_ELEVATED);
        JButton deleteDbBtn = createDarkButton("DELETE  Удалить из БД", ACCENT_RED);

        createBtn.addActionListener(e -> {
            try {
                Integer selectedTableNum = (Integer) tableBox.getSelectedItem();
                int tableNum = selectedTableNum != null ? selectedTableNum : 1;
                MenuItem selectedItem = (MenuItem) itemBox.getSelectedItem();
                if (selectedItem == null) {
                    throw new RestaurantException("Не выбрана позиция меню.");
                }

                Table chosenTable = tables.stream()
                        .filter(t -> t.getNumber() == tableNum)
                        .findFirst()
                        .orElseThrow(() -> new RestaurantException("Стол не найден."));

                User guestUser = userRepository.findByUsername("guest1");
                if (guestUser == null) {
                    guestUser = new Customer("U-0", "guest1", "", "Гость зала", "");
                }

                User waiterUser = userRepository.findByUsername("waiter1");
                Waiter waiter = (waiterUser instanceof Waiter w)
                        ? w
                        : new Waiter("W-0", "waiter1", "", "Дежурный официант");

                String code = "ORD-" + (++orderCounter);
                Order order = new Order(code, guestUser, waiter, chosenTable);
                order.addItem(selectedItem, 1);

                createdOrders.add(order);
                catalogService.addActiveOrder(order);
                refreshOrdersTable();
                updateStats();

                if (!"U-0".equals(guestUser.getId()) && !"W-0".equals(waiter.getId())) {
                    int guestId = Integer.parseInt(guestUser.getId().replace("U-", ""));
                    int waiterId = Integer.parseInt(waiter.getId().replace("W-", "").replace("U-", ""));
                    orderRepository.saveOrder(order, guestId, waiterId);
                    appendLog("[CREATE] Заказ " + code + " сохранён в PostgreSQL.");
                } else {
                    appendLog("[CREATE] Заказ " + code + " создан в памяти (добавь guest1 и waiter1 в users для записи в БД).");
                }
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        payBtn.addActionListener(e -> {
            int idx = ordersTable.getSelectedRow();
            if (idx < 0 || idx >= createdOrders.size()) {
                showError("Выбери заказ в таблице.");
                return;
            }
            Order order = createdOrders.get(idx);
            PaymentStrategy strategy = "Карта".equals(payBox.getSelectedItem())
                    ? new CardPaymentStrategy("** 4821")
                    : new CashPaymentStrategy();
            try {
                String receipt = strategy.processPayment(order);
                order.setStatus(Order.Status.PAID);
                orderRepository.updateOrderStatus(order.getOrderId(), Order.Status.PAID);
                refreshOrdersTable();
                updateStats();
                appendLog("[UPDATE] " + receipt);
            } catch (RestaurantException ex) {
                showError(ex.getMessage());
            }
        });

        cleanupBtn.addActionListener(e -> {
            int removed = catalogService.removeFinishedOrdersUsingIterator();
            updateStats();
            appendLog("[ITERATOR] Удалено завершённых заказов: " + removed);
        });

        deleteDbBtn.addActionListener(e -> {
            int idx = ordersTable.getSelectedRow();
            if (idx < 0 || idx >= createdOrders.size()) {
                showError("Выбери заказ в таблице для удаления.");
                return;
            }
            Order order = createdOrders.get(idx);
            try {
                orderRepository.deleteOrderByCode(order.getOrderId());
                createdOrders.remove(idx);
                refreshOrdersTable();
                updateStats();
                appendLog("[DELETE] Заказ " + order.getOrderId() + " удалён из БД.");
            } catch (RestaurantException ex) {
                showError(ex.getMessage());
            }
        });

        actionsCard.add(payBtn);
        actionsCard.add(cleanupBtn);
        actionsCard.add(deleteDbBtn);

        container.add(createCard, BorderLayout.NORTH);
        container.add(tableCard, BorderLayout.CENTER);
        container.add(actionsCard, BorderLayout.SOUTH);
        return container;
    }

    private JPanel buildDbAndThreadPanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setOpaque(false);
        container.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel logCard = createCardPanel(new BorderLayout(8, 8));
        JLabel logTitle = new JLabel("CONSOLE LOG // PostgreSQL & KitchenStatusWorker");
        logTitle.setFont(FONT_BOLD);
        logTitle.setForeground(TEXT_PRIMARY);

        logArea.setEditable(false);
        logArea.setFont(FONT_MONO);
        logArea.setBackground(new Color(2, 6, 23));
        logArea.setForeground(new Color(52, 211, 153));
        logArea.setCaretColor(TEXT_PRIMARY);
        logArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        logCard.add(logTitle, BorderLayout.NORTH);
        logCard.add(createDarkScrollPane(logArea), BorderLayout.CENTER);

        JPanel bottomCard = createCardPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton loadHistoryBtn = createDarkButton("READ  История заказов из БД", ACCENT_BLUE);
        JButton clearLogBtn = createDarkButton("Очистить лог", BG_ELEVATED);

        loadHistoryBtn.addActionListener(e -> {
            try {
                List<String> rows = orderRepository.findOrderSummariesByUsername("waiter1", true);
                appendLog("--- История из PostgreSQL (" + rows.size() + " записей) ---");
                for (String row : rows) {
                    appendLog(row);
                }
            } catch (RestaurantException ex) {
                showError(ex.getMessage());
            }
        });

        clearLogBtn.addActionListener(e -> logArea.setText(""));

        bottomCard.add(loadHistoryBtn);
        bottomCard.add(clearLogBtn);

        container.add(logCard, BorderLayout.CENTER);
        container.add(bottomCard, BorderLayout.SOUTH);
        return container;
    }

    private JPanel createCardPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BG_SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(10, 14, 10, 14)
        ));
        return panel;
    }

    private JScrollPane createDarkScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.getViewport().setBackground(BG_SURFACE);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        return sp;
    }

    private JLabel createDarkLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    private JTextField createDarkField(String text, int columns) {
        JTextField field = new JTextField(text, columns);
        field.setFont(FONT_REGULAR);
        field.setBackground(BG_ELEVATED);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return field;
    }

    private <T> JComboBox<T> createDarkCombo(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(FONT_REGULAR);
        combo.setBackground(BG_ELEVATED);
        combo.setForeground(TEXT_PRIMARY);
        return combo;
    }

    private JButton createDarkButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(TEXT_PRIMARY);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.brighter(), 1),
                new EmptyBorder(6, 14, 6, 14)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleDarkTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(30);
        table.setBackground(BG_SURFACE);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(ACCENT_BLUE);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(BG_ELEVATED);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(BG_ELEVATED);
        header.setForeground(TEXT_PRIMARY);
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        centerRenderer.setBackground(BG_SURFACE);
        centerRenderer.setForeground(TEXT_PRIMARY);
        if (table.getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        }
    }

    private void startBackgroundWorker() {
        kitchenWorker = new KitchenStatusWorker(catalogService, this::appendLog);
        kitchenThread = new Thread(kitchenWorker, "Kitchen-Status-Thread");
        kitchenThread.setDaemon(true);
        kitchenThread.start();
    }

    private void refreshMenuTable() {
        menuTableModel.setRowCount(0);
        for (MenuItem item : catalogService.getAllMenuItems()) {
            menuTableModel.addRow(new Object[]{
                    item.getId(),
                    item.getName(),
                    String.format("%.2f", item.getPrice()),
                    item.isAvailable() ? "Да" : "Нет"
            });
        }
    }

    private void refreshOrdersTable() {
        ordersTableModel.setRowCount(0);
        for (Order o : createdOrders) {
            ordersTableModel.addRow(new Object[]{
                    o.getOrderId(),
                    "№" + o.getTable().getNumber(),
                    o.getCustomer() != null ? o.getCustomer().getFullName() : "Гость",
                    o.getWaiter() != null ? o.getWaiter().getFullName() : "Официант",
                    o.getStatus().getLabel(),
                    String.format("%.2f", o.getTotalAmount())
            });
        }
    }

    private void updateStats() {
        int menuCount = catalogService.getAllMenuItems().size();
        int activeCount = catalogService.getActiveOrdersSnapshot().size();
        statsMenuLabel.setText("Меню: " + menuCount);
        statsOrdersLabel.setText("Заказов: " + activeCount);
    }

    private void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RestaurantAppGui().setVisible(true));
    }
}