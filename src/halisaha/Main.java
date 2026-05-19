package halisaha;

import halisaha.db.DBConnection;
import halisaha.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        boolean ok = DBConnection.testConnection();
        if (!ok) {
            JOptionPane.showMessageDialog(null,
                "MySQL bağlantısı kurulamadı.\n\nDetay: " + DBConnection.getLastError()
                    + "\n\nUygulama yine de açılacak; bağlantıyı düzelttikten sonra "
                    + "üst menüden Yenile düğmesine basabilirsin.",
                "Bağlantı Hatası",
                JOptionPane.WARNING_MESSAGE);
        }

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
