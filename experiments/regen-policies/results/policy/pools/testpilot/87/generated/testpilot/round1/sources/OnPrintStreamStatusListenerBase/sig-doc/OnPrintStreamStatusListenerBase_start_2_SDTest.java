package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.PrintStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests the {@code start()} method of {@link OnPrintStreamStatusListenerBase}.
 * The test verifies that:
 * <ul>
 *   <li>The listener registers itself with the {@link StatusManager} of the supplied {@link Context}.</li>
 *   <li>The {@code started} flag is set to {@code true} after invoking {@code start()}.</li>
 * </ul>
 */
public class OnPrintStreamStatusListenerBase_start_2_SDTest {

    /**
     * A minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * required for instantiation in the test.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        @Override
        protected PrintStream getPrintStream() {
            // Use an in‑memory stream – we are not interested in the actual output.
            return new PrintStream(new ByteArrayOutputStream());
        }
    }

    @Test
    public void testStart() {
        // Arrange: mock the Context and its StatusManager.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the listener and wire the mocked context.
        TestListener listener = new TestListener();
        listener.setContext(mockContext);
        // Ensure the retrospective threshold is zero so no retrospective printing occurs.
        listener.setRetrospectiveThreshold(0L);

        // Act: invoke start().
        listener.start();

        // Assert: the listener should have registered itself with the StatusManager.
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(listener);
        // The started flag (exposed via LifeCycle) must be true.
        assertThat("Listener should be started after start()", listener.isStarted(), is(true));
    }
}
