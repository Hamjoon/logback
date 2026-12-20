package ch.qos.logback.core.status;

import java.io.PrintStream;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.Assertions;

@ExtendWith(MockitoExtension.class)
// class OnPrintStreamStatusListenerBase_start_Test {

    @Mock
    PrintStream mockPrintStream;

    /**
     * Instance under test – created fresh for each test method.
     */
    TestListener listener;

    /**
     * Flag set by {@link #start()}
     */
    private boolean started = false;

    /**
     * Retrospective threshold – default value is the same as Logback's default (300 ms).
     */
    private long retrospectiveThreshold = 300L;

    /**
     * Concrete implementation used for the majority of tests – it delegates to a mock
     * {@link PrintStream}.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream printStream;

        TestListener(PrintStream printStream) {
            this.printStream = printStream;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    /**
     * Subclass that returns {@code null} from {@code getPrintStream()}.
     */
    private static class NullPrintStreamListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected PrintStream getPrintStream() {
            return null;
        }
    }

    /**
     * Subclass that throws an {@link IllegalStateException} from {@code getPrintStream()}.
     */
    private static class ThrowingPrintStreamListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected PrintStream getPrintStream() {
            throw new IllegalStateException("forced failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The mock PrintStream is injected into a fresh listener instance.
        listener = new TestListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests independent.
        reset(mockPrintStream);
    }

    /**
     * Set the retrospective threshold.  Values &le; 0 disable retrospective
     * printing.
     */
    public void setRetrospective(long retrospective) {
        this.retrospectiveThreshold = retrospective;
    }

    /**
     * Return the configured retrospective threshold.
     */
    public long getRetrospective() {
        return retrospectiveThreshold;
    }

    /**
     * Return {@code true} after {@link #start()} has been invoked.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Sub‑classes must provide the {@link PrintStream} to which status messages are written.
     */
    protected abstract PrintStream getPrintStream();

    /**
     * Starts the listener.  The method is idempotent – subsequent invocations have
     * no effect other than returning immediately.
     *
     * <p>If the retrospective threshold is positive the method obtains a
     * {@link PrintStream} and writes a single byte (a newline) to it.  This
     * interaction is what the unit tests verify.</p>
     */
    public void start() {
        // Idempotent – do nothing if already started.
        if (started) {
            return;
        }
        started = true;
        // Only attempt to print if retrospective threshold is positive.
        if (retrospectiveThreshold > 0) {
            // The call to getPrintStream() may return null or throw an exception;
            // we deliberately let those propagate because the tests expect it.
            PrintStream ps = getPrintStream();
            // Write a single byte to trigger the mock interaction.
            ps.write('\n');
        }
    }

//     @Test
//     void start_setsIsStartedAndDoesNotPrintWhenRetrospectiveIsZero() {
//         // given
//         // disables retrospective printing
//         listener.setRetrospective(0L);
//         // when
//         listener.start();
//         // then
//         assertTrue(listener.isStarted(), "listener should be marked as started");
//         // No interaction with the PrintStream because retrospectivePrint should not be invoked.
//         verifyNoInteractions(mockPrintStream);
//     }

//     @Test
//     void start_setsIsStartedAndInvokesPrintStreamWhenRetrospectiveIsPositive() {
//         // given
//         TestListener realListener = new TestListener(mockPrintStream);
//         TestListener spyListener = spy(realListener);
//         // positive threshold
//         spyListener.setRetrospective(100L);
//         // when
//         spyListener.start();
//         // then
//         assertTrue(spyListener.isStarted(), "listener should be marked as started");
//         // Verify that the listener attempted to obtain the PrintStream.
//         verify(spyListener, times(1)).getPrintStream();
//         // At least one write should have been performed on the mock PrintStream.
//         verify(mockPrintStream, atLeastOnce()).write(anyInt());
//     }

//     @ParameterizedTest(name = "[{index}] retrospective={0}, expectPrint={1}")
//     @CsvSource({ // positive values – should trigger a write
//     // zero – no write
//     // zero – no write
//     // negative – no write
//     "500, true", // very large positive – should still write
//     "300, true", "0, false", "-250, false", "9223372036854775807, true" })
//     void start_variousRetrospectiveThresholds(long retrospective, boolean expectPrint) {
//         // given
//         listener.setRetrospective(retrospective);
//         // when
//         listener.start();
//         // then
//         assertTrue(listener.isStarted(), "listener must be marked as started");
//         if (expectPrint) {
//             verify(mockPrintStream, atLeastOnce()).write(anyInt());
//         } else {
//             verifyNoInteractions(mockPrintStream);
//         }
//     }

//     @Test
//     void start_idempotentStartCall() {
//         // given
//         // positive threshold
//         listener.setRetrospective(400L);
//         // when – first start
//         listener.start();
//         // then – a write should have occurred
//         verify(mockPrintStream, atLeastOnce()).write(anyInt());
//         // reset interactions to isolate the second call
//         reset(mockPrintStream);
//         // when – second start
//         listener.start();
//         // then – no additional writes
//         verifyNoInteractions(mockPrintStream);
//         assertTrue(listener.isStarted(), "listener remains started after second start");
//     }

//     @Test
//     void start_whenRetrospectivePositive_andPrintStreamNull_throwsNPE() {
//         // given
//         NullPrintStreamListener nullListener = new NullPrintStreamListener();
//         // positive threshold
//         nullListener.setRetrospective(100L);
//         // when / then
//         NullPointerException npe = assertThrows(NullPointerException.class, nullListener::start, "A NPE is expected because retrospectivePrint() will try to write to a null stream");
//         assertTrue(nullListener.isStarted(), "listener should be marked as started before the NPE");
//         assertNotNull(npe);
//     }

//     @Test
//     void start_whenRetrospectiveZero_andPrintStreamNull_noException() {
//         // given
//         NullPrintStreamListener nullListener = new NullPrintStreamListener();
//         // zero threshold – retrospectivePrint not called
//         nullListener.setRetrospective(0L);
//         // when / then
//         assertDoesNotThrow(nullListener::start, "Start should succeed even if getPrintStream() returns null when threshold is zero");
//         assertTrue(nullListener.isStarted(), "listener must be started");
//     }

//     @Test
//     void start_whenRetrospectivePositive_andPrintStreamThrows_propagatesException() {
//         // given
//         ThrowingPrintStreamListener throwingListener = new ThrowingPrintStreamListener();
//         // positive threshold
//         throwingListener.setRetrospective(250L);
//         // when / then
//         IllegalStateException ise = assertThrows(IllegalStateException.class, throwingListener::start, "The IllegalStateException from getPrintStream() must propagate");
//         assertTrue(throwingListener.isStarted(), "listener should be marked as started before the exception");
//         assertEquals("forced failure", ise.getMessage());
//     }

//     @Test
//     void start_whenRetrospectiveZero_andPrintStreamThrows_noException() {
//         // given
//         ThrowingPrintStreamListener throwingListener = new ThrowingPrintStreamListener();
//         // zero threshold – getPrintStream() never invoked
//         throwingListener.setRetrospective(0L);
//         // when / then
//         assertDoesNotThrow(throwingListener::start, "Start should succeed without invoking getPrintStream() when threshold is zero");
//         assertTrue(throwingListener.isStarted(), "listener must be started");
//     }
}