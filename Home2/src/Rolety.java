import java.util.Random;

public class Rolety {
    protected String nazwa;
    boolean zasuniete;
    boolean mechanizm_zablokowany;

    protected double kosztEnergetyczny;

    Random random = new Random();

    public Rolety(String nazwa){
        this.nazwa = nazwa;
        zasuniete = false;
        mechanizm_zablokowany = false;
    }

    public Rolety(){
        this("Rolety");
    }

    public String getNazwa(){
        return nazwa;
    }

    public void setNazwa(String nazwa){
        this.nazwa = nazwa;
    }
    public void opusc_rolety(){
        if (mechanizm_zablokowany == false) {
            zasuniete = true;
        } else {
            System.out.println("Błąd, rolety są zablokowane");
        }
        int number = random.nextInt(100);

        if (number < 5) {
            mechanizm_zablokowany = true;
        }
    }
    public void wsun(){
        if (mechanizm_zablokowany == false) {
            zasuniete = false;
        } else {
            System.out.println("Błąd, rolety są zablokowane");
        }
        int number = random.nextInt(100);

        if (number < 5) {
            mechanizm_zablokowany = true;
        }
    }
    public double getKosztEnergetyczny() {
        return kosztEnergetyczny;
    }
    public void setKosztEnergetyczny(double kosztEnergetyczny) {
        this.kosztEnergetyczny = kosztEnergetyczny;
    }
}
