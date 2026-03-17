import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PomiarEnergii {
    double poborEnergii; // ostatnie naliczenie (np. dzienne)
    boolean awariaCzujnika;
    double cena = 1.09;
    Random random = new Random();

    // lista urządzeń
    private List<Object> urzadzenia = new ArrayList<>();

    // symulacja czasu
    private double totalAccumulatedEnergy = 0.0; // suma energii przez wszystkie dni
    private int days = 0; // liczba przeskoczonych dni
    private double lastDayEnergy = 0.0; // energia ostatniego dnia

    public PomiarEnergii() {
        poborEnergii = 0.0;
        awariaCzujnika = false;
    }

    // dodajemy dowolny obiekt, który ma kosztEnergetyczny
    public void dodajUrzadzenie(Object u) {
        urzadzenia.add(u);
    }

    public void usunUrzadzenie(Object u) {
        urzadzenia.remove(u);
    }

    // naliczanie całkowitego kosztu (dla bieżącego stanu urządzeń)
    public void nalicz() {
        poborEnergii = 0.0;
        for (Object u : urzadzenia) {
            try {
                // wywołanie metody getKosztEnergetyczny przez refleksję
                double koszt = (double) u.getClass()
                        .getMethod("getKosztEnergetyczny")
                        .invoke(u);
                poborEnergii += koszt;
            } catch (Exception e) {
                System.out.println("Obiekt nie ma metody getKosztEnergetyczny: " + u.getClass().getName());
            }
        }
    }

    // symulacja jednego dnia: naliczaj zużycie na podstawie aktualnego stanu urządzeń
    public void advanceDay() {
        // nalicz energię dla jednego dnia na podstawie aktualnych stanów urządzeń
        nalicz();
        lastDayEnergy = poborEnergii;
        totalAccumulatedEnergy += lastDayEnergy;
        days++;

        // jeśli urządzenie posiada metodę aktualizujZuzycie(double czasPracy), wywołaj ją (czas = 1 dzień)
        for (Object u : urzadzenia) {
            try {
                java.lang.reflect.Method m = u.getClass().getMethod("aktualizujZuzycie", double.class);
                m.invoke(u, 1.0);
            } catch (NoSuchMethodException ns) {
                // ignoruj — urządzenie nie ma takiej metody
            } catch (Exception ex) {
                System.out.println("Błąd przy aktualizacji zużycia dla: " + u.getClass().getSimpleName());
            }
        }
    }

    public void podsumowanie() {
        System.out.println("Lista aktywnych urządzeń:");
        for (Object u : urzadzenia) {
            System.out.println(" - " + u.getClass().getSimpleName());
        }

        System.out.println("Całkowity pobór energii: " + poborEnergii + " kWh");
        System.out.println("Estimated energy cost (1,09zł/kWh): " + String.format("%.2f", poborEnergii * cena) + " PLN");

    }

    public double getPoborEnergii() {
        return poborEnergii;
    }

    public double getTotalAccumulatedEnergy() {
        return totalAccumulatedEnergy;
    }

    public int getDays() {
        return days;
    }

    public double getLastDayEnergy() {
        return lastDayEnergy;
    }

}
