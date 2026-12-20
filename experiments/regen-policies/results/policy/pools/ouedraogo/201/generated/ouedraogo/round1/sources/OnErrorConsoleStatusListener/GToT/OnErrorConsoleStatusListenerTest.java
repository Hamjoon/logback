package ch.qos.logback.core.status;
import ch.qos.logback.core.spi.FilterAttachable;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OnErrorConsoleStatusListenerTest {

    private OnErrorConsoleStatusListener listener;
    private PrintStream originalErr;
    private ByteArrayOutputStream errContent;

    /** Helper subclass that makes the protected getPrintStream() visible for testing. */
    private static class TestableListener extends OnErrorConsoleStatusListener {
        public PrintStream exposeGetPrintStream() {
            return super.getPrintStream();
        }
    }

    @Before
    public void setUp() {
        listener = new TestableListener();

        // capture System.err
        originalErr = System.err;
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
    }

    @After
    public void tearDown() {
        // restore original System.err
        System.setErr(originalErr);
    }

    /* --------------------------------------------------------------
     *  Basic public‑API tests
     * -------------------------------------------------------------- */

    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        PrintStream ps = ((TestableListener) listener).exposeGetPrintStream();
        assertSame(System.err, ps);
    }

    @Test
    public void testLifecycleStartStop() {
        assertFalse(listener.isStarted());

        listener.start();
        assertTrue(listener.isStarted());

        // second start must be harmless
        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse(listener.isStarted());

        // second stop must be harmless
        listener.stop();
        assertFalse(listener.isStarted());
    }

    @Test
    public void testPrefixHandling() {
        assertNull(listener.getPrefix());

        listener.setPrefix("myPrefix");
        assertEquals("myPrefix", listener.getPrefix());

        // null is allowed and should clear the prefix
        listener.setPrefix(null);
        assertNull(listener.getPrefix());
    }

    @Test
    public void testRetrospectiveHandling() {
        assertEquals(0L, listener.getRetrospective());

        listener.setRetrospective(1234L);
        assertEquals(1234L, listener.getRetrospective());

        // negative values are stored as‑is
        listener.setRetrospective(-5L);
        assertEquals(-5L, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        assertFalse(listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse(listener.isResetResistant());
    }

    @Test
    public void testAddStatusEventWritesToErr() {
        // Build a simple concrete Status instance.
        // The public constructor of Status in Logback is:
        //   public Status(Level level, String msg, Throwable ex, Object origin)
        // For the purpose of the test we use the simplest overload.
        Status status = new Status(Status.INFO, "test message", null, this);

        listener.start();               // listener must be started to process events
        listener.addStatusEvent(status);

        String output = errContent.toString();
        assertThat(output, not(isEmptyOrNullString()));
        assertThat(output, containsString("test message"));
    }

    @Test(expected = NullPointerException.class)
    public void testAddStatusEventWithNullThrows() {
        listener.start();
        listener.addStatusEvent(null); // should raise NPE according to base implementation
    }

    /* --------------------------------------------------------------
     *  ContextAwareBase related tests (edge cases)
     * -------------------------------------------------------------- */

    @Test
    public void testSetAndGetContext() {
        Context ctx = new ContextBase(); // ContextBase is a concrete implementation in logback
        listener.setContext(ctx);
        assertSame(ctx, listener.getContext());

        listener.setContext(null);
        assertNull(listener.getContext());
    }

    @Test
    public void testAddInfoDoesNotThrowWhenMessageIsNull() {
        // The API allows a null message – it should be handled gracefully.
        listener.addInfo(null);
        // No exception means success; also ensure nothing was printed to err.
        assertThat(errContent.toString(), isEmptyString());
    }

    @Test
    public void testAddInfoWithThrowableNullMessage() {
        listener.addInfo(null, null);
        assertThat(errContent.toString(), isEmptyString());
    }

    @Test
    public void testAddWarnDoesNotThrowWhenMessageIsNull() {
        listener.addWarn(null);
        assertThat(errContent.toString(), isEmptyString());
    }

    @Test
    public void testAddErrorDoesNotThrowWhenMessageIsNull() {
        listener.addError(null);
        assertThat(errContent.toString(), isEmptyString());
    }

    @Test
    public void testAddStatusDoesNotThrowWhenStatusIsNull() {
        // addStatus(null) is allowed – it should simply be ignored.
        listener.addStatus(null);
        assertThat(errContent.toString(), isEmptyString());
    }

    /* --------------------------------------------------------------
     *  Idempotent start/stop tests (edge cases)
     * -------------------------------------------------------------- */

    @Test
    public void testStartIsIdempotent() {
        listener.start();
        assertTrue(listener.isStarted());
        listener.start(); // second call
        assertTrue(listener.isStarted());
    }

    @Test
    public void testStopIsIdempotent() {
        listener.start();
        listener.stop();
        assertFalse(listener.isStarted());
        listener.stop(); // second call
        assertFalse(listener.isStarted());
    }
}

/* --------------------------------------------------------------
 *  Minimal concrete Context implementation required for the test.
 *  Logback provides ContextBase, but we declare it here to avoid
 *  external dependencies beyond the supplied API.
 * -------------------------------------------------------------- */
class ContextBase implements Context {
    // All methods are no‑ops for the purpose of the unit test.
    public String getName() { return null; }
    public void setName(String name) {}
    public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
    public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
    public void addObject(Object o) {}
    public Object getObject(String key) { return null; }
    public void putObject(String key, Object value) {}
    public void reset() {}
    public StatusManager getStatusManager() { return null; }
    public void addStatusListener(StatusListener sl) {}
    public void removeStatusListener(StatusListener sl) {}
    public void addTurboFilter(ch.qos.logback.core.filter.FilterAttachable attachable) {}
    public void removeTurboFilter(ch.qos.logback.core.filter.FilterAttachable attachable) {}
    public void addProperty(String key, String value) {}
    public String getProperty(String key) { return null; }
}
