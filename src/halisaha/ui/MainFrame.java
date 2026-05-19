package halisaha.ui;

import halisaha.dao.MatchDAO;
import halisaha.dao.PlayerDAO;
import halisaha.dao.TeamDAO;
import halisaha.db.DBConnection;
import halisaha.model.Match;
import halisaha.model.Player;
import halisaha.model.Team;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainFrame extends JFrame {

    private final PlayerDAO playerDao = new PlayerDAO();
    private final TeamDAO   teamDao   = new TeamDAO();
    private final MatchDAO  matchDao  = new MatchDAO();

    private final JLabel statusLabel = new JLabel();

    private JTable playersTable;
    private DefaultTableModel playersModel;
    private JTextField playerSearchField;

    private JList<Team> teamsList;
    private DefaultListModel<Team> teamsListModel;
    private JList<Player> inTeamList;
    private JList<Player> outTeamList;
    private DefaultListModel<Player> inTeamModel;
    private DefaultListModel<Player> outTeamModel;

    private JTable matchesTable;
    private DefaultTableModel matchesModel;
    private JComboBox<String> statusFilter;

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public MainFrame() {
        super("Halı Saha Organizatör");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 640);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Oyuncular", buildPlayersTab());
        tabs.addTab("Takımlar",  buildTeamsTab());
        tabs.addTab("Maçlar",    buildMatchesTab());

        add(tabs, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        refreshAll();
    }

    // ---------------- menü ----------------
    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("Dosya");
        JMenuItem refreshItem = new JMenuItem("Yenile");
        refreshItem.addActionListener(e -> refreshAll());
        JMenuItem exitItem = new JMenuItem("Çıkış");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Yardım");
        JMenuItem aboutItem = new JMenuItem("Hakkında");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Halı Saha Organizatör\nUI dersi dönem projesi\nJava Swing + MySQL",
            "Hakkında", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        bar.add(fileMenu);
        bar.add(helpMenu);
        return bar;
    }

    // ---------------- status bar ----------------
    private JComponent buildStatusBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setBorder(BorderFactory.createEtchedBorder());
        p.add(statusLabel);
        updateStatus();
        return p;
    }

    private void updateStatus() {
        boolean ok = DBConnection.testConnection();
        statusLabel.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
        statusLabel.setText(ok ? "MySQL: Bağlı" : "MySQL: Bağlantı yok — " + DBConnection.getLastError());
    }

    // ---------------- OYUNCULAR sekmesi ----------------
    private JComponent buildPlayersTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new BorderLayout(6, 0));
        top.add(new JLabel("Ara:"), BorderLayout.WEST);
        playerSearchField = new JTextField();
        playerSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { reloadPlayers(); }
            public void removeUpdate(DocumentEvent e)  { reloadPlayers(); }
            public void changedUpdate(DocumentEvent e) { reloadPlayers(); }
        });
        top.add(playerSearchField, BorderLayout.CENTER);

        playersModel = new DefaultTableModel(
            new Object[] { "ID", "Ad Soyad", "Telefon", "Mevki", "Yetenek" }, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        playersTable = new JTable(playersModel);
        playersTable.setAutoCreateRowSorter(true);
        playersTable.removeColumn(playersTable.getColumnModel().getColumn(0));

        JButton addBtn  = new JButton("Ekle");
        JButton editBtn = new JButton("Düzenle");
        JButton delBtn  = new JButton("Sil");
        JButton refBtn  = new JButton("Yenile");
        addBtn.addActionListener(e ->
            new PlayerDialog(null, this::reloadPlayers).setVisible(true));
        editBtn.addActionListener(e -> editSelectedPlayer());
        delBtn.addActionListener(e -> deleteSelectedPlayer());
        refBtn.addActionListener(e -> reloadPlayers());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(delBtn);
        buttons.add(refBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(playersTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void reloadPlayers() {
        try {
            List<Player> list = playerDao.search(playerSearchField.getText());
            playersModel.setRowCount(0);
            for (Player p : list) {
                playersModel.addRow(new Object[] {
                    p.getId(), p.getFullName(), p.getPhone(), p.getPosition(), p.getSkillRating()
                });
            }
        } catch (SQLException ex) {
            showDbError("Oyuncular yüklenemedi", ex);
        }
    }

    private Player selectedPlayer() {
        int viewRow = playersTable.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = playersTable.convertRowIndexToModel(viewRow);
        int id = (int) playersModel.getValueAt(modelRow, 0);
        try {
            return playerDao.findById(id);
        } catch (SQLException ex) {
            showDbError("Oyuncu okunamadı", ex);
            return null;
        }
    }

    private void editSelectedPlayer() {
        Player p = selectedPlayer();
        if (p == null) { selectionWarning(); return; }
        new PlayerDialog(p, this::reloadPlayers).setVisible(true);
    }

    private void deleteSelectedPlayer() {
        Player p = selectedPlayer();
        if (p == null) { selectionWarning(); return; }
        int ans = JOptionPane.showConfirmDialog(this,
            "\"" + p.getFullName() + "\" silinsin mi?",
            "Silme onayı", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ans != JOptionPane.YES_OPTION) return;
        try {
            playerDao.delete(p.getId());
            reloadPlayers();
            reloadTeamPlayerLists();
        } catch (SQLException ex) {
            showDbError("Silme başarısız", ex);
        }
    }

    // ---------------- TAKIMLAR sekmesi ----------------
    private JComponent buildTeamsTab() {
        teamsListModel = new DefaultListModel<>();
        teamsList = new JList<>(teamsListModel);
        teamsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        teamsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) reloadTeamPlayerLists();
        });

        inTeamModel  = new DefaultListModel<>();
        outTeamModel = new DefaultListModel<>();
        inTeamList   = new JList<>(inTeamModel);
        outTeamList  = new JList<>(outTeamModel);

        JButton addTeamBtn    = new JButton("Yeni Takım");
        JButton renameTeamBtn = new JButton("Yeniden Adlandır");
        JButton delTeamBtn    = new JButton("Takımı Sil");
        addTeamBtn.addActionListener(e -> createTeam());
        renameTeamBtn.addActionListener(e -> renameTeam());
        delTeamBtn.addActionListener(e -> deleteTeam());

        JPanel teamsLeft = new JPanel(new BorderLayout(4, 4));
        teamsLeft.setBorder(BorderFactory.createTitledBorder("Takımlar"));
        teamsLeft.add(new JScrollPane(teamsList), BorderLayout.CENTER);
        JPanel teamBtns = new JPanel(new GridLayout(3, 1, 4, 4));
        teamBtns.add(addTeamBtn);
        teamBtns.add(renameTeamBtn);
        teamBtns.add(delTeamBtn);
        teamsLeft.add(teamBtns, BorderLayout.SOUTH);

        JButton addToTeamBtn      = new JButton("<<  Kadroya Al");
        JButton removeFromTeamBtn = new JButton("Kadrodan Çıkar  >>");
        addToTeamBtn.addActionListener(e -> movePlayerToTeam());
        removeFromTeamBtn.addActionListener(e -> removePlayerFromTeam());

        JPanel center = new JPanel(new GridLayout(1, 1, 4, 4));
        JPanel midBtns = new JPanel();
        midBtns.setLayout(new BoxLayout(midBtns, BoxLayout.Y_AXIS));
        midBtns.add(Box.createVerticalGlue());
        addToTeamBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        removeFromTeamBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        midBtns.add(addToTeamBtn);
        midBtns.add(Box.createVerticalStrut(8));
        midBtns.add(removeFromTeamBtn);
        midBtns.add(Box.createVerticalGlue());

        JPanel inPanel = new JPanel(new BorderLayout());
        inPanel.setBorder(BorderFactory.createTitledBorder("Kadrodaki Oyuncular"));
        inPanel.add(new JScrollPane(inTeamList), BorderLayout.CENTER);

        JPanel outPanel = new JPanel(new BorderLayout());
        outPanel.setBorder(BorderFactory.createTitledBorder("Kadro Dışı Oyuncular"));
        outPanel.add(new JScrollPane(outTeamList), BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(4, 4));
        JPanel listsRow = new JPanel(new GridLayout(1, 2, 4, 4));
        listsRow.add(inPanel);
        listsRow.add(outPanel);
        right.add(listsRow, BorderLayout.CENTER);
        right.add(midBtns, BorderLayout.WEST);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, teamsLeft, right);
        split.setResizeWeight(0.3);
        split.setDividerLocation(260);
        return split;
    }

    private void createTeam() {
        String name = JOptionPane.showInputDialog(this, "Takım adı:", "Yeni Takım", JOptionPane.PLAIN_MESSAGE);
        if (name == null) return;
        name = name.trim();
        if (name.isEmpty()) return;
        String color = JOptionPane.showInputDialog(this, "Takım rengi (opsiyonel):", "Yeni Takım", JOptionPane.PLAIN_MESSAGE);
        Team t = new Team();
        t.setName(name);
        t.setColor(color == null || color.isBlank() ? null : color.trim());
        try {
            teamDao.insert(t);
            reloadTeams();
        } catch (SQLException ex) {
            showDbError("Takım eklenemedi", ex);
        }
    }

    private void renameTeam() {
        Team t = teamsList.getSelectedValue();
        if (t == null) { selectionWarning(); return; }
        String newName = JOptionPane.showInputDialog(this, "Yeni ad:", t.getName());
        if (newName == null || newName.isBlank()) return;
        t.setName(newName.trim());
        try {
            teamDao.update(t);
            reloadTeams();
        } catch (SQLException ex) {
            showDbError("Takım güncellenemedi", ex);
        }
    }

    private void deleteTeam() {
        Team t = teamsList.getSelectedValue();
        if (t == null) { selectionWarning(); return; }
        int ans = JOptionPane.showConfirmDialog(this,
            "\"" + t.getName() + "\" takımı silinsin mi?\n(Maçlar bağlıysa silinemez.)",
            "Silme onayı", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ans != JOptionPane.YES_OPTION) return;
        try {
            teamDao.delete(t.getId());
            reloadTeams();
            reloadMatches();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Takım silinemedi. Bu takıma bağlı maçlar olabilir.\n\n" + ex.getMessage(),
                "Silme başarısız", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void movePlayerToTeam() {
        Team t = teamsList.getSelectedValue();
        Player p = outTeamList.getSelectedValue();
        if (t == null || p == null) { selectionWarning(); return; }
        try {
            teamDao.addPlayerToTeam(t.getId(), p.getId());
            reloadTeamPlayerLists();
        } catch (SQLException ex) {
            showDbError("Kadroya eklenemedi", ex);
        }
    }

    private void removePlayerFromTeam() {
        Team t = teamsList.getSelectedValue();
        Player p = inTeamList.getSelectedValue();
        if (t == null || p == null) { selectionWarning(); return; }
        try {
            teamDao.removePlayerFromTeam(t.getId(), p.getId());
            reloadTeamPlayerLists();
        } catch (SQLException ex) {
            showDbError("Kadrodan çıkarılamadı", ex);
        }
    }

    private void reloadTeams() {
        try {
            Team selected = teamsList.getSelectedValue();
            List<Team> teams = teamDao.findAll();
            teamsListModel.clear();
            for (Team t : teams) teamsListModel.addElement(t);
            if (selected != null) {
                for (int i = 0; i < teamsListModel.size(); i++) {
                    if (teamsListModel.get(i).getId() == selected.getId()) {
                        teamsList.setSelectedIndex(i);
                        break;
                    }
                }
            } else if (!teamsListModel.isEmpty()) {
                teamsList.setSelectedIndex(0);
            }
            reloadTeamPlayerLists();
        } catch (SQLException ex) {
            showDbError("Takımlar yüklenemedi", ex);
        }
    }

    private void reloadTeamPlayerLists() {
        Team t = teamsList.getSelectedValue();
        inTeamModel.clear();
        outTeamModel.clear();
        if (t == null) return;
        try {
            for (Player p : teamDao.findPlayersInTeam(t.getId()))    inTeamModel.addElement(p);
            for (Player p : teamDao.findPlayersNotInTeam(t.getId())) outTeamModel.addElement(p);
        } catch (SQLException ex) {
            showDbError("Kadro bilgisi okunamadı", ex);
        }
    }

    // ---------------- MAÇLAR sekmesi ----------------
    private JComponent buildMatchesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        top.add(new JLabel("Durum filtresi:"));
        statusFilter = new JComboBox<>(new String[] { "TÜMÜ", "PLANLANDI", "OYNANDI", "IPTAL" });
        statusFilter.addActionListener(e -> reloadMatches());
        top.add(statusFilter);

        matchesModel = new DefaultTableModel(
            new Object[] { "ID", "Tarih", "Ev Sahibi", "Skor", "Deplasman", "Saha", "Durum" }, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        matchesTable = new JTable(matchesModel);
        matchesTable.setAutoCreateRowSorter(true);
        matchesTable.removeColumn(matchesTable.getColumnModel().getColumn(0));

        JButton addBtn  = new JButton("Ekle");
        JButton editBtn = new JButton("Düzenle");
        JButton delBtn  = new JButton("Sil");
        JButton refBtn  = new JButton("Yenile");
        addBtn.addActionListener(e ->
            new MatchDialog(null, this::reloadMatches).setVisible(true));
        editBtn.addActionListener(e -> editSelectedMatch());
        delBtn.addActionListener(e -> deleteSelectedMatch());
        refBtn.addActionListener(e -> reloadMatches());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(delBtn);
        buttons.add(refBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(matchesTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void reloadMatches() {
        try {
            String filter = statusFilter == null ? "TÜMÜ" : (String) statusFilter.getSelectedItem();
            List<Match> list = matchDao.findAll(filter);
            matchesModel.setRowCount(0);
            for (Match m : list) {
                matchesModel.addRow(new Object[] {
                    m.getId(),
                    m.getMatchDate() == null ? "" : DT_FMT.format(m.getMatchDate()),
                    m.getHomeTeamName(),
                    m.getHomeScore() + " - " + m.getAwayScore(),
                    m.getAwayTeamName(),
                    m.getLocation() == null ? "" : m.getLocation(),
                    m.getStatus()
                });
            }
        } catch (SQLException ex) {
            showDbError("Maçlar yüklenemedi", ex);
        }
    }

    private Match selectedMatch() {
        int viewRow = matchesTable.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = matchesTable.convertRowIndexToModel(viewRow);
        int id = (int) matchesModel.getValueAt(modelRow, 0);
        try {
            for (Match m : matchDao.findAll("TÜMÜ")) {
                if (m.getId() == id) return m;
            }
        } catch (SQLException ex) {
            showDbError("Maç okunamadı", ex);
        }
        return null;
    }

    private void editSelectedMatch() {
        Match m = selectedMatch();
        if (m == null) { selectionWarning(); return; }
        new MatchDialog(m, this::reloadMatches).setVisible(true);
    }

    private void deleteSelectedMatch() {
        Match m = selectedMatch();
        if (m == null) { selectionWarning(); return; }
        int ans = JOptionPane.showConfirmDialog(this,
            "Bu maç silinsin mi?", "Silme onayı",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ans != JOptionPane.YES_OPTION) return;
        try {
            matchDao.delete(m.getId());
            reloadMatches();
        } catch (SQLException ex) {
            showDbError("Silme başarısız", ex);
        }
    }

    // ---------------- ortak ----------------
    private void refreshAll() {
        updateStatus();
        reloadPlayers();
        reloadTeams();
        reloadMatches();
    }

    private void selectionWarning() {
        JOptionPane.showMessageDialog(this,
            "Önce listeden bir kayıt seç.",
            "Seçim yok", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showDbError(String title, SQLException ex) {
        JOptionPane.showMessageDialog(this,
            title + ":\n" + ex.getMessage(),
            "Veritabanı hatası", JOptionPane.ERROR_MESSAGE);
    }
}
