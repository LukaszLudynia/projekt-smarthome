import java.util.Random;

public class TmpOutside {
    private double temperatura;
    private double min;
    private double max;
    private Random random;

    public TmpOutside(double min, double max) {
        this.min = min;
        this.max = max;
        this.random = new Random();
        this.temperatura = generujTemperature();
    }


    public double generujTemperature() {
        temperatura = min + (max - min) * random.nextDouble();
        return temperatura;
    }


    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public double getMin() {
        return min;
    }

    public void setMin(double min) {
        this.min = min;
    }


    public double getMax() {
        return max;
    }

    public void setMax(double max) {
        this.max = max;
    }
}
