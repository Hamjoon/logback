package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnConsoleStatusListenerTest {

    private OnConsoleStatusListener listener;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    @Before
    public void setUp() {
        listener = new OnConsoleStatusListener();
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void tearDown() {
        System.setOut(originalOut);
    }

    /**
     * Helper concrete Status implementation – the real Logback library provides several
     * concrete subclasses (InfoStatus, WarnStatus, …).  For the purpose of these tests we
     * only need a minimal concrete class that can be instantiated.
     */
    private static class SimpleStatus extends Status {
        public SimpleStatus(int level, String msg) {
            super(level, msg, null);
        }

        @Override
        public String getMessage() {
            return super.getMessage();
        }
    }

    // -----------------------------------------------------------------------
    //  Public method list (inherited from the super‑classes)
    // -----------------------------------------------------------------------
    //   void addStatusEvent(Status status)
    //   void start()
    //   void stop()
    //   boolean isStarted()
    //   String getPrefix()
    //   void setPrefix(String prefix)
    //   long getRetrospective()
    //   void setRetrospective(long retrospective)
    //   boolean isResetResistant()
    //   void setResetResistant(boolean resetResistant)
    //   void setContext(Context context)
    //   Context getContext()
    //   StatusManager getStatusManager()
    //   void addInfo(String msg)
    //   void addInfo(String msg, Throwable ex)
    //   void addWarn(String msg)
    //   void addWarn(String msg, Throwable ex)
    //   void addError(String msg)
    //   void addError(String msg, Throwable ex)
    //   void addStatus(Status status)
    //   Object getDeclaredOrigin()
    // -----------------------------------------------------------------------

    @Test
    public void testGetPrintStream_returnsSystemOut() throws Exception {
        // The method is protected; we obtain it via reflection.
        java.lang.reflect.Method m = OnConsoleStatusListener.class.getDeclaredMethod("getPrintStream");
        m.setAccessible(true);
        PrintStream ps = (PrintStream) m.invoke(listener);
        assertSame(System.out, ps);
    }

    @Test
    public void testStartStopLifecycle() {
        assertFalse("Listener should not be started before start()", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Starting again must keep the same state (idempotent)
        listener.start();
        assertTrue("Listener should remain started after a second start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());

        // Stopping again must stay stopped
        listener.stop();
        assertFalse("Listener should remain stopped after a second stop()", listener.isStarted());
    }

    @Test
    public void testPrefixGetterSetter() {
        String prefix = "TEST-PREFIX";
        listener.setPrefix(prefix);
        assertEquals("Getter should return the prefix that was set", prefix, listener.getPrefix());

        // Edge case: set null prefix
        listener.setPrefix(null);
        assertNull("Getter should return null after setting null prefix", listener.getPrefix());
    }

    @Test
    public void testRetrospectiveGetterSetter() {
        long retrospective = 12345L;
        listener.setRetrospective(retrospective);
        assertEquals("Getter should return the retrospective that was set", retrospective, listener.getRetrospective());

        // Edge case: negative retrospective (the base class does not forbid it)
        long negative = -1L;
        listener.setRetrospective(negative);
        assertEquals("Getter should return the negative retrospective that was set", negative, listener.getRetrospective());
    }

    @Test
    public void testResetResistantGetterSetter() {
        listener.setResetResistant(true);
        assertTrue("Listener should report resetResistant true after being set true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Listener should report resetResistant false after being set false", listener.isResetResistant());
    }

    @Test
    public void testAddStatusEventPrintsMessage() {
        // Prepare a simple status with a known message
        String testMessage = "ConsoleStatusListener test message";
        SimpleStatus status = new SimpleStatus(Status.INFO, testMessage);

        // The listener prints the formatted status to the PrintStream returned by getPrintStream()
        // (which we have redirected to outContent in setUp()).
        listener.addStatusEvent(status);

        // The exact format used by the base class is:
        //   [prefix] <level> message
        // where prefix may be null.  We only assert that the original message appears.
        String output = outContent.toString();
        assertTrue("Output should contain the status message", output.contains(testMessage));
    }

    @Test
    public void testAddInfoWarnErrorMethodsDoNotThrow() {
        // These methods delegate to the underlying ContextAwareBase implementation.
        // They should not throw any exception even when the message is null.
        listener.addInfo("Info message");
        listener.addInfo(null, new RuntimeException("dummy"));
        listener.addWarn("Warn message");
        listener.addWarn(null, null);
        listener.addError("Error message");
        listener.addError(null, new IllegalStateException("dummy"));
    }

    @Test
    public void testContextAwareMethods() {
        // Verify that setContext / getContext work as expected.
        Context dummyContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public String getName() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        };

        listener.setContext(dummyContext);
        assertSame("getContext should return the context that was set", dummyContext, listener.getContext());

        // getDeclaredOrigin should initially be null for a freshly constructed listener
        assertNull("Declared origin should be null for a new listener", listener.getDeclaredOrigin());
    }
}
