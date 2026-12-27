
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Stopwatch extends JFrame {

    private JLabel timeLabel;
    private JLabel statusLabel;
    private JLabel lapCountLabel;

    private JButton startButton;
    private JButton lapButton;
    private JButton resetButton;

    private DefaultListModel<String> lapModel;
    private JList<String> lapList;

    private javax.swing.Timer timer;

    private boolean running = false;

    // Time already accumulated before the current run
    private long elapsedNanos = 0;

    // Starting timestamp of the current running session
    private long startNanos = 0;

    // Previous lap's total elapsed time
    private long previousLapNanos = 0;

    private int lapCount = 0;

    public Stopwatch() {

        setTitle("Stopwatch Application");
        setSize(450, 570);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        createUI();

        // Update display every 10 milliseconds
        timer = new javax.swing.Timer(10, e -> updateDisplay());

        setVisible(true);
    }

    private void createUI() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));

        mainPanel.setBackground(new Color(240, 244, 250));
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Heading
        JLabel heading = new JLabel(
                "STOPWATCH",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(40, 60, 100));

        mainPanel.add(heading, BorderLayout.NORTH);

        // Center panel
        JPanel centerPanel = new JPanel();

        centerPanel.setLayout(
                new BoxLayout(centerPanel, BoxLayout.Y_AXIS)
        );

        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(
                new EmptyBorder(25, 15, 25, 15)
        );

        // Status
        statusLabel = new JLabel(
                "Ready to start",
                SwingConstants.CENTER
        );

        statusLabel.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );

        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(statusLabel);

        centerPanel.add(Box.createVerticalStrut(30));

        // Time display
        timeLabel = new JLabel(
                "00:00:00.00",
                SwingConstants.CENTER
        );

        timeLabel.setFont(
                new Font("Arial", Font.BOLD, 36)
        );

        timeLabel.setForeground(
                new Color(40, 60, 100)
        );

        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(timeLabel);

        centerPanel.add(Box.createVerticalStrut(30));

        // Buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 5)
        );

        buttonPanel.setBackground(Color.WHITE);

        startButton = new JButton("Start");
        lapButton = new JButton("Lap");
        resetButton = new JButton("Reset");

        styleButton(
                startButton,
                new Color(46, 139, 87)
        );

        styleButton(
                lapButton,
                new Color(55, 120, 220)
        );

        styleButton(
                resetButton,
                new Color(220, 80, 80)
        );

        buttonPanel.add(startButton);
        buttonPanel.add(lapButton);
        buttonPanel.add(resetButton);

        centerPanel.add(buttonPanel);

        centerPanel.add(Box.createVerticalStrut(25));

        // Lap heading
        lapCountLabel = new JLabel(
                "Lap History (0)",
                SwingConstants.LEFT
        );

        lapCountLabel.setFont(
                new Font("Arial", Font.BOLD, 17)
        );

        lapCountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(lapCountLabel);

        centerPanel.add(Box.createVerticalStrut(10));

        // Lap list
        lapModel = new DefaultListModel<>();

        lapList = new JList<>(lapModel);

        lapList.setFont(
                new Font("Monospaced", Font.PLAIN, 14)
        );

        lapList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(lapList);

        scrollPane.setPreferredSize(
                new Dimension(340, 180)
        );

        centerPanel.add(scrollPane);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Event handling
        startButton.addActionListener(e -> toggleStopwatch());

        lapButton.addActionListener(e -> recordLap());

        resetButton.addActionListener(e -> resetStopwatch());

        lapButton.setEnabled(false);
        resetButton.setEnabled(false);
    }

    // Button styling
    private void styleButton(JButton button, Color color) {

        button.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        button.setBackground(color);
        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setPreferredSize(
                new Dimension(105, 42)
        );
    }

    // Start, pause and resume
    private void toggleStopwatch() {

        if (!running) {

            // Start or resume
            startNanos = System.nanoTime();

            running = true;

            timer.start();

            startButton.setText("Pause");

            statusLabel.setText("Stopwatch Running");

            lapButton.setEnabled(true);
            resetButton.setEnabled(true);

        } else {

            // Pause
            elapsedNanos +=
                    System.nanoTime() - startNanos;

            running = false;

            timer.stop();

            startButton.setText("Resume");

            statusLabel.setText("Stopwatch Paused");

            updateDisplay();
        }
    }

    // Calculate current elapsed time
    private long getElapsedNanos() {

        if (running) {
            return elapsedNanos +
                    (System.nanoTime() - startNanos);
        }

        return elapsedNanos;
    }

    // Update digital display
    private void updateDisplay() {

        long elapsed = getElapsedNanos();

        timeLabel.setText(formatTime(elapsed));
    }

    // Convert nanoseconds into HH:MM:SS.CS
    private String formatTime(long nanos) {

        long totalCentiseconds = nanos / 10_000_000L;

        long hours = totalCentiseconds / 360000;
        long minutes = (totalCentiseconds / 6000) % 60;
        long seconds = (totalCentiseconds / 100) % 60;
        long centiseconds = totalCentiseconds % 100;

        return String.format(
                "%02d:%02d:%02d.%02d",
                hours,
                minutes,
                seconds,
                centiseconds
        );
    }

    // Record lap
    private void recordLap() {

        if (!running) {
            return;
        }

        long currentElapsed = getElapsedNanos();

        long lapTime = currentElapsed - previousLapNanos;

        lapCount++;

        String lapDetails = String.format(
                "Lap %d    Total: %s    Split: %s",
                lapCount,
                formatTime(currentElapsed),
                formatTime(lapTime)
        );

        // Add latest lap at the top
        lapModel.insertElementAt(lapDetails, 0);

        lapCountLabel.setText(
                "Lap History (" + lapCount + ")"
        );

        previousLapNanos = currentElapsed;
    }

    // Reset stopwatch
    private void resetStopwatch() {

        if (timer.isRunning()) {
            timer.stop();
        }

        running = false;

        elapsedNanos = 0;
        startNanos = 0;
        previousLapNanos = 0;

        lapCount = 0;

        timeLabel.setText("00:00:00.00");

        lapModel.clear();

        lapCountLabel.setText("Lap History (0)");

        statusLabel.setText("Ready to start");

        startButton.setText("Start");

        lapButton.setEnabled(false);
        resetButton.setEnabled(false);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Stopwatch();
        });
    }
}
