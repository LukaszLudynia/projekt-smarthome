public class Ogrzewanie {
    protected String nazwa;
    protected double ogrzaneStopnie;
    protected double kosztEnergetyczny;

    public Ogrzewanie(String nazwa, double ogrzaneStopnie){
        this.nazwa = nazwa;
        this.ogrzaneStopnie=ogrzaneStopnie;
        this.kosztEnergetyczny=ogrzaneStopnie*10;
    }

    public Ogrzewanie(double ogrzaneStopnie){
        this("Ogrzewanie", ogrzaneStopnie);
    }

    public String getNazwa() {
        return nazwa;
    }

    public void setNazwa(String nazwa) {
        this.nazwa = nazwa;
    }

    public void ustalOgrzewanie(TmpOutside outsideTemp, double desiredTemp) {
        double roznica = desiredTemp - outsideTemp.getTemperatura();
        if (roznica > 0) {
            setOgrzaneStopnie(roznica);
            setKosztEnergetyczny(roznica * 10);
            System.out.println("Grzejnik ma ogrzać o " + roznica + " stopni.");
            System.out.println("Koszt energii wynosi: " + getKosztEnergetyczny() + " jednostek.");
        } else {
            System.out.println("Temperatura zewnętrzna jest wyższa lub równa pożądanej. Grzejnik nie jest potrzebny.");
        }
    }

    public void setKosztEnergetyczny(double kosztEnergetyczny) {
        this.kosztEnergetyczny = kosztEnergetyczny;
    }

    public void setOgrzaneStopnie(double ogrzaneStopnie) {
        this.ogrzaneStopnie = ogrzaneStopnie;
    }

    public double getKosztEnergetyczny() {
        return kosztEnergetyczny;
    }

    public double getOgrzaneStopnie() {
        return ogrzaneStopnie;
    }
}
