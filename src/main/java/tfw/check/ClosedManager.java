package tfw.check;

public class ClosedManager {
    private boolean closed = false;

    public boolean close() {
        if (!closed) {
            closed = true;

            return true;
        }

        return false;
    }

    public boolean isClosed() {
        return closed;
    }

    public void checkClosed() {
        if (closed) {
            throw new IllegalStateException("This object is closed!");
        }
    }
}
