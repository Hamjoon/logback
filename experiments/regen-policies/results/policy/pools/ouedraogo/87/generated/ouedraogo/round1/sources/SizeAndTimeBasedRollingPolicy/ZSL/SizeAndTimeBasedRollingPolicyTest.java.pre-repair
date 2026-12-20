package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP.Usage;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicyTest {

    private SizeAndTimeBasedRollingPolicy<Object> policy;
    private TestStatusManager testStatusManager;

    /** Simple {@link StatusManager} implementation that records all added {@link Status} objects. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        /** Returns the messages of all recorded statuses. */
        List<String> getMessages() {
            List<String> msgs = new ArrayList<>();
            for (Status s : statuses) {
                msgs.add(s.getMessage());
            }
            return msgs;
        }
    }

    /** Minimal {@link Context} implementation – the real Logback context is not needed for these tests. */
    private static class TestContext implements Context {
        // All methods are no‑ops; they exist only so that ContextAwareBase can hold a non‑null context.
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void reset() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public void resetStatusManager() {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(StatusManager statusManager) {}
        @Override public void register(Class<?> clazz) {}
        @Override public Object getObjectByClass(Class<?> clazz) { return null; }
        @Override public void putObject(Class<?> clazz, Object object) {}
        @Override public void putObjectIfAbsent(Class<?> clazz, Object object) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
    }

    @Before
    public void setUp() throws Exception {
        policy = new SizeAndTimeBasedRollingPolicy<>();

        // inject a test StatusManager so that we can later inspect error/info messages
        testStatusManager = new TestStatusManager();

        // The field is declared in ContextAwareBase (super‑class of TimeBasedRollingPolicy)
        Field smField = policy.getClass().getSuperclass().getSuperclass()
                .getDeclaredField("statusManager");
        smField.setAccessible(true);
        smField.set(policy, testStatusManager);

        // also give the policy a (non‑null) context – required by the parent start()
        policy.setContext(new TestContext());

        // set a dummy file name pattern – the parent class validates it during start()
        policy.setFileNamePattern("test.%d{yyyy-MM-dd}.%i.log");
    }

    @Test
    public void startFailsWhenMaxFileSizeIsMissing() {
        // maxFileSize is left null
        policy.start();

        // start should have failed – the policy is not marked as started
        assertFalse("Policy should not be started when maxFileSize is missing", policy.isStarted());

        // an error message about the missing maxFileSize must have been recorded
        List<String> msgs = testStatusManager.getMessages();
        assertTrue("Expected error about mandatory maxFileSize", msgs.stream()
                .anyMatch(m -> m.contains("maxFileSize property is mandatory.")));
    }

    @Test
    public void startFailsWhenTotalSizeCapIsSmallerThanMaxFileSize() {
        // configure a maxFileSize of 10 MB
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        // configure a totalSizeCap of 5 MB (smaller than maxFileSize)
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));

        policy.start();

        assertFalse("Policy should not be started when totalSizeCap < maxFileSize", policy.isStarted());

        List<String> msgs = testStatusManager.getMessages();
        assertTrue("Expected error about totalSizeCap being smaller than maxFileSize",
                msgs.stream().anyMatch(m -> m.contains("totalSizeCap of [5MB] is smaller than maxFileSize [10MB]")));
    }

    @Test
    public void successfulStartInitialisesSizeAndTimeBasedFNATP() throws Exception {
        // maxFileSize = 1 MB, totalSizeCap = 10 MB (larger, therefore acceptable)
        policy.setMaxFileSize(FileSize.valueOf("1MB"));
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));

        policy.start();

        assertTrue("Policy should be started when configuration is correct", policy.isStarted());

        // verify that an informational message about the archive size limit was added
        List<String> msgs = testStatusManager.getMessages();
        assertTrue("Expected info message about archive file size limit",
                msgs.stream().anyMatch(m -> m.contains("Archive files will be limited to [1MB] each.")));

        // the triggering policy must be an instance of SizeAndTimeBasedFNATP
        TimeBasedFileNamingAndTriggeringPolicy<Object> tp = policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull("Triggering policy must not be null after successful start", tp);
        assertTrue("Triggering policy should be a SizeAndTimeBasedFNATP",
                tp instanceof SizeAndTimeBasedFNATP);

        // verify that the maxFileSize property has been propagated to the FNATP instance
        SizeAndTimeBasedFNATP<Object> fnatp = (SizeAndTimeBasedFNATP<Object>) tp;
        Field maxFileSizeField = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        FileSize propagated = (FileSize) maxFileSizeField.get(fnatp);
        assertEquals("The FNATP should receive the same maxFileSize as configured on the policy",
                FileSize.valueOf("1MB"), propagated);
    }

    @Test
    public void setMaxFileSizeStoresTheValue() throws Exception {
        FileSize size = FileSize.valueOf("2MB");
        policy.setMaxFileSize(size);

        // Use reflection to read the private field and verify it was set
        Field field = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        field.setAccessible(true);
        FileSize stored = (FileSize) field.get(policy);
        assertEquals("setMaxFileSize should store the provided FileSize", size, stored);
    }

    @Test
    public void toStringContainsClassNameAndHashCode() {
        String s = policy.toString();
        assertTrue("toString should start with class name",
                s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // the part after '@' must be the hash code of the instance
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertEquals("Hash code part must match Object.hashCode()", Integer.toHexString(System.identityHashCode(policy)), hashPart);
    }
}
