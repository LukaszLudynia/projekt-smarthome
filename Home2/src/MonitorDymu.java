public class MonitorDymu {
    protected String nazwa;
    protected boolean czyDym = false;
    protected double kosztEnergetyczny;
    protected double zuzycieEnergii = 0;
    public MonitorDymu(String nazwa, double kosztEnergetyczny){
        this.nazwa = nazwa;
        this.kosztEnergetyczny = kosztEnergetyczny;
    }

    public MonitorDymu(double kosztEnergetyczny){
        this("Monitor dymu", kosztEnergetyczny);
    }

    public String getNazwa() {
        return nazwa;
    }

    public void setNazwa(String nazwa) {
        this.nazwa = nazwa;
    }

    public void wykrytoDym(){
        czyDym = true;
        uruchomAlarm();
    }

    public void reset(){
        czyDym = false;
    }
    private void uruchomAlarm(){
        System.out.println("ALARM! Wykryto dym!");
    }
    public void aktualizujZuzycie(double czasPracy){
        zuzycieEnergii += kosztEnergetyczny * czasPracy;
    }
    public String raportStanu(){
        return czyDym ? "Dym wykryty!" : "Brak dymu.";
    }
    public double getZuzycieEnergii() {
        return zuzycieEnergii;
    }
    public double getKosztEnergetyczny() {
        return kosztEnergetyczny;
    }
}

