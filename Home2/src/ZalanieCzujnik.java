public class ZalanieCzujnik {
    protected String nazwa;
    protected boolean czyZalane = false;
    protected double kosztEnergetyczny;
    protected double zuzycieEnergii = 0;
    public ZalanieCzujnik(String nazwa, double kosztEnergetyczny){
        this.nazwa = nazwa;
        this.kosztEnergetyczny = kosztEnergetyczny;
    }

    public ZalanieCzujnik(double kosztEnergetyczny){
        this("Czujnik zalania", kosztEnergetyczny);
    }

    public String getNazwa() {
        return nazwa;
    }

    public void setNazwa(String nazwa) {
        this.nazwa = nazwa;
    }

    public void wykrytoZalanie(){
        czyZalane = true;
        System.out.println("Czujnik zalania: Wykryto wodę!");
    }
    public void reset(){
        czyZalane = false;
        System.out.println("Czujnik zalania: Reset – brak zalania.");
    }
    public void aktualizujZuzycie(double czasPracy){
        zuzycieEnergii += kosztEnergetyczny * czasPracy;
    }
    public String raportStanu(){
        return czyZalane ? "Zalanie wykryte!" : "Brak zalania.";
    }
    public double getKosztEnergetyczny() {
        // Czujnik zalania zużywa energię tylko gdy jest w stanie alarmu
        return czyZalane ? kosztEnergetyczny : 0.0;
    }
    public void setKosztEnergetyczny(double kosztEnergetyczny) {
        this.kosztEnergetyczny = kosztEnergetyczny;
    }
    public double getZuzycieEnergii() {
        return zuzycieEnergii;
    }
}
