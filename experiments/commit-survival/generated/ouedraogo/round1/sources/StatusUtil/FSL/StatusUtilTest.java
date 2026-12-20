package ch.qos.logback.core.status;
import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.ContextBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

import static org.junit.Assert.*;

public class StatusUtilTest {

    /* ---------------------------------------------------------------------- */
    /* Helper listener – a minimal implementation of StatusListener          */
    /* ---------------------------------------------------------------------- */
    private static class DummyListener implements StatusListener {
        @Override
        public void addStatusEvent(Status status) {
            // No‑op for test purposes
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Helper method to create a fresh StatusUtil with a clean manager        */
    /* ---------------------------------------------------------------------- */
    private StatusUtil newUtil() {
        return new StatusUtil(new BasicStatusManager());
    }

    /* ---------------------------------------------------------------------- */
    /* 1. contextHasStatusListener                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testContextHasStatusListener_NoListeners() {
        Context ctx = new ContextBase(); // default manager has no listeners
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_WithListener() {
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new DummyListener());
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    /* ---------------------------------------------------------------------- */
    /* 2. filterStatusListByTimeThreshold                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testFilterStatusListByTimeThreshold() {
        List<Status> raw = new ArrayList<Status>();
        InfoStatus s1 = new InfoStatus("msg1", this);
        InfoStatus s2 = new InfoStatus("msg2", this);
        InfoStatus s3 = new InfoStatus("msg3", this);
        raw.add(s1);
        raw.add(s2);
        raw.add(s3);

        long threshold = s2.getTimestamp(); // include s2 and s3
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, threshold);
        assertEquals(2, filtered.size());
        assertTrue(filtered.contains(s2));
        assertTrue(filtered.contains(s3));
    }

    /* ---------------------------------------------------------------------- */
    /* 3. addInfo / addWarn / addError                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddInfoAddsInfoStatus() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "info message");

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info message", s.getMessage());
    }

    @Test
    public void testAddWarnAddsWarnStatus() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addWarn(this, "warn message");

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn message", s.getMessage());
    }

    @Test
    public void testAddErrorAddsErrorStatus() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        IllegalArgumentException iae = new IllegalArgumentException("bad arg");
        util.addError(this, "error message", iae);

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error message", s.getMessage());
        assertNotNull(s.getThrowable());
        assertEquals(iae, s.getThrowable());
    }

    /* ---------------------------------------------------------------------- */
    /* 4. hasXMLParsingErrors / noXMLParsingErrorsOccurred                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testHasXMLParsingErrorsDetected() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        // Message that starts with the XML parsing constant
        String xmlMsg = CoreConstants.XML_PARSING + " could not parse";
        util.addError(this, xmlMsg, null);

        assertTrue(util.hasXMLParsingErrors(0));
        assertFalse(util.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void testHasXMLParsingErrorsNotDetected() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addError(this, "some other error", null);
        assertFalse(util.hasXMLParsingErrors(0));
    }

    /* ---------------------------------------------------------------------- */
    /* 5. getHighestLevel, isErrorFree, isWarningOrErrorFree                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testHighestLevelAndErrorFreeChecks() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "info");
        util.addWarn(this, "warn");
        util.addError(this, "error", null);

        int highest = util.getHighestLevel(0);
        assertEquals(Status.ERROR, highest);
        assertFalse(util.isErrorFree(0));
        assertFalse(util.isWarningOrErrorFree(0));

        // Remove the error and re‑evaluate
        sm.clear();
        util.addInfo(this, "info");
        util.addWarn(this, "warn");
        highest = util.getHighestLevel(0);
        assertEquals(Status.WARN, highest);
        assertTrue(util.isErrorFree(0));
        assertTrue(util.isWarningOrErrorFree(0));
    }

    /* ---------------------------------------------------------------------- */
    /* 6. containsMatch (various overloads)                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testContainsMatchWithLevelAndThreshold() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "alpha");
        util.addWarn(this, "beta");
        util.addError(this, "gamma", null);

        // look for WARN level messages that start with "b"
        assertTrue(util.containsMatch(0, Status.WARN, "^b"));
        // threshold after the WARN message – should be false
        long afterWarn = sm.getCopyOfStatusList().get(1).getTimestamp() + 1;
        assertFalse(util.containsMatch(afterWarn, Status.WARN, "^b"));
    }

    @Test
    public void testContainsMatchWithoutLevel() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "first");
        util.addInfo(this, "second");

        assertTrue(util.containsMatch("first"));
        assertFalse(util.containsMatch("^third$"));
    }

    /* ---------------------------------------------------------------------- */
    /* 7. levelCount                                                          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLevelCount() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "i1");
        util.addInfo(this, "i2");
        util.addWarn(this, "w1");
        util.addError(this, "e1", null);

        assertEquals(2, util.levelCount(Status.INFO, 0));
        assertEquals(1, util.levelCount(Status.WARN, 0));
        assertEquals(1, util.levelCount(Status.ERROR, 0));
    }

    /* ---------------------------------------------------------------------- */
    /* 8. matchCount                                                          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testMatchCount() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "apple");
        util.addInfo(this, "apricot");
        util.addInfo(this, "banana");

        // messages starting with "ap"
        assertEquals(2, util.matchCount("^ap"));
        // messages ending with "e"
        assertEquals(2, util.matchCount("e$"));
    }

    /* ---------------------------------------------------------------------- */
    /* 9. containsException                                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testContainsExceptionSimple() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        RuntimeException re = new RuntimeException("runtime problem");
        util.addError(this, "exception occurred", re);

        assertTrue(util.containsException(RuntimeException.class));
        assertFalse(util.containsException(IllegalArgumentException.class));
    }

    @Test
    public void testContainsExceptionWithMessageRegex() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        IllegalArgumentException iae = new IllegalArgumentException("bad input value");
        util.addError(this, "bad thing", iae);

        assertTrue(util.containsException(IllegalArgumentException.class, "^bad"));
        assertFalse(util.containsException(IllegalArgumentException.class, "^good"));
    }

    @Test
    public void testContainsExceptionWithCauseChain() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        NullPointerException npe = new NullPointerException("null!");
        IllegalStateException ise = new IllegalStateException("state", npe);
        util.addError(this, "wrapped", ise);

        // Search for the cause type
        assertTrue(util.containsException(NullPointerException.class));
    }

    /* ---------------------------------------------------------------------- */
    /* 10. timeOfLastReset                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testTimeOfLastResetFound() throws InterruptedException {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        // some unrelated status first
        util.addInfo(this, "something");
        Thread.sleep(1); // ensure timestamp difference
        // reset status
        InfoStatus resetStatus = new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this);
        sm.add(resetStatus);
        long ts = util.timeOfLastReset();
        assertEquals(resetStatus.getTimestamp(), ts);
    }

    @Test
    public void testTimeOfLastResetNotFound() {
        BasicStatusManager sm = new BasicStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "no reset here");
        assertEquals(-1, util.timeOfLastReset());
    }

    /* ---------------------------------------------------------------------- */
    /* 11. diff                                                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDiffDetectsAllDifferences() {
        // left: INFO level, timestamp 1000, message "left"
        SimpleStatus left = new SimpleStatus(Status.INFO, "left", 1000L, null);
        // right: WARN level, timestamp 2000, message "right"
        SimpleStatus right = new SimpleStatus(Status.WARN, "right", 2000L, null);

        String diff = StatusUtil.diff(left, right);
        assertThat(diff, Matchers.containsString("left.level " + Status.INFO));
        assertThat(diff, Matchers.containsString("right.level " + Status.WARN));
        assertThat(diff, Matchers.containsString("left.timestamp 1000"));
        assertThat(diff, Matchers.containsString("right.timestamp 2000"));
        assertThat(diff, Matchers.containsString("left.message left"));
        assertThat(diff, Matchers.containsString("right.message right"));
    }

    /* ---------------------------------------------------------------------- */
    /* Simple concrete Status implementation used only for the diff test    */
    /* ---------------------------------------------------------------------- */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;
        private final Throwable throwable;

        SimpleStatus(int level, String message, long timestamp, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return timestamp; }

        // The remaining API methods are not needed for the diff test.
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }
        @Override public int INFO() { return Status.INFO; }
        @Override public int WARN() { return Status.WARN; }
        @Override public int ERROR() { return Status.ERROR; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return null; }
        @Override public int getCount() { return 0; }
        @Override public java.util.Iterator<Status> iterator(java.util.Iterator<Status> iterator) { return iterator; }
        @Override public java.lang.Long getDate() { return null; }
    }
}
