import java.io.Serializable;
import java.util.Date;

public class BloodRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    int id, quantity;
    String patientName, phone, hospital, requesterEmail;
    BloodGroup bloodGroup;
    Date requestDate;
    RequestStatus status;

    public BloodRequest(int id, String patientName, String phone,
                        BloodGroup bloodGroup, String hospital, int quantity,
                        Date requestDate, RequestStatus status, String requesterEmail) {
        this.id = id;
        this.patientName = patientName;
        this.phone = phone;
        this.bloodGroup = bloodGroup;
        this.hospital = hospital;
        this.quantity = quantity;
        this.requestDate = new Date(requestDate.getTime());
        this.status = status;
        this.requesterEmail = requesterEmail;
    }

    public String toString() {
        return id + " - " + patientName + " (" + bloodGroup + ", " + status + ")";
    }
}
