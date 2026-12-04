package io.github.lucasaw2.hammersenchantments.platform.event;

/** An event that can stop the vanilla action. */
public abstract class CancellableEvent {
    private boolean canceled;

    public boolean isCanceled() {
        return canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }
}
