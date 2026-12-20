package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusUtilTest {

    /* ----------------------------------------------------------------------
     * Helper concrete implementations required for the tests
     * ---------------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used throughout the test suite. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;
        private final Object origin;

        SimpleStatus(int level, String message) {
            this(level, message, null, System.currentTimeMillis(), null);
        }

        SimpleStatus(int level, String message, Throwable throwable) {
            this(level, message, throwable, System.currentTimeMillis(), null);
        }

        SimpleStatus(int level, String message, Throwable throwable, long timestamp, Object origin) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
            this.origin = origin;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) {
            throw new UnsupportedOperationException("SimpleStatus does not support children");
        }

        @Override public boolean remove(Status child) {
            throw new UnsupportedOperationException("SimpleStatus does not support children");
        }

        @Override public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }
    }

    /** Minimal {@link StatusManager} implementation that stores statuses in memory. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listeners = new ArrayList<>();

        @Override public void add(Status status) {
            statusList.add(status);
        }

        @Override public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override public int getCount() {
            return statusList.size();
        }

        @Override public boolean add(StatusListener listener) {
            return listeners.add(listener);
        }

        @Override public void remove(StatusListener listener) {
            listeners.remove(listener);
        }

        @Override public void clear() {
            statusList.clear();
        }

        @Override public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listeners);
        }
    }

    /** Minimal {@link Context} implementation that returns a fixed {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are implemented as no‑ops or simple stubs.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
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

    /** Context that deliberately returns {@code null} for its {@link StatusManager}. */
    private static class NullManagerContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        // all other methods are irrelevant for the test and return defaults
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "null-manager-context"; }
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

    /** Simple {@link StatusListener} implementation used to test listener registration. */
    private static class DummyStatusListener implements StatusListener {
        @Override public void addStatusEvent(Status status) {}
    }

    /* ----------------------------------------------------------------------
     * Actual test cases – one per public method of StatusUtil
     * ---------------------------------------------------------------------- */

    @Test
    public void testContextHasStatusListener_NoManager() {
        Context ctx = new NullManagerContext();
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_EmptyListenerList() {
        SimpleContext ctx = new SimpleContext();
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_NonEmptyListenerList() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new DummyStatusListener());
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testFilterStatusListByTimeThreshold() {
        long now = System.currentTimeMillis();
        List<Status> raw = Arrays.asList(
                new SimpleStatus(Status.INFO, "old", null, now - 10_000, null),
                new SimpleStatus(Status.WARN, "new", null, now + 1_000, null)
        );
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, now);
        assertEquals(1, filtered.size());
        assertEquals("new", filtered.get(0).getMessage());
    }

    @Test
    public void testAddStatus() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        SimpleStatus s = new SimpleStatus(Status.INFO, "hello");
        util.addStatus(s);
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        assertSame(s, list.get(0));
    }

    @Test
    public void testAddInfoWarnError() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);

        Object caller = this;
        util.addInfo(caller, "info message");
        util.addWarn(caller, "warn message");
        util.addError(caller, "error message", new IllegalArgumentException("bad"));

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(3, list.size());

        // Verify levels – InfoStatus/WarnStatus/ErrorStatus are part of the real library.
        assertEquals(Status.INFO, list.get(0).getLevel());
        assertEquals("info message", list.get(0).getMessage());

        assertEquals(Status.WARN, list.get(1).getLevel());
        assertEquals("warn message", list.get(1).getMessage());

        assertEquals(Status.ERROR, list.get(2).getLevel());
        assertEquals("error message", list.get(2).getMessage());
        assertTrue(list.get(2).getThrowable() instanceof IllegalArgumentException);
    }

    @Test
    public void testHasXMLParsingErrors_TrueAndFalse() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        long now = System.currentTimeMillis();

        // status that does NOT match XML parsing
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "some other error", null, now, null));
        // status that matches XML parsing
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR,
                CoreConstants.XML_PARSING + " - unexpected token", null, now + 10, null));

        // threshold before any messages -> should find the XML parsing error
        assertTrue(util.hasXMLParsingErrors(now - 1));

        // threshold after the XML parsing error -> should NOT find it
        assertFalse(util.hasXMLParsingErrors(now + 20));
    }

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR,
                CoreConstants.XML_PARSING + " problem", null, System.currentTimeMillis(), null));
        assertFalse(util.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void testGetHighestLevelAndIsErrorFree() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        long base = System.currentTimeMillis();

        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "info", null, base, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "warn", null, base + 5, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "error", null, base + 10, null));

        assertEquals(Status.ERROR, util.getHighestLevel(base));
        assertFalse(util.isErrorFree(base));
        assertFalse(util.isWarningOrErrorFree(base));
    }

    @Test
    public void testIsErrorFreeWhenNoError() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        long now = System.currentTimeMillis();
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "warn", null, now, null));
        assertTrue(util.isErrorFree(now - 1));
        assertFalse(util.isWarningOrErrorFree(now - 1)); // because highest is WARN
        assertTrue(util.isWarningOrErrorFree(now + 1)); // threshold excludes the WARN
    }

    @Test
    public void testContainsMatch_WithThresholdLevelAndRegex() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        long now = System.currentTimeMillis();

        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "XML parsing failed", null, now, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "XML parsing warning", null, now + 5, null));

        // exact level & regex
        assertTrue(util.containsMatch(now, Status.ERROR, "XML parsing.*"));
        // wrong level
        assertFalse(util.containsMatch(now, Status.WARN, "XML parsing failed"));
        // too new threshold
        assertFalse(util.containsMatch(now + 10, Status.ERROR, "XML parsing.*"));
    }

    @Test
    public void testContainsMatch_WithoutThreshold() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "startup complete", null, 0, null));
        assertTrue(util.containsMatch("startup.*"));
        assertFalse(util.containsMatch("shutdown.*"));
    }

    @Test
    public void testContainsMatch_LevelOnly() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "first warning", null, 0, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "second warning", null, 0, null));
        assertTrue(util.containsMatch(Status.WARN, "first.*"));
        assertTrue(util.containsMatch(Status.WARN, "second.*"));
        assertFalse(util.containsMatch(Status.ERROR, ".*"));
    }

    @Test
    public void testLevelCount() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        long now = System.currentTimeMillis();
        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "i1", null, now, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "i2", null, now + 1, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "w1", null, now + 2, null));

        assertEquals(2, util.levelCount(Status.INFO, now - 1));
        assertEquals(1, util.levelCount(Status.WARN, now - 1));
        // threshold after the WARN
        assertEquals(0, util.levelCount(Status.WARN, now + 3));
    }

    @Test
    public void testMatchCount() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "alpha", null, 0, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.WARN, "alphabet", null, 0, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "beta", null, 0, null));

        assertEquals(2, util.matchCount("alpha.*"));
        assertEquals(0, util.matchCount("gamma"));
    }

    @Test
    public void testContainsException_WithAndWithoutMessageRegex() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);

        IllegalArgumentException iae = new IllegalArgumentException("bad argument");
        RuntimeException rte = new RuntimeException("wrapper", iae);
        ctx.getStatusManager().add(new SimpleStatus(Status.ERROR, "exception", rte));

        // only type
        assertTrue(util.containsException(IllegalArgumentException.class));
        // type + matching message regex
        assertTrue(util.containsException(IllegalArgumentException.class, "bad.*"));
        // type + non‑matching message regex
        assertFalse(util.containsException(IllegalArgumentException.class, "good.*"));
        // unrelated type
        assertFalse(util.containsException(NullPointerException.class));
    }

    @Test
    public void testTimeOfLastReset_FoundAndNotFound() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        long now = System.currentTimeMillis();

        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "some message", null, now - 100, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, CoreConstants.RESET_MSG_PREFIX, null, now, null));
        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "after reset", null, now + 50, null));

        assertEquals(now, util.timeOfLastReset());

        // remove reset message and verify -1
        ctx.getStatusManager().clear();
        ctx.getStatusManager().add(new SimpleStatus(Status.INFO, "no reset here", null, now, null));
        assertEquals(-1, util.timeOfLastReset());
    }

    @Test
    public void testDiff_AllFieldsDiffer() {
        SimpleStatus left = new SimpleStatus(Status.INFO, "left message", null, 1000L, null);
        SimpleStatus right = new SimpleStatus(Status.ERROR, "right message", null, 2000L, null);

        String diff = StatusUtil.diff(left, right);
        assertThat(diff, containsString("left.level 1 != right.level 3"));
        assertThat(diff, containsString("left.timestamp 1000 != right.timestamp 2000"));
        assertThat(diff, containsString("left.message left message != right.message right message"));
    }

    @Test
    public void testDiff_NoDifference() {
        SimpleStatus s1 = new SimpleStatus(Status.WARN, "same", null, 1234L, null);
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "same", null, 1234L, null);
        assertEquals("", StatusUtil.diff(s1, s2));
    }

    @Test
    public void testConstructor_WithContext() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        // The util should use the same manager instance as the context.
        SimpleStatus s = new SimpleStatus(Status.INFO, "test");
        util.addStatus(s);
        assertSame(s, ctx.getStatusManager().getCopyOfStatusList().get(0));
    }

    @Test
    public void testConstructor_WithStatusManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        SimpleStatus s = new SimpleStatus(Status.INFO, "direct");
        util.addStatus(s);
        assertSame(s, sm.getCopyOfStatusList().get(0));
    }
}
