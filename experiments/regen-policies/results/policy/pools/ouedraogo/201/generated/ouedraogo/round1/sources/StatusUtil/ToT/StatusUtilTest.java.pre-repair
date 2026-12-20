package ch.qos.logback.core.status;

import ch.qos.logback.core.BasicStatusManager;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.OnConsoleStatusListener;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StatusUtilTest {

    private BasicStatusManager statusManager;
    private ContextBase context;
    private StatusUtil statusUtil;

    @Before
    public void setUp() {
        statusManager = new BasicStatusManager();
        context = new ContextBase();
        // ContextBase creates its own BasicStatusManager internally; we replace it
        // with the one we control for deterministic tests.
        context.putObject(CoreConstants.STATUS_LISTENER_CLASS_KEY, statusManager);
        // The constructor that receives a Context will retrieve this manager.
        statusUtil = new StatusUtil(context);
    }

    /* -------------------------------------------------------------
     *  contextHasStatusListener()
     * ------------------------------------------------------------- */
    @Test
    public void contextHasStatusListener_whenNoListeners_returnsFalse() {
        // BasicStatusManager starts with an empty listener list
        assertFalse(StatusUtil.contextHasStatusListener(context));
    }

    @Test
    public void contextHasStatusListener_whenOneListener_returnsTrue() {
        // OnConsoleStatusListener is a concrete implementation of StatusListener
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        statusManager.add(listener);
        assertTrue(StatusUtil.contextHasStatusListener(context));
    }

    /* -------------------------------------------------------------
     *  filterStatusListByTimeThreshold()
     * ------------------------------------------------------------- */
    @Test
    public void filterStatusListByTimeThreshold_keepsOnlyRecentStatuses() throws InterruptedException {
        InfoStatus old = new InfoStatus("old", this);
        Thread.sleep(5); // ensure a measurable time gap
        long threshold = System.currentTimeMillis();
        Thread.sleep(5);
        InfoStatus recent = new InfoStatus("recent", this);

        List<Status> raw = new ArrayList<>();
        raw.add(old);
        raw.add(recent);

        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, threshold);
        assertThat(filtered, hasSize(1));
        assertEquals("recent", filtered.get(0).getMessage());
    }

    /* -------------------------------------------------------------
     *  addInfo / addWarn / addError()
     * ------------------------------------------------------------- */
    @Test
    public void addInfo_addsInfoStatus() {
        statusUtil.addInfo(this, "info message");
        List<Status> list = statusManager.getCopyOfStatusList();
        assertThat(list, hasSize(1));
        assertThat(list.get(0), instanceOf(InfoStatus.class));
        assertEquals("info message", list.get(0).getMessage());
    }

    @Test
    public void addWarn_addsWarnStatus() {
        statusUtil.addWarn(this, "warn message");
        List<Status> list = statusManager.getCopyOfStatusList();
        assertThat(list, hasSize(1));
        assertThat(list.get(0), instanceOf(WarnStatus.class));
        assertEquals("warn message", list.get(0).getMessage());
    }

    @Test
    public void addError_addsErrorStatusWithThrowable() {
        RuntimeException ex = new RuntimeException("boom");
        statusUtil.addError(this, "error message", ex);
        List<Status> list = statusManager.getCopyOfStatusList();
        assertThat(list, hasSize(1));
        assertThat(list.get(0), instanceOf(ErrorStatus.class));
        assertEquals("error message", list.get(0).getMessage());
        assertEquals(ex, list.get(0).getThrowable());
    }

    /* -------------------------------------------------------------
     *  hasXMLParsingErrors() / noXMLParsingErrorsOccurred()
     * ------------------------------------------------------------- */
    @Test
    public void hasXMLParsingErrors_detectsErrorWithXMLParsingMessage() {
        // message starts with the constant defined in CoreConstants
        String xmlErrorMsg = CoreConstants.XML_PARSING + " - illegal element";
        statusUtil.addError(this, xmlErrorMsg, null);
        assertTrue(statusUtil.hasXMLParsingErrors(0));
        assertFalse(statusUtil.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void hasXMLParsingErrors_returnsFalseWhenNoMatchingError() {
        statusUtil.addInfo(this, "just info");
        assertFalse(statusUtil.hasXMLParsingErrors(0));
    }

    /* -------------------------------------------------------------
     *  getHighestLevel()
     * ------------------------------------------------------------- */
    @Test
    public void getHighestLevel_returnsMaximumLevelWithinThreshold() {
        statusUtil.addInfo(this, "info");
        statusUtil.addWarn(this, "warn");
        statusUtil.addError(this, "error", null);
        // threshold 0 includes everything
        assertEquals(Status.ERROR, statusUtil.getHighestLevel(0));
    }

    @Test
    public void getHighestLevel_ignoresOlderEntries() throws InterruptedException {
        statusUtil.addInfo(this, "old info");
        Thread.sleep(5);
        long threshold = System.currentTimeMillis();
        Thread.sleep(5);
        statusUtil.addError(this, "new error", null);
        assertEquals(Status.ERROR, statusUtil.getHighestLevel(threshold));
    }

    /* -------------------------------------------------------------
     *  isErrorFree() / isWarningOrErrorFree()
     * ------------------------------------------------------------- */
    @Test
    public void isErrorFree_isTrueWhenNoError() {
        statusUtil.addInfo(this, "info");
        statusUtil.addWarn(this, "warn");
        assertTrue(statusUtil.isErrorFree(0));
    }

    @Test
    public void isErrorFree_isFalseWhenErrorPresent() {
        statusUtil.addError(this, "error", null);
        assertFalse(statusUtil.isErrorFree(0));
    }

    @Test
    public void isWarningOrErrorFree_isTrueWhenOnlyInfo() {
        statusUtil.addInfo(this, "info");
        assertTrue(statusUtil.isWarningOrErrorFree(0));
    }

    @Test
    public void isWarningOrErrorFree_isFalseWhenWarnOrErrorPresent() {
        statusUtil.addWarn(this, "warn");
        assertFalse(statusUtil.isWarningOrErrorFree(0));
        statusUtil = new StatusUtil(context); // reset
        statusUtil.addError(this, "error", null);
        assertFalse(statusUtil.isWarningOrErrorFree(0));
    }

    /* -------------------------------------------------------------
     *  containsMatch() overloads
     * ------------------------------------------------------------- */
    @Test
    public void containsMatch_withThresholdLevelAndRegex_findsMatch() {
        statusUtil.addInfo(this, "matchMe123");
        assertTrue(statusUtil.containsMatch(0, Status.INFO, "matchMe\\d+"));
    }

    @Test
    public void containsMatch_withThresholdLevelAndRegex_returnsFalseWhenNoMatch() {
        statusUtil.addInfo(this, "nothing here");
        assertFalse(statusUtil.containsMatch(0, Status.INFO, "absent"));
    }

    @Test
    public void containsMatch_levelAndRegex_usesZeroThreshold() {
        statusUtil.addWarn(this, "warnMessage");
        assertTrue(statusUtil.containsMatch(Status.WARN, "warnM.*"));
    }

    @Test
    public void containsMatch_regexOnly_scansAllStatuses() {
        statusUtil.addInfo(this, "alpha");
        statusUtil.addWarn(this, "beta");
        assertTrue(statusUtil.containsMatch("beta"));
        assertFalse(statusUtil.containsMatch("gamma"));
    }

    /* -------------------------------------------------------------
     *  levelCount()
     * ------------------------------------------------------------- */
    @Test
    public void levelCount_countsStatusesOfGivenLevelAfterThreshold() throws InterruptedException {
        statusUtil.addInfo(this, "info1");
        Thread.sleep(5);
        long threshold = System.currentTimeMillis();
        Thread.sleep(5);
        statusUtil.addInfo(this, "info2");
        statusUtil.addWarn(this, "warn1");
        assertEquals(1, statusUtil.levelCount(Status.INFO, threshold));
        assertEquals(1, statusUtil.levelCount(Status.WARN, threshold));
    }

    /* -------------------------------------------------------------
     *  matchCount()
     * ------------------------------------------------------------- */
    @Test
    public void matchCount_countsAllMatchingMessages() {
        statusUtil.addInfo(this, "apple");
        statusUtil.addWarn(this, "apricot");
        statusUtil.addError(this, "banana", null);
        assertEquals(2, statusUtil.matchCount("ap.*"));
        assertEquals(0, statusUtil.matchCount("cherry"));
    }

    /* -------------------------------------------------------------
     *  containsException()
     * ------------------------------------------------------------- */
    @Test
    public void containsException_detectsExceptionByClassOnly() {
        Exception ex = new IllegalArgumentException("bad arg");
        statusUtil.addError(this, "exception status", ex);
        assertTrue(statusUtil.containsException(IllegalArgumentException.class));
        assertFalse(statusUtil.containsException(NullPointerException.class));
    }

    @Test
    public void containsException_withMessageRegex() {
        Exception ex = new IllegalStateException("state is broken");
        statusUtil.addError(this, "status", ex);
        assertTrue(statusUtil.containsException(IllegalStateException.class, "state is.*"));
        assertFalse(statusUtil.containsException(IllegalStateException.class, "different"));
    }

    @Test
    public void containsException_traversesCauseChain() {
        RuntimeException root = new RuntimeException("root");
        IllegalArgumentException wrapper = new IllegalArgumentException("wrapper", root);
        statusUtil.addError(this, "chain", wrapper);
        assertTrue(statusUtil.containsException(RuntimeException.class));
    }

    /* -------------------------------------------------------------
     *  timeOfLastReset()
     * ------------------------------------------------------------- */
    @Test
    public void timeOfLastReset_returnsTimestampOfLastResetMessage() {
        // first some unrelated statuses
        statusUtil.addInfo(this, "something");
        // reset message
        Status resetStatus = new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this);
        statusManager.add(resetStatus);
        // another status after reset
        statusUtil.addInfo(this, "after reset");

        long ts = statusUtil.timeOfLastReset();
        assertEquals(resetStatus.getTimestamp(), ts);
    }

    @Test
    public void timeOfLastReset_returnsMinusOneWhenNoResetMessage() {
        statusUtil.addInfo(this, "no reset here");
        assertEquals(-1L, statusUtil.timeOfLastReset());
    }

    /* -------------------------------------------------------------
     *  diff()
     * ------------------------------------------------------------- */
    @Test
    public void diff_reportsAllDifferences() throws InterruptedException {
        InfoStatus left = new InfoStatus("leftMsg", this);
        Thread.sleep(1);
        InfoStatus right = new InfoStatus("rightMsg", this);
        // force different levels by using WarnStatus for right
        WarnStatus rightWarn = new WarnStatus("rightMsg", this);

        String diffResult = StatusUtil.diff(left, rightWarn);
        // level difference
        assertThat(diffResult, containsString("left.level"));
        // timestamp difference
        assertThat(diffResult, containsString("left.timestamp"));
        // message difference
        assertThat(diffResult, containsString("left.message"));
    }

    /* -------------------------------------------------------------
     *  addStatus() – direct usage
     * ------------------------------------------------------------- */
    @Test
    public void addStatus_directlyAddsToManager() {
        Status s = new InfoStatus("direct", this);
        statusUtil.addStatus(s);
        List<Status> list = statusManager.getCopyOfStatusList();
        assertThat(list, hasSize(1));
        assertEquals(s, list.get(0));
    }
}
