import java.io.Serializable;

public class Donor implements Serializable {
    private static final long serialVersionUID = 1L;
    int id;
    String name, email, phone;
    BloodGroup bloodGroup;
    Availability availability;

    public Donor(int id, String name, String email, String phone,
                 BloodGroup bloodGroup, Availability availability) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.bloodGroup = bloodGroup;
        this.availability = availability;
    }

    public String toString() {
        return id + " - " + name + " (" + bloodGroup + ")";
    }
}
