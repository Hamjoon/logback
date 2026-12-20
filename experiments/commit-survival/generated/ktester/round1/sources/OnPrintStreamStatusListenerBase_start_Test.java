package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_start_Test {

    /**
     * Mocked {@link PrintStream} that will be returned by the test listener.
     */
    @Mock
    PrintStream mockPrintStream;

    /**
     * Concrete instance of the abstract class under test.
     */
    TestListener listener;

    /**
     * Simple concrete subclass that supplies the mocked {@link PrintStream}.
     */
    static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener for each test.
        listener = new TestListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the listener is stopped after each test to avoid side‑effects.
        if (listener.isStarted()) {
            listener.stop();
        }
    }

    @Test
    void start_setsIsStartedTrue_whenRetrospectivePositive() {
        // GIVEN
        // any value > 0 triggers retrospectivePrint
        listener.setRetrospective(500L);
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener should be marked as started");
        // No exception means retrospectivePrint was executed (its internal
        // behaviour is not verified here because it is private).
    }

    @Test
    void start_setsIsStartedTrue_whenRetrospectiveZero() {
        // GIVEN
        // disables retrospectivePrint
        listener.setRetrospective(0L);
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener should be marked as started even when retrospective is 0");
    }

    /* -------------------------------------------------------------
     *  Positive retrospective – the private method retrospectivePrint()
     *  should be invoked, which results in at least one call on the
     *  supplied PrintStream.
     * ------------------------------------------------------------- */
    @Test
    void start_positiveRetrospective_invokesPrintStream() {
        // GIVEN
        // > 0 triggers retrospectivePrint
        listener.setRetrospective(500L);
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener must be marked as started");
        // Verify that the PrintStream was used at least once (println is the
        // most common method used by StatusPrinter).
        verify(mockPrintStream, atLeastOnce()).println(anyString());
    }

    /* -------------------------------------------------------------
     *  Zero retrospective – start() must still set isStarted but must
     *  NOT call retrospectivePrint().
     * ------------------------------------------------------------- */
    @Test
    void start_zeroRetrospective_doesNotInvokePrintStream() {
        // GIVEN
        // disables retrospectivePrint
        listener.setRetrospective(0L);
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener must be started even with retrospective = 0");
        verifyNoInteractions(mockPrintStream);
    }

    /* -------------------------------------------------------------
     *  Negative retrospective – same expectation as zero case.
     * ------------------------------------------------------------- */
    @Test
    void start_negativeRetrospective_doesNotInvokePrintStream() {
        // GIVEN
        listener.setRetrospective(-100L);
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener must be started even with negative retrospective");
        verifyNoInteractions(mockPrintStream);
    }

    /* -------------------------------------------------------------
     *  Default retrospective (DEFAULT_RETROSPECTIVE = 300) – should invoke.
     * ------------------------------------------------------------- */
    @Test
    void start_defaultRetrospective_invokesPrintStream() {
        // GIVEN – no explicit call to setRetrospective, so default is used.
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener must be started with default retrospective");
        verify(mockPrintStream, atLeastOnce()).println(anyString());
    }

    /* -------------------------------------------------------------
     *  Minimal positive retrospective (1) – still considered positive.
     * ------------------------------------------------------------- */
    @Test
    void start_minimalPositiveRetrospective_invokesPrintStream() {
        // GIVEN
        listener.setRetrospective(1L);
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener must be started with minimal positive retrospective");
        verify(mockPrintStream, atLeastOnce()).println(anyString());
    }

    /* -------------------------------------------------------------
     *  Maximal positive retrospective (Long.MAX_VALUE) – should still invoke.
     * ------------------------------------------------------------- */
    @Test
    void start_maximalPositiveRetrospective_invokesPrintStream() {
        // GIVEN
        listener.setRetrospective(Long.MAX_VALUE);
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener must be started with maximal positive retrospective");
        verify(mockPrintStream, atLeastOnce()).println(anyString());
    }

    /* -------------------------------------------------------------
     *  Idempotent start – calling start() twice must invoke retrospectivePrint()
     *  twice (i.e., the PrintStream receives at least two calls).
     * ------------------------------------------------------------- */
    @Test
    void start_idempotent_callsPrintStreamTwice() {
        // GIVEN
        listener.setRetrospective(200L);
        // WHEN
        listener.start();
        // second invocation
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener must remain started after repeated start calls");
        // At least two println invocations are expected.
        verify(mockPrintStream, atLeast(2)).println(anyString());
    }

    /* -------------------------------------------------------------
     *  Restart after stop – start → stop → start should behave like a fresh start.
     * ------------------------------------------------------------- */
    @Test
    void start_afterStop_canRestartAndInvokePrintStream() {
        // GIVEN
        listener.setRetrospective(200L);
        // first start
        listener.start();
        // stop the listener
        listener.stop();
        // WHEN – restart
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener must be started after restart");
        // Two starts → at least two interactions with the PrintStream.
        verify(mockPrintStream, atLeast(2)).println(anyString());
    }

    /* -------------------------------------------------------------
     *  Null PrintStream – retrospectivePrint() will attempt to use the stream
     *  and therefore a NullPointerException must propagate.
     * ------------------------------------------------------------- */
    @Test
    void start_nullPrintStream_throwsNullPointerException() {
        // GIVEN – concrete subclass that returns null from getPrintStream()
        TestListener nullListener = new TestListener(null);
        nullListener.setRetrospective(100L);
        // WHEN / THEN
        assertThrows(NullPointerException.class, nullListener::start, "A null PrintStream should cause a NullPointerException");
    }

    /* -------------------------------------------------------------
     *  PrintStream that throws a RuntimeException during printing.
     * ------------------------------------------------------------- */
    @Test
    void start_printStreamRuntimeException_propagatesException() {
        // GIVEN – mock PrintStream that throws on println()
        PrintStream explodingPrintStream = mock(PrintStream.class);
        doThrow(new RuntimeException("boom")).when(explodingPrintStream).println(anyString());
        TestListener explodingListener = new TestListener(explodingPrintStream);
        explodingListener.setRetrospective(100L);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, explodingListener::start, "RuntimeException from PrintStream must propagate");
        assertEquals("boom", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Negative retrospective with a valid PrintStream – no exception should be thrown.
     * ------------------------------------------------------------- */
    @Test
    void start_negativeRetrospective_withValidPrintStream_noException() {
        // GIVEN
        // negative → retrospectivePrint not called
        listener.setRetrospective(-10L);
        // WHEN – should not throw
        assertDoesNotThrow(() -> listener.start(), "Negative retrospective must not cause an exception");
        // THEN
        assertTrue(listener.isStarted(), "Listener must be started even when retrospective is negative");
        verifyNoInteractions(mockPrintStream);
    }

    /* -------------------------------------------------------------
     *  Verify that something is actually written to the underlying stream
     *  when retrospectivePrint() is triggered. This uses a real
     *  ByteArrayOutputStream instead of a mock.
     * ------------------------------------------------------------- */
    @Test
    void start_positiveRetrospective_writesToRealPrintStream() {
        // GIVEN – a real PrintStream backed by a ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream realPrintStream = new PrintStream(baos, true);
        TestListener realListener = new TestListener(realPrintStream);
        // positive
        realListener.setRetrospective(300L);
        // Add a dummy status so that retrospectivePrint() has something to output.
        Status dummyStatus = mock(Status.class);
        when(dummyStatus.toString()).thenReturn("DUMMY_STATUS");
        realListener.addStatusEvent(dummyStatus);
        // WHEN
        realListener.start();
        // THEN
        assertTrue(realListener.isStarted(), "Listener must be started");
        String output = baos.toString();
        assertFalse(output.isEmpty(), "Output stream should contain data after retrospectivePrint");
        assertTrue(output.contains("DUMMY_STATUS"), "Output should contain the dummy status text");
    }
}
