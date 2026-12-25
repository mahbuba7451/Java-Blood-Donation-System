import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    final JTextField email=new JTextField(25);
    final JPasswordField password=new JPasswordField(25);
    final JButton signIn=Theme.button("Sign in",true);
    final JButton register=Theme.button("Create account",false);
    final JLabel message=Theme.label("Use your registered email to continue.",12,false,Theme.MUTED);
    public LoginPanel(){this(true);}
    public LoginPanel(boolean demoUserAvailable){
        super(new GridLayout(1,2));setBackground(Theme.BG);
        JPanel brand=new JPanel(new GridBagLayout());brand.setBackground(Theme.RED_DARK);
        JPanel story=Theme.transparent(new GridBagLayout());
        GridBagConstraints s=new GridBagConstraints();s.gridx=0;s.gridy=0;s.anchor=GridBagConstraints.WEST;s.insets=new Insets(7,0,7,0);
        story.add(new JLabel(Theme.mark(68,Theme.WHITE)),s);s.gridy++;
        story.add(Theme.label("BloodLink",44,true,Theme.WHITE),s);s.gridy++;
        story.add(Theme.label("Blood donation management",19,false,new Color(255,216,226)),s);s.gridy++;
        story.add(Box.createVerticalStrut(22),s);s.gridy++;
        story.add(Theme.label("Register donors",15,true,Theme.WHITE),s);s.gridy++;
        story.add(Theme.label("Track blood requests",15,true,Theme.WHITE),s);s.gridy++;
        story.add(Theme.label("Match and monitor allocations",15,true,Theme.WHITE),s);s.gridy++;
        JLabel note=Theme.label("Java Swing academic demonstration",11,false,new Color(255,216,226));s.insets=new Insets(32,0,0,0);story.add(note,s);
        brand.add(story);add(brand);
        JPanel right=new JPanel(new GridBagLayout());right.setBackground(Theme.BG);
        JPanel form=Theme.card(new GridBagLayout(),29);
        GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.gridy=0;c.anchor=GridBagConstraints.WEST;c.fill=GridBagConstraints.HORIZONTAL;c.weightx=1;c.insets=new Insets(6,0,6,0);
        form.add(Theme.label("Welcome back",28,true,Theme.INK),c);c.gridy++;
        form.add(Theme.label("Sign in to your BloodLink account",13,false,Theme.MUTED),c);c.gridy++;
        form.add(Box.createVerticalStrut(12),c);c.gridy++;
        form.add(Theme.label("EMAIL ADDRESS",11,true,Theme.MUTED),c);c.gridy++;
        Theme.input(email);form.add(email,c);c.gridy++;
        form.add(Theme.label("PASSWORD",11,true,Theme.MUTED),c);c.gridy++;
        Theme.input(password);form.add(password,c);c.gridy++;
        JCheckBox visible=new JCheckBox("Show password");visible.setOpaque(false);visible.setForeground(Theme.MUTED);
        char original=password.getEchoChar();visible.addActionListener(e->password.setEchoChar(visible.isSelected()?(char)0:original));form.add(visible,c);c.gridy++;
        form.add(signIn,c);c.gridy++;form.add(register,c);c.gridy++;
        JPanel demoButtons=Theme.transparent(new GridLayout(1,demoUserAvailable?2:1,8,0));
        JButton adminDemo=Theme.button("Demo admin",false);
        adminDemo.addActionListener(e->{email.setText(Accounts.ADMIN);password.setText(Accounts.ADMIN_PASSWORD);message.setText("Demo admin filled. Click Sign in.");message.setForeground(Theme.MUTED);});
        demoButtons.add(adminDemo);
        if(demoUserAvailable){
            JButton userDemo=Theme.button("Demo user",false);
            userDemo.addActionListener(e->{email.setText(Accounts.DEMO_USER);password.setText(Accounts.DEMO_PASSWORD);message.setText("Demo user filled. Click Sign in.");message.setForeground(Theme.MUTED);});
            demoButtons.add(userDemo);
        }
        form.add(demoButtons,c);c.gridy++;
        form.add(message,c);
        right.add(form);add(right);
    }
}
