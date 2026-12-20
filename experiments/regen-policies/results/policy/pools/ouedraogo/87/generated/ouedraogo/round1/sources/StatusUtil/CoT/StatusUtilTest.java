package ch.qos.logback.core.status;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.PatternSyntaxException;

import static org.junit.Assert.*;

public class StatusUtilTest {

    /* -------------------------------------------------
       Minimal concrete implementations used only for testing
       ------------------------------------------------- */

    /** Simple implementation of {@link Status} */
    static class SimpleStatus implements Status {
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;

        private final int level;
        private final String message;
        private final long timestamp;
        private final Throwable throwable;
        private final Object origin;

        SimpleStatus(int level, String message) {
            this(level, message, System.currentTimeMillis(), null, null);
        }

        SimpleStatus(int level, String message, long timestamp) {
            this(level, message, timestamp, null, null);
        }

        SimpleStatus(int level, String message, long timestamp, Throwable throwable, Object origin) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
            this.throwable = throwable;
            this.origin = origin;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public long getTimestamp() { return timestamp; }

        // The remaining methods are not needed for the tests
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
        @Override public java.lang.Long getDate() { return null; }
    }

    /** Simple implementation of {@link StatusManager} */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listenerList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        @Override public int getCount() { return statusList.size(); }

        @Override public boolean add(StatusListener listener) { return listenerList.add(listener); }

        @Override public void remove(StatusListener listener) { listenerList.remove(listener); }

