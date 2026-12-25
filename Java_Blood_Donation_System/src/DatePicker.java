import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DatePicker extends JPanel {
    private Date selected = new Date();
    private final JTextField display = new JTextField(12);
    private final JButton calendar = Theme.button("Calendar", false);
    private final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

    public DatePicker() {
        super(new BorderLayout(6, 0));
        display.setEditable(false);
        Theme.input(display);
        setOpaque(false);
        add(display, BorderLayout.CENTER);
        add(calendar, BorderLayout.EAST);
        setDate(selected);
        calendar.addActionListener(e -> showCalendar());
    }

    public Date getDate() { return new Date(selected.getTime()); }

    public void setDate(Date date) {
        selected = new Date(date.getTime());
        display.setText(format.format(selected));
    }

    private void showCalendar() {
        JPopupMenu popup = new JPopupMenu();
        LocalDate date = selected.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        final YearMonth[] month = { YearMonth.from(date) };
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel navigation = new JPanel(new BorderLayout());
        JButton previous = new JButton("<"), next = new JButton(">");
        JLabel title = new JLabel("", SwingConstants.CENTER);
        navigation.add(previous, BorderLayout.WEST);
        navigation.add(title, BorderLayout.CENTER);
        navigation.add(next, BorderLayout.EAST);
        JPanel days = new JPanel(new GridLayout(0, 7, 2, 2));
        Runnable redraw = () -> {
            title.setText(month[0].format(DateTimeFormatter.ofPattern("MMMM yyyy")));
            days.removeAll();
            for (String day : new String[]{"Mon","Tue","Wed","Thu","Fri","Sat","Sun"})
                days.add(new JLabel(day, SwingConstants.CENTER));
            int blanks = month[0].atDay(1).getDayOfWeek().getValue() - 1;
            for (int i = 0; i < blanks; i++) days.add(new JLabel());
            for (int i = 1; i <= month[0].lengthOfMonth(); i++) {
                final LocalDate picked = month[0].atDay(i);
                JButton button = new JButton(String.valueOf(i));
                if (picked.equals(date)) button.setBackground(new Color(250, 183, 190));
                button.addActionListener(e -> {
                    setDate(Date.from(picked.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                    popup.setVisible(false);
                });
                days.add(button);
            }
            int total = blanks + month[0].lengthOfMonth();
            for (int i = total; i < 42; i++) days.add(new JLabel());
            days.revalidate();
            days.repaint();
        };
        previous.addActionListener(e -> { month[0] = month[0].minusMonths(1); redraw.run(); });
        next.addActionListener(e -> { month[0] = month[0].plusMonths(1); redraw.run(); });
        JButton today = new JButton("Today");
        today.addActionListener(e -> { setDate(new Date()); popup.setVisible(false); });
        panel.add(navigation, BorderLayout.NORTH);
        panel.add(days, BorderLayout.CENTER);
        panel.add(today, BorderLayout.SOUTH);
        redraw.run();
        popup.add(panel);
        popup.show(calendar, 0, calendar.getHeight());
    }
}
