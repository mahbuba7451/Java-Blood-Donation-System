import java.io.Serializable;
import java.util.Date;

public class Donation implements Serializable {
    private static final long serialVersionUID = 1L;
    int id, donorId, requestId, quantity;
    Date donationDate;
    String notes;

    public Donation(int id, int donorId, int requestId, Date donationDate,
                    int quantity, String notes) {
        this.id = id;
        this.donorId = donorId;
        this.requestId = requestId;
        this.donationDate = new Date(donationDate.getTime());
        this.quantity = quantity;
        this.notes = notes;
    }
}
