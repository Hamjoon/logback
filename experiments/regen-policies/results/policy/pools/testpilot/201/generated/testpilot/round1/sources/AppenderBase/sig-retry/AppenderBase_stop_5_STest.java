package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderBase#stop()}.
 */
public class AppenderBase_stop_5_STest {

    /**
     * Verifies that invoking {@code stop()} on an {@link AppenderBase} that has not been started
     * results in a {@link WarnStatus} being added to the {@link StatusManager} and that the
     * appender remains not started.
     */
    @Test
    public void testStop() {
        // ----- arrange -------------------------------------------------------
        // Mock the Logback context and its status manager.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Concrete AppenderBase implementation for testing.
        class TestAppender extends AppenderBase<Object> {
            @Override
            protected void append(Object eventObject) {
                // No‑op for the test.
            }
        }

        TestAppender appender = new TestAppender();
        appender.setContext(mockContext);

        // Ensure the appender is not started.
        assertFalse("Precondition: appender must not be started", appender.isStarted());

        // ----- act -----------------------------------------------------------
        // Call stop() without a prior start().
        appender.stop();

        // ----- assert --------------------------------------------------------
        // The appender should still report not started.
        assertFalse("Appender should remain not started after stop()", appender.isStarted());

        // A WarnStatus should have been added to the status manager.
        Mockito.verify(mockStatusManager, Mockito.times(1))
                .add(Mockito.argThat((Status status) ->
                        status instanceof WarnStatus &&
                        ((WarnStatus) status).getMessage()
                                .contains("Attempted to stop a non-started appender")));
    }
}
