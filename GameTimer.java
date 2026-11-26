import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JLabel;
import javax.swing.Timer;

public class GameTimer {
    private final JLabel label;
    private final Timer timer;
    private int seconds;

    public GameTimer(JLabel label) {
        this.label = label;
        this.timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                seconds++;
                GameTimer.this.label.setText(Integer.toString(seconds));
            }
        });
    }

    public void start() {
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    public void stop() {
        timer.stop();
    }

    public void reset() {
        stop();
        seconds = 0;
        label.setText("0");
    }
}
