import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import java.util.Arrays;

public class Main extends JFrame {
    private final DataStore store;
    private final Accounts accounts;
    private String email;
    private boolean admin;

    public Main() throws Exception {
        Path directory=Paths.get("data");ProjectData project=new ProjectData(directory);store=project.store;accounts=project.accounts;
        setTitle("BloodLink | Blood Donation Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Dimension screen=Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1440,screen.width-50),Math.min(900,screen.height-70));
        setMinimumSize(new Dimension(Math.min(1000,screen.width),Math.min(660,screen.height-35)));
        setLocationRelativeTo(null);loginScreen();
    }
    private void loginScreen(){
        email=null;admin=false;setJMenuBar(null);
        LoginPanel screen=new LoginPanel(accounts.exists(Accounts.DEMO_USER));
        screen.signIn.addActionListener(e->{
            char[] secret=screen.password.getPassword();
            try{
                String candidate=Accounts.normalize(screen.email.getText());
                if(!accounts.login(candidate,secret)){
                    screen.message.setForeground(Theme.RED);screen.message.setText("Incorrect email or password.");return;
                }
                email=candidate;admin=accounts.isAdmin(email);screen.password.setText("");buildMenu();showDashboard();
            }finally{Arrays.fill(secret,'\0');}
        });
        screen.register.addActionListener(e->registerAccount());
        getRootPane().setDefaultButton(screen.signIn);setContentPane(screen);revalidate();repaint();
    }
    private void registerAccount(){
        JTextField name=new JTextField(25),email=new JTextField(25);JPasswordField password=new JPasswordField(25);
        Theme.input(name);Theme.input(email);Theme.input(password);
        JPanel form=new JPanel(new GridLayout(0,1,4,5));
        form.add(new JLabel("Full name"));form.add(name);form.add(new JLabel("Email"));form.add(email);
        form.add(new JLabel("Password (at least 6 characters)"));form.add(password);
        if(JOptionPane.showConfirmDialog(this,form,"Register user",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        char[] secret=password.getPassword();
        try{accounts.register(email.getText(),name.getText(),secret);JOptionPane.showMessageDialog(this,"Account created. Please sign in.");}
        catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Registration failed",JOptionPane.ERROR_MESSAGE);}
        finally{Arrays.fill(secret,'\0');}
    }
    private void menuItem(JMenu menu,String name,Runnable action){JMenuItem item=new JMenuItem(name);item.addActionListener(e->action.run());menu.add(item);}
    private void buildMenu(){
        JMenuBar bar=new JMenuBar();JMenu forms=new JMenu("Forms");
        menuItem(forms,"Dashboard",this::showDashboard);menuItem(forms,admin?"Donor registry":"Available donors",this::showDonors);
        menuItem(forms,admin?"Blood requests":"My requests",this::showRequests);
        if(admin){menuItem(forms,"Matching center",this::showDonations);menuItem(forms,"Reports & analytics",this::showReports);}
        JMenu account=new JMenu("Account");menuItem(account,"Logout",this::loginScreen);menuItem(account,"Exit",this::dispose);
        bar.add(forms);bar.add(account);setJMenuBar(bar);getRootPane().setDefaultButton(null);
    }
    private void showDashboard(){showPage(new Dashboard(store,admin,email,accounts.name(email),this::showDonors,this::showRequests,this::showDonations,this::showReports),"Overview");}
    private void showDonors(){showPage(new DonorForm(store,admin),"Donors");}
    private void showRequests(){showPage(new RequestForm(store,admin,email),"Requests");}
    private void showDonations(){if(admin)showPage(new DonationForm(store),"Matching");}
    private void showReports(){if(admin)showPage(new ReportsForm(store),"Reports");}
    private void seed(){
        if(!admin)return;
        if(JOptionPane.showConfirmDialog(this,"Load fictional demonstration records? Only an empty project can be seeded.","Sample data",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try{store.loadDemoData(admin,email);showDashboard();}
        catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Could not load sample data",JOptionPane.ERROR_MESSAGE);}
    }
    private void showPage(JPanel page,String active){
        setContentPane(new AppShell(page,active,admin,accounts.name(email),email,this::showDashboard,this::showDonors,
            this::showRequests,this::showDonations,this::showReports,this::seed,this::loginScreen,store.empty()));revalidate();repaint();
    }
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{try{Theme.install();new Main().setVisible(true);}
        catch(Exception e){JOptionPane.showMessageDialog(null,"Cannot start: "+e.getMessage(),"Startup error",JOptionPane.ERROR_MESSAGE);}});
    }
}
