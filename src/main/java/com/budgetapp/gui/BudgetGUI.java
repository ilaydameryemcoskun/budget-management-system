package com.budgetapp.gui;

//İlayda Meryem Coşkun - 241201019


import com.budgetapp.adapter.CurrencyConverter;
import com.budgetapp.adapter.EurConverter;
import com.budgetapp.adapter.TlConverter;
import com.budgetapp.adapter.UsdConverter;
import com.budgetapp.decorator.RecurringTransactionDecorator;
import com.budgetapp.decorator.TransactionDecorator;
import com.budgetapp.decorator.UrgentTransactionDecorator;
import com.budgetapp.factory.NotificationFactoryProvider;
import com.budgetapp.model.*;
import com.budgetapp.observer.AlertObserver;
import com.budgetapp.service.BudgetServiceImpl;
import com.budgetapp.singleton.BudgetManager;
import com.budgetapp.strategy.ReportContext;
import com.budgetapp.strategy.ReportStrategy;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;


@Component
public class BudgetGUI extends JFrame {

    private static final Color ROSE     = Color.decode("#EFE1E1");
    private static final Color PINK     = Color.decode("#F0D2DA");
    private static final Color MAUVE    = Color.decode("#E0C1C6");
    private static final Color PURPLE   = Color.decode("#D1B4C6");
    private static final Color LAVENDER = Color.decode("#CBC4D6");
    private static final Color TEXT     = Color.decode("#3A3040");
    private static final Color TEXT_MID = Color.decode("#6B5B6E");
    private static final Color BG       = Color.decode("#FDFAFC");

    private static final Font F_PLAIN14 = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font F_PLAIN13 = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font F_BOLD17  = new Font("Segoe UI", Font.BOLD,  17);
    private static final Font F_BOLD14  = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font F_BOLD13  = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font F_BOLD11  = new Font("Segoe UI", Font.BOLD,  11);
    private static final Font F_BOLD26  = new Font("Segoe UI", Font.BOLD,  26);

    private static final CurrencyConverter[] CONVERTERS = {
        new TlConverter(), new UsdConverter(), new EurConverter()
    };
    private static final String[] TABLE_COLS = {"ID", "Başlık", "Tutar (₺)", "Tür", "Kategori", "Tarih", "Not", "Tekrarlı"};
    private static final String[] GELIR_KAT  = {"MAAS", "EK GELIR", "KIRA GELIRI", "FAIZ / TEMETTU", "HEDIYE", "SATIS GELIRI", "DIGER GELIR"};
    private static final String[] GIDER_KAT  = {"GIDA / MARKET", "KIRA / KONUT", "ULASIM", "FATURA", "EGITIM", "SAGLIK", "MAGAZA", "BORC ODEMESI", "DIGER GIDER"};

    private final BudgetServiceImpl service;
    private final BudgetManager     budgetManager = BudgetManager.getInstance();
    private JLabel  lblBalance, lblIncome, lblExpense;
    private JTable  table;
    private JTextArea reportArea;
    private DefaultListModel<String> noteListModel;

    public BudgetGUI(BudgetServiceImpl service) {
        this.service = service;
        budgetManager.addObserver(new AlertObserver(this));
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        setTitle("Bütçe Yönetim Sistemi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1050, 720));
        setLocationRelativeTo(null);
        buildUI();
        refreshAll();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        setContentPane(root);
        root.add(buildTopBar(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(F_BOLD14);
        tabs.addTab("  Genel Bakış  ",     buildDashboard());
        tabs.addTab("  İşlemler  ",        buildIslemler());
        tabs.addTab("  Raporlar  ",        buildRaporlar());
        tabs.addTab("  Bütçe Limitleri  ", buildLimitler());
        tabs.addTab("  Notlar  ",          buildNotlar());
        root.add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PURPLE);
        bar.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("Bütçe Yönetim Sistemi");
        title.setFont(F_BOLD26); title.setForeground(TEXT);
        bar.add(title, BorderLayout.WEST);

        JPanel cards = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        cards.setOpaque(false);
        lblIncome  = summaryCard(cards, "TOPLAM GELİR",  "0,00 ₺", LAVENDER);
        lblExpense = summaryCard(cards, "TOPLAM GİDER",  "0,00 ₺", PINK);
        lblBalance = summaryCard(cards, "NET BAKİYE",    "0,00 ₺", MAUVE);
        bar.add(cards, BorderLayout.EAST);
        return bar;
    }

    private JLabel summaryCard(JPanel parent, String label, String val, Color bg) {
        JPanel card = new JPanel(new GridLayout(2, 1, 2, 2));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bg.darker(), 1), new EmptyBorder(6, 14, 6, 14)));
        card.setPreferredSize(new Dimension(155, 60));

        JLabel lTop = new JLabel(label, SwingConstants.CENTER);
        lTop.setFont(F_BOLD11); lTop.setForeground(TEXT_MID);

        JLabel lBot = new JLabel(val, SwingConstants.CENTER);
        lBot.setFont(new Font("Segoe UI", Font.BOLD, 17)); lBot.setForeground(TEXT);

        card.add(lTop); card.add(lBot);
        parent.add(card);
        return lBot;
    }

    private JPanel buildDashboard() {
        JPanel p = new JPanel(new BorderLayout(20, 20));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(28, 20, 20, 20));

        JLabel info = new JLabel("<html><div style='color:#3A3040;font-family:Segoe UI;font-size:13px;line-height:1.8'>" +
            "<b style='font-size:15px'>Nasıl Kullanılır?</b><br><br>" +
            "• Gelir veya gider eklemek için <b>İşlemler</b> sekmesine gidin, bilgileri doldurun ve <b>İşlemi Kaydet</b>'e tıklayın.<br>" +
            "• Tutar girerken para birimini (TL / USD / EUR) seçebilirsiniz; dönüşüm <b>sabit kur</b> üzerinden yapılır (1 USD = 38,50 ₺ / 1 EUR = 41,80 ₺).<br>" +
            "• Bir ödemeyi <b>Acil</b> olarak işaretlerseniz, kayıt kırmızı işaretle öne çıkar ve Genel Bakış ekranında görünür.<br>" +
            "• <b>Tekrarlayan Şablon Etiketi</b> seçeneğiyle düzenli ödemeleri (kira, fatura vb.) takip edebilirsiniz.<br>" +
            "• Kategori bazlı harcama sınırı belirlemek için <b>Bütçe Limitleri</b> sekmesini kullanın; limit aşılırsa otomatik uyarı alırsınız.<br>" +
            "• Aylık özet, kategori dağılımı ve gelir/gider karşılaştırması için <b>Raporlar</b> sekmesini inceleyin." +
            "</div></html>");

        JPanel infoBox = new JPanel(new BorderLayout());
        infoBox.setBackground(ROSE);
        infoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MAUVE, 1), new EmptyBorder(20, 28, 20, 28)));
        infoBox.add(info);
        p.add(infoBox, BorderLayout.NORTH);

        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> list = styledList(model);
        list.setFixedCellHeight(44);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(sectionBorder("Yaklaşan Ödemeler Takibi"));
        styleScroll(scroll);

        JButton btnRef = softBtn("Listeyi Yenile", LAVENDER);
        btnRef.addActionListener(e -> refreshReminders(model));

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(scroll, BorderLayout.CENTER);
        bottom.add(btnRef, BorderLayout.SOUTH);
        p.add(bottom, BorderLayout.CENTER);

        refreshReminders(model);
        return p;
    }

    private void refreshReminders(DefaultListModel<String> model) {
        model.clear();
        List<Transaction> acil   = service.getAllTransactions().stream()
            .filter(t -> t.getTitle() != null && t.getTitle().contains("[ACİL]")).toList();
        List<Transaction> remind = service.getUpcomingReminders();

        if (acil.isEmpty() && remind.isEmpty()) {
            model.addElement("   Şu an için yaklaşan acil bir ödemeniz bulunmuyor."); return;
        }
        if (!acil.isEmpty()) {
            model.addElement("── 🔴 ACİL ÖDEMELER ──");
            acil.forEach(t -> model.addElement(String.format("   %-30s   %.2f ₺   [%s]", t.getTitle(), t.getAmount(), t.getDate())));
        }
        if (!remind.isEmpty()) {
            model.addElement("── YAKLAŞAN DÜZENLİ ÖDEMELER ──");
            remind.forEach(t -> model.addElement(String.format("   %-30s   %.2f ₺   [%s]", t.getTitle(), t.getAmount(), t.getDate())));
        }
    }

    private JPanel buildIslemler() {
        JPanel sol = buildEkleFormu();
        sol.setPreferredSize(new Dimension(450, 0));
        sol.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MAUVE, 1), new EmptyBorder(22, 22, 22, 22)));
        sol.setBackground(BG);

        JPanel p = new JPanel(new BorderLayout(15, 0));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(12, 0, 0, 0));
        p.add(sol, BorderLayout.WEST);
        p.add(buildIslemListesi(), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildEkleFormu() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG);

        JLabel baslik = new JLabel("Yeni İşlem Ekle");
        baslik.setFont(F_BOLD17); baslik.setForeground(TEXT);
        baslik.setBorder(new EmptyBorder(0, 0, 16, 0));
        p.add(baslik);

        JRadioButton rbGelir = radio("  Gelir"), rbGider = radio("  Gider");
        rbGelir.setSelected(true);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbGelir); bg.add(rbGider);
        JPanel turPanel = new JPanel(new GridLayout(1, 2));
        turPanel.setBackground(BG);
        turPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        turPanel.add(rbGelir); turPanel.add(rbGider);
        p.add(row("İşlem Türü", turPanel));

        JTextField txtBaslik = field();
        p.add(row("Başlık", txtBaslik));

        JTextField txtTutar = field(); txtTutar.setText("0.00");
        JComboBox<String> cmbBirim = new JComboBox<>(
            new String[]{CONVERTERS[0].getCurrencyName(), CONVERTERS[1].getCurrencyName(), CONVERTERS[2].getCurrencyName()});
        styleCombo(cmbBirim); cmbBirim.setPreferredSize(new Dimension(110, 36));
        JPanel tutarPanel = new JPanel(new BorderLayout(6, 0));
        tutarPanel.setOpaque(false);
        tutarPanel.add(txtTutar, BorderLayout.CENTER); tutarPanel.add(cmbBirim, BorderLayout.EAST);
        p.add(row("Tutar", tutarPanel));

        JComboBox<String> cmbKat = new JComboBox<>(GELIR_KAT);
        styleCombo(cmbKat);
        p.add(row("Kategori", cmbKat));
        rbGelir.addActionListener(e -> cmbKat.setModel(new DefaultComboBoxModel<>(GELIR_KAT)));
        rbGider.addActionListener(e -> cmbKat.setModel(new DefaultComboBoxModel<>(GIDER_KAT)));

        JTextField txtTarih = field();
        txtTarih.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        p.add(row("Tarih (GG-AA-YYYY)", txtTarih));

        JTextField txtNot = field();
        p.add(row("Not", txtNot));

        JCheckBox chkAcil   = checkbox("Acil Ödeme Olarak İşaretle");
        JCheckBox chkEtiket = checkbox("Tekrarlayan Şablon Etiketi Ekle");
        p.add(Box.createVerticalStrut(10));
        p.add(wrapLeft(chkAcil)); p.add(Box.createVerticalStrut(5));
        p.add(wrapLeft(chkEtiket)); p.add(Box.createVerticalStrut(20));

        JButton btnKaydet = primaryBtn("İşlemi Kaydet", PURPLE);
        btnKaydet.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnKaydet.setAlignmentX(LEFT_ALIGNMENT);
        p.add(btnKaydet);

        btnKaydet.addActionListener(e -> {
            try {
                String titleV = txtBaslik.getText().trim();
                if (titleV.isEmpty()) throw new IllegalArgumentException("Başlık boş bırakılamaz.");
                double raw = Double.parseDouble(txtTutar.getText().replace(",", "."));
                if (raw <= 0) throw new IllegalArgumentException("Tutar sıfırdan büyük olmalıdır.");

                CurrencyConverter conv = CONVERTERS[cmbBirim.getSelectedIndex()];
                boolean isAcil = chkAcil.isSelected(), isRec = chkEtiket.isSelected();

                Transaction tx = new Transaction(titleV, conv.convertToTL(raw),
                    rbGelir.isSelected() ? TransactionType.INCOME : TransactionType.EXPENSE,
                    mapKategori((String) cmbKat.getSelectedItem()),
                    LocalDate.parse(txtTarih.getText().trim(), DateTimeFormatter.ofPattern("dd-MM-yyyy")),
                    txtNot.getText().trim(), isRec, isRec ? 7 : 0);

                if (isAcil) { TransactionDecorator d = new UrgentTransactionDecorator(tx);    tx.setTitle(d.getDecoratedTitle()); tx.setNote(d.getDescription()); }
                if (isRec)  { TransactionDecorator d = new RecurringTransactionDecorator(tx); tx.setTitle(d.getDecoratedTitle()); tx.setNote(d.getDescription()); }

                if (tx.getType() == TransactionType.INCOME)
                    service.addIncome(tx.getTitle(), tx.getAmount(), tx.getCategory(), tx.getDate(), tx.getNote(), tx.isRecurring(), tx.getReminderDaysBefore());
                else
                    service.addExpense(tx.getTitle(), tx.getAmount(), tx.getCategory(), tx.getDate(), tx.getNote(), tx.isRecurring(), tx.getReminderDaysBefore());

                txtBaslik.setText(""); txtTutar.setText("0.00"); txtNot.setText("");
                chkAcil.setSelected(false); chkEtiket.setSelected(false);
                refreshAll();

                notify("SUCCESS", String.format("%.2f %s → %.2f ₺ olarak kaydedildi.%s",
                    raw, conv.getCurrencyName(), conv.convertToTL(raw), isAcil ? "\n🔴 Acil ödeme olarak uygulandı." : ""));

            } catch (NumberFormatException ex)                     { showErr("Tutar sayısal bir değer olmalıdır."); }
              catch (java.time.format.DateTimeParseException ex)   { showErr("Tarih GG-AA-YYYY formatında girilmelidir."); }
              catch (Exception ex)                                 { showErr(ex.getMessage()); }
        });
        return p;
    }

    private Category mapKategori(String kat) {
        if (kat == null) return Category.DIGER;
        return switch (kat) {
            case "MAAS"           -> Category.MAAS;
            case "EK GELIR"       -> Category.YATIRIM;
            case "KIRA GELIRI"    -> Category.KIRA;
            case "FAIZ " -> Category.YATIRIM;
            case "GIDA / MARKET"  -> Category.GIDA;
            case "KIRA / KONUT"   -> Category.KIRA;
            case "ULASIM"         -> Category.ULASIM;
            case "FATURA"         -> Category.FATURA;
            case "EGITIM"         -> Category.EGITIM;
            case "SAGLIK"         -> Category.SAGLIK;
            case "MAGAZA"         -> Category.MAGAZA;
            default               -> Category.DIGER;
        };
    }

    private JPanel buildIslemListesi() {
        table = new JTable(new Object[0][8], TABLE_COLS);
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        styleScroll(scroll); scroll.setBorder(sectionBorder("Tüm Hesap Hareketleri"));

        JButton btnSil = softBtn("Seçilen Kaydı Sil", PINK);
        JButton btnRef = softBtn("Tabloyu Yenile", LAVENDER);
        btnRef.addActionListener(e -> refreshAll());
        btnSil.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showErr("Tablodan bir satır seçin."); return; }
            if (JOptionPane.showConfirmDialog(this, "Seçilen kayıt silinsin mi?", "Onay", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                service.deleteTransaction(Long.parseLong(table.getValueAt(row, 0).toString()));
                refreshAll();
            }
        });

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setBackground(BG); toolbar.setBorder(new EmptyBorder(10, 0, 6, 0));
        toolbar.add(btnSil); toolbar.add(btnRef);

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BG);
        p.add(toolbar, BorderLayout.NORTH); p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildRaporlar() {
        List<ReportStrategy> stratejiler = ReportContext.availableStrategies();
        JComboBox<String> cmbS = new JComboBox<>();
        stratejiler.forEach(s -> cmbS.addItem(s.getReportName()));
        styleCombo(cmbS); cmbS.setPreferredSize(new Dimension(240, 36));
        JButton btnOlustur = primaryBtn("Rapor Oluştur", PURPLE);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        toolbar.setOpaque(false);
        toolbar.add(lbl("Rapor Türü:")); toolbar.add(cmbS); toolbar.add(btnOlustur);

        reportArea = new JTextArea();
        reportArea.setFont(F_PLAIN14); reportArea.setBackground(Color.WHITE);
        reportArea.setForeground(TEXT); reportArea.setEditable(false); reportArea.setLineWrap(false);
        reportArea.setBorder(new EmptyBorder(20, 24, 20, 24));
        JScrollPane scroll = new JScrollPane(reportArea);
        styleScroll(scroll); scroll.setBorder(sectionBorder("Rapor Çıktısı"));

        btnOlustur.addActionListener(e -> {
            reportArea.setText(formatReport(new ReportContext(stratejiler.get(cmbS.getSelectedIndex()))
                .executeReport(service.getAllTransactions())));
            reportArea.setCaretPosition(0);
        });

        JPanel p = new JPanel(new BorderLayout(0, 15));
        p.setBackground(ROSE); p.setBorder(new EmptyBorder(26, 18, 18, 18));
        p.add(toolbar, BorderLayout.NORTH); p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private String formatReport(String raw) {
        StringBuilder sb = new StringBuilder();
        for (String line : raw.split("\n")) {
            String t = line.trim();
            if      (t.startsWith("=====") && t.endsWith("=====")) sb.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n  ").append(t.replace("=", "").trim()).append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
            else if (t.startsWith("--")    && t.endsWith("--"))    sb.append("\n  ── ").append(t.replace("-", "").trim()).append(" ──\n\n");
            else if (!t.isEmpty())                                  sb.append("  ").append(line).append("\n");
            else                                                    sb.append("\n");
        }
        return sb.toString();
    }

    private JPanel buildLimitler() {
        String[]   labels = {"Gida / Market", "Kira / Konut", "Ulasim", "Fatura", "Egitim", "Saglik", "Magaza", "Maas", "Yatirim", "Diger"};
        Category[] cats   = {Category.GIDA, Category.KIRA, Category.ULASIM, Category.FATURA, Category.EGITIM,
                              Category.SAGLIK, Category.MAGAZA, Category.MAAS, Category.YATIRIM, Category.DIGER};

        JComboBox<String> cmbKat = new JComboBox<>(labels); styleCombo(cmbKat);
        JTextField txtLimit = field();
        JButton btn = primaryBtn("Limiti Kaydet", PURPLE);

        btn.addActionListener(e -> {
            try {
                service.setBudgetLimit(cats[cmbKat.getSelectedIndex()], Double.parseDouble(txtLimit.getText().replace(",", ".")));
                txtLimit.setText("");
                notify("SUCCESS", "Limit güncellendi.");
            } catch (Exception ex) { showErr("Geçersiz limit tutarı."); }
        });

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(12, 10, 12, 10); g.fill = GridBagConstraints.HORIZONTAL;

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MAUVE, 1), new EmptyBorder(35, 50, 35, 50)));

        JLabel baslik = new JLabel("Kategori Tabanlı Bütçe Sınırı");
        baslik.setFont(F_BOLD17); baslik.setForeground(TEXT);

        g.gridy = 0; g.gridwidth = 2;                    form.add(baslik, g);
        g.gridy = 1; g.gridwidth = 1; g.gridx = 0;       form.add(lbl("Kategori:"), g);
        g.gridx = 1;                                      form.add(cmbKat, g);
        g.gridy = 2; g.gridx = 0;                        form.add(lbl("Limit (₺):"), g);
        g.gridx = 1;                                      form.add(txtLimit, g);
        g.gridy = 3; g.gridx = 0; g.gridwidth = 2;       form.add(btn, g);

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG); outer.add(form);
        return outer;
    }

    private JPanel buildNotlar() {
        noteListModel = new DefaultListModel<>();
        JList<String> list = styledList(noteListModel);
        list.setFixedCellHeight(42);

        JLabel lNotlar = new JLabel("  Notlar");
        lNotlar.setFont(new Font("Segoe UI", Font.BOLD, 15)); lNotlar.setForeground(TEXT);
        lNotlar.setBackground(LAVENDER); lNotlar.setOpaque(true);
        lNotlar.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane listScroll = new JScrollPane(list); styleScroll(listScroll);

        JPanel sol = new JPanel(new BorderLayout(0, 8));
        sol.setBackground(BG); sol.setPreferredSize(new Dimension(295, 0));
        sol.add(lNotlar, BorderLayout.NORTH); sol.add(listScroll, BorderLayout.CENTER);

        JTextField txtBaslik = field();
        JTextArea  txtIcerik = new JTextArea(8, 30);
        txtIcerik.setFont(F_PLAIN14); txtIcerik.setLineWrap(true); txtIcerik.setWrapStyleWord(true);
        txtIcerik.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MAUVE, 1), new EmptyBorder(10, 12, 10, 12)));

        JButton btnKaydet = primaryBtn("Notu Kaydet", PURPLE);
        JButton btnSil    = softBtn("Seçili Notu Sil", PINK);
        JPanel  btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setBackground(BG); btns.add(btnKaydet); btns.add(btnSil);

        JPanel form = new JPanel(new BorderLayout(0, 10));
        form.setBackground(BG);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MAUVE, 1), new EmptyBorder(20, 20, 20, 20)));
        form.add(row("Not Başlığı", txtBaslik), BorderLayout.NORTH);
        form.add(new JScrollPane(txtIcerik),    BorderLayout.CENTER);
        form.add(btns,                          BorderLayout.SOUTH);

        list.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int idx = list.getSelectedIndex();
            if (idx < 0) return;
            List<UserNote> notes = service.getAllNotes();
            if (idx >= notes.size()) return;
            txtBaslik.setText(notes.get(idx).getTitle());
            txtIcerik.setText(notes.get(idx).getContent());
            txtIcerik.setCaretPosition(0);
        });

        btnKaydet.addActionListener(e -> {
            String t = txtBaslik.getText().trim(), b = txtIcerik.getText().trim();
            if (t.isEmpty() || b.isEmpty()) { showErr("Başlık ve içerik boş bırakılamaz."); return; }
            service.addNote(t, b); txtBaslik.setText(""); txtIcerik.setText(""); refreshNotes();
        });
        btnSil.addActionListener(e -> {
            int idx = list.getSelectedIndex();
            if (idx < 0) { showErr("Listeden bir not seçin."); return; }
            service.deleteNote(service.getAllNotes().get(idx).getId());
            txtBaslik.setText(""); txtIcerik.setText(""); refreshNotes();
        });

        JPanel p = new JPanel(new BorderLayout(15, 0));
        p.setBackground(BG); p.setBorder(new EmptyBorder(22, 15, 15, 15));
        p.add(sol, BorderLayout.WEST); p.add(form, BorderLayout.CENTER);
        return p;
    }

    public void refreshAll() {
        service.recalculateFromDb();
        lblBalance.setText(String.format("%.2f ₺", budgetManager.getTotalBalance()));
        lblIncome .setText(String.format("%.2f ₺", budgetManager.getTotalIncome()));
        lblExpense.setText(String.format("%.2f ₺", budgetManager.getTotalExpense()));
        refreshTable(); refreshNotes();
    }

    private void refreshTable() {
        if (table == null) return;
        List<Transaction> list = service.getAllTransactions();
        Object[][] data = new Object[list.size()][8];
        for (int i = 0; i < list.size(); i++) {
            Transaction t = list.get(i);
            data[i] = new Object[]{ t.getId(), t.getTitle(), String.format("%.2f ₺", t.getAmount()),
                t.getType() == TransactionType.INCOME ? "Gelir" : "Gider",
                t.getCategory() != null ? t.getCategory().name() : "",
                t.getDate(), t.getNote() != null ? t.getNote() : "", t.isRecurring() ? "Evet" : "Hayır" };
        }
        table.setModel(new javax.swing.table.DefaultTableModel(data, TABLE_COLS) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        styleTable(table);
    }

    private void refreshNotes() {
        if (noteListModel == null) return;
        noteListModel.clear();
        service.getAllNotes().forEach(n -> noteListModel.addElement("  " + n.getTitle() + "   [" + n.getCreatedDate() + "]"));
    }

    private void notify(String type, String msg) {
        NotificationFactoryProvider.getFactory(type).createDialog().show(this, msg);
    }
    private void showErr(String msg) { notify("WARNING", msg); }


    private JPanel row(String label, JComponent comp) {
        JPanel r = new JPanel(new BorderLayout(15, 0));
        r.setBackground(BG); r.setBorder(new EmptyBorder(6, 0, 6, 0));
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        JLabel l = new JLabel(label);
        l.setFont(F_BOLD13); l.setForeground(TEXT); l.setPreferredSize(new Dimension(158, 28));
        r.add(l, BorderLayout.WEST); r.add(comp, BorderLayout.CENTER);
        return r;
    }

    private JPanel wrapLeft(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(BG); p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(c); return p;
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text); l.setFont(F_BOLD14); l.setForeground(TEXT); return l;
    }

    private JTextField field() {
        JTextField f = new JTextField(24);
        f.setFont(F_PLAIN14);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MAUVE, 1), new EmptyBorder(8, 12, 8, 12)));
        return f;
    }

    private JButton softBtn(String text, Color border) {
        JButton b = new JButton(text);
        b.setFont(F_BOLD13); b.setBackground(BG); b.setForeground(TEXT); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(border, 2), new EmptyBorder(8, 18, 8, 18)));
        return b;
    }

    private JButton primaryBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(F_BOLD14); b.setBackground(bg); b.setForeground(TEXT); b.setFocusPainted(false); b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bg.darker(), 1), new EmptyBorder(10, 22, 10, 22)));
        return b;
    }

    private JRadioButton radio(String text) {
        JRadioButton r = new JRadioButton(text);
        r.setFont(F_PLAIN14); r.setForeground(TEXT); r.setBackground(BG); return r;
    }

    private JCheckBox checkbox(String text) {
        JCheckBox cb = new JCheckBox(text);
        cb.setFont(F_PLAIN14); cb.setForeground(TEXT); cb.setBackground(BG); return cb;
    }

    private <T> void styleCombo(JComboBox<T> cb) {
        cb.setBackground(Color.WHITE); cb.setForeground(TEXT); cb.setFont(F_PLAIN14);
    }

    private void styleTable(JTable t) {
        t.setRowHeight(38); t.setShowGrid(true); t.setGridColor(new Color(220, 210, 220));
        t.setBackground(Color.WHITE); t.setForeground(TEXT); t.setFont(F_PLAIN13);
        t.setSelectionBackground(PINK); t.setSelectionForeground(TEXT);
        t.getTableHeader().setBackground(LAVENDER); t.getTableHeader().setForeground(TEXT);
        t.getTableHeader().setFont(F_BOLD13);
    }

    private void styleScroll(JScrollPane s) {
        s.getViewport().setBackground(Color.WHITE);
        s.setBorder(BorderFactory.createLineBorder(MAUVE, 1));
    }

    private <T> JList<T> styledList(DefaultListModel<T> model) {
        JList<T> list = new JList<>(model);
        list.setBackground(Color.WHITE); list.setForeground(TEXT);
        list.setFont(F_PLAIN14); list.setSelectionBackground(PINK); list.setSelectionForeground(TEXT);
        return list;
    }

    private TitledBorder sectionBorder(String label) {
        TitledBorder tb = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(MAUVE, 1), " " + label + " ");
        tb.setTitleColor(TEXT_MID); tb.setTitleFont(F_BOLD13);
        return tb;
    }
}