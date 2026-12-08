package tfw.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

final class ClosedManagerTest {
    @Test
    void closeTest() {
        final ClosedManager closedManager = new ClosedManager();

        assertThat(closedManager.isClosed()).isFalse();
        assertThat(closedManager.close()).isTrue();
        assertThat(closedManager.isClosed()).isTrue();
        assertThat(closedManager.close()).isFalse();
        assertThat(closedManager.isClosed()).isTrue();

        assertThatThrownBy(closedManager::checkClosed)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("This object is closed!");
    }

    @Test
    void checkClosedTest() {
        final ClosedManager closedManager = new ClosedManager();

        closedManager.checkClosed();

        assertThat(closedManager.isClosed()).isFalse();
    }
}
