import java.io.*;
import java.nio.file.*;
import java.util.*;

public class DataStore {
    final ArrayList<Donor> donors;
    final ArrayList<BloodRequest> requests;
    final ArrayList<Donation> donations;
    private final Path directory;

    public DataStore(Path directory) throws IOException, ClassNotFoundException {
        this.directory = directory;
        Files.createDirectories(directory);
        donors = load("donors.dat", Donor.class);
        requests = load("requests.dat", BloodRequest.class);
        donations = load("donations.dat", Donation.class);
        for (Donation d : donations) {
            if (donor(d.donorId) == null || request(d.requestId) == null)
                throw new IOException("Invalid stored donation relationship.");
        }
        save();
    }

    private <T> ArrayList<T> load(String filename, Class<T> type)
            throws IOException, ClassNotFoundException {
        Path file = directory.resolve(filename);
        ArrayList<T> list = new ArrayList<>();
        if (!Files.exists(file)) return list;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            Object data = in.readObject();
            if (!(data instanceof ArrayList<?>))
                throw new IOException("Invalid data file: " + filename);
            for (Object item : (ArrayList<?>) data) list.add(type.cast(item));
        }
        return list;
    }

    private void write(String filename, Object data) throws IOException {
        Path file = directory.resolve(filename);
        Path temp = directory.resolve(filename + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
            out.writeObject(data);
        }
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    public void save() throws IOException {
        write("donors.dat", donors);
        write("requests.dat", requests);
        write("donations.dat", donations);
    }

    public Donor donor(int id) {
        for (Donor d : donors) if (d.id == id) return d;
        return null;
    }

    public BloodRequest request(int id) {
        for (BloodRequest r : requests) if (r.id == id) return r;
        return null;
    }

    public Donation donation(int id) {
        for (Donation d : donations) if (d.id == id) return d;
        return null;
    }

    int nextDonorId() {
        int max = 0;
        for (Donor d : donors) max = Math.max(max, d.id);
        return max + 1;
    }

    int nextRequestId() {
        int max = 0;
        for (BloodRequest r : requests) max = Math.max(max, r.id);
        return max + 1;
    }

    int nextDonationId() {
        int max = 0;
        for (Donation d : donations) max = Math.max(max, d.id);
        return max + 1;
    }

    private void requireAdmin(boolean admin) {
        if (!admin) throw new IllegalArgumentException("Administrator permission required.");
    }

    public boolean linkedDonor(int id) {
        for (Donation d : donations) if (d.donorId == id) return true;
        return false;
    }

    public boolean linkedRequest(int id) {
        for (Donation d : donations) if (d.requestId == id) return true;
        return false;
    }

    // Allocation and suggestion calculations are derived from the link records.
    public int allocated(int requestId) { return allocatedExcept(requestId, 0); }
    public int allocatedExcept(int requestId, int excludedId) {
        int units = 0;
        for (Donation d : donations) if (d.requestId == requestId && d.id != excludedId) units += d.quantity;
        return units;
    }
    public int remaining(BloodRequest request) {
        return Math.max(0, request.quantity - allocated(request.id));
    }
    public ArrayList<Donor> suggestions(BloodRequest r, Donation editing) {
        ArrayList<Donor> result = new ArrayList<>();
        if (r == null) return result;
        for (Donor d : donors) {
            if (d.bloodGroup == r.bloodGroup && (d.availability == Availability.Available
                    || (editing != null && d.id == editing.donorId))) result.add(d);
        }
        result.sort(Comparator.comparing(d -> d.name.toLowerCase(Locale.ROOT)));
        return result;
    }

    public boolean empty() { return donors.isEmpty() && requests.isEmpty() && donations.isEmpty(); }

    // Fictional records for classroom presentations only.
    public void loadDemoData(boolean admin, String owner) throws IOException {
        requireAdmin(admin);
        if (!empty()) throw new IllegalArgumentException("Sample data can only be loaded into an empty project.");
        BloodGroup[] groups = {
            BloodGroup.A_POS,BloodGroup.A_POS,BloodGroup.A_POS,BloodGroup.A_POS,BloodGroup.A_POS,
            BloodGroup.O_POS,BloodGroup.O_POS,BloodGroup.O_POS,BloodGroup.O_POS,
            BloodGroup.B_POS,BloodGroup.B_POS,BloodGroup.B_POS,BloodGroup.AB_POS,BloodGroup.AB_POS,
            BloodGroup.A_NEG,BloodGroup.O_NEG,BloodGroup.B_NEG,BloodGroup.AB_NEG
        };
        String[] names = {"Ayaan (Demo)","Nusrat (Demo)","Rafi (Demo)","Maya (Demo)","Arif (Demo)",
            "Samira (Demo)","Tanim (Demo)","Nadia (Demo)","Fahim (Demo)","Sadia (Demo)",
            "Imran (Demo)","Tania (Demo)","Rohan (Demo)","Safa (Demo)","Mubin (Demo)",
            "Anika (Demo)","Nabil (Demo)","Rima (Demo)"};
        for(int i=0;i<groups.length;i++)
            donors.add(new Donor(i+1,names[i],"donor"+(i+1)+"@example.test",
                String.format(Locale.ROOT,"000000%05d",i+1),groups[i],Availability.Available));
        BloodGroup[] requested = {BloodGroup.A_POS,BloodGroup.O_POS,BloodGroup.B_POS,
            BloodGroup.A_POS,BloodGroup.O_NEG,BloodGroup.AB_POS,BloodGroup.O_NEG,BloodGroup.A_NEG,
            BloodGroup.B_NEG,BloodGroup.AB_NEG,BloodGroup.O_POS,BloodGroup.B_POS};
        String[] patient = {"Hasan (Demo)","Sumi (Demo)","Karim (Demo)","Farah (Demo)","Naim (Demo)",
            "Rupa (Demo)","Adnan (Demo)","Lima (Demo)","Tamim (Demo)","Nila (Demo)","Rumi (Demo)","Asha (Demo)"};
        String[] hospital = {"Demo General Hospital","Demo Medical Center","Demo City Clinic"};
        int[] units={1,2,1,2,1,2,1,1,1,1,1,2};
        for(int i=0;i<requested.length;i++) {
            Calendar date=Calendar.getInstance();date.add(Calendar.DATE,-(requested.length-i));
            requests.add(new BloodRequest(i+1,patient[i],
                String.format(Locale.ROOT,"000001%05d",i+1),requested[i],hospital[i%3],
                units[i],date.getTime(),RequestStatus.Pending,owner));
        }
        int[] donorIds={1,6,10,2,3,16};
        int[] requestIds={1,2,3,4,4,5};
        for(int i=0;i<donorIds.length;i++){
            Calendar date=Calendar.getInstance();date.add(Calendar.DATE,-(donorIds.length-i-1));
            donations.add(new Donation(i+1,donorIds[i],requestIds[i],date.getTime(),1,"Sample allocation"));
            donor(donorIds[i]).availability=Availability.Unavailable;
            request(requestIds[i]).status=RequestStatus.Matched;
        }
        request(1).status=RequestStatus.Completed;
        request(3).status=RequestStatus.Completed;
        request(5).status=RequestStatus.Completed;
        request(10).status=RequestStatus.Cancelled;
        save();
    }

    public void saveDonor(Donor d, boolean admin) throws IOException {
        Donor old = donor(d.id);
        if (old != null) requireAdmin(admin);
        if (d.name.isEmpty() || !Accounts.validEmail(d.email) || !validPhone(d.phone))
            throw new IllegalArgumentException("Enter name, valid email and phone (7-15 digits, optional +).");
        for (Donor item : donors)
            if (item.id != d.id && (item.email.equalsIgnoreCase(d.email) || item.phone.equals(d.phone)))
                throw new IllegalArgumentException("Email or phone already exists.");
        if (old != null && linkedDonor(d.id)) {
            if (old.bloodGroup != d.bloodGroup)
                throw new IllegalArgumentException("Remove related donations before changing blood group.");
            if (d.availability == Availability.Available)
                for (Donation match : donations)
                    if (match.donorId == d.id && request(match.requestId).status == RequestStatus.Matched)
                        throw new IllegalArgumentException("This donor is assigned to an active request.");
        }
        if (old != null) donors.set(donors.indexOf(old), d);
        else donors.add(d);
        save();
    }

    public void deleteDonor(int id, boolean admin) throws IOException {
        requireAdmin(admin);
        if (linkedDonor(id)) throw new IllegalArgumentException("Delete related donation records first.");
        donors.remove(donor(id));
        save();
    }

    public static boolean validPhone(String phone) {
        return phone.matches("\\+?[0-9]{7,15}");
    }

    public void saveRequest(BloodRequest r, boolean admin) throws IOException {
        BloodRequest old = request(r.id);
        if (old != null) requireAdmin(admin);
        if (r.patientName.isEmpty() || r.hospital.isEmpty() || !validPhone(r.phone) || r.quantity <= 0)
            throw new IllegalArgumentException("Enter patient, valid phone, hospital and positive quantity.");
        boolean linked = linkedRequest(r.id);
        int units=allocated(r.id);
        if (r.quantity < units && (old == null || r.quantity != old.quantity))
            throw new IllegalArgumentException("Requested quantity cannot be less than allocated quantity.");
        if(r.status==RequestStatus.Completed && units<r.quantity && (old==null || old.status!=RequestStatus.Completed || old.quantity!=r.quantity))
            throw new IllegalArgumentException("Allocate the full requested quantity before completing this request.");
        if (linked && old.bloodGroup != r.bloodGroup)
            throw new IllegalArgumentException("Remove related donations before changing blood group.");
        if (linked && (r.status == RequestStatus.Pending || r.status == RequestStatus.Cancelled))
            throw new IllegalArgumentException("Remove related donations before reopening or cancelling.");
        if (!linked && (r.status == RequestStatus.Matched || r.status == RequestStatus.Completed))
            throw new IllegalArgumentException("Match a donor before setting this status.");
        if (old != null) requests.set(requests.indexOf(old), r);
        else requests.add(r);
        save();
    }

    public void deleteRequest(int id, boolean admin) throws IOException {
        requireAdmin(admin);
        if (linkedRequest(id)) throw new IllegalArgumentException("Delete related donation records first.");
        requests.remove(request(id));
        save();
    }

    public void saveDonation(Donation d, boolean admin) throws IOException {
        requireAdmin(admin);
        Donor donor = donor(d.donorId);
        BloodRequest request = request(d.requestId);
        Donation old = donation(d.id);
        if (donor == null || request == null || d.quantity <= 0)
            throw new IllegalArgumentException("Choose a donor and request, and enter positive quantity.");
        if (donor.bloodGroup != request.bloodGroup)
            throw new IllegalArgumentException("Blood groups must match exactly in this demo.");
        boolean sameDonor = old != null && old.donorId == d.donorId;
        boolean sameRequest = old != null && old.requestId == d.requestId;
        if (allocatedExcept(d.requestId, d.id) + d.quantity > request.quantity &&
                !(sameRequest && old.quantity == d.quantity))
            throw new IllegalArgumentException("Quantity exceeds the remaining requested units.");
        if(request.status==RequestStatus.Completed && allocatedExcept(d.requestId,d.id)+d.quantity<request.quantity)
            throw new IllegalArgumentException("Reopen the completed request to Matched before reducing its allocation.");
        if (!sameDonor && donor.availability != Availability.Available)
            throw new IllegalArgumentException("Choose an available donor.");
        if (request.status == RequestStatus.Cancelled ||
                (request.status == RequestStatus.Completed && (!sameDonor || !sameRequest)))
            throw new IllegalArgumentException("This request is closed.");
        for (Donation item : donations) {
            if (item.id != d.id && item.requestId == d.requestId && item.donorId == d.donorId)
                throw new IllegalArgumentException("This donor is already linked to that request.");
        }
        if (old != null) {
            donations.remove(old);
            if (!sameDonor || !sameRequest) release(old);
        }
        donations.add(d);
        donor.availability = Availability.Unavailable;
        if (request.status == RequestStatus.Pending) request.status = RequestStatus.Matched;
        save();
    }

    private void release(Donation old) {
        Donor donor = donor(old.donorId);
        BloodRequest request = request(old.requestId);
        if (!linkedDonor(old.donorId)) donor.availability = Availability.Available;
        if (!linkedRequest(old.requestId) &&
                (request.status == RequestStatus.Matched || request.status == RequestStatus.Completed))
            request.status = RequestStatus.Pending;
        else if(request.status==RequestStatus.Completed && allocated(request.id)<request.quantity)
            request.status=RequestStatus.Matched;
    }

    public void deleteDonation(int id, boolean admin) throws IOException {
        requireAdmin(admin);
        Donation d = donation(id);
        if (d == null) return;
        donations.remove(d);
        release(d);
        save();
    }

    public String matchedContacts(int requestId) {
        ArrayList<String> contacts = new ArrayList<>();
        for (Donation match : donations) {
            if (match.requestId == requestId) {
                Donor d = donor(match.donorId);
                contacts.add(d.name + " (" + d.phone + ")");
            }
        }
        return String.join("; ", contacts);
    }
}
