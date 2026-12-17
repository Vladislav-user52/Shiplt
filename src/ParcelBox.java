import java.util.ArrayList;

public class ParcelBox <T extends Parcel> {

    private int boxWeight = 0;
    private int maxBoxWeight;
    private final ArrayList<T> parcelsInBox = new ArrayList<>();

    public ParcelBox(int maxBoxWeight) {
        this.maxBoxWeight = maxBoxWeight;
    }


    public int getMaxBoxWeight() {
        return maxBoxWeight;
    }

    public void setMaxBoxWeight(int maxBoxWeight) {
        this.maxBoxWeight = maxBoxWeight;
    }

    public void addParcel(T parcel) {
        if (boxWeight + parcel.getWeight() <= maxBoxWeight) {
            parcelsInBox.add(parcel);
            boxWeight += parcel.getWeight();
        } else {
            System.out.println("Эта посылка заполнена!");
        }
    }

    public void getAllParcels() {
        for (T parcel : parcelsInBox) {
            System.out.println(parcel);
        }
    }
}
