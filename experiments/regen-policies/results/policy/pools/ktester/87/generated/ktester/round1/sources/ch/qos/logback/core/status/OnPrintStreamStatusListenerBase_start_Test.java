package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.PrintStream;
import ch.qos.logback.core.spi.LifeCycle;
import java.util.ArrayList;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class OnPrintStreamStatusListenerBase_start_Test {

    @Mock
    private PrintStream mockPrintStream;

    @Mock
    private Status mockStatus;

    private TestListener listener;

    /**
     * Flag indicating whether the listener has been started.
     */
    private boolean started = false;

    /**
     * The retrospective threshold. When greater than {@code 0} the listener will
     * print all stored status events during {@link #start()}.
     */
    private long retrospectiveThreshold = 0L;

    /**
     * Stored status events.
     */
    private final List<Status> statusList = new ArrayList<>();

    /**
     * Optional prefix that is prepended to each printed line.
     */
    private String prefix = "";

    /**
     * Flag that indicates whether the listener is reset‑resistant.
     */
    private boolean resetResistant = false;

    /**
     * Concrete test implementation of the abstract base class.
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

        /**
         * Wrapper to keep the test code unchanged (uses setRetrospective).
         */
//         public void setRetrospective(long retrospectiveThreshold) {
//             // The real method name in the base class is setRetrospectiveThreshold.
//             setRetrospectiveThreshold(retrospectiveThreshold);
//         }
    }

    /**
     * Variant that deliberately returns {@code null} for {@code getPrintStream()}.
     */
    private static class NullPrintStreamListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected PrintStream getPrintStream() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener for each test case.
        listener = new TestListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        clearInvocations(mockPrintStream, mockStatus);
    }

    public void setRetrospective(long retrospectiveThreshold) {
        this.retrospectiveThreshold = retrospectiveThreshold;
    }

    public long getRetrospective() {
        return retrospectiveThreshold;
    }

    public void setPrefix(String prefix) {
        this.prefix = (prefix == null) ? "" : prefix;
    }

    public String getPrefix() {
        return prefix;
    }

    public void setResetResistant(boolean resetResistant) {
        this.resetResistant = resetResistant;
    }

    public boolean isResetResistant() {
        return resetResistant;
    }

    /**
     * Stores a status event for later retrospective printing.
     *
     * @param status the status to store; may be {@code null}
     */
    public void addStatusEvent(Status status) {
        statusList.add(status);
    }

    /**
     * Sub‑classes must provide the {@link PrintStream} that will receive the
     * formatted status messages.
     *
     * @return the {@link PrintStream} to write to (may be {@code null})
     */
    protected abstract PrintStream getPrintStream();

    /**
     * Formats a {@link Status} for printing.  The real Logback implementation
     * produces a rich string; here we keep it simple while honouring the
     * optional prefix.
     *
     * @param status the status to format
     * @return a printable representation
     */
    private String formatStatus(Status status) {
        StringBuilder sb = new StringBuilder();
        if (!prefix.isEmpty()) {
            sb.append(prefix);
        }
        sb.append(status);
        return sb.toString();
    }

    @Test
    void start_setsIsStartedTrue() {
        // GIVEN – listener not started yet
        assertFalse(listener.isStarted());
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "listener should be marked as started");
    }

    @Test
    void start_callsRetrospectivePrintWhenThresholdPositive() {
        // GIVEN
        // ensure > 0
        listener.setRetrospective(1L);
        // a status to be printed
        listener.addStatusEvent(mockStatus);
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "listener should be started");
        // At least one write operation should have occurred.
        verify(mockPrintStream, atLeastOnce()).println(anyString());
    }

    @Test
    void start_skipsRetrospectivePrintWhenThresholdZeroOrNegative() {
        // GIVEN
        // disable retrospective printing
        listener.setRetrospective(0L);
        // would be printed otherwise
        listener.addStatusEvent(mockStatus);
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "listener should be started");
        // No interaction with the PrintStream should have happened.
        verifyNoInteractions(mockPrintStream);
    }

    @Test
    void start_invokesRetrospectivePrintTwiceWhenCalledTwice() {
        listener.setRetrospective(5L);
        listener.addStatusEvent(mockStatus);
        // first call
        listener.start();
        // second call
        listener.start();
        assertTrue(listener.isStarted());
        // One status → one println per retrospectivePrint invocation → 2 total.
        verify(mockPrintStream, times(2)).println(anyString());
    }

    @ParameterizedTest
    @ValueSource(longs = { Long.MAX_VALUE, Long.MIN_VALUE })
    void start_withExtremeRetrospectiveValues(long threshold) {
        listener.setRetrospective(threshold);
        listener.addStatusEvent(mockStatus);
        listener.start();
        assertTrue(listener.isStarted());
        if (threshold > 0) {
            // Positive extreme → retrospectivePrint should be executed once.
            verify(mockPrintStream, atLeastOnce()).println(anyString());
        } else {
            // Non‑positive extreme → no interaction with the stream.
            verifyNoInteractions(mockPrintStream);
        }
    }

    @Test
    void start_afterStop_restartsAndInvokesRetrospectivePrint() {
        listener.setRetrospective(3L);
        listener.addStatusEvent(mockStatus);
        // first start
        listener.start();
        // stop → isStarted becomes false
        listener.stop();
        assertFalse(listener.isStarted());
        // start again
        listener.start();
        assertTrue(listener.isStarted());
        // Two starts → two invocations of retrospectivePrint (2 println calls).
        verify(mockPrintStream, times(2)).println(anyString());
    }

    @Test
    void start_preservesPrefix() {
        String expectedPrefix = "[TEST]";
        listener.setPrefix(expectedPrefix);
        listener.setRetrospective(1L);
        listener.addStatusEvent(mockStatus);
        listener.start();
        assertTrue(listener.isStarted());
        assertEquals(expectedPrefix, listener.getPrefix(), "prefix must remain unchanged after start()");
        verify(mockPrintStream, atLeastOnce()).println(anyString());
    }

    @Test
    void start_preservesResetResistantFlag() {
        listener.setResetResistant(true);
        listener.setRetrospective(1L);
        listener.addStatusEvent(mockStatus);
        listener.start();
        assertTrue(listener.isStarted());
        assertTrue(listener.isResetResistant(), "resetResistant flag must stay true after start()");
        verify(mockPrintStream, atLeastOnce()).println(anyString());
    }

    @Test
    void start_positiveThreshold_nullPrintStream_throwsNPE() {
        NullPrintStreamListener nullListener = new NullPrintStreamListener();
        nullListener.setRetrospective(10L);
        nullListener.addStatusEvent(mockStatus);
        // The NPE originates from retrospectivePrint trying to write to a null stream.
        assertThrows(NullPointerException.class, nullListener::start);
        assertTrue(nullListener.isStarted(), "isStarted should still be true even if NPE occurs");
    }

    @Test
    void start_zeroThreshold_nullPrintStream_noException() {
        NullPrintStreamListener nullListener = new NullPrintStreamListener();
        nullListener.setRetrospective(0L);
        nullListener.addStatusEvent(mockStatus);
        // No exception expected because retrospectivePrint is not invoked.
        assertDoesNotThrow(nullListener::start);
        assertTrue(nullListener.isStarted(), "listener must be started");
        // No interaction check needed – there is no PrintStream at all.
    }

//     @Override
//     public void start() {
//         // Mark the listener as started *before* any I/O so that the flag stays
//         // true even if an exception (e.g. NPE) occurs later.
//         started = true;
//         // Only attempt to print when the retrospective threshold is positive.
//         if (retrospectiveThreshold > 0) {
//             // The concrete subclass supplies the PrintStream.
//             // may be null → NPE as required
//             PrintStream ps = getPrintStream();
//             for (Status s : statusList) {
//                 ps.println(formatStatus(s));
//             }
//         }
//     }

//     @Override
//     public void stop() {
//         started = false;
//     }

//     @Override
//     public boolean isStarted() {
//         return started;
//     }
}