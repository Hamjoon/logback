package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class StatusUtilTest {

    /** --------------------------------------------------------------------
     *  Simple concrete implementations required for the tests.
     * -------------------------------------------------------------------- */
    /** Minimal {@link StatusManager} implementation that records added statuses
     *  and listeners. */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listeners = new ArrayList<>();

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

        @Override
        public boolean add(StatusListener listener) {
            return listeners.add(listener);
        }

        @Override
        public void remove(StatusListener listener) {
            listeners.remove(listener);
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listeners);
        }
    }

    /** Minimal {@link Context} implementation that returns a {@link SimpleStatusManager}. */
    private static class SimpleContext implements Context {

        private final SimpleStatusManager sm = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return sm;
        }

        // The remaining methods are not needed for the tests – provide dummy implementations.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------
     *  Tests for static utility methods.
     * -------------------------------------------------------------------- */

    @Test
    public void testContextHasStatusListener_NoManager() {
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0; }
            @Override public ReentrantLock getConfigurationLock() { return null; }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_NoListeners() {
        SimpleContext ctx = new SimpleContext();
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_WithListener() {
        SimpleContext ctx = new SimpleContext();
        StatusListener dummy = new StatusListener() {
            @Override public void addStatusEvent(Status status) {}
        };
        ctx.getStatusManager().add(dummy);
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testFilterStatusListByTimeThreshold() {
        long now = System.currentTimeMillis();
        Status s1 = new InfoStatus("msg1", this);
        setTimestamp(s1, now - 1000);
        Status s2 = new WarnStatus("msg2", this);
        setTimestamp(s2, now + 1000);
        List<Status> raw = Arrays.asList(s1, s2);
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, now);
        assertEquals(1, filtered.size());
        assertSame(s2, filtered.get(0));
    }

    @Test
    public void testDiff_AllFieldsDifferent() {
        Status left = new InfoStatus("leftMsg", this);
        setTimestamp(left, 1000);
        Status right = new WarnStatus("rightMsg", this);
        setTimestamp(right, 2000);
        String diff = StatusUtil.diff(left, right);
        assertThat(diff, org.hamcrest.Matchers.allOf(
                org.hamcrest.Matchers.containsString("left.level"),
                org.hamcrest.Matchers.containsString("right.level"),
                org.hamcrest.Matchers.containsString("left.timestamp"),
                org.hamcrest.Matchers.containsString("right.timestamp"),
                org.hamcrest.Matchers.containsString("left.message"),
                org.hamcrest.Matchers.containsString("right.message")
        ));
    }

    /** --------------------------------------------------------------------
     *  Tests for instance methods (using a real StatusManager).
     * -------------------------------------------------------------------- */

    @Test
    public void testAddInfoWarnError() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil su = new StatusUtil(ctx);
        su.addInfo(this, "info message");
        su.addWarn(this, "warn message");
        su.addError(this, "error message", new IllegalArgumentException("bad"));
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(3, list.size());
        assertTrue(list.get(0) instanceof InfoStatus);
        assertEquals("info message", list.get(0).getMessage());
        assertTrue(list.get(1) instanceof WarnStatus);
        assertEquals("warn message", list.get(1).getMessage());
        assertTrue(list.get(2) instanceof ErrorStatus);
        assertEquals("error message", list.get(2).getMessage());
        assertTrue(list.get(2).getThrowable() instanceof IllegalArgumentException);
    }

    @Test
    public void testHasXMLParsingErrors() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil su = new StatusUtil(ctx);
        // Message that starts with the XML parsing constant and level ERROR
        su.addError(this, CoreConstants.XML_PARSING + " - something bad", new RuntimeException());
        assertTrue(su.hasXMLParsingErrors(0));
        assertFalse(su.noXMLParsingErrorsOccurred(0));
        // A non‑error level should not be counted
        su.addInfo(this, CoreConstants.XML_PARSING + " info", null);
        assertTrue(su.hasXMLParsingErrors(0)); // still true because error is present
    }

    @Test
    public void testGetHighestLevelAndErrorFreeChecks() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil su = new StatusUtil(ctx);
        long now = System.currentTimeMillis();
        // INFO
        su.addInfo(this, "info");
        // WARN
        su.addWarn(this, "warn");
        // ERROR with older timestamp
        Status errorOld = new ErrorStatus("old error", this, null);
        setTimestamp(errorOld, now - 2000);
        ctx.getStatusManager().add(errorOld);
        // ERROR with recent timestamp
        su.addError(this, "recent error", null);
        int highest = su.getHighestLevel(now - 1000); // should ignore the old error
        assertEquals(Status.ERROR, highest);
        assertFalse(su.isErrorFree(now - 1000));
        assertTrue(su.isWarningOrErrorFree(now - 1000)); // highest is ERROR, WARN > ERROR is false, so should be false
        // Actually isWarningOrErrorFree returns true only when highest < WARN
        assertFalse(su.isWarningOrErrorFree(now - 1000));
    }

    @Test
    public void testContainsMatchVariousOverloads() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil su = new StatusUtil(ctx);
        su.addInfo(this, "Alpha123");
        su.addWarn(this, "Beta456");
        su.addError(this, "Gamma789", null);
        // threshold version
        assertTrue(su.containsMatch(0, Status.INFO, "Alpha.*"));
        assertFalse(su.containsMatch(0, Status.WARN, "Alpha.*"));
        // level‑only overload
        assertTrue(su.containsMatch(Status.WARN, "Beta.*"));
        // regex‑only overload
        assertTrue(su.containsMatch("Gamma.*"));
        assertFalse(su.containsMatch("Delta.*"));
    }

    @Test
    public void testLevelCountAndMatchCount() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil su = new StatusUtil(ctx);
        su.addInfo(this, "msg1");
        su.addInfo(this, "msg2");
        su.addWarn(this, "warn1");
        su.addWarn(this, "warn2");
        su.addError(this, "error1", null);
        long now = System.currentTimeMillis();
        assertEquals(2, su.levelCount(Status.INFO, now - 1000));
        assertEquals(2, su.levelCount(Status.WARN, now - 1000));
        assertEquals(1, su.levelCount(Status.ERROR, now - 1000));
        assertEquals(2, su.matchCount("msg\\d"));
        assertEquals(2, su.matchCount("warn\\d"));
    }

    @Test
    public void testContainsExceptionWithAndWithoutMessageRegex() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil su = new StatusUtil(ctx);
        IllegalStateException cause = new IllegalStateException("root cause");
        RuntimeException wrapper = new RuntimeException("wrapper", cause);
        su.addError(this, "exception test", wrapper);
        // Detect by class only
        assertTrue(su.containsException(IllegalStateException.class));
        // Detect by class + message regex
        assertTrue(su.containsException(IllegalStateException.class, "root.*"));
        assertFalse(su.containsException(IllegalStateException.class, "no match"));
        // Wrong class
        assertFalse(su.containsException(NullPointerException.class));
    }

    @Test
    public void testTimeOfLastReset() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil su = new StatusUtil(ctx);
        // No reset yet
        assertEquals(-1L, su.timeOfLastReset());
        // Add a reset status
        Status reset = new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this);
        setTimestamp(reset, 123456L);
        ctx.getStatusManager().add(reset);
        // Add another status after reset
        su.addInfo(this, "after reset");
        assertEquals(123456L, su.timeOfLastReset());
    }

    /** --------------------------------------------------------------------
     *  Helper to set a timestamp on a {@link Status}. The concrete Status
     *  implementations expose a protected field; reflection is used to avoid
     *  dependence on internal APIs.
     * -------------------------------------------------------------------- */
    private static void setTimestamp(Status status, long ts) {
        try {
            java.lang.reflect.Field f = status.getClass().getDeclaredField("timestamp");
            f.setAccessible(true);
            f.setLong(status, ts);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
