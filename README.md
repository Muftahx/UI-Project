# Halı Saha Organizatör

Kişisel Halı Saha Takım ve Maç Organizatörü — UI dersi dönem projesi.
Java Swing + MySQL ile geliştirilmiş masaüstü CRUD uygulaması.

## Gereksinimler
- JDK 17 veya üzeri
- MySQL 8.x (XAMPP veya bağımsız kurulum)
- NetBeans 21+ (veya Ant kurulu herhangi bir komut satırı)
- `lib/` klasörüne MySQL JDBC sürücüsü: **mysql-connector-j-8.x.x.jar**
  (https://dev.mysql.com/downloads/connector/j/ adresinden Platform Independent ZIP indir, içindeki jar'ı `lib/` altına koy)

## Kurulum
1. MySQL'i başlat.
2. `sql/schema.sql` dosyasını çalıştır (MySQL Workbench → Open → Run, ya da `mysql -u root -p < sql/schema.sql`).
3. `config.properties.example` dosyasını `config.properties` olarak kopyala ve MySQL kullanıcı/şifrene göre düzenle.
4. NetBeans'te projeyi aç (File → Open Project → bu klasörü seç) veya komut satırından `ant run` çalıştır.

## Çalıştırma
- NetBeans: F6 (Run Project).
- Komut satırı: `ant run`.

İlk açılışta sol-alt köşede yeşil **Bağlı** etiketini görürsen MySQL bağlantısı tamam demektir. Kırmızı görünüyorsa `config.properties` ayarlarını ve MySQL servisinin çalıştığını kontrol et.

## Ekranlar
| Ekran          | Açıklama                                                                 |
|----------------|--------------------------------------------------------------------------|
| MainFrame      | Üç sekmeli ana ekran (Oyuncular / Takımlar / Maçlar) + menü çubuğu.      |
| PlayerDialog   | Oyuncu ekleme/düzenleme formu.                                           |
| MatchDialog    | Maç ekleme/düzenleme formu.                                              |

## Kullanılan Swing bileşenleri (≥ 7 zorunlu — 13 adet kullanılmıştır)
JFrame, JPanel, JLabel, JTextField, JTextArea, JButton, JTable, JList, JComboBox, JSpinner, JScrollPane, JTabbedPane, JMenuBar (+ JOptionPane).

## CRUD özeti
Oyuncu, Takım ve Maç varlıkları için tam CRUD; ayrıca takım kadro yönetimi (oyuncu ekle/çıkar).

## Proje yapısı
```
HaliSahaOrganizator/
├── src/halisaha/         Java kaynak kodu
│   ├── Main.java
│   ├── db/DBConnection.java
│   ├── model/            POJO sınıfları
│   ├── dao/              JDBC katmanı (PreparedStatement)
│   └── ui/               Swing ekranları
├── sql/schema.sql        MySQL şeması + örnek veri
├── lib/                  mysql-connector-j-8.x.x.jar (kendin koyacaksın)
├── config.properties     DB ayarları
├── build.xml             Ant build dosyası
└── manifest.mf
```
