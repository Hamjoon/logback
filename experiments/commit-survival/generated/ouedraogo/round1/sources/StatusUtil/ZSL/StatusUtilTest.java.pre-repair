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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class StatusUtilTest {

    /** -----------------------------------------------------------------------
     *  Minimal in‑memory implementation of {@link StatusManager} used only for
     *  unit testing.  It stores added {@link Status} objects and listeners in
     *  simple {@link ArrayList}s.
     *  -----------------------------------------------------------------------
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listenerList = new ArrayList<>();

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
            return listenerList.add(listener);
        }

        @Override
        public void remove(StatusListener listener) {
            listenerList.remove(listener);
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listenerList);
        }
    }

    /** -----------------------------------------------------------------------
     *  Minimal {@link Context} implementation that only returns a
     *  {@link SimpleStatusManager}.  All other methods return harmless defaults.
     *  -----------------------------------------------------------------------
     */
    private static class SimpleContext implements Context {

        private final SimpleStatusManager sm = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return sm;
        }

        // ----- the remaining Context methods are not needed for the tests -----
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        // PropertyContainer methods (inherited) – default no‑op implementations
        @Override public void setProperty(String key, String value) {}
        @Override public String getProperty(String key, String defaultValue) { return defaultValue; }
        @Override public boolean containsProperty(String key) { return false; }
        @Override public Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties) { return Collections.emptyMap(); }
    }

    /** Dummy {@link StatusListener} – no behaviour required. */
    private static class DummyListener implements StatusListener {
        @Override public void addStatusEvent(Status status) {}
    }

    /** Helper to create a timestamp that is guaranteed to be older than “now”. */
    private static long olderThanNow() {
        return System.currentTimeMillis() - 10_000;
    }

    /** Helper to create a timestamp that is guaranteed to be newer than “now”. */
    private static long newerThanNow() {
        return System.currentTimeMillis() + 10_000;
    }

    // -----------------------------------------------------------------------
    //  Tests for static utility methods
    // -----------------------------------------------------------------------

    @Test
    public void testContextHasStatusListener_NoManager() {
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            // other methods are irrelevant for this test
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0; }
            @Override public Object getConfigurationLock() { return null; }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_EmptyListenerList() {
        SimpleContext ctx = new SimpleContext();
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_WithListener() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new DummyListener());
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testFilterStatusListByTimeThreshold() {
        List<Status> raw = new ArrayList<>();
        raw.add(new InfoStatus("old", this));
        raw.add(new InfoStatus("new", this));

        // manipulate timestamps via reflection (Status implementations expose setTimestamp in real library,
        // but here we rely on the constructor which uses current time, so we simply compare with now)
        long threshold = System.currentTimeMillis();
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, threshold);
        assertEquals(1, filtered.size());
        assertEquals("new", filtered.get(0).getMessage());
    }

    // -----------------------------------------------------------------------
    //  Tests for instance methods (addInfo / addWarn / addError)
    // -----------------------------------------------------------------------

    @Test
    public void testAddInfoAddsInfoStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "info message");
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info message", s.getMessage());
    }

    @Test
    public void testAddWarnAddsWarnStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addWarn(this, "warn message");
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn message", s.getMessage());
    }

    @Test
    public void testAddErrorAddsErrorStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        RuntimeException ex = new RuntimeException("boom");
        util.addError(this, "error message", ex);
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error message", s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    // -----------------------------------------------------------------------
    //  Tests for XML parsing error detection helpers
    // -----------------------------------------------------------------------

    @Test
    public void testHasXMLParsingErrors_Detected() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        // Message starts with the XML parsing constant – regex uses lookingAt()
        util.addError(this, CoreConstants.XML_PARSING + " unexpected token", new RuntimeException());
        assertTrue(util.hasXMLParsingErrors(0));
        assertFalse(util.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void testHasXMLParsingErrors_NotDetectedWhenLevelDiffers() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        // INFO level with matching text should NOT be counted because method looks for ERROR level
        util.addInfo(this, CoreConstants.XML_PARSING + " harmless");
        assertFalse(util.hasXMLParsingErrors(0));
    }

    // -----------------------------------------------------------------------
    //  Tests for level related helpers
    // -----------------------------------------------------------------------

    @Test
    public void testGetHighestLevelAndIsErrorFree() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "info");
        util.addWarn(this, "warn");
        util.addError(this, "error", new RuntimeException());

        long now = System.currentTimeMillis();
        int highest = util.getHighestLevel(olderThanNow());
        assertEquals(Status.ERROR, highest);
        assertFalse(util.isErrorFree(olderThanNow()));
        assertFalse(util.isWarningOrErrorFree(olderThanNow()));
    }

    @Test
    public void testIsErrorFreeWhenOnlyInfoAndWarn() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "i1");
        util.addWarn(this, "w1");

        assertTrue(util.isErrorFree(olderThanNow()));
        // warning is present, so warningOrErrorFree should be false
        assertFalse(util.isWarningOrErrorFree(olderThanNow()));
    }

    @Test
    public void testIsWarningOrErrorFreeWhenOnlyInfo() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "only info");

        assertTrue(util.isWarningOrErrorFree(olderThanNow()));
    }

    // -----------------------------------------------------------------------
    //  Tests for containsMatch overloads
    // -----------------------------------------------------------------------

    @Test
    public void testContainsMatchWithThresholdAndLevel() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "alpha");
        util.addWarn(this, "beta");
        util.addError(this, "gamma", null);

        // regex that matches "beta" exactly
        assertTrue(util.containsMatch(olderThanNow(), Status.WARN, "beta"));
        // level mismatch – should be false
        assertFalse(util.containsMatch(olderThanNow(), Status.INFO, "beta"));
    }

    @Test
    public void testContainsMatchLevelOnly() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "start");
        // level‑only overload defaults threshold to 0 (all records)
        assertTrue(util.containsMatch(Status.INFO, "start"));
    }

    @Test
    public void testContainsMatchRegexOnly() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "foo123");
        util.addWarn(this, "bar456");
        assertTrue(util.containsMatch("^foo\\d+"));
        assertFalse(util.containsMatch("^baz"));
    }

    // -----------------------------------------------------------------------
    //  Tests for levelCount and matchCount
    // -----------------------------------------------------------------------

    @Test
    public void testLevelCount() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "i1");
        util.addInfo(this, "i2");
        util.addWarn(this, "w1");
        assertEquals(2, util.levelCount(Status.INFO, olderThanNow()));
        assertEquals(1, util.levelCount(Status.WARN, olderThanNow()));
        assertEquals(0, util.levelCount(Status.ERROR, olderThanNow()));
    }

    @Test
    public void testMatchCount() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "apple");
        util.addInfo(this, "apricot");
        util.addWarn(this, "banana");
        assertEquals(2, util.matchCount("^ap"));
        assertEquals(1, util.matchCount("^ba"));
        assertEquals(0, util.matchCount("^zz"));
    }

    // -----------------------------------------------------------------------
    //  Tests for exception inspection helpers
    // -----------------------------------------------------------------------

    @Test
    public void testContainsExceptionWithoutMessageRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        IllegalArgumentException iae = new IllegalArgumentException("bad arg");
        util.addError(this, "oops", iae);
        assertTrue(util.containsException(IllegalArgumentException.class));
    }

    @Test
    public void testContainsExceptionWithMessageRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        IllegalStateException ise = new IllegalStateException("state failed");
        util.addError(this, "bad state", ise);
        assertTrue(util.containsException(IllegalStateException.class, "^state"));
        assertFalse(util.containsException(IllegalStateException.class, "^other"));
    }

    @Test
    public void testContainsExceptionWhenExceptionIsNested() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        RuntimeException inner = new RuntimeException("inner");
        IllegalStateException outer = new IllegalStateException("outer", inner);
        util.addError(this, "nested", outer);
        // Should find the inner RuntimeException as well
        assertTrue(util.containsException(RuntimeException.class));
    }

    // -----------------------------------------------------------------------
    //  Tests for timeOfLastReset and diff
    // -----------------------------------------------------------------------

    @Test
    public void testTimeOfLastResetFound() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        // some unrelated status
        util.addInfo(this, "foo");
        // reset status with the known prefix
        long resetTime = newerThanNow();
        Status resetStatus = new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this) {
            @Override public long getTimestamp() { return resetTime; }
        };
        sm.add(resetStatus);
        // another status after reset – should not affect result
        util.addWarn(this, "after reset");
        assertEquals(resetTime, util.timeOfLastReset());
    }

    @Test
    public void testTimeOfLastResetNotFoundReturnsMinusOne() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "nothing");
        assertEquals(-1, util.timeOfLastReset());
    }

    @Test
    public void testDiffProducesExpectedString() {
        Status left = new InfoStatus("leftMsg", this) {
            @Override public int getLevel() { return Status.WARN; }
            @Override public long getTimestamp() { return 1000L; }
        };
        Status right = new InfoStatus("rightMsg", this) {
            @Override public int getLevel() { return Status.ERROR; }
            @Override public long getTimestamp() { return 2000L; }
        };
        String diff = StatusUtil.diff(left, right);
        // All three fields differ – verify each part appears in the string
        assertTrue(diff.contains("left.level " + Status.WARN));
        assertTrue(diff.contains("right.level " + Status.ERROR));
        assertTrue(diff.contains("left.timestamp 1000"));
        assertTrue(diff.contains("right.timestamp 2000"));
        assertTrue(diff.contains("left.message leftMsg"));
        assertTrue(diff.contains("right.message rightMsg"));
    }
}
