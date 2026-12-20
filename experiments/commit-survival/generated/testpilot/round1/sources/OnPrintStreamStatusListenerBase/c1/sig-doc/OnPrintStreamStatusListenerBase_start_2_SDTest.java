package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OnPrintStreamStatusListenerBase_start_2_SDTest {

    /**
     * Verify that {@link OnPrintStreamStatusListenerBase#start()}:
     * <ul>
     *   <li>marks the listener as started (via {@link LifeCycle#isStarted()})</li>
     *   <li>registers the listener with the {@link ch.qos.logback.core.status.StatusManager}</li>
     *   <li>prints retrospective status messages when retrospective mode is enabled</li>
     * </ul>
     */
    @Test
    public void testStart() {
        // ----- arrange ---------------------------------------------------------
        // a PrintStream that writes into a byte array so we can inspect the output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream testPrintStream = new PrintStream(baos, true);

        // concrete listener (OnPrintStreamStatusListenerBase is abstract)
        TestListener listener = new TestListener(testPrintStream);
        listener.setRetrospective(true);
        // set a very small threshold so that *any* status will be considered recent
        listener.setRetrospectiveThreshold(0L);

        // mock Context and its StatusManager
        ch.qos.logback.core.spi.Context mockContext = Mockito.mock(ch.qos.logback.core.spi.Context.class);
        ch.qos.logback.core.status.StatusManager mockStatusManager = Mockito.mock(ch.qos.logback.core.status.StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        listener.setContext(mockContext);

        // a single mock Status that will be returned by the StatusManager
        Status mockStatus = Mockito.mock(Status.class);
        long now = System.currentTimeMillis();
        Mockito.when(mockStatus.getDate()).thenReturn(now);
        Mockito.when(mockStatus.getMessage()).thenReturn("retroactive test message");
        List<Status> statusList = new ArrayList<>();
        statusList.add(mockStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // ----- act -------------------------------------------------------------
        listener.start();

        // ----- assert ----------------------------------------------------------
        // 1. the listener must be marked as started
        assertTrue("Listener should be started after start()", listener.isStarted());

        // 2. the listener must have been added to the StatusManager
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(listener);

        // 3. retrospective messages must have been printed to the supplied PrintStream
        String output = baos.toString();
        assertThat("Retrospective output should contain the status message",
                output, containsString("retroactive test message"));
    }

    /**
     * Minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * required for testing. It simply returns the {@link PrintStream} supplied at
     * construction time.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }
}
