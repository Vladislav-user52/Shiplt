public class PerishableParcel extends Parcel{


    private static final int BASE_DELIVERY_COST = 3;
    private int timeToLive;

    public PerishableParcel(String description, int weight, String deliveryAddress, int sendDay, int timeToLive) {
        super(description, weight, deliveryAddress, sendDay);
        this.timeToLive = timeToLive;
    }


    public int getTimeToLive() {
        return timeToLive;
    }

    public void setTimeToLive(int timeToLive) {
        this.timeToLive = timeToLive;
    }

    @Override
    int getBasicDeliveryCost() {
        return BASE_DELIVERY_COST;
    }

    public boolean isExpired(int currentDay) {
        if (getSendDay() + timeToLive >= currentDay) {
            return false;
        } else {
            return true;
        }
    }

}
