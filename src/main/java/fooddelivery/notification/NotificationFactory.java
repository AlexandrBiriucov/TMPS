package fooddelivery.notification;

/** Factory Method (Lab 1): subclasses decide which notification channel to create. */
public abstract class NotificationFactory {

    public Notifier create() {
        return createNotifier();
    }

    protected abstract Notifier createNotifier();
}
