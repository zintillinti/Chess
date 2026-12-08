import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SachGui extends JFrame {
    private final Sachovnica sachovnica = new Sachovnica();
    private final SachBot bot = new SachBot();

    private final JButton[][] policka = new JButton[8][8];
    private final JLabel stavLabel = new JLabel("Na ťahu: Biely (Ty)");
    private final JLabel skoreBielaLabel = new JLabel("Skóre Hráč (Biely): 0");
    private final JLabel skoreCiernaLabel = new JLabel("Skóre Bot (Čierny): 0");
    private final JLabel vyhodaLabel = new JLabel("Materiálová výhoda: 0");
    private final JLabel chyteneBielouLabel = new JLabel("Vyhodené hráčom: -");
    private final JLabel chyteneCiernouLabel = new JLabel("Vyhodené botom: -");
    private final JComboBox<String> obtiaznostBox = new JComboBox<>(
        new String[]{"Ľahký (hĺbka 1)", "Stredný (hĺbka 2)", "Ťažký (hĺbka 3)"}
    );

    private int vybranyRiadok = -1;
    private int vybranyStlpec = -1;
    private List<Tah> legalneTahyVybranej = new ArrayList<>();
    private boolean botPremysla = false;
    private boolean koniecHry = false;

    public SachGui() {
        setTitle("Šach proti Botovi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Ľavá strana: Šachovnica 8x8
        JPanel sachovnicaPanel = new JPanel(new GridLayout(8, 8));
        sachovnicaPanel.setPreferredSize(new Dimension(600, 600));
        sachovnicaPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 3));

        Font figurkaFont = new Font("SansSerif", Font.PLAIN, 44);
        for (int r = 0; r < 8; r++) {
            for (int s = 0; s < 8; s++) {
                JButton btn = new JButton();
                btn.setFont(figurkaFont);
                btn.setFocusPainted(false);
                btn.setOpaque(true);
                btn.setBorder(BorderFactory.createLineBorder(new Color(90, 90, 90), 1));

                final int riadok = r;
                final int stlpec = s;
                btn.addActionListener(e -> spracujKlik(riadok, stlpec));

                policka[r][s] = btn;
                sachovnicaPanel.add(btn);
            }
        }

        // Pravá strana: Informačný panel a skóre
        JPanel pravyPanel = new JPanel();
        pravyPanel.setLayout(new BoxLayout(pravyPanel, BoxLayout.Y_AXIS));
        pravyPanel.setPreferredSize(new Dimension(270, 600));
        pravyPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 15));

        stavLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        skoreBielaLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        skoreCiernaLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        vyhodaLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        chyteneBielouLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        chyteneCiernouLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        obtiaznostBox.setSelectedIndex(2); // Predvolene ťažký (hĺbka 3)
        obtiaznostBox.setMaximumSize(new Dimension(240, 30));
        obtiaznostBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton novaHraBtn = new JButton("Nová hra");
        novaHraBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        novaHraBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        novaHraBtn.addActionListener(e -> resetujHru());

        pravyPanel.add(stavLabel);
        pravyPanel.add(Box.createVerticalStrut(20));
        pravyPanel.add(new JSeparator());
        pravyPanel.add(Box.createVerticalStrut(15));
        pravyPanel.add(skoreBielaLabel);
        pravyPanel.add(Box.createVerticalStrut(8));
        pravyPanel.add(skoreCiernaLabel);
        pravyPanel.add(Box.createVerticalStrut(8));
        pravyPanel.add(vyhodaLabel);
        pravyPanel.add(Box.createVerticalStrut(20));
        pravyPanel.add(chyteneBielouLabel);
        pravyPanel.add(Box.createVerticalStrut(8));
        pravyPanel.add(chyteneCiernouLabel);
        pravyPanel.add(Box.createVerticalStrut(25));
        pravyPanel.add(new JSeparator());
        pravyPanel.add(Box.createVerticalStrut(15));
        pravyPanel.add(new JLabel("Obtiažnosť bota:"));
        pravyPanel.add(Box.createVerticalStrut(5));
        pravyPanel.add(obtiaznostBox);
        pravyPanel.add(Box.createVerticalStrut(20));
        pravyPanel.add(novaHraBtn);

        add(sachovnicaPanel, BorderLayout.CENTER);
        add(pravyPanel, BorderLayout.EAST);

        aktualizujZobrazenie();
        pack();
        setLocationRelativeTo(null);
    }

    private void spracujKlik(int r, int s) {
        if (botPremysla || koniecHry || sachovnica.getNaTahu() != Farba.BIELA) {
            return;
        }

        // Skontroluj, či hráč klikol na cieľové políčko vybranej figúrky
        List<Tah> mozneCiele = new ArrayList<>();
        for (Tah t : legalneTahyVybranej) {
            if (t.doRiadku == r && t.doStlpca == s) {
                mozneCiele.add(t);
            }
        }

        if (!mozneCiele.isEmpty()) {
            Tah zvolenyTah = mozneCiele.get(0);
            if (mozneCiele.size() > 1) {
                zvolenyTah = vyberPremenuPesiaka(mozneCiele);
            }

            sachovnica.vykonajTah(zvolenyTah);
            zrusVyber();
            aktualizujZobrazenie();

            if (!skontrolujKoniecHry()) {
                spustiTahBota();
            }
            return;
        }

        // Výber vlastnej figúrky
        Figurka kliknuta = sachovnica.getFigurka(r, s);
        if (kliknuta != null && kliknuta.getFarba() == Farba.BIELA) {
            vybranyRiadok = r;
            vybranyStlpec = s;
            legalneTahyVybranej.clear();
            for (Tah t : sachovnica.dajVsetkyLegalneTahy(Farba.BIELA)) {
                if (t.zRiadku == r && t.zStlpca == s) {
                    legalneTahyVybranej.add(t);
                }
            }
        } else {
            zrusVyber();
        }
        aktualizujZobrazenie();
    }

    private Tah vyberPremenuPesiaka(List<Tah> moznostiPremeny) {
        String[] nazvy = {"Dáma (9)", "Veža (5)", "Strelec (3)", "Jazdec (3)"};
        int volba = JOptionPane.showOptionDialog(
            this,
            "Vyber figúrku pre premenu pešiaka:",
            "Premena pešiaka",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            nazvy,
            nazvy[0]
        );

        TypFigurky cielovyTyp = switch (volba) {
            case 1 -> TypFigurky.VEZA;
            case 2 -> TypFigurky.STRELEC;
            case 3 -> TypFigurky.JAZDEC;
            default -> TypFigurky.DAMA;
        };

        for (Tah t : moznostiPremeny) {
            if (t.premenaNa == cielovyTyp) return t;
        }
        return moznostiPremeny.get(0);
    }

    private void spustiTahBota() {
        botPremysla = true;
        stavLabel.setText("Na ťahu: Čierny (Bot premýšľa...)");
        int hlbka = obtiaznostBox.getSelectedIndex() + 1;

        SwingWorker<Tah, Void> worker = new SwingWorker<>() {
            @Override
            protected Tah doInBackground() {
                return bot.najdiNajlepsiTah(sachovnica.kopia(), hlbka);
            }

            @Override
            protected void done() {
                try {
                    Tah tahBota = get();
                    if (tahBota != null) {
                        sachovnica.vykonajTah(tahBota);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    botPremysla = false;
                    aktualizujZobrazenie();
                    skontrolujKoniecHry();
                }
            }
        };
        worker.execute();
    }

    private boolean skontrolujKoniecHry() {
        Farba naTahu = sachovnica.getNaTahu();
        if (sachovnica.jeSachmat(naTahu)) {
            koniecHry = true;
            String vitaz = (naTahu == Farba.CIERNA) ? "Vyhral si! Šachmat!" : "Vyhral Bot! Šachmat!";
            stavLabel.setText(vitaz);
            JOptionPane.showMessageDialog(this, vitaz, "Koniec hry", JOptionPane.INFORMATION_MESSAGE);
            return true;
        }
        if (sachovnica.jePat(naTahu)) {
            koniecHry = true;
            stavLabel.setText("Remíza - Pat!");
            JOptionPane.showMessageDialog(this, "Hra skončila remízou (Pat).", "Koniec hry", JOptionPane.INFORMATION_MESSAGE);
            return true;
        }
        return false;
    }

    private void zrusVyber() {
        vybranyRiadok = -1;
        vybranyStlpec = -1;
        legalneTahyVybranej.clear();
    }

    private void resetujHru() {
        if (botPremysla) return;
        sachovnica.inicializujSachovnicu();
        zrusVyber();
        koniecHry = false;
        aktualizujZobrazenie();
    }

    private void aktualizujZobrazenie() {
        Color svetlePolicko = new Color(240, 217, 181);
        Color tmavePolicko = new Color(181, 136, 99);
        Color vybranePolicko = new Color(246, 246, 105);
        Color moznyTahFarba = new Color(130, 185, 110);
        Color sachFarba = new Color(220, 75, 75);

        Farba naTahu = sachovnica.getNaTahu();
        boolean kralVSachu = sachovnica.jeKralVSachu(naTahu);

        for (int r = 0; r < 8; r++) {
            for (int s = 0; s < 8; s++) {
                JButton btn = policka[r][s];
                Figurka f = sachovnica.getFigurka(r, s);
                btn.setText(f != null ? f.getSymbol() : "");

                Color zakladnaFarba = ((r + s) % 2 == 0) ? svetlePolicko : tmavePolicko;
                btn.setBackground(zakladnaFarba);

                if (f != null && f.getTyp() == TypFigurky.KRAL && f.getFarba() == naTahu && kralVSachu) {
                    btn.setBackground(sachFarba);
                }
                if (r == vybranyRiadok && s == vybranyStlpec) {
                    btn.setBackground(vybranePolicko);
                }
                for (Tah t : legalneTahyVybranej) {
                    if (t.doRiadku == r && t.doStlpca == s) {
                        btn.setBackground(moznyTahFarba);
                        break;
                    }
                }
            }
        }

        if (!koniecHry && !botPremysla) {
            String sachText = kralVSachu ? " (ŠACH!)" : "";
            stavLabel.setText("Na ťahu: " + (naTahu == Farba.BIELA ? "Biely (Ty)" : "Čierny (Bot)") + sachText);
        }

        int biela = sachovnica.getSkoreBiela();
        int cierna = sachovnica.getSkoreCierna();
        skoreBielaLabel.setText("Skóre Hráč (Biely): " + biela);
        skoreCiernaLabel.setText("Skóre Bot (Čierny): " + cierna);

        int rozdiel = biela - cierna;
        if (rozdiel > 0) {
            vyhodaLabel.setText("Materiálová výhoda: +" + rozdiel + " (Biely)");
        } else if (rozdiel < 0) {
            vyhodaLabel.setText("Materiálová výhoda: +" + Math.abs(rozdiel) + " (Bot)");
        } else {
            vyhodaLabel.setText("Materiálová výhoda: Vyrovnané (0)");
        }

        chyteneBielouLabel.setText("Vyhodené hráčom: " + formatujChytene(sachovnica.getChyteneBielou()));
        chyteneCiernouLabel.setText("Vyhodené botom: " + formatujChytene(sachovnica.getChyteneCiernou()));
    }

    private String formatujChytene(List<Figurka> zoznam) {
        if (zoznam.isEmpty()) return "-";
        StringBuilder sb = new StringBuilder();
        for (Figurka f : zoznam) {
            sb.append(f.getSymbol()).append(" ");
        }
        return sb.toString().trim();
    }
}