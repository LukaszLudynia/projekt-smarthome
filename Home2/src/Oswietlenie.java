import java.util.Random;

public class Oswietlenie {
    protected String nazwa;
    protected double kosztEnergetyczny;
    protected boolean stan=false;

    private Random random = new Random();

    public Oswietlenie(String nazwa, double kosztEnergetyczny) {
        this.nazwa = nazwa;
        this.kosztEnergetyczny = kosztEnergetyczny;
    }

    public void Switch(boolean stan){
        int number = random.nextInt(100);
        if (number < 5) {
            System.out.println("Błąd: nie przesłano sygnału do modułu oświetlenia (awaria komunikacji)");
        } else if (number < 10) {
            System.out.println("Błąd: brak zasilania modułu oświetlenia. Rejestruję błąd.");
        } else {
            this.stan = stan;
            System.out.println("Oświetlenie '" + nazwa + "' ustawione na: " + (stan ? "ON" : "OFF"));
        }
    }
    public boolean getStan(){
        return stan;
    }

    public String getNazwa() { return nazwa; }

    public double getKosztEnergetyczny() {
        // Jeśli światło jest wyłączone, nie pobiera energii
        return stan ? kosztEnergetyczny : 0.0;
    }

    public void setNazwa(String nazwa) {
        this.nazwa = nazwa;
    }

    public void setKosztEnergetyczny(double kosztEnergetyczny) {
        this.kosztEnergetyczny = kosztEnergetyczny;
    }
    public void reagujNaRuch(RuchCzujnik czujnik){
        if (czujnik.czyRuch) {
            this.Switch(true);
        } else {
            this.Switch(false);
        }
    }
}
