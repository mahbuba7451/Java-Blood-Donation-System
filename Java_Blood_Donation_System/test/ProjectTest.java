import java.nio.file.*;
import java.util.Date;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class ProjectTest {
    private static int assertions;

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        assertions++;
    }

    interface Checked { void run() throws Exception; }

    static void rejects(Checked action, String message) throws Exception {
        try {
            action.run();
            throw new AssertionError("Expected rejection: " + message);
        } catch (IllegalArgumentException expected) {
            assertions++;
        }
    }

    static JButton button(Container panel,String text) {
        for(Component child:panel.getComponents()) {
            if(child instanceof JButton && text.equals(((JButton)child).getText()))return (JButton)child;
            if(child instanceof Container){JButton found=button((Container)child,text);if(found!=null)return found;}
        }
        return null;
    }

    static void layout(Container c) {
        c.doLayout();
        for (Component component : c.getComponents())
            if (component instanceof Container) layout((Container) component);
    }

    static void render(JPanel panel, Path target) {
        int width=Integer.getInteger("preview.width",1440),height=Integer.getInteger("preview.height",840);
        panel.setSize(width,height);
        layout(panel);
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        panel.printAll(g);
        g.dispose();
        try { ImageIO.write(img, "png", target.toFile()); }
        catch (Exception ex) { throw new RuntimeException(ex); }
    }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("blood-test-");
        try {
            Accounts accounts = new Accounts(directory);
            check(accounts.login(Accounts.ADMIN, "Admin@123".toCharArray()), "admin login");
            check(!accounts.login(Accounts.ADMIN, "wrong123".toCharArray()), "wrong password");
            String user = "user@example.test";
            accounts.register(user, "Demo User", "Test123".toCharArray());
            check(new Accounts(directory).login(user, "Test123".toCharArray()), "user login persists");
            check(!accounts.isAdmin(user), "normal account is not admin");
            rejects(() -> accounts.register(user, "Duplicate", "Test123".toCharArray()), "duplicate user");
            DataStore store = new DataStore(directory);
            Date date = new Date();
            Donor d1 = new Donor(1, "Sample Donor", "donor@example.test", "01700000001", BloodGroup.A_POS, Availability.Available);
            Donor d2 = new Donor(2, "Second Donor", "other@example.test", "01700000002", BloodGroup.B_POS, Availability.Available);
            store.saveDonor(d1, false);
            store.saveDonor(d2, true);
            check(store.donors.size() == 2, "two donors created");
            rejects(() -> store.saveDonor(d1, false), "user cannot edit donor");
            rejects(() -> store.deleteDonor(1, false), "user cannot delete donor");
            rejects(() -> store.saveDonor(new Donor(3, "Duplicate", d1.email, "01700000003", BloodGroup.A_POS, Availability.Available), true), "duplicate donor");
            BloodRequest r1 = new BloodRequest(1, "Sample Patient", "01800000001", BloodGroup.A_POS, "Demo Hospital", 2, date, RequestStatus.Pending, user);
            BloodRequest r2 = new BloodRequest(2, "Other Patient", "01800000002", BloodGroup.B_POS, "Demo Hospital", 2, date, RequestStatus.Pending, "other@example.test");
            store.saveRequest(r1, false);
            store.saveRequest(r2, true);
            rejects(() -> store.saveRequest(r1, false), "user cannot update request");
            rejects(() -> store.saveDonation(new Donation(1, 2, 1, date, 1, ""), true), "mismatch");
            rejects(() -> store.saveDonation(new Donation(1, 1, 1, date, 1, ""), false), "user cannot match");
            store.saveDonation(new Donation(1, 1, 1, date, 1, "Test match"), true);
            check(r1.status == RequestStatus.Matched, "request matched");
            check(d1.availability == Availability.Unavailable, "donor reserved");
            check(store.matchedContacts(1).contains(d1.phone), "contacts linked");
            rejects(() -> store.deleteRequest(1, true), "linked request protected");
            rejects(() -> store.deleteDonor(1, true), "linked donor protected");
            check(store.allocated(1)==1 && store.remaining(r1)==1, "partial allocation");
            rejects(() -> store.saveDonation(new Donation(1,1,1,date,3,"Too much"),true),"reject allocation above requested units");
            rejects(() -> store.saveRequest(new BloodRequest(1,r1.patientName,r1.phone,r1.bloodGroup,r1.hospital,2,date,RequestStatus.Completed,user),true),"reject premature completion");
            check(store.suggestions(r1,store.donation(1)).size()==1,"same-group suggestion");
            store.saveDonation(new Donation(1, 1, 1, date, 2, "Updated note"), true);
            check(store.donation(1).quantity == 2, "donation update");
            BloodRequest completed = new BloodRequest(1, r1.patientName, r1.phone, r1.bloodGroup, r1.hospital, r1.quantity, date, RequestStatus.Completed, user);
            store.saveRequest(completed, true);
            DataStore restored = new DataStore(directory);
            check(restored.donors.size() == 2 && restored.requests.size() == 2 &&
                    restored.donations.size() == 1, "three lists restored");
            check(restored.request(1).status == RequestStatus.Completed, "status restored");
            check(restored.donation(1).notes.equals("Updated note"), "donation update restored");
            for (String file : new String[]{"donors.dat", "requests.dat", "donations.dat"})
                check(Files.size(directory.resolve(file)) > 0, "serialized " + file);

            SwingUtilities.invokeAndWait(() -> {
                Theme.install();
                RequestForm userForm = new RequestForm(restored, false, user);
                check(userForm.table.getRowCount() == 1, "user sees own requests only");
                DonorForm userDonors = new DonorForm(restored, false);
                check(userDonors.table.getRowCount() == 1, "user sees available donors only");
                userDonors.groupFilter.setSelectedItem("A+");
                check(userDonors.table.getRowCount()==0,"blood group filter excludes unmatched rows");
                userDonors.groupFilter.setSelectedIndex(0);
                check(userDonors.table.getRowCount()==1,"blood group filter reset");
                userForm.statusFilter.setSelectedItem("Pending");
                check(userForm.table.getRowCount()==0,"status filter");
                userForm.statusFilter.setSelectedIndex(0);
                check(userForm.table.getRowCount()==1,"status filter reset");
                DonationForm adminForm = new DonationForm(restored);
                check(adminForm.table.getRowCount() == 1, "donation table");
                adminForm.table.setRowSelectionInterval(0,0);
                check(adminForm.donors.getSelectedItem() == restored.donor(1), "selected donation loads donor");
                DatePicker picker = new DatePicker();
                picker.setDate(date);
                check(picker.getDate().equals(date), "Date widget round trip");
                
            });
            restored.deleteDonation(1, true);
            check(restored.donation(1) == null, "donation deleted");
            check(restored.request(1).status == RequestStatus.Pending &&
                    restored.donor(1).availability == Availability.Available, "links released");
            restored.saveDonor(new Donor(1, "Updated Donor", d1.email, d1.phone, d1.bloodGroup, Availability.Available), true);
            check(restored.donor(1).name.equals("Updated Donor"), "donor updated");
            restored.deleteDonor(1, true);
            restored.deleteRequest(1, true);
            check(restored.donor(1) == null && restored.request(1) == null, "unlinked records deleted");
            Path samples=directory.resolve("samples");
            ProjectData initialized=new ProjectData(samples);
            DataStore demo=initialized.store;
            check(initialized.accounts.login(Accounts.ADMIN,Accounts.ADMIN_PASSWORD.toCharArray()),"fresh admin login");
            check(initialized.accounts.login(Accounts.DEMO_USER,Accounts.DEMO_PASSWORD.toCharArray()),"fresh demo login");
            check(!initialized.accounts.isAdmin(Accounts.DEMO_USER),"demo user role");
            check(new Analytics(demo,false,Accounts.DEMO_USER).requests(null,null)==12,"demo user can view seeded requests");
            check(demo.donors.size()==18 && demo.requests.size()==12 && demo.donations.size()==6,"fictional sample data seeded");
            rejects(()->demo.loadDemoData(true,Accounts.ADMIN),"sample data cannot overwrite records");
            Analytics a=new Analytics(demo,true,Accounts.ADMIN);
            check(a.available(null)==12 && a.allocated(null)==6 && a.outstanding(null)==9,"aggregate analytics");
            Path csv=directory.resolve("report.csv");
            a.export(csv,BloodGroup.A_POS);
            check(Files.readAllLines(csv).size()==2 && Files.readString(csv).contains("A+,5,2"),"filtered aggregate CSV");
            check(!Files.readString(csv).contains("@"),"reports exclude contact data");
            ProjectData reopened=new ProjectData(samples);
            check(reopened.store.donors.size()==18 && reopened.store.donations.size()==6,"sample persistence, no duplicate seeding");
            Path old=directory.resolve("existing");
            DataStore existing=new DataStore(old);
            existing.saveDonor(new Donor(1,"Keep Me","keep@example.test","00000000001",BloodGroup.A_POS,Availability.Available),true);
            check(new ProjectData(old).store.donors.size()==1,"existing records are preserved");
            Path empty=directory.resolve("existing-empty");
            new DataStore(empty);
            check(new ProjectData(empty).store.empty(),"old empty project stays empty");
            SwingUtilities.invokeAndWait(()->{
                LoginPanel login=new LoginPanel(true);
                button(login,"Demo admin").doClick();
                check(initialized.accounts.login(login.email.getText(),login.password.getPassword()),"demo admin autofill authenticates");
                button(login,"Demo user").doClick();
                check(initialized.accounts.login(login.email.getText(),login.password.getPassword()),"demo user autofill authenticates");
                check(button(new LoginPanel(false),"Demo user")==null,"demo user button hidden for older data");
            });
            if(args.length>0)SwingUtilities.invokeAndWait(()->{
                Path output=Paths.get(args[0]);Runnable noop=()->{};
                render(new LoginPanel(),output.resolve("login.png"));
                render(new AppShell(new Dashboard(demo,true,Accounts.ADMIN,"Administrator"),"Overview",true,"Administrator",Accounts.ADMIN,noop,noop,noop,noop,noop,noop,noop,false),output.resolve("dashboard.png"));
                render(new AppShell(new DonorForm(demo,true),"Donors",true,"Administrator",Accounts.ADMIN,noop,noop,noop,noop,noop,noop,noop,false),output.resolve("donors.png"));
                render(new AppShell(new RequestForm(demo,true,Accounts.ADMIN),"Requests",true,"Administrator",Accounts.ADMIN,noop,noop,noop,noop,noop,noop,noop,false),output.resolve("requests.png"));
                render(new AppShell(new DonationForm(demo),"Matching",true,"Administrator",Accounts.ADMIN,noop,noop,noop,noop,noop,noop,noop,false),output.resolve("matching.png"));
                render(new AppShell(new ReportsForm(demo),"Reports",true,"Administrator",Accounts.ADMIN,noop,noop,noop,noop,noop,noop,noop,false),output.resolve("reports.png"));
            });
            System.out.println("PASS: " + assertions + " assertions (data, persistence, authorization, validation and Swing panels).");
        } finally {
            try (java.util.stream.Stream<Path> paths = Files.walk(directory)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                    try { Files.delete(p); } catch (Exception ignored) {}
                });
            }
        }
    }
}
