package halisaha.ui;

import halisaha.dao.PlayerDAO;
import halisaha.model.Player;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class PlayerDialog extends JFrame {

    private final PlayerDAO dao = new PlayerDAO();
    private final Player editing;
    private final Runnable onSaved;

    private final JTextField nameField   = new JTextField(20);
    private final JTextField phoneField  = new JTextField(20);
    private final JComboBox<String> positionBox =
        new JComboBox<>(new String[] { "Kaleci", "Defans", "Orta Saha", "Forvet" });
    private final JSpinner skillSpinner =
        new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
    private final JTextArea notesArea = new JTextArea(5, 20);

    public PlayerDialog(Player editing, Runnable onSaved) {
        super(editing == null ? "Yeni Oyuncu" : "Oyuncu Düzenle");
        this.editing = editing;
        this.onSaved = onSaved;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(420, 360);
        setMinimumSize(new Dimension(380, 320));
        setLocationRelativeTo(null);

        buildUi();
        if (editing != null) loadFromPlayer(editing);
    }

    private void buildUi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.LINE_START;

        int row = 0;
        addRow(form, gc, row++, "Ad Soyad:",  nameField);
        addRow(form, gc, row++, "Telefon:",   phoneField);
        addRow(form, gc, row++, "Mevki:",     positionBox);
        addRow(form, gc, row++, "Yetenek (1-10):", skillSpinner);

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

    private void loadFromPlayer(Player p) {
        nameField.setText(p.getFullName());
        phoneField.setText(p.getPhone());
        positionBox.setSelectedItem(p.getPosition());
        skillSpinner.setValue(p.getSkillRating());
        notesArea.setText(p.getNotes() == null ? "" : p.getNotes());
    }

    private void save() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ad Soyad boş olamaz.", "Eksik bilgi", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus();
            return;
        }
        Player p = editing == null ? new Player() : editing;
        p.setFullName(name);
        p.setPhone(phoneField.getText().trim());
        p.setPosition((String) positionBox.getSelectedItem());
        p.setSkillRating((Integer) skillSpinner.getValue());
        String notes = notesArea.getText().trim();
        p.setNotes(notes.isEmpty() ? null : notes);

        try {
            if (editing == null) dao.insert(p);
            else dao.update(p);
            if (onSaved != null) onSaved.run();
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Kayıt sırasında veritabanı hatası:\n" + ex.getMessage(),
                "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}
