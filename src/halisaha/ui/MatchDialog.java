package halisaha.ui;

import halisaha.dao.MatchDAO;
import halisaha.dao.TeamDAO;
import halisaha.model.Match;
import halisaha.model.Team;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class MatchDialog extends JFrame {

    private final MatchDAO matchDao = new MatchDAO();
    private final TeamDAO teamDao = new TeamDAO();
    private final Match editing;
    private final Runnable onSaved;

    private final JSpinner dateSpinner =
        new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.MINUTE));
    private final JTextField locationField = new JTextField(20);
    private final JComboBox<Team> homeBox = new JComboBox<>();
    private final JComboBox<Team> awayBox = new JComboBox<>();
    private final JSpinner homeScore = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
    private final JSpinner awayScore = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
    private final JComboBox<String> statusBox =
        new JComboBox<>(new String[] { "PLANLANDI", "OYNANDI", "IPTAL" });
    private final JTextArea notesArea = new JTextArea(4, 20);

    public MatchDialog(Match editing, Runnable onSaved) {
        super(editing == null ? "Yeni Maç" : "Maç Düzenle");
        this.editing = editing;
        this.onSaved = onSaved;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(480, 460);
        setMinimumSize(new Dimension(440, 420));
        setLocationRelativeTo(null);

        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd.MM.yyyy HH:mm"));

        buildUi();
        loadTeams();
        if (editing != null) loadFromMatch(editing);
    }

    private void buildUi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.LINE_START;

        int row = 0;
        addRow(form, gc, row++, "Maç tarihi:", dateSpinner);
        addRow(form, gc, row++, "Saha / konum:", locationField);
        addRow(form, gc, row++, "Ev sahibi:", homeBox);
        addRow(form, gc, row++, "Deplasman:", awayBox);

        JPanel scorePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        scorePanel.add(homeScore);
        scorePanel.add(new JLabel(" — "));
        scorePanel.add(awayScore);
        addRow(form, gc, row++, "Skor:", scorePanel);

        addRow(form, gc, row++, "Durum:", statusBox);

        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        form.add(new JLabel("Notlar:"), gc);
        gc.gridx = 1; gc.weightx = 1; gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        form.add(new JScrollPane(notesArea), gc);

        JButton saveBtn   = new JButton("Kaydet");
        JButton cancelBtn = new JButton("İptal");
        saveBtn.addActionListener(e -> save());
        cancelBtn.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(saveBtn);
        buttons.add(cancelBtn);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveBtn);
    }

    private void addRow(JPanel form, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        form.add(new JLabel(label), gc);
        gc.gridx = 1; gc.weightx = 1;
        form.add(field, gc);
    }

    private void loadTeams() {
        try {
            List<Team> teams = teamDao.findAll();
            homeBox.removeAllItems();
            awayBox.removeAllItems();
            for (Team t : teams) {
                homeBox.addItem(t);
                awayBox.addItem(t);
            }
            if (teams.size() >= 2) awayBox.setSelectedIndex(1);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Takımlar yüklenemedi:\n" + ex.getMessage(),
                "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFromMatch(Match m) {
        if (m.getMatchDate() != null) {
            Date d = Date.from(m.getMatchDate().atZone(ZoneId.systemDefault()).toInstant());
            dateSpinner.setValue(d);
        }
        locationField.setText(m.getLocation() == null ? "" : m.getLocation());
        selectTeamById(homeBox, m.getHomeTeamId());
        selectTeamById(awayBox, m.getAwayTeamId());
        homeScore.setValue(m.getHomeScore());
        awayScore.setValue(m.getAwayScore());
        statusBox.setSelectedItem(m.getStatus());
        notesArea.setText(m.getNotes() == null ? "" : m.getNotes());
    }

    private void selectTeamById(JComboBox<Team> box, int id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).getId() == id) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private void save() {
        Team home = (Team) homeBox.getSelectedItem();
        Team away = (Team) awayBox.getSelectedItem();
        if (home == null || away == null) {
            JOptionPane.showMessageDialog(this,
                "Önce en az iki takım eklemelisin (Takımlar sekmesi).",
                "Eksik bilgi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (home.getId() == away.getId()) {
            JOptionPane.showMessageDialog(this,
                "Ev sahibi ve deplasman takımı aynı olamaz.",
                "Geçersiz", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Match m = editing == null ? new Match() : editing;
        Date d = (Date) dateSpinner.getValue();
        m.setMatchDate(LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault()));
        String loc = locationField.getText().trim();
        m.setLocation(loc.isEmpty() ? null : loc);
        m.setHomeTeamId(home.getId());
        m.setAwayTeamId(away.getId());
        m.setHomeScore((Integer) homeScore.getValue());
        m.setAwayScore((Integer) awayScore.getValue());
        m.setStatus((String) statusBox.getSelectedItem());
        String notes = notesArea.getText().trim();
        m.setNotes(notes.isEmpty() ? null : notes);

        try {
            if (editing == null) matchDao.insert(m);
            else matchDao.update(m);
            if (onSaved != null) onSaved.run();
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Kayıt sırasında veritabanı hatası:\n" + ex.getMessage(),
                "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}
