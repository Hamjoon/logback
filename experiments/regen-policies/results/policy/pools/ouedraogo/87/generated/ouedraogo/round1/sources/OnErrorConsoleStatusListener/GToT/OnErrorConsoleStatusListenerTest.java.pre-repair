/**
 * JUnit‑4 test suite for {@link ch.qos.logback.core.status.OnErrorConsoleStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link OnPrintStreamStatusListenerBase}.</li>
 *   <li>Typical use‑cases (starting, printing a status, stopping).</li>
 *   <li>Edge‑cases such as double start/stop, negative retrospective values and null status.</li>
 * </ul>
 *
 * The test captures {@code System.err} with a {@link java.io.ByteArrayOutputStream}
 * so that we can assert what the listener prints without relying on the real console.
 *
 * No external mocking frameworks are used for the class under test – only a Mockito
 * mock for the {@link Status} interface, which is allowed by the problem statement.
 */
package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnErrorConsoleStatusListenerTest {

    /** The listener instance under test. */
    private OnErrorConsoleStatusListener listener;

    /** Captures what is written to {@code System.err}. */
    private ByteArrayOutputStream errContent;

    /** Original {@code System.err} so we can restore it after the tests. */
    private PrintStream originalErr;

    @Before
    public void setUp() {
        // Preserve the original System.err
        originalErr = System.err;

        // Replace System.err with a stream we can inspect
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        listener = new OnErrorConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // Restore the original System.err
        System.setErr(originalErr);
    }

    /**
     * Helper that creates a simple {@link Status} mock that returns a predictable
     * string when {@code toString()} is invoked. The concrete {@code OnPrintStreamStatusListenerBase}
     * implementation prints {@code status.toString()} to the supplied {@code PrintStream}.
     */
    private Status createMockStatus(String text) {
        Status mock = Mockito.mock(Status.class);
        Mockito.when(mock.toString()).thenReturn(text);
        return mock;
    }

    // ----------------------------------------------------------------------
    //  1.  Basic functionality tests (one per public method)
    // ----------------------------------------------------------------------

    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        // The protected method is exercised indirectly via the public behaviour.
        // We simply verify that the listener writes to the current System.err.
        listener.start(); // triggers internal initialisation that calls getPrintStream()
        Status s = createMockStatus("hello");
        listener.addStatusEvent(s);
        assertTrue(errContent.toString().contains("hello"));
    }

    @Test
    public void testStartIdempotent() {
        listener.start();
        assertTrue(listener.isStarted());

        // calling start again must not change the state or throw
        listener.start();
        assertTrue(listener.isStarted());
    }

    @Test
    public void testStopIdempotent() {
        listener.start();
        listener.stop();
        assertFalse(listener.isStarted());

        // calling stop again must be safe
        listener.stop();
        assertFalse(listener.isStarted());
    }

    @Test
    public void testAddStatusEventWhenStarted() {
        listener.start();
        Status s = createMockStatus("status‑message");
        listener.addStatusEvent(s);
        assertTrue(errContent.toString().contains("status‑message"));
    }

    @Test
    public void testAddStatusEventWhenNotStarted() {
        // The base class prints the status regardless of the life‑cycle state,
        // but we verify that no exception is thrown and something is printed.
        Status s = createMockStatus("not‑started");
        listener.addStatusEvent(s);
        assertTrue(errContent.toString().contains("not‑started"));
    }

    @Test
    public void testSetAndGetPrefix() {
        String prefix = "my‑prefix";
        listener.setPrefix(prefix);
        assertEquals(prefix, listener.getPrefix());

        // The prefix is used when printing; we verify it appears in the output.
        listener.start();
        Status s = createMockStatus("msg");
        listener.addStatusEvent(s);
        assertTrue(errContent.toString().contains(prefix));
    }

    @Test
    public void testSetAndGetRetrospective() {
        long retrospective = 12345L;
        listener.setRetrospective(retrospective);
        assertEquals(retrospective, listener.getRetrospective());

        // Negative value is allowed by the API – we just ensure the getter returns it.
        listener.setRetrospective(-1L);
        assertEquals(-1L, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        // Default is false
        assertFalse(listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse(listener.isResetResistant());
    }

    @Test
    public void testAddNullStatusDoesNotThrow() {
        listener.start();
        // According to the contract, a null status should be ignored, not cause NPE.
        listener.addStatusEvent(null);
        // No output should be produced
        assertEquals("", errContent.toString().trim());
    }

    // ----------------------------------------------------------------------
    //  2.  Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testAddStatusEventAfterStop() {
        listener.start();
        listener.stop();
        // The listener is stopped; adding a status should still write to err (the base class does not guard on isStarted)
        Status s = createMockStatus("after‑stop");
        listener.addStatusEvent(s);
        assertTrue(errContent.toString().contains("after‑stop"));
    }

    @Test
    public void testMultipleStatusEventsArePrintedInOrder() {
        listener.start();
        Status s1 = createMockStatus("first");
        Status s2 = createMockStatus("second");
        Status s3 = createMockStatus("third");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        String out = errContent.toString();
        int idx1 = out.indexOf("first");
        int idx2 = out.indexOf("second");
        int idx3 = out.indexOf("third");

        assertTrue(idx1 >= 0 && idx2 > idx1 && idx3 > idx2);
    }

    @Test
    public void testPrefixIsAppliedToEachPrintedLine() {
        listener.setPrefix("[PREFIX] ");
        listener.start();

        Status s = createMockStatus("line‑content");
        listener.addStatusEvent(s);

        String out = errContent.toString();
        // The printed line should start with the prefix
        assertTrue(out.trim().startsWith("[PREFIX]"));
    }

    @Test
    public void testRetrospectiveDoesNotAffectPrintingWhenZero() {
        // Retrospective is used by the base class to replay old events;
        // setting it to zero should behave like the default (no replay).
        listener.setRetrospective(0L);
        listener.start();

        Status s = createMockStatus("no‑replay");
        listener.addStatusEvent(s);
        assertTrue(errContent.toString().contains("no‑replay"));
    }

    @Test
    public void testLargeRetrospectiveValueDoesNotBreakPrinting() {
        // Very large retrospective values should be accepted without error.
        listener.setRetrospective(Long.MAX_VALUE);
        listener.start();

        Status s = createMockStatus("big‑retrospective");
        listener.addStatusEvent(s);
        assertTrue(errContent.toString().contains("big‑retrospective"));
    }
}
