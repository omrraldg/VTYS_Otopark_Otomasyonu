import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date; 
import java.util.ArrayList;

public class OtoparkEkrani extends JFrame {
    
    private JTabbedPane tabbedPane;
    
    private JTable tblAraclar;
    private DefaultTableModel modelArac;
    private AracDal aracDal = new AracDal();
    
    private JTextField txtPlaka = new JTextField();
    private JTextField txtRenk = new JTextField();
    private JTextField txtYil = new JTextField();
    private JComboBox<ComboBoxItem> cmbModel = new JComboBox<>();
    private JButton btnModelEkle = new JButton("+");
    private JComboBox<ComboBoxItem> cmbTip = new JComboBox<>();
    private JComboBox<ComboBoxItem> cmbParkYeri = new JComboBox<>();
    private JComboBox<ComboBoxItem> cmbAracSahibi = new JComboBox<>();
    
    private DefaultTableModel modelCikis;
    private JTable tblCikis;
    private JTextField txtCikisPlaka = new JTextField();
    private JButton btnCikisYap = new JButton("Araç Çıkışı Yap");

    private JTable tblMusteriler;
    private DefaultTableModel modelMusteri;
    private MusteriDal musteriDal = new MusteriDal();
    
    private JTextField txtAd = new JTextField();
    private JTextField txtSoyad = new JTextField();
    private JTextField txtTel = new JTextField();
    private JTextField txtEmail = new JTextField();
    private JTextField txtAdres = new JTextField(); 
    private JComboBox<String> cmbMusteriTip = new JComboBox<>(new String[]{"Bireysel", "Kurumsal", "VIP"});
    private int seciliMusteriId = 0;

    public OtoparkEkrani() {
        setTitle("Otopark Otomasyon Sistemi");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
    
        tabbedPane = new JTabbedPane();
        
        JPanel pnlArac = new JPanel();
        pnlArac.setLayout(null);
        hazirlaAracPanel(pnlArac);
        tabbedPane.addTab("Araç Giriş & Liste", pnlArac);

        JPanel pnlCikis = new JPanel();
        pnlCikis.setLayout(null);
        hazirlaCikisPanel(pnlCikis);
        tabbedPane.addTab("Araç Çıkış İşlemi", pnlCikis);
        
        JPanel pnlMusteri = new JPanel();
        pnlMusteri.setLayout(null);
        hazirlaMusteriPanel(pnlMusteri);
        tabbedPane.addTab("Müşteri Yönetimi", pnlMusteri);
        
        add(tabbedPane);

        veriListeleriniGuncelle();
    }

    private void hazirlaAracPanel(JPanel panel) {
        
        modelArac = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        modelArac.setColumnIdentifiers(new Object[]{"ID", "Plaka", "Renk", "Yıl", "Müşteri", "Model", "Tip"});
        tblAraclar = new JTable(modelArac);
        JScrollPane sp = new JScrollPane(tblAraclar);
        sp.setBounds(350, 20, 600, 520);
        panel.add(sp);

        int y = 20; int h = 25; int gap = 35;
        
        JLabel l0 = new JLabel("Araç Sahibi:"); l0.setBounds(20, y, 100, 20); panel.add(l0);
        cmbAracSahibi.setBounds(120, y, 180, h); panel.add(cmbAracSahibi); y += gap;

        JLabel l1=new JLabel("Plaka:"); l1.setBounds(20, y, 80, 20); panel.add(l1);
        txtPlaka.setBounds(120, y, 180, h); panel.add(txtPlaka); y += gap;
        
        JLabel lRenk=new JLabel("Renk:"); lRenk.setBounds(20, y, 80, 20); panel.add(lRenk);
        txtRenk.setBounds(120, y, 180, h); panel.add(txtRenk); y += gap;

        JLabel lYil=new JLabel("Model Yılı:"); lYil.setBounds(20, y, 80, 20); panel.add(lYil);
        txtYil.setBounds(120, y, 180, h); panel.add(txtYil); y += gap;

        JLabel l2=new JLabel("Model:"); l2.setBounds(20, y, 80, 20); panel.add(l2);
        cmbModel.setBounds(120, y, 140, h); panel.add(cmbModel);
        btnModelEkle.setBounds(265, y, 35, h); panel.add(btnModelEkle); y += gap;
        
        JLabel l3=new JLabel("Tip:"); l3.setBounds(20, y, 80, 20); panel.add(l3);
        cmbTip.setBounds(120, y, 180, h); panel.add(cmbTip); y += gap;
        
        JLabel l4=new JLabel("Park Yeri:"); l4.setBounds(20, y, 80, 20); panel.add(l4);
        cmbParkYeri.setBounds(120, y, 180, h); panel.add(cmbParkYeri); y += gap + 10;

        JButton btnEkle = new JButton("Giriş Yap (Kaydet)"); 
        btnEkle.setBounds(120, y, 180, 35); 
        panel.add(btnEkle); y += 45;

        JButton btnSil = new JButton("Seçili Aracı Sil"); 
        btnSil.setBounds(120, y, 180, 35); 
        panel.add(btnSil); y += 45;

        JButton btnTemizle = new JButton("Formu Temizle"); 
        btnTemizle.setBounds(120, y, 180, 30); 
        panel.add(btnTemizle);

        btnModelEkle.addActionListener(e -> {
            String yeniModel = JOptionPane.showInputDialog(null, "Yeni Model Adını Yazınız:");
            if (yeniModel != null && !yeniModel.trim().isEmpty()) {
                try {
                    aracDal.modelEkle(yeniModel);
                    modelleriYukle();
                    JOptionPane.showMessageDialog(null, "Model listeye eklendi!");
                } catch (Exception ex) { JOptionPane.showMessageDialog(null, "Hata: " + ex.getMessage()); }
            }
        });

        btnEkle.addActionListener(e -> {
            try {
                String girilenPlaka = txtPlaka.getText();
                if (girilenPlaka.trim().isEmpty()) { JOptionPane.showMessageDialog(null, "Plaka giriniz!"); return; }
                
                if (aracDal.plakaVarMi(girilenPlaka)) { 
                    JOptionPane.showMessageDialog(null, "Bu plaka zaten içeride!", "Uyarı", JOptionPane.WARNING_MESSAGE); 
                    return; 
                }
                
                if (cmbParkYeri.getItemCount() == 0) { 
                    JOptionPane.showMessageDialog(null, "Otopark DOLU! Boş yer yok.", "Hata", JOptionPane.ERROR_MESSAGE); 
                    return; 
                }
                
                int yil = 0;
                try { yil = Integer.parseInt(txtYil.getText()); } 
                catch (NumberFormatException nfe) { JOptionPane.showMessageDialog(null, "Yıl sadece sayı olmalı!"); return; }
                
                if(cmbModel.getSelectedItem() == null || cmbTip.getSelectedItem() == null || cmbParkYeri.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(null, "Lütfen tüm seçimleri yapınız.");
                    return;
                }

                int musteriID = 0;
                if(cmbAracSahibi.getSelectedItem() != null) {
                    musteriID = ((ComboBoxItem)cmbAracSahibi.getSelectedItem()).getId();
                }

                aracDal.aracEkle(girilenPlaka, 
                    ((ComboBoxItem)cmbModel.getSelectedItem()).getId(), 
                    ((ComboBoxItem)cmbTip.getSelectedItem()).getId(), 
                    ((ComboBoxItem)cmbParkYeri.getSelectedItem()).getId(), 
                    musteriID, 
                    txtRenk.getText(), 
                    yil);
                
                veriListeleriniGuncelle();
                JOptionPane.showMessageDialog(null, "Araç Girişi Başarılı!");
            } catch(Exception ex) { JOptionPane.showMessageDialog(null, "Hata: " + ex.getMessage()); }
        });
        
        btnSil.addActionListener(e -> {
            int row = tblAraclar.getSelectedRow();
            if(row == -1) {
                JOptionPane.showMessageDialog(null, "Lütfen silinecek aracı sağdaki listeden seçiniz.");
                return;
            }
            
            int aracID = (int) modelArac.getValueAt(row, 0);
            String plaka = (String) modelArac.getValueAt(row, 1);
            
            int confirm = JOptionPane.showConfirmDialog(null, plaka + " plakalı aracı silmek istediğinize emin misiniz?", "Silme Onayı", JOptionPane.YES_NO_OPTION);
            
            if(confirm == JOptionPane.YES_OPTION) {
                try {
                    aracDal.aracSil(aracID);
                    veriListeleriniGuncelle();
                    JOptionPane.showMessageDialog(null, "Araç Silindi!");
                } catch(Exception ex) { 
                    JOptionPane.showMessageDialog(null, "Hata: " + ex.getMessage()); 
                }
            }
        });

        btnTemizle.addActionListener(e -> formTemizle());
    }

    private void hazirlaCikisPanel(JPanel panel) {
        
        modelCikis = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        modelCikis.setColumnIdentifiers(new Object[]{"Plaka", "Konum", "Giriş Saati", "Anlık Borç"});
        tblCikis = new JTable(modelCikis);
        JScrollPane sp = new JScrollPane(tblCikis);
        sp.setBounds(20, 20, 500, 520);
        panel.add(sp);

        JLabel lblInfo = new JLabel("Çıkış Yapılacak Plaka:");
        lblInfo.setBounds(550, 50, 200, 20);
        panel.add(lblInfo);

        txtCikisPlaka.setBounds(550, 80, 200, 30);
        panel.add(txtCikisPlaka);

        btnCikisYap.setBounds(550, 130, 200, 40);
        panel.add(btnCikisYap);
        
        JButton btnYenile = new JButton("Listeyi Yenile");
        btnYenile.setBounds(550, 180, 200, 30);
        panel.add(btnYenile);

        JLabel lblNot = new JLabel("<html>Not: Tablodan seçim yapabilirsiniz.<br>Çıkış yapıldığında park yeri boşa çıkar.</html>");
        lblNot.setBounds(550, 230, 200, 60);
        panel.add(lblNot);

        tblCikis.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblCikis.getSelectedRow();
                if(row != -1) {
                    String seciliPlaka = (String) modelCikis.getValueAt(row, 0);
                    txtCikisPlaka.setText(seciliPlaka);
                }
            }
        });

        btnYenile.addActionListener(e -> iceridekiAraclariListele());

        btnCikisYap.addActionListener(e -> {
            String plaka = txtCikisPlaka.getText().trim();
            if(plaka.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Lütfen plaka giriniz veya listeden seçiniz.");
                return;
            }
            
            try {
                aracDal.aracCikis(plaka);
                
                JOptionPane.showMessageDialog(null, "Araç Çıkışı Başarılı! \nÜcret tahsil edildi ve park yeri boşaltıldı.");
                txtCikisPlaka.setText("");
                
                veriListeleriniGuncelle(); 
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Hata: " + ex.getMessage());
            }
        });
    }

    private void hazirlaMusteriPanel(JPanel panel) {
        
        modelMusteri = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        modelMusteri.setColumnIdentifiers(new Object[]{"ID", "Ad", "Soyad", "Telefon", "Email", "Adres", "Tip", "Tarih"});
        tblMusteriler = new JTable(modelMusteri);
        JScrollPane sp = new JScrollPane(tblMusteriler);
        sp.setBounds(350, 20, 600, 500);
        panel.add(sp);

        int y = 50; int h = 25; int gap = 35;
        
        JLabel l1=new JLabel("Ad:"); l1.setBounds(20,y,80,20); panel.add(l1);
        txtAd.setBounds(100,y,160,h); panel.add(txtAd); y+=gap;
        
        JLabel l2=new JLabel("Soyad:"); l2.setBounds(20,y,80,20); panel.add(l2);
        txtSoyad.setBounds(100,y,160,h); panel.add(txtSoyad); y+=gap;
        
        JLabel l3=new JLabel("Telefon:"); l3.setBounds(20,y,80,20); panel.add(l3);
        txtTel.setBounds(100,y,160,h); panel.add(txtTel); y+=gap;
        
        JLabel l4=new JLabel("Email:"); l4.setBounds(20,y,80,20); panel.add(l4);
        txtEmail.setBounds(100,y,160,h); panel.add(txtEmail); y+=gap;

        JLabel lAdres=new JLabel("Adres:"); lAdres.setBounds(20,y,80,20); panel.add(lAdres);
        txtAdres.setBounds(100,y,160,h); panel.add(txtAdres); y+=gap;
        
        JLabel l5=new JLabel("Üyelik:"); l5.setBounds(20,y,80,20); panel.add(l5);
        cmbMusteriTip.setBounds(100,y,160,h); panel.add(cmbMusteriTip); y+=gap+10;

        JButton btnEkle = new JButton("Kaydet"); btnEkle.setBounds(100,y,160,30); panel.add(btnEkle); y+=40;
        JButton btnGuncelle = new JButton("Güncelle"); btnGuncelle.setBounds(100,y,160,30); panel.add(btnGuncelle); y+=40;
        JButton btnSil = new JButton("Sil"); btnSil.setBounds(100,y,160,30); panel.add(btnSil);
        JButton btnTemizle = new JButton("Temizle"); btnTemizle.setBounds(100,y+40,160,30); panel.add(btnTemizle);

        btnEkle.addActionListener(e -> {
            try {
                if (txtAd.getText().isEmpty() || txtSoyad.getText().isEmpty()) return;
                
                musteriDal.ekle(
                    txtAd.getText(), 
                    txtSoyad.getText(), 
                    txtTel.getText(), 
                    txtEmail.getText(), 
                    cmbMusteriTip.getSelectedItem().toString()
                );
                
                veriListeleriniGuncelle();
                JOptionPane.showMessageDialog(null, "Müşteri Eklendi!");
            } catch(Exception ex) { JOptionPane.showMessageDialog(null, "Hata: " + ex.getMessage()); }
        });

        btnGuncelle.addActionListener(e -> {
             if(seciliMusteriId == 0) return;
             try {
                 Musteri m = new Musteri(
                     seciliMusteriId, 
                     txtAd.getText(), 
                     txtSoyad.getText(), 
                     txtTel.getText(), 
                     txtEmail.getText(), 
                     txtAdres.getText(), 
                     cmbMusteriTip.getSelectedItem().toString(),
                     null 
                 );
                 
                 musteriDal.guncelle(m);
                 veriListeleriniGuncelle();
                 JOptionPane.showMessageDialog(null, "Müşteri Bilgileri Güncellendi!");
             } catch(Exception ex) { JOptionPane.showMessageDialog(null, "Hata: " + ex.getMessage()); }
        });

        btnSil.addActionListener(e -> {
             if(seciliMusteriId != 0) {
                 int confirm = JOptionPane.showConfirmDialog(null, "Silmek istediğinize emin misiniz?", "Onay", JOptionPane.YES_NO_OPTION);
                 if(confirm == JOptionPane.YES_OPTION) {
                     try {
                         musteriDal.sil(seciliMusteriId);
                         veriListeleriniGuncelle();
                         seciliMusteriId = 0;
                         musteriFormTemizle();
                         JOptionPane.showMessageDialog(null, "Müşteri Silindi!");
                     } catch(Exception ex) { JOptionPane.showMessageDialog(null, "Hata: " + ex.getMessage()); }
                 }
             }
        });

        btnTemizle.addActionListener(e -> musteriFormTemizle());

        tblMusteriler.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = tblMusteriler.getSelectedRow();
                try {
                    ArrayList<Musteri> mList = musteriDal.getAll();
                    Musteri seciliKisi = mList.get(row);
                    seciliMusteriId = seciliKisi.getKisiID();
                    
                    txtAd.setText(seciliKisi.getAd());
                    txtSoyad.setText(seciliKisi.getSoyad());
                    txtTel.setText(seciliKisi.getTelefon());
                    txtEmail.setText(seciliKisi.getEmail());
                    txtAdres.setText(seciliKisi.getAdres());
                    cmbMusteriTip.setSelectedItem(seciliKisi.getMusteriTipi());
                } catch(Exception ex) {}
            }
        });
    }

    private void veriListeleriniGuncelle() {
        if (modelArac != null) araclariListele();
        if (modelMusteri != null) musterileriListele();
        if (modelCikis != null) iceridekiAraclariListele(); 
        
        modelleriYukle();
        tipleriYukle();
        parkYerleriniYenile();
        musteriListesiniYukle();
    }

    private void araclariListele() {
        modelArac.setRowCount(0);
        try { 
            for(Arac a : aracDal.getAll()) {
                modelArac.addRow(new Object[]{
                    a.getAracID(), 
                    a.getPlaka(), 
                    a.getRenk(), 
                    a.getYil(), 
                    (a.getMusteriID() == 0 ? "Misafir" : a.getMusteriID()), 
                    a.getModelAdi(), 
                    a.getTipAdi()    
                });
            } 
        } catch(Exception e){ e.printStackTrace(); }
    }
    
    private void iceridekiAraclariListele() {
        if(modelCikis == null) return;
        modelCikis.setRowCount(0);
        ArrayList<String[]> araclar = aracDal.getIceridekiAraclar();
        for (String[] satir : araclar) {
            modelCikis.addRow(satir);
        }
    }

    private void musterileriListele() {
        modelMusteri.setRowCount(0);
        try { 
            for(Musteri m : musteriDal.getAll()) {
                modelMusteri.addRow(new Object[]{
                    m.getKisiID(), 
                    m.getAd(), 
                    m.getSoyad(), 
                    m.getTelefon(), 
                    m.getEmail(),
                    m.getAdres(),
                    m.getMusteriTipi(),
                    m.getUyelikTarihi()
                });
            } 
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void parkYerleriniYenile() {
        cmbParkYeri.removeAllItems();
        try { for(ComboBoxItem i : aracDal.getBosParkYerleri()) cmbParkYeri.addItem(i); } catch(Exception e){}
    }
    
    private void modelleriYukle() {
        cmbModel.removeAllItems();
        try { for(ComboBoxItem i : aracDal.getModeller()) cmbModel.addItem(i); } catch(Exception e){}
    }
    
    private void tipleriYukle() {
        cmbTip.removeAllItems();
        try { for(ComboBoxItem i : aracDal.getTipler()) cmbTip.addItem(i); } catch(Exception e){}
    }
    
    private void musteriListesiniYukle() {
        cmbAracSahibi.removeAllItems();
        try { for(ComboBoxItem i : aracDal.getMusteriListesi()) cmbAracSahibi.addItem(i); } catch(Exception e){}
    }

    private void formTemizle() {
        txtPlaka.setText("");
        txtRenk.setText("");
        txtYil.setText("");
        if(cmbModel.getItemCount()>0) cmbModel.setSelectedIndex(0);
        if(cmbTip.getItemCount()>0) cmbTip.setSelectedIndex(0);
        if(cmbParkYeri.getItemCount()>0) cmbParkYeri.setSelectedIndex(0);
        if(cmbAracSahibi.getItemCount()>0) cmbAracSahibi.setSelectedIndex(0);
    }

    private void musteriFormTemizle() {
        seciliMusteriId = 0;
        txtAd.setText("");
        txtSoyad.setText("");
        txtTel.setText("");
        txtEmail.setText("");
        txtAdres.setText("");
        cmbMusteriTip.setSelectedIndex(0);
    }
}