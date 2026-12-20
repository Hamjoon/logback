package ch.qos.logback.core.rolling;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFileNamingAndTriggeringPolicy.Usage;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicyTest {

    /** Minimal {@link StatusManager} that records all added {@link Status} objects. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        // The rest of the StatusManager contract is not required for these tests.
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status, int i) { }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public List<Status> getCopyOfStatusList(int i) { return new ArrayList<>(statuses); }
        @Override public void add(Status status, int i, int i1) { }
        @Override public void addInfo(Status status) { }
        @Override public void addWarn(Status status) { }
        @Override public void addError(Status status) { }
        @Override public void add(Status status, int i, Throwable throwable) { }
        @Override public void addInfo(Status status, Throwable throwable) { }
        @Override public void addWarn(Status status, Throwable throwable) { }
        @Override public void addError(Status status, Throwable throwable) { }
        @Override public void add(Status status, int i, int i1, Throwable throwable) { }
        @Override public void addInfo(Status status, int i, Throwable throwable) { }
        @Override public void addWarn(Status status, int i, Throwable throwable) { }
        @Override public void addError(Status status, int i, Throwable throwable) { }
        @Override public void add(Status status, int i, String s) { }
        @Override public void addInfo(Status status, int i, String s) { }
        @Override public void addWarn(Status status, int i, String s) { }
        @Override public void addError(Status status, int i, String s) { }
        @Override public void clear() { statuses.clear(); }

        List<Status> getRecordedStatuses() {
            return statuses;
        }
    }

    /** Minimal {@link Context} that returns the {@link RecordingStatusManager}. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public void removeObject(String key) { }
        @Override public void reset() { }
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) { statusManager.addInfo(msg); }
        @Override public void addInfo(String msg, Throwable ex) { statusManager.addInfo(msg, ex); }
        @Override public void addWarn(String msg) { statusManager.addWarn(msg); }
        @Override public void addWarn(String msg, Throwable ex) { statusManager.addWarn(msg, ex); }
        @Override public void addError(String msg) { statusManager.addError(msg); }
        @Override public void addError(String msg, Throwable ex) { statusManager.addError(msg, ex); }
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) { }
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) { }
        @Override public void addTurboFilter(ch.qos.logback.core.spi.TurboFilter filter) { }
        @Override public void resetTurboFilterList() { }
        @Override public java.util.List<ch.qos.logback.core.spi.TurboFilter> getTurboFilterList() { return null; }
        @Override public void putObject(String key, Object value, boolean replace) { }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) { }
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaxCallerDataDepth(int maxCallerDataDepth) { }
        @Override public int getMaxCallerDataDepth() { return 0; }
        @Override public void setFrameworkPackages(String frameworkPackages) { }
        @Override public java.util.Set<String> getFrameworkPackages() { return null; }
    }

    /** Helper to find a status message that contains the given text. */
    private static boolean containsMessage(RecordingStatusManager mgr, String fragment) {
        for (Status s : mgr.getRecordedStatuses()) {
            if (s.getMessage() != null && s.getMessage().contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void startFailsWhenMaxFileSizeNotSet() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        SimpleContext ctx = new SimpleContext();
        policy.setContext(ctx);
        // deliberately do NOT set maxFileSize
        policy.start();

        assertFalse("Policy should not be started when maxFileSize is missing", policy.isStarted());

        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertTrue("Expected error about mandatory maxFileSize",
                containsMessage(sm, "maxFileSize property is mandatory."));
    }

    @Test
    public void startFailsWhenTotalSizeCapIsSmallerThanMaxFileSize() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        SimpleContext ctx = new SimpleContext();
        policy.setContext(ctx);

        // set a reasonable max file size
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        // set totalSizeCap smaller than maxFileSize to trigger the validation error
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));

        policy.start();

        assertFalse("Policy should not be started when totalSizeCap < maxFileSize", policy.isStarted());

        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertTrue("Expected error about totalSizeCap being smaller than maxFileSize",
                containsMessage(sm, "totalSizeCap"));
    }

    @Test
    public void startSucceedsWithValidConfiguration() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        SimpleContext ctx = new SimpleContext();
        policy.setContext(ctx);

        // valid configuration: maxFileSize <= totalSizeCap
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("20MB"));

        policy.start();

        assertTrue("Policy should be started with a proper configuration", policy.isStarted());

        // The triggering policy installed by start() must be a SizeAndTimeBasedFileNamingAndTriggeringPolicy
        TimeBasedFileNamingAndTriggeringPolicy<Object> tnftp = policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull("Time based file naming and triggering policy must not be null after start()", tnftp);
        assertTrue("Policy should use SizeAndTimeBasedFileNamingAndTriggeringPolicy",
                tnftp instanceof SizeAndTimeBasedFileNamingAndTriggeringPolicy);

        // Verify that an informational message about the archive limit was recorded
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertTrue("Expected info message about archive file size limit",
                containsMessage(sm, "Archive files will be limited to"));
    }

    @Test
    public void toStringReturnsExpectedPattern() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        String s = policy.toString();

        assertTrue("toString should start with the fully‑qualified class name and '@'",
                s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // the part after '@' must be the hash code in decimal form
        String hashPart = s.substring(s.indexOf('@') + 1);
        try {
            int hash = Integer.parseInt(hashPart);
            // hash code parsing succeeded – nothing else to assert
        } catch (NumberFormatException e) {
            fail("The part after '@' in toString should be a decimal hash code, got: " + hashPart);
        }
    }
}
