package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ContextAwareBaseTest {

    /* -----------------------------------------------------------
     *  Simple test‑double implementations of Context and StatusManager
     * ----------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {
        final List<Status> added = new ArrayList<>();

        @Override public void add(Status status) { added.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(added); }
        @Override public int getCount() { return added.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { added.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(); }
    }

    private static class TestContext implements Context {
        private final TestStatusManager sm = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }

        // --- the remaining Context methods are not needed for the tests ---
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* -----------------------------------------------------------
     *  Subclass exposing the protected getDeclaredOrigin()
     * ----------------------------------------------------------- */
    private static class ExposedContextAwareBase extends ContextAwareBase {
        Object exposedOrigin() { return super.getDeclaredOrigin(); }
    }

    private ExposedContextAwareBase base;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @Before
    public void setUp() {
        base = new ExposedContextAwareBase();
        originalOut = System.out;
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void tearDown() {
        System.setOut(originalOut);
    }

    /* ====================  setContext / getContext ==================== */

    @Test
    public void setContext_firstTime_succeeds() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        assertSame("Context should be stored", ctx, base.getContext());
    }

    @Test
    public void setContext_sameInstance_isNoOp() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        // second call with the same instance must NOT throw
        base.setContext(ctx);
        assertSame(ctx, base.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void setContext_differentInstance_throwsIllegalStateException() {
        TestContext ctx1 = new TestContext();
        TestContext ctx2 = new TestContext();
        base.setContext(ctx1);
        // different instance -> exception
        base.setContext(ctx2);
    }

    @Test
    public void getContext_withoutSetting_returnsNull() {
        assertNull("Context should be null before setContext()", base.getContext());
    }

    /* ====================  getStatusManager ==================== */

    @Test
    public void getStatusManager_withoutContext_returnsNull() {
        assertNull(base.getStatusManager());
    }

    @Test
    public void getStatusManager_withContext_returnsItsManager() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        assertSame(ctx.getStatusManager(), base.getStatusManager());
    }

    /* ====================  addStatus ==================== */

    @Test
    public void addStatus_withoutContext_printsWarningOnlyOnce() {
        // first call – warning expected
        base.addStatus(new InfoStatus("msg1", base));
        String firstOut = outContent.toString().trim();
        assertTrue(firstOut.contains("LOGBACK: No context given for"));

        // reset captured output
        outContent.reset();

        // second call – no additional warning
        base.addStatus(new InfoStatus("msg2", base));
        assertEquals("No warning should be printed on subsequent calls", "", outContent.toString().trim());
    }

    @Test
    public void addStatus_withContext_forwardsToStatusManager() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        InfoStatus status = new InfoStatus("test", base);
        base.addStatus(status);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        assertSame(status, sm.added.get(0));
    }

    /* ====================  addInfo ==================== */

    @Test
    public void addInfo_createsInfoStatus_andAddsToManager() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        base.addInfo("hello");
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("hello", s.getMessage());
        assertSame(base, s.getOrigin());
    }

    @Test
    public void addInfo_withThrowable_createsInfoStatusWithThrowable() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        RuntimeException ex = new RuntimeException("boom");
        base.addInfo("msg", ex);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof InfoStatus);
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void addInfo_nullMessage_isAccepted() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        base.addInfo(null);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        assertNull(sm.added.get(0).getMessage());
    }

    /* ====================  addWarn ==================== */

    @Test
    public void addWarn_createsWarnStatus_andAddsToManager() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        base.addWarn("warnMsg");
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warnMsg", s.getMessage());
        assertSame(base, s.getOrigin());
    }

    @Test
    public void addWarn_withThrowable_createsWarnStatusWithThrowable() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        IllegalArgumentException ex = new IllegalArgumentException("bad");
        base.addWarn("warn", ex);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof WarnStatus);
        assertSame(ex, s.getThrowable());
    }

    /* ====================  addError ==================== */

    @Test
    public void addError_createsErrorStatus_andAddsToManager() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        base.addError("errorMsg");
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("errorMsg", s.getMessage());
        assertSame(base, s.getOrigin());
    }

    @Test
    public void addError_withThrowable_createsErrorStatusWithThrowable() {
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        NullPointerException ex = new NullPointerException("null");
        base.addError("error", ex);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertSame(ex, s.getThrowable());
    }

    /* ====================  protected getDeclaredOrigin ==================== */

    @Test
    public void getDeclaredOrigin_returnsThisInstanceByDefault() {
        assertSame("Declared origin should be the ContextAwareBase instance itself",
                base, base.exposedOrigin());
    }
}
