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
import java.util.regex.PatternSyntaxException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusUtilTest {

    /* -------------------------------------------------------------
     *  Minimal concrete implementations of Logback interfaces
     * ------------------------------------------------------------- */

    /** Simple immutable {@link Status} implementation used only for tests. */
    static class SimpleStatus implements Status {
        private final int level;
        private final long timestamp;
        private final String message;
        private final Throwable throwable;
        private final Object origin;

        SimpleStatus(int level, long timestamp, String message) {
            this(level, timestamp, message, null, null);
        }

        SimpleStatus(int level, long timestamp, String message, Object origin) {
            this(level, timestamp, message, origin, null);
        }

        SimpleStatus(int level, long timestamp, String message, Object origin, Throwable throwable) {
            this.level = level;
            this.timestamp = timestamp;
            this.message = message;
            this.origin = origin;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public long getTimestamp() { return timestamp; }

        // Unused methods – provide trivial implementations
        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }

        @Override public Long getDate() { return null; }

        // Constants from the interface (they are static final anyway)
        @Override public int INFO() { return INFO; }

        @Override public int WARN() { return WARN; }

        @Override public int ERROR() { return ERROR; }
    }

    /** Simple {@link StatusManager} that stores statuses in memory. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listeners = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        @Override public int getCount() { return statusList.size(); }

        @Override public boolean add(StatusListener listener) { return listeners.add(listener); }

        @Override public void remove(StatusListener listener) { listeners.remove(listener); }

        @Override public void clear() { statusList.clear(); listeners.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(listeners); }
    }

    /** Simple {@link Context} that only returns a {@link SimpleStatusManager}. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager sm = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }

        // The remaining methods are not needed for the tests – they throw
        // UnsupportedOperationException to make accidental usage obvious.
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }

        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }

        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }

        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }

        @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }

        @Override public String getName() { return "test-context"; }

        @Override public void setName(String name) { throw new UnsupportedOperationException(); }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }

        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }

        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }

        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /* -------------------------------------------------------------
     *  1.  Public method signatures (extracted for documentation)
     * ------------------------------------------------------------- */
    // Constructors
    //   StatusUtil(StatusManager sm)
    //   StatusUtil(Context context)

    // Static methods
    //   boolean contextHasStatusListener(Context context)
    //   List<Status> filterStatusListByTimeThreshold(List<Status> rawList, long threshold)
    //   String diff(Status left, Status right)

    // Instance methods
    //   void addStatus(Status status)
    //   void addInfo(Object caller, String msg)
    //   void addWarn(Object caller, String msg)
    //   void addError(Object caller, String msg, Throwable t)
    //   boolean hasXMLParsingErrors(long threshold)
    //   boolean noXMLParsingErrorsOccurred(long threshold)
    //   int getHighestLevel(long threshold)
    //   boolean isErrorFree(long threshold)
    //   boolean isWarningOrErrorFree(long threshold)
    //   boolean containsMatch(long threshold, int level, String regex)
    //   boolean containsMatch(int level, String regex)
    //   boolean containsMatch(String regex)
    //   int levelCount(int level, long threshold)
    //   int matchCount(String regex)
    //   boolean containsException(Class<?> exceptionType)
    //   boolean containsException(Class<?> exceptionType, String msgRegex)
    //   long timeOfLastReset()

    /* -------------------------------------------------------------
     *  2.  Basic test cases for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorWithStatusManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil su = new StatusUtil(sm);
        assertNotNull(su);
    }

    @Test
    public void testConstructorWithContext() {
        SimpleContext ctx = new SimpleContext();
        StatusUtil su = new StatusUtil(ctx);
        assertNotNull(su);
    }

    @Test
    public void testContextHasStatusListener_NoManager() {
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            // other methods omitted – not used in this test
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
            @Override public ExecutorService getAlternateExecutorService() { return null; }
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
    public void testContextHasStatusListener_WithListener() {
        SimpleContext ctx = new SimpleContext();
        // add a dummy listener
        ctx.getStatusManager().add(new StatusListener() {
            @Override public void addStatusEvent(Status status) {}
        });
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testFilterStatusListByTimeThreshold() {
        List<Status> list = Arrays.asList(
                new SimpleStatus(Status.INFO, 1000L, "msg1"),
                new SimpleStatus(Status.WARN, 2000L, "msg2"),
                new SimpleStatus(Status.ERROR, 3000L, "msg3")
        );
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(list, 2000L);
        assertEquals(2, filtered.size());
        assertThat(filtered, containsInAnyOrder(
                hasProperty("timestamp", equalTo(2000L)),
                hasProperty("timestamp", equalTo(3000L))
        ));
    }

    @Test
    public void testAddInfoAddsInfoStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil su = new StatusUtil(sm);
        Object caller = this;
        String msg = "information";
        su.addInfo(caller, msg);

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertEquals(Status.INFO, s.getLevel());
        assertEquals(msg, s.getMessage());
        assertEquals(caller, s.getOrigin());
    }

    @Test
    public void testAddWarnAddsWarnStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil su = new StatusUtil(sm);
        Object caller = this;
        String msg = "warning";
        su.addWarn(caller, msg);

        Status s = sm.getCopyOfStatusList().get(0);
        assertEquals(Status.WARN, s.getLevel());
        assertEquals(msg, s.getMessage());
        assertEquals(caller, s.getOrigin());
    }

    @Test
    public void testAddErrorAddsErrorStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil su = new StatusUtil(sm);
        Object caller = this;
        String msg = "error";
        Throwable t = new RuntimeException("boom");
        su.addError(caller, msg, t);

        Status s = sm.getCopyOfStatusList().get(0);
        assertEquals(Status.ERROR, s.getLevel());
        assertEquals(msg, s.getMessage());
        assertEquals(caller, s.getOrigin());
        assertEquals(t, s.getThrowable());
    }

    @Test
    public void testHasXMLParsingErrors_Found() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil su = new StatusUtil(sm);
        // XML parsing error status (level ERROR, message starts with CoreConstants.XML_PARSING)
        sm.add(new SimpleStatus(Status.ERROR, System.currentTimeMillis(),
                CoreConstants.XML_PARSING + " - unexpected token"));
        assertTrue(su.hasXMLParsingErrors(0));
    }

    @Test
    public void testHasXMLParsingErrors_NotFound() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil su = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.ERROR, System.currentTimeMillis(),
                "some other error"));
        assertFalse(su.hasXMLParsingErrors(0));
    }

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil su = new StatusUtil(sm);
        assertTrue(su.noXMLParsingErrorsOccurred(0));
        sm.add(new SimpleStatus(Status.ERROR, System.currentTimeMillis(),
                CoreConstants.XML_PARSING + " problem"));
        assertFalse(su.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void testGetHighestLevel() {
        SimpleStatusManager sm = new SimpleStatusManager();
        long now = System.currentTimeMillis();
        sm.add(new SimpleStatus(Status.INFO, now - 1000, "info"));
        sm.add(new SimpleStatus(Status.WARN, now, "warn"));
        sm.add(new SimpleStatus(Status.ERROR, now + 1000, "error"));
        StatusUtil su = new StatusUtil(sm);
        // threshold excludes the last (error) entry
        assertEquals(Status.WARN, su.getHighestLevel(now));
    }

    @Test
    public void testIsErrorFree_TrueWhenNoError() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.WARN, System.currentTimeMillis(), "warn"));
        StatusUtil su = new StatusUtil(sm);
        assertTrue(su.isErrorFree(0));
    }

    @Test
    public void testIsErrorFree_FalseWhenErrorPresent() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.ERROR, System.currentTimeMillis(), "error"));
        StatusUtil su = new StatusUtil(sm);
        assertFalse(su.isErrorFree(0));
    }

    @Test
    public void testIsWarningOrErrorFree_TrueWhenOnlyInfo() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, System.currentTimeMillis(), "info"));
        StatusUtil su = new StatusUtil(sm);
        assertTrue(su.isWarningOrErrorFree(0));
    }

    @Test
    public void testIsWarningOrErrorFree_FalseWhenWarnOrError() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.WARN, System.currentTimeMillis(), "warn"));
        StatusUtil su = new StatusUtil(sm);
        assertFalse(su.isWarningOrErrorFree(0));
    }

    @Test
    public void testContainsMatch_LevelAndRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.ERROR, System.currentTimeMillis(),
                "XML_PARSING failure"));
        StatusUtil su = new StatusUtil(sm);
        assertTrue(su.containsMatch(0, Status.ERROR, "XML_PARSING"));
        assertFalse(su.containsMatch(0, Status.WARN, "XML_PARSING"));
    }

    @Test(expected = PatternSyntaxException.class)
    public void testContainsMatch_InvalidRegex_Throws() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil su = new StatusUtil(sm);
        // The method does not catch PatternSyntaxException – it should propagate.
        su.containsMatch(0, Status.INFO, "*invalid[");
    }

    @Test
    public void testContainsMatch_LevelOnly() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.WARN, System.currentTimeMillis(), "some warning"));
        StatusUtil su = new StatusUtil(sm);
        assertTrue(su.containsMatch(Status.WARN, "some"));
        assertFalse(su.containsMatch(Status.INFO, "some"));
    }

    @Test
    public void testContainsMatch_NoLevel() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, System.currentTimeMillis(), "hello world"));
        StatusUtil su = new StatusUtil(sm);
        assertTrue(su.containsMatch("hello"));
        assertFalse(su.containsMatch("bye"));
    }

    @Test
    public void testLevelCount() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, 1000L, "i1"));
        sm.add(new SimpleStatus(Status.WARN, 2000L, "w1"));
        sm.add(new SimpleStatus(Status.INFO, 3000L, "i2"));
        StatusUtil su = new StatusUtil(sm);
        assertEquals(2, su.levelCount(Status.INFO, 0));
        assertEquals(1, su.levelCount(Status.WARN, 0));
        // threshold excludes first INFO
        assertEquals(1, su.levelCount(Status.INFO, 2000L));
    }

    @Test
    public void testMatchCount() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, 0L, "alpha"));
        sm.add(new SimpleStatus(Status.WARN, 0L, "beta"));
        sm.add(new SimpleStatus(Status.ERROR, 0L, "alphabet"));
        StatusUtil su = new StatusUtil(sm);
        assertEquals(2, su.matchCount("alpha"));
        assertEquals(0, su.matchCount("gamma"));
    }

    @Test
    public void testContainsException_DirectMatch() {
        SimpleStatusManager sm = new SimpleStatusManager();
        Throwable ex = new IllegalArgumentException("bad argument");
        sm.add(new SimpleStatus(Status.ERROR, 0L, "exception", null, ex));
        StatusUtil su = new StatusUtil(sm);
        assertTrue(su.containsException(IllegalArgumentException.class));
    }

    @Test
    public void testContainsException_NestedCause() {
        SimpleStatusManager sm = new SimpleStatusManager();
        Throwable root = new NullPointerException("null");
        Throwable wrapper = new RuntimeException("wrapper", root);
        sm.add(new SimpleStatus(Status.ERROR, 0L, "nested", null, wrapper));
        StatusUtil su = new StatusUtil(sm);
        assertTrue(su.containsException(NullPointerException.class));
    }

    @Test
    public void testContainsException_WithMessageRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        Throwable ex = new IllegalStateException("state is bad");
        sm.add(new SimpleStatus(Status.ERROR, 0L, "msg", null, ex));
        StatusUtil su = new StatusUtil(sm);
        assertTrue(su.containsException(IllegalStateException.class, "state is"));
        assertFalse(su.containsException(IllegalStateException.class, "different"));
    }

    @Test
    public void testTimeOfLastReset_Found() {
        SimpleStatusManager sm = new SimpleStatusManager();
        long resetTime = 123456789L;
        sm.add(new SimpleStatus(Status.INFO, resetTime, CoreConstants.RESET_MSG_PREFIX));
        sm.add(new SimpleStatus(Status.INFO, resetTime + 1, "later"));
        StatusUtil su = new StatusUtil(sm);
        assertEquals(resetTime, su.timeOfLastReset());
    }

    @Test
    public void testTimeOfLastReset_NotFound() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, 1L, "something"));
        StatusUtil su = new StatusUtil(sm);
        assertEquals(-1L, su.timeOfLastReset());
    }

    @Test
    public void testDiff_AllDifferences() {
        Status left = new SimpleStatus(Status.INFO, 1000L, "leftMsg");
        Status right = new SimpleStatus(Status.ERROR, 2000L, "rightMsg");
        String diff = StatusUtil.diff(left, right);
        assertThat(diff, allOf(
                containsString("left.level"),
                containsString("right.level"),
                containsString("left.timestamp"),
                containsString("right.timestamp"),
                containsString("left.message"),
                containsString("right.message")
        ));
    }

    @Test
    public void testDiff_NoDifferences() {
        Status s1 = new SimpleStatus(Status.WARN, 5000L, "same");
        Status s2 = new SimpleStatus(Status.WARN, 5000L, "same");
        assertEquals("", StatusUtil.diff(s1, s2));
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case & exception‑handling tests (identified above)
     * ------------------------------------------------------------- */

    @Test
    public void testAddStatus_WithNullStatusManagerDoesNothing() {
        StatusUtil su = new StatusUtil((StatusManager) null);
        // should not throw NPE
        su.addInfo(this, "msg");
        // nothing to assert – just the absence of exception
    }

    @Test
    public void testFilterStatusListByTimeThreshold_EmptyInput() {
        List<Status> empty = Collections.emptyList();
        List<Status> result = StatusUtil.filterStatusListByTimeThreshold(empty, 0L);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContainsMatch_RegexMatchesOnlyAtStart() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, 0L, "prefix_match"));
        sm.add(new SimpleStatus(Status.INFO, 0L, "no_prefix"));
        StatusUtil su = new StatusUtil(sm);
        // lookingAt() requires match at beginning
        assertTrue(su.containsMatch("prefix"));
        assertFalse(su.containsMatch("match$")); // not at start
    }

    @Test
    public void testMatchCount_RegexMatchesMultipleWithSamePrefix() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, 0L, "abc123"));
        sm.add(new SimpleStatus(Status.WARN, 0L, "abcXYZ"));
        sm.add(new SimpleStatus(Status.ERROR, 0L, "def"));
        StatusUtil su = new StatusUtil(sm);
        assertEquals(2, su.matchCount("abc"));
    }

    @Test
    public void testContainsException_NoThrowableInStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, 0L, "no throwable"));
        StatusUtil su = new StatusUtil(sm);
        assertFalse(su.containsException(RuntimeException.class));
    }

    @Test
    public void testTimeOfLastReset_NullStatusList() {
        // Simulate a manager that returns null (contrary to typical contract)
        StatusManager nullListManager = new StatusManager() {
            @Override public void add(Status status) {}
            @Override public List<Status> getCopyOfStatusList() { return null; }
            @Override public int getCount() { return 0; }
            @Override public boolean add(StatusListener listener) { return false; }
            @Override public void remove(StatusListener listener) {}
            @Override public void clear() {}
            @Override public List<StatusListener> getCopyOfStatusListenerList() { return null; }
        };
        StatusUtil su = new StatusUtil(nullListManager);
        assertEquals(-1L, su.timeOfLastReset());
    }

    @Test
    public void testDiff_NullMessages() {
        Status left = new SimpleStatus(Status.INFO, 1000L, null);
        Status right = new SimpleStatus(Status.INFO, 1000L, null);
        assertEquals("", StatusUtil.diff(left, right));
    }

    @Test
    public void testDiff_OneMessageNullOtherNot() {
        Status left = new SimpleStatus(Status.INFO, 1000L, null);
        Status right = new SimpleStatus(Status.INFO, 1000L, "msg");
        String diff = StatusUtil.diff(left, right);
        assertTrue(diff.contains("left.message"));
        assertTrue(diff.contains("right.message"));
    }
}
