interface Notifier {
    void send(String alertMessage);
}

class InAppNotifier implements Notifier {
    public void send(String alertMessage) {
        System.out.println("[In-App] " + alertMessage);
    }
}

abstract class NotifierDecorator implements Notifier {
    protected Notifier wrapped;

    public NotifierDecorator(Notifier wrapped) {
        this.wrapped = wrapped;
    }

    public void send(String alertMessage) {
        wrapped.send(alertMessage);
    }
}

class EmailNotifierDecorator extends NotifierDecorator {
    public EmailNotifierDecorator(Notifier wrapped) { super(wrapped); }

    public void send(String alertMessage) {
        super.send(alertMessage);
        System.out.println("[Email] Sent: " + alertMessage);
    }
}

class SmsNotifierDecorator extends NotifierDecorator {
    public SmsNotifierDecorator(Notifier wrapped) { super(wrapped); }

    public void send(String alertMessage) {
        super.send(alertMessage);
        System.out.println("[SMS] Sent: " + alertMessage);
    }
}

class SlackWebhookDecorator extends NotifierDecorator {
    public SlackWebhookDecorator(Notifier wrapped) { super(wrapped); }

    public void send(String alertMessage) {
        super.send(alertMessage);
        System.out.println("[Slack] Posted: " + alertMessage);
    }
}

public class Task04 {
    public static void main(String[] args) {
        String severity = "CRITICAL";
        Notifier notifier = new InAppNotifier();

        if (severity.equals("WARNING") || severity.equals("CRITICAL")) {
            notifier = new EmailNotifierDecorator(notifier);
            notifier = new SlackWebhookDecorator(notifier);
        }
        if (severity.equals("CRITICAL")) {
            notifier = new SmsNotifierDecorator(notifier);
        }

        notifier.send("Database CPU usage at 99%!");
    }
}