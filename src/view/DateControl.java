package view;

import com.github.lgooddatepicker.components.CalendarPanel;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.github.lgooddatepicker.optionalusertools.CalendarListener;
import com.github.lgooddatepicker.zinternaltools.CalendarSelectionEvent;
import com.github.lgooddatepicker.zinternaltools.YearMonthChangeEvent;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.*;
import javax.swing.*;

/** Keeps the existing editable field and adds a keyboard-accessible calendar. */
public final class DateControl {
    private DateControl() {}

    static boolean allowed(LocalDate date, boolean birth) {
        if (date == null || date.getYear() < 1000 || date.getYear() > 9999) return false;
        return birth ? !date.isAfter(LocalDate.now()) : !date.isBefore(LocalDate.now());
    }

    public static void attach(JTextField field, boolean birth) {
        DateTimeFormatter format = birth
                ? DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)
                : DateTimeFormatter.ISO_LOCAL_DATE;
        JButton button = new JButton("▾");
        button.setName("calendar");
        button.setFont(new Font("Dialog",Font.BOLD,11));
        button.setForeground(new Color(0,117,110));
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setToolTipText("Choose date (Alt+Down)");
        button.getAccessibleContext().setAccessibleName(birth ? "Birth date calendar" : "Service date calendar");
        field.setToolTipText((birth ? "DD/MM/YYYY" : "YYYY-MM-DD") + " or Alt+Down for calendar");
        Insets margin = field.getMargin();
        int width = Math.max(26, button.getPreferredSize().width);
        field.setMargin(new Insets(margin.top, margin.left, margin.bottom, width + 2));
        field.setLayout(null);
        field.add(button);
        Runnable resize = () -> button.setBounds(field.getWidth()-width-1, 1, width, Math.max(0,field.getHeight()-2));
        field.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent e) { resize.run(); }
        });
        resize.run();
        field.addPropertyChangeListener("enabled", e -> button.setEnabled(field.isEnabled()));
        field.registerKeyboardAction(e -> button.doClick(), KeyStroke.getKeyStroke("alt DOWN"), JComponent.WHEN_FOCUSED);
        button.addActionListener(e -> {
            DatePickerSettings settings = new DatePickerSettings();
            settings.setVisibleClearButton(birth);
            CalendarPanel calendar = new CalendarPanel(settings);
            settings.setVetoPolicy(date -> allowed(date, birth));
            try {
                LocalDate current = LocalDate.parse(field.getText().strip(), format);
                if (allowed(current, birth)) calendar.setSelectedDate(current);
            } catch (DateTimeParseException ignored) {
                // Keep invalid typed text intact until the user chooses a date.
            }
            JPopupMenu popup = new JPopupMenu();
            popup.add(calendar);
            calendar.addCalendarListener(new CalendarListener() {
                public void yearMonthChanged(YearMonthChangeEvent event) {}
                public void selectedDateChanged(CalendarSelectionEvent event) {
                    LocalDate choice = event.getNewDate();
                    if (choice == null && birth) field.setText("");
                    else if (allowed(choice, birth)) field.setText(format.format(choice));
                    else return;
                    popup.setVisible(false);
                    field.requestFocusInWindow();
                }
            });
            popup.show(field, 0, field.getHeight());
        });
    }
}