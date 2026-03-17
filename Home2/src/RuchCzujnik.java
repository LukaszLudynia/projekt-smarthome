public class RuchCzujnik {
    protected String nazwa;
    protected boolean czyRuch = false;
    protected double kosztEnergetyczny;
    protected double zuzycieEnergii = 0;

    public RuchCzujnik(String nazwa, double kosztEnergetyczny){
        this.nazwa = nazwa;
        this.kosztEnergetyczny = kosztEnergetyczny;
    }

    public RuchCzujnik(double kosztEnergetyczny){
        this("Czujnik ruchu", kosztEnergetyczny);
    }

    public String getNazwa() {
        return nazwa;
    }

    public void setNazwa(String nazwa) {
        this.nazwa = nazwa;
    }

    public void wykrytoRuch(){
        czyRuch = true;
        System.out.println("Czujnik ruchu: Wykryto ruch!");
    }
    public void brakRuchu(){
        czyRuch = false;
        System.out.println("Czujnik ruchu: Brak ruchu.");
    }
    public void aktualizujZuzycie(double czasPracy){
        zuzycieEnergii += kosztEnergetyczny * czasPracy;
    }
    public String raportStanu(){
        return czyRuch ? "Ruch wykryty!" : "Brak ruchu.";
    }
    public double getKosztEnergetyczny() {
        // Czujnik zużywa energię tylko gdy jest aktywny (np. wykryto ruch)
        return czyRuch ? kosztEnergetyczny : 0.0;
    }
    public void setKosztEnergetyczny(double kosztEnergetyczny) {
        this.kosztEnergetyczny = kosztEnergetyczny;
    }
    public double getZuzycieEnergii() {
        return zuzycieEnergii;
    }
}

