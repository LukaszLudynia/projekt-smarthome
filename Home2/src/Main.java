import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // model systemu
        PomiarEnergii pomiarEnergii = new PomiarEnergii();
        TmpOutside tmpOutside = new TmpOutside(-20, 40);

        List<Ogrzewanie> ogrzewania = new ArrayList<>();
        List<Oswietlenie> oswietlenia = new ArrayList<>();
        List<Rolety> rolety = new ArrayList<>();
        List<MonitorDymu> monitory = new ArrayList<>();
        List<RuchCzujnik> ruchy = new ArrayList<>();
        List<ZalanieCzujnik> zalania = new ArrayList<>();

        // kilka początkowych urządzeń
        Ogrzewanie o1 = new Ogrzewanie("Ogrzewanie 1", 5);
        ogrzewania.add(o1);
        pomiarEnergii.dodajUrzadzenie(o1);

        Oswietlenie s1 = new Oswietlenie("Salon", 1.5);
        oswietlenia.add(s1);
        pomiarEnergii.dodajUrzadzenie(s1);

        MonitorDymu m1 = new MonitorDymu("Monitor dymu 1", 0.2);
        monitory.add(m1);
        pomiarEnergii.dodajUrzadzenie(m1);

        SwingUtilities.invokeLater(() -> createAndShowGUI(tmpOutside, pomiarEnergii,
                ogrzewania, oswietlenia, rolety, monitory, ruchy, zalania));
    }

    private static void createAndShowGUI(TmpOutside tmpOutside,
                                         PomiarEnergii pomiarEnergii,
                                         List<Ogrzewanie> ogrzewania,
                                         List<Oswietlenie> oswietlenia,
                                         List<Rolety> rolety,
                                         List<MonitorDymu> monitory,
                                         List<RuchCzujnik> ruchy,
                                         List<ZalanieCzujnik> zalania) {
        JFrame frame = new JFrame("SmartHome - Panel Sterowania");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        JTabbedPane tabs = new JTabbedPane();

        // --- Główna zakładka: Podsumowanie ---
        JPanel summary = new JPanel(new BorderLayout(10,10));
        JLabel tempLabel = new JLabel();
        tempLabel.setHorizontalAlignment(SwingConstants.CENTER);
        tempLabel.setFont(new Font("Arial", Font.BOLD, 16));
        updateTempLabel(tempLabel, tmpOutside);

        JLabel energyLabel = new JLabel();
        JLabel costLabel = new JLabel();
        updateEnergyLabels(pomiarEnergii, energyLabel, costLabel);

        JButton regenTemp = new JButton("Generuj nową temperaturę");
        regenTemp.addActionListener(e -> {
            tmpOutside.generujTemperature();
            updateTempLabel(tempLabel, tmpOutside);
        });

        JPanel top = new JPanel(new GridLayout(2,1));
        top.add(tempLabel);

        JPanel buttons = new JPanel();
        buttons.add(regenTemp);
        top.add(buttons);

        summary.add(top, BorderLayout.NORTH);

        JPanel energyPanel = new JPanel(new GridLayout(2,1));
        energyPanel.add(energyLabel);
        energyPanel.add(costLabel);

        JPanel center = new JPanel(new BorderLayout());
        center.add(energyPanel, BorderLayout.NORTH);

        JButton recalc = new JButton("Przelicz pobór energii");
        recalc.addActionListener(e -> {
            pomiarEnergii.nalicz();
            updateEnergyLabels(pomiarEnergii, energyLabel, costLabel);
        });
        center.add(recalc, BorderLayout.CENTER);

        summary.add(center, BorderLayout.CENTER);

        tabs.addTab("Podsumowanie", summary);

        DefaultListModel<String> heatModel = new DefaultListModel<>();
        JList<String> heatList = new JList<>(heatModel);
        JScrollPane heatScroll = new JScrollPane(heatList);
        
        for (int i = 0; i < ogrzewania.size(); i++) {
            Ogrzewanie o = ogrzewania.get(i);
            heatModel.addElement(o.getNazwa() + " - " + o.getOgrzaneStopnie() + " stopni");
        }

        JButton addHeat = new JButton("Dodaj ogrzewanie");
        JButton setTemp = new JButton("Ustal żądaną temperaturę");
        JButton removeHeat = new JButton("Usuń zaznaczone ogrzewanie");

        JPanel heatPanel = new JPanel(new BorderLayout());
        heatPanel.add(heatScroll, BorderLayout.CENTER);

        JPanel heatButtons = new JPanel();
        heatButtons.add(addHeat);
        heatButtons.add(setTemp);
        heatButtons.add(removeHeat);
        heatPanel.add(heatButtons, BorderLayout.SOUTH);

        addHeat.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Nazwa ogrzewania:", "Ogrzewanie " + (ogrzewania.size() + 1));
            String val = JOptionPane.showInputDialog(frame, "Ogrzane stopnie (np. 2.5):", "2");
            try {
                double d = Double.parseDouble(val);
                Ogrzewanie o = new Ogrzewanie(name, d);
                ogrzewania.add(o);
                pomiarEnergii.dodajUrzadzenie(o);
                heatModel.addElement(o.getNazwa() + " - " + d + " stopni");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Niepoprawna wartość");
            }
        });

        setTemp.addActionListener(e -> {
            int idx = heatList.getSelectedIndex();
            if (idx >= 0) {
                String val = JOptionPane.showInputDialog(frame, "Wprowadź docelową temperaturę:", "20");
                try {
                    double desired = Double.parseDouble(val);
                    Ogrzewanie o = ogrzewania.get(idx);
                    o.ustalOgrzewanie(tmpOutside, desired);
                    heatModel.set(idx, o.getNazwa() + " - " + o.getOgrzaneStopnie() + " stopni");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Niepoprawna wartość");
                }
            }
        });

        removeHeat.addActionListener(e -> {
            int idx = heatList.getSelectedIndex();
            if (idx >= 0) {
                Ogrzewanie o = ogrzewania.remove(idx);
                pomiarEnergii.usunUrzadzenie(o);
                heatModel.remove(idx);
            }
        });

        tabs.addTab("Ogrzewanie", heatPanel);

        // --- Oświetlenie ---
        DefaultListModel<String> lightModel = new DefaultListModel<>();
        JList<String> lightList = new JList<>(lightModel);
        JScrollPane lightScroll = new JScrollPane(lightList);
        // Wypełnij model początkowymi światłami
        for (int i = 0; i < oswietlenia.size(); i++) {
            Oswietlenie s = oswietlenia.get(i);
            lightModel.addElement(s.getNazwa() + " (" + (s.getStan() ? "ON" : "OFF") + ")");
        }

        JButton addLight = new JButton("Dodaj oświetlenie");
        JButton toggleLight = new JButton("Włącz / Wyłącz");
        JButton removeLight = new JButton("Usuń oświetlenie");

        JPanel lightPanel = new JPanel(new BorderLayout());
        lightPanel.add(lightScroll, BorderLayout.CENTER);
        JPanel lightButtons = new JPanel();
        lightButtons.add(addLight);
        lightButtons.add(toggleLight);
        lightButtons.add(removeLight);
        lightPanel.add(lightButtons, BorderLayout.SOUTH);

        addLight.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Nazwa oświetlenia:", "Salon");
            String costStr = JOptionPane.showInputDialog(frame, "Koszt energetyczny (np. 1.5):", "1.0");
            try {
                double cost = Double.parseDouble(costStr);
                Oswietlenie s = new Oswietlenie(name, cost);
                oswietlenia.add(s);
                pomiarEnergii.dodajUrzadzenie(s);
                lightModel.addElement(name + " (OFF)");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Niepoprawne dane");
            }
        });

        toggleLight.addActionListener(e -> {
            int idx = lightList.getSelectedIndex();
            if (idx >= 0) {
                Oswietlenie s = oswietlenia.get(idx);
                s.Switch(!s.getStan());
                lightModel.set(idx, s.getNazwa() + " (" + (s.getStan() ? "ON" : "OFF") + ")");
            }
        });

        removeLight.addActionListener(e -> {
            int idx = lightList.getSelectedIndex();
            if (idx >= 0) {
                Oswietlenie s = oswietlenia.remove(idx);
                pomiarEnergii.usunUrzadzenie(s);
                lightModel.remove(idx);
            }
        });

        tabs.addTab("Oświetlenie", lightPanel);

        // --- Rolety ---
        DefaultListModel<String> blindModel = new DefaultListModel<>();
        JList<String> blindList = new JList<>(blindModel);
        JScrollPane blindScroll = new JScrollPane(blindList);
        // Wypełnij model początkowy roletami
        for (int i = 0; i < rolety.size(); i++) {
            Rolety r = rolety.get(i);
            blindModel.addElement(r.getNazwa() + " (zasunięte: " + r.zasuniete + ")");
        }

        JButton addBlind = new JButton("Dodaj rolety");
        JButton upBlind = new JButton("Wsuwaj / Opuść");
        JButton removeBlind = new JButton("Usuń rolety");

        JPanel blindPanel = new JPanel(new BorderLayout());
        blindPanel.add(blindScroll, BorderLayout.CENTER);
        JPanel blindButtons = new JPanel();
        blindButtons.add(addBlind);
        blindButtons.add(upBlind);
        blindButtons.add(removeBlind);
        blindPanel.add(blindButtons, BorderLayout.SOUTH);

        addBlind.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Nazwa rolet:", "Rolety " + (rolety.size() + 1));
            Rolety r = new Rolety(name);
            rolety.add(r);
            pomiarEnergii.dodajUrzadzenie(r);
            blindModel.addElement(r.getNazwa() + " (zasunięte: " + r.zasuniete + ")");
        });

        upBlind.addActionListener(e -> {
            int idx = blindList.getSelectedIndex();
            if (idx >= 0) {
                Rolety r = rolety.get(idx);
                if (r.zasuniete) {
                    r.wsun();
                } else {
                    r.opusc_rolety();
                }
                blindModel.set(idx, r.getNazwa() + " (zasunięte: " + r.zasuniete + ")");
            }
        });

        removeBlind.addActionListener(e -> {
            int idx = blindList.getSelectedIndex();
            if (idx >= 0) {
                Rolety r = rolety.remove(idx);
                pomiarEnergii.usunUrzadzenie(r);
                blindModel.remove(idx);
            }
        });

        tabs.addTab("Rolety", blindPanel);

        // --- Czujniki ---
        JPanel sensorPanel = new JPanel(new GridLayout(3,1));

        // Dym
        DefaultListModel<String> smokeModel = new DefaultListModel<>();
        JList<String> smokeList = new JList<>(smokeModel);
        JScrollPane smokeScroll = new JScrollPane(smokeList);
        // Wypełnij model monitora dymu
        for (int i = 0; i < monitory.size(); i++) {
            MonitorDymu m = monitory.get(i);
            smokeModel.addElement(m.getNazwa() + " - " + m.raportStanu());
        }
        JButton addSmoke = new JButton("Dodaj monitor dymu");
        JButton triggerSmoke = new JButton("Wykryj dym / Reset");
        JButton removeSmoke = new JButton("Usuń monitor dymu");
        JPanel smokeP = new JPanel(new BorderLayout());
        smokeP.add(smokeScroll, BorderLayout.CENTER);
        JPanel smokeB = new JPanel();
        smokeB.add(addSmoke);
        smokeB.add(triggerSmoke);
        smokeB.add(removeSmoke);
        smokeP.add(smokeB, BorderLayout.SOUTH);

        addSmoke.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Nazwa monitora dymu:", "Monitor dymu " + (monitory.size() + 1));
            MonitorDymu m = new MonitorDymu(name, 0.2);
            monitory.add(m);
            pomiarEnergii.dodajUrzadzenie(m);
            smokeModel.addElement(m.getNazwa() + " - " + m.raportStanu());
        });

        triggerSmoke.addActionListener(e -> {
            int idx = smokeList.getSelectedIndex();
            if (idx >= 0) {
                MonitorDymu m = monitory.get(idx);
                if (m.raportStanu().contains("Brak")) {
                    m.wykrytoDym();
                } else {
                    m.reset();
                }
                smokeModel.set(idx, m.getNazwa() + " - " + m.raportStanu());
            }
        });

        removeSmoke.addActionListener(e -> {
            int idx = smokeList.getSelectedIndex();
            if (idx >= 0) {
                MonitorDymu m = monitory.remove(idx);
                pomiarEnergii.usunUrzadzenie(m);
                smokeModel.remove(idx);
            }
        });

        // Ruch
        DefaultListModel<String> motionModel = new DefaultListModel<>();
        JList<String> motionList = new JList<>(motionModel);
        JScrollPane motionScroll = new JScrollPane(motionList);
        // Wypełnij model czujników ruchu
        for (int i = 0; i < ruchy.size(); i++) {
            RuchCzujnik r = ruchy.get(i);
            motionModel.addElement(r.getNazwa() + " - " + r.raportStanu());
        }
        JButton addMotion = new JButton("Dodaj czujnik ruchu");
        JButton triggerMotion = new JButton("Wywołaj / Resetuj ruch");
        JButton removeMotion = new JButton("Usuń czujnik ruchu");
        JPanel motionP = new JPanel(new BorderLayout());
        motionP.add(motionScroll, BorderLayout.CENTER);
        JPanel motionB = new JPanel();
        motionB.add(addMotion);
        motionB.add(triggerMotion);
        motionB.add(removeMotion);
        motionP.add(motionB, BorderLayout.SOUTH);

        addMotion.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Nazwa czujnika ruchu:", "Czujnik ruchu " + (ruchy.size() + 1));
            RuchCzujnik r = new RuchCzujnik(name, 0.1);
            ruchy.add(r);
            pomiarEnergii.dodajUrzadzenie(r);
            motionModel.addElement(r.getNazwa() + " - " + r.raportStanu());
        });

        triggerMotion.addActionListener(e -> {
            int idx = motionList.getSelectedIndex();
            if (idx >= 0) {
                RuchCzujnik r = ruchy.get(idx);
                if (r.raportStanu().contains("Brak")) {
                    r.wykrytoRuch();
                } else {
                    r.brakRuchu();
                }
                motionModel.set(idx, r.getNazwa() + " - " + r.raportStanu());
            }
        });

        removeMotion.addActionListener(e -> {
            int idx = motionList.getSelectedIndex();
            if (idx >= 0) {
                RuchCzujnik r = ruchy.remove(idx);
                pomiarEnergii.usunUrzadzenie(r);
                motionModel.remove(idx);
            }
        });

        // Zalanie
        DefaultListModel<String> floodModel = new DefaultListModel<>();
        JList<String> floodList = new JList<>(floodModel);
        JScrollPane floodScroll = new JScrollPane(floodList);
        // Wypełnij model czujników zalania
        for (int i = 0; i < zalania.size(); i++) {
            ZalanieCzujnik z = zalania.get(i);
            floodModel.addElement(z.getNazwa() + " - " + z.raportStanu());
        }
        JButton addFlood = new JButton("Dodaj czujnik zalania");
        JButton triggerFlood = new JButton("Wykryj / Resetuj zalanie");
        JButton removeFlood = new JButton("Usuń czujnik zalania");
        JPanel floodP = new JPanel(new BorderLayout());
        floodP.add(floodScroll, BorderLayout.CENTER);
        JPanel floodB = new JPanel();
        floodB.add(addFlood);
        floodB.add(triggerFlood);
        floodB.add(removeFlood);
        floodP.add(floodB, BorderLayout.SOUTH);

        addFlood.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Nazwa czujnika zalania:", "Czujnik zalania " + (zalania.size() + 1));
            ZalanieCzujnik z = new ZalanieCzujnik(name, 0.1);
            zalania.add(z);
            pomiarEnergii.dodajUrzadzenie(z);
            floodModel.addElement(z.getNazwa() + " - " + z.raportStanu());
        });

        triggerFlood.addActionListener(e -> {
            int idx = floodList.getSelectedIndex();
            if (idx >= 0) {
                ZalanieCzujnik z = zalania.get(idx);
                if (z.raportStanu().contains("Brak")) {
                    z.wykrytoZalanie();
                } else {
                    z.reset();
                }
                floodModel.set(idx, z.getNazwa() + " - " + z.raportStanu());
            }
        });

        removeFlood.addActionListener(e -> {
            int idx = floodList.getSelectedIndex();
            if (idx >= 0) {
                ZalanieCzujnik z = zalania.remove(idx);
                pomiarEnergii.usunUrzadzenie(z);
                floodModel.remove(idx);
            }
        });

        sensorPanel.add(smokeP);
        sensorPanel.add(motionP);
        sensorPanel.add(floodP);

        tabs.addTab("Czujniki", sensorPanel);

        // --- Symulacja czasu ---
        JPanel simPanel = new JPanel(new BorderLayout());
        JPanel simTop = new JPanel(new GridLayout(3,1));
        JLabel dayLabel = new JLabel("Dzień: " + pomiarEnergii.getDays());
        JLabel lastDayLabel = new JLabel("Energia ostatniego dnia: " + String.format("%.2f", pomiarEnergii.getLastDayEnergy()) + " kWh");
        JLabel totalLabel = new JLabel("Całkowita zgromadzona energia: " + String.format("%.2f", pomiarEnergii.getTotalAccumulatedEnergy()) + " kWh");
        simTop.add(dayLabel);
        simTop.add(lastDayLabel);
        simTop.add(totalLabel);

        JPanel simButtons = new JPanel();
        JButton nextDay = new JButton("Następny dzień");
        JButton advanceNDays = new JButton("Przyspiesz (N dni)");
        simButtons.add(nextDay);
        simButtons.add(advanceNDays);

        simPanel.add(simTop, BorderLayout.NORTH);
        simPanel.add(simButtons, BorderLayout.SOUTH);

        // Obsługa przycisku "Następny dzień"
        nextDay.addActionListener(e -> {
            // generuj nową temperaturę
            tmpOutside.generujTemperature();
            updateTempLabel(tempLabel, tmpOutside);
            // symuluj dzień
            pomiarEnergii.advanceDay();
            // aktualizuj etykiety
            dayLabel.setText("Dzień: " + pomiarEnergii.getDays());
            lastDayLabel.setText("Energia ostatniego dnia: " + String.format("%.2f", pomiarEnergii.getLastDayEnergy()) + " kWh");
            totalLabel.setText("Całkowita zgromadzona energia: " + String.format("%.2f", pomiarEnergii.getTotalAccumulatedEnergy()) + " kWh");
            // zaktualizuj też widok energii na zakładce Podsumowanie
            updateEnergyLabels(pomiarEnergii, energyLabel, costLabel);
        });

        advanceNDays.addActionListener(e -> {
            String val = JOptionPane.showInputDialog(frame, "Ile dni przeskoczyć?", "7");
            try {
                int n = Integer.parseInt(val);
                for (int i = 0; i < n; i++) {
                    tmpOutside.generujTemperature();
                    pomiarEnergii.advanceDay();
                }
                dayLabel.setText("Dzień: " + pomiarEnergii.getDays());
                lastDayLabel.setText("Energia ostatniego dnia: " + String.format("%.2f", pomiarEnergii.getLastDayEnergy()) + " kWh");
                totalLabel.setText("Całkowita zgromadzona energia: " + String.format("%.2f", pomiarEnergii.getTotalAccumulatedEnergy()) + " kWh");
                updateTempLabel(tempLabel, tmpOutside);
                updateEnergyLabels(pomiarEnergii, energyLabel, costLabel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Niepoprawna wartość");
            }
        });

        tabs.addTab("Symulacja", simPanel);

        frame.getContentPane().add(tabs, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private static void updateTempLabel(JLabel label, TmpOutside tmpOutside) {
        label.setText("Aktualna temperatura na zewnątrz: " + String.format("%.1f", tmpOutside.getTemperatura()) + " °C");
    }

    private static void updateEnergyLabels(PomiarEnergii pomiar, JLabel energy, JLabel cost) {
        // pokaż ogólny ostatni stan i przybliżony koszt
        pomiar.nalicz();
        energy.setText("Całkowity pobór energii: " + String.format("%.2f", pomiar.getPoborEnergii()) + " kWh");
        cost.setText("Szacowany koszt: " + String.format("%.2f", pomiar.getPoborEnergii() * pomiar.cena) + " PLN");
    }
}
