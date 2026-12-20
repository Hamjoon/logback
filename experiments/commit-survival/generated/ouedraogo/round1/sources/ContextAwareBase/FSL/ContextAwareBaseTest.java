package ch.qos.logback.core.spi;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ContextAwareBaseTest {

    /** Simple concrete Context implementation used only for the tests */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The rest of the Context API is not needed for these tests.
        // Implementations throw UnsupportedOperationException to keep the
        // test focused on the behaviour of ContextAwareBase.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { throw new UnsupportedOperationException(); }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public Object getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** Simple concrete StatusManager implementation used only for the tests */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override
        public int getCount() {
            return statusList.size();
        }

        // The remaining methods are not needed for the current test suite.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statusList.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal ContextAware implementation used to test the declaredOrigin constructor */
    private static class DummyContextAware implements ContextAware {
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    // -----------------------------------------------------------------
    // 1. setContext / getContext behaviour
    // -----------------------------------------------------------------
    @Test
    public void testSetAndGetContext() {
        ContextAwareBase base = new ContextAwareBase();
        assertNull("Context should be null initially", base.getContext());

        SimpleContext ctx1 = new SimpleContext();
        base.setContext(ctx1);
        assertSame("getContext should return the instance that was set", ctx1, base.getContext());

        // Setting the same instance again must be a no‑op and must NOT throw
        base.setContext(ctx1);
        assertSame("Context must stay the same after re‑setting the identical instance", ctx1, base.getContext());

        // Setting a *different* context must raise IllegalStateException
        SimpleContext ctx2 = new SimpleContext();
        try {
            base.setContext(ctx2);
            fail("Expected IllegalStateException when setting a different context");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    // -----------------------------------------------------------------
    // 2. getStatusManager returns null when no context
    // -----------------------------------------------------------------
    @Test
    public void testGetStatusManagerWhenNoContext() {
        ContextAwareBase base = new ContextAwareBase();
        assertNull("StatusManager should be null when context is not set", base.getStatusManager());
    }

    // -----------------------------------------------------------------
    // 3. addStatus delegates to the StatusManager when context is present
    // -----------------------------------------------------------------
    @Test
    public void testAddStatusDelegatesToStatusManager() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        InfoStatus info = new InfoStatus("test-message", base);
        base.addStatus(info);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals("Exactly one status should have been added", 1, sm.getCount());
        assertSame("The status added must be the same instance passed to addStatus", info, sm.getCopyOfStatusList().get(0));
    }

    // -----------------------------------------------------------------
    // 4. addStatus prints a warning only once when there is no context
    // -----------------------------------------------------------------
    @Test
    public void testAddStatusNoContextWarningPrintedOnce() {
        ContextAwareBase base = new ContextAwareBase();

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // First call – should print the warning
            base.addStatus(new InfoStatus("first", base));
            // Second call – no additional warning
            base.addStatus(new InfoStatus("second", base));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        String output = baos.toString();
        String expected = "LOGBACK: No context given for " + base;
        // The warning must appear exactly once
        assertEquals("Warning must be printed only once", 1, countOccurrences(output, expected));
    }

    private int countOccurrences(String text, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = text.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }

    // -----------------------------------------------------------------
    // 5. addInfo / addInfo(msg, Throwable) create InfoStatus with correct data
    // -----------------------------------------------------------------
    @Test
    public void testAddInfoCreatesInfoStatus() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        String message = "information";
        base.addInfo(message);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(message, s.getMessage());
        assertSame("Origin must be the declared origin (this)", base, s.getOrigin());
        assertNull("Throwable must be null when not supplied", s.getThrowable());

        // Now test the overloaded version with a Throwable
        sm.clear();
        RuntimeException ex = new RuntimeException("boom");
        base.addInfo(message, ex);
        assertEquals(1, sm.getCount());
        s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(message, s.getMessage());
        assertSame(base, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    // -----------------------------------------------------------------
    // 6. addWarn / addWarn(msg, Throwable) create WarnStatus with correct data
    // -----------------------------------------------------------------
    @Test
    public void testAddWarnCreatesWarnStatus() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        String message = "warning";
        base.addWarn(message);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(message, s.getMessage());
        assertSame(base, s.getOrigin());
        assertNull(s.getThrowable());

        // Overloaded version
        sm.clear();
        IllegalStateException ex = new IllegalStateException("bad state");
        base.addWarn(message, ex);
        assertEquals(1, sm.getCount());
        s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(message, s.getMessage());
        assertSame(base, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    // -----------------------------------------------------------------
    // 7. addError / addError(msg, Throwable) create ErrorStatus with correct data
    // -----------------------------------------------------------------
    @Test
    public void testAddErrorCreatesErrorStatus() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        String message = "error occurred";
        base.addError(message);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(message, s.getMessage());
        assertSame(base, s.getOrigin());
        assertNull(s.getThrowable());

        // Overloaded version
        sm.clear();
        NullPointerException ex = new NullPointerException("null");
        base.addError(message, ex);
        assertEquals(1, sm.getCount());
        s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(message, s.getMessage());
        assertSame(base, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    // -----------------------------------------------------------------
    // 8. Declared origin supplied via constructor is used for status origin
    // -----------------------------------------------------------------
    @Test
    public void testDeclaredOriginViaConstructorIsUsed() {
        DummyContextAware dummyOrigin = new DummyContextAware();
        ContextAwareBase base = new ContextAwareBase(dummyOrigin);
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        String msg = "origin test";
        base.addInfo(msg);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame("Origin must be the object supplied to the constructor",
                dummyOrigin, s.getOrigin());
    }
}