        @Override public void clear() { statusList.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listenerList);
        }
    }

    /** Simple implementation of {@link Context} */
    static class SimpleContext implements Context {
        private final SimpleStatusManager sm = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }

        // The remaining methods are not needed for the tests
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /* -------------------------------------------------
       1. List of public methods (extracted)
       ------------------------------------------------- */

    // Constructors
    // public StatusUtil(StatusManager sm)
    // public StatusUtil(Context context)

    // static public boolean contextHasStatusListener(Context context)
    // static public List<Status> filterStatusListByTimeThreshold(List<Status> rawList, long threshold)
    // public void addStatus(Status status)
    // public void addInfo(Object caller, String msg)
    // public void addWarn(Object caller, String msg)
    // public void addError(Object caller, String msg, Throwable t)
    // public boolean hasXMLParsingErrors(long threshold)
    // public boolean noXMLParsingErrorsOccurred(long threshold)
    // public int getHighestLevel(long threshold)
    // public boolean isErrorFree(long threshold)
    // public boolean isWarningOrErrorFree(long threshold)
    // public boolean containsMatch(long threshold, int level, String regex)
    // public boolean containsMatch(int level, String regex)
    // public boolean containsMatch(String regex)
    // public int levelCount(int level, long threshold)
    // public int matchCount(String regex)
    // public boolean containsException(Class<?> exceptionType)
    // public boolean containsException(Class<?> exceptionType, String msgRegex)
    // public long timeOfLastReset()
    // static public String diff(Status left, Status right)

    /* -------------------------------------------------
       2. Basic functionality tests
       ------------------------------------------------- */

    @Test
    public void testConstructorWithStatusManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        // simply ensure no exception and internal manager is set (indirectly via behavior)
        util.addStatus(new SimpleStatus(SimpleStatus.INFO, "test"));
        assertEquals(1, sm.getCount());
    }

    @Test
    public void testConstructorWithContext() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil util = new StatusUtil(ctx);
        util.addInfo(this, "info message");
        assertEquals(1, ctx.getStatusManager().getCount());
    }

    @Test
    public void testContextHasStatusListener_nullManager() {
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            // other methods omitted (not used)
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) { }
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) { }
            @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) { }
            @Override public long getBirthTime() { return 0; }
            @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
            @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) { }
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        };
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_noListeners() {
        SimpleContext ctx = new SimpleContext();
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_withListener() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new StatusListener() {
            @Override public void addStatusEvent(Status status) { }
        });
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testFilterStatusListByTimeThreshold() {
        long now = System.currentTimeMillis();
        List<Status> raw = new ArrayList<>();
        raw.add(new SimpleStatus(SimpleStatus.INFO, "old", now - 10000));
        raw.add(new SimpleStatus(SimpleStatus.INFO, "new", now + 1000));
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, now);
        assertEquals(1, filtered.size());
        assertEquals("new", filtered.get(0).getMessage());
    }

    @Test
    public void testAddInfoWarnError() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "info");
        util.addWarn(this, "warn");
        util.addError(this, "error", new RuntimeException("boom"));
        assertEquals(3, sm.getCount());

        // Verify levels (InfoStatus, WarnStatus, ErrorStatus use library constants)
        int infoLevel = sm.getCopyOfStatusList().get(0).getLevel();
        int warnLevel = sm.getCopyOfStatusList().get(1).getLevel();
        int errorLevel = sm.getCopyOfStatusList().get(2).getLevel();

        assertTrue(infoLevel <= warnLevel && warnLevel <= errorLevel);
    }

    @Test
    public void testHasXMLParsingErrors() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        // status that matches XML parsing error
        sm.add(new SimpleStatus(Status.ERROR, CoreConstants.XML_PARSING + " something"));
        // status with same level but different message
        sm.add(new SimpleStatus(Status.ERROR, "different"));
        assertTrue(util.hasXMLParsingErrors(0));
        assertFalse(util.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void testGetHighestLevel() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.INFO, "info"));
        sm.add(new SimpleStatus(Status.WARN, "warn"));
        sm.add(new SimpleStatus(Status.ERROR, "error"));
        assertEquals(Status.ERROR, util.getHighestLevel(0));
    }

    @Test
    public void testIsErrorFree_and_isWarningOrErrorFree() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.WARN, "warn"));
        assertTrue(util.isErrorFree(0));
        assertTrue(util.isWarningOrErrorFree(0));

        sm.add(new SimpleStatus(Status.ERROR, "error"));
        assertFalse(util.isErrorFree(0));
        assertFalse(util.isWarningOrErrorFree(0));
    }

    @Test
    public void testContainsMatch_levelAndRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.ERROR, "XML parsing failed"));
        sm.add(new SimpleStatus(Status.WARN, "just a warning"));
        // correct level and regex
        assertTrue(util.containsMatch(0, Status.ERROR, "XML.*"));
        // wrong level
        assertFalse(util.containsMatch(0, Status.WARN, "XML.*"));
        // regex that does not match
        assertFalse(util.containsMatch(0, Status.ERROR, "FOO"));
    }

    @Test
    public void testContainsMatch_overloads() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.WARN, "warning message"));
        assertTrue(util.containsMatch(Status.WARN, "warning.*"));
        assertTrue(util.containsMatch("warning.*"));
    }

    @Test
    public void testLevelCount_and_matchCount() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.INFO, "info one"));
        sm.add(new SimpleStatus(Status.INFO, "info two"));
        sm.add(new SimpleStatus(Status.WARN, "warn one"));
        sm.add(new SimpleStatus(Status.WARN, "warn two"));
        sm.add(new SimpleStatus(Status.WARN, "warn three"));
        assertEquals(2, util.levelCount(Status.INFO, 0));
        assertEquals(3, util.levelCount(Status.WARN, 0));
        assertEquals(5, util.matchCount(".*"));
        assertEquals(2, util.matchCount("info.*"));
    }

    @Test
    public void testContainsException_withoutMessageRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        Exception ex = new IllegalArgumentException("bad argument");
        sm.add(new SimpleStatus(Status.ERROR, "exception", System.currentTimeMillis(), ex, null));
        assertTrue(util.containsException(IllegalArgumentException.class));
    }

    @Test
    public void testContainsException_withMessageRegex_andCauseChain() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        Exception cause = new IllegalStateException("state broken");
        Exception wrapper = new RuntimeException("wrapper", cause);
        sm.add(new SimpleStatus(Status.ERROR, "exception", System.currentTimeMillis(), wrapper, null));
        // match cause type and message regex
        assertTrue(util.containsException(IllegalStateException.class, "state.*"));
        // wrong regex
        assertFalse(util.containsException(IllegalStateException.class, "nope"));
    }

    @Test
    public void testTimeOfLastReset() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long t1 = 1000L;
        long t2 = 2000L;
        sm.add(new SimpleStatus(Status.INFO, "some msg", t1));
        sm.add(new SimpleStatus(Status.INFO, CoreConstants.RESET_MSG_PREFIX, t2));
        sm.add(new SimpleStatus(Status.INFO, "later msg", t2 + 500));
        assertEquals(t2, util.timeOfLastReset());
    }

    @Test
    public void testTimeOfLastReset_notFound() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.INFO, "no reset here"));
        assertEquals(-1L, util.timeOfLastReset());
    }

    @Test
    public void testDiff_variousDifferences() {
        SimpleStatus left = new SimpleStatus(Status.INFO, "msg1", 1000L);
        SimpleStatus right = new SimpleStatus(Status.WARN, "msg2", 2000L);
        String diff = StatusUtil.diff(left, right);
        assertThat(diff, Matchers.containsString("left.level"));
        assertThat(diff, Matchers.containsString("left.timestamp"));
        assertThat(diff, Matchers.containsString("left.message"));
    }

    @Test
    public void testDiff_noDifference() {
        SimpleStatus left = new SimpleStatus(Status.INFO, "same", 1234L);
        SimpleStatus right = new SimpleStatus(Status.INFO, "same", 1234L);
        assertEquals("", StatusUtil.diff(left, right));
    }

    /* -------------------------------------------------
       3. Edge‑case / exception handling tests
       ------------------------------------------------- */

    @Test
    public void testContextHasStatusListener_nullListenerList() {
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() {
                return new StatusManager() {
                    @Override public void add(Status status) { }
                    @Override public List<Status> getCopyOfStatusList() { return null; }
                    @Override public int getCount() { return 0; }
                    @Override public boolean add(StatusListener listener) { return false; }
                    @Override public void remove(StatusListener listener) { }
                    @Override public void clear() { }
                    @Override public List<StatusListener> getCopyOfStatusListenerList() { return null; }
                };
            }
            // other methods not used
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) { }
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) { }
            @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) { }
            @Override public long getBirthTime() { return 0; }
            @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
            @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) { }
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        };
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test(expected = PatternSyntaxException.class)
    public void testContainsMatch_invalidRegexThrows() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, "any"));
        StatusUtil util = new StatusUtil(sm);
        util.containsMatch(0, Status.INFO, "[unclosed");
    }

    @Test(expected = PatternSyntaxException.class)
    public void testContainsMatch_overload_invalidRegexThrows() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, "any"));
        StatusUtil util = new StatusUtil(sm);
        util.containsMatch("[bad");
    }

    @Test
    public void testAddStatus_withNullStatusManagerDoesNotFail() {
        StatusUtil util = new StatusUtil((StatusManager) null);
        // should simply ignore the call without NPE
        util.addStatus(new SimpleStatus(Status.INFO, "test"));
        // nothing to assert – test passes if no exception is thrown
    }

    @Test
    public void testFilterStatusListByTimeThreshold_emptyInput() {
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(Collections.emptyList(), 0L);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testLevelCount_thresholdFiltersOutOldEntries() throws InterruptedException {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.WARN, "old", System.currentTimeMillis() - 10000));
        sm.add(new SimpleStatus(Status.WARN, "new", System.currentTimeMillis()));
        long threshold = System.currentTimeMillis() - 5000;
        assertEquals(1, util.levelCount(Status.WARN, threshold));
    }

    @Test
    public void testMatchCount_regexMatchesOnlyBeginning() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.INFO, "prefixMatch"));
        sm.add(new SimpleStatus(Status.INFO, "noMatch"));
        // regex "prefix" should match only the first status because lookingAt() checks start of string
        assertEquals(1, util.matchCount("^prefix"));
    }
}
