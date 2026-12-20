package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.time.Instant;

/**
 * JUnit‑4 test suite for {@link TimeBasedRollingPolicy}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API signatures</li>
 *   <li>basic functional behaviour of each public method</li>
 *   <li>edge‑case handling (missing file name pattern, null parent file property, etc.)</li>
 *   <li>exception scenarios (IllegalStateException when start() is invoked without a pattern)</li>
 * </ul>
 *
 * The test class deliberately avoids any mocking framework – only real
 * implementations that are part of the Logback core library are used.
 */
public class TimeBasedRollingPolicyTest {

    /** Helper to create a freshly‑initialised TimeBasedRollingPolicy with a real Context. */
    private TimeBasedRollingPolicy<String> createPolicy() {
        Context ctx = new ContextBase();
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(ctx);
        return policy;
    }

    // -------------------------------------------------------------------------
    // 1.  Public method signatures (extracted manually from the source)
    // -------------------------------------------------------------------------
    //
    // public void start()
    // protected boolean isUnboundedTotalSizeCap()
    // public void stop()
    // private void waitForAsynchronousJobToStop(Future<?> aFuture, String jobDescription)
    // private String transformFileNamePattern2ZipEntry(String fileNamePatternStr)
    // public void setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy<E> timeBasedTriggering)
    // public TimeBasedFileNamingAndTriggeringPolicy<E> getTimeBasedFileNamingAndTriggeringPolicy()
    // public void rollover() throws RolloverFailure
    // Future<?> renameRawAndAsyncCompress(String nameOfCompressedFile, String innerEntryName) throws RolloverFailure
    // public String getActiveFileName()
    // public boolean isTriggeringEvent(File activeFile, final E event)
    // public int getMaxHistory()
    // public void setMaxHistory(int maxHistory)
    // public boolean isCleanHistoryOnStart()
    // public void setCleanHistoryOnStart(boolean cleanHistoryOnStart)
    // public String toString()
    // public void setTotalSizeCap(FileSize totalSizeCap)

    // -------------------------------------------------------------------------
    // 2.  Basic functional tests
    // -------------------------------------------------------------------------

    @Test(expected = IllegalStateException.class)
    public void testStartWithoutFileNamePatternThrows() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        // No call to setFileNamePattern – start() must fail
        policy.start();
    }

    @Test
    public void testStartWithValidPatternInitialisesComponents() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        // Simple daily pattern without compression suffix
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        policy.start();

        // after start the policy must be marked as started
        assertTrue("Policy should be started", policy.isStarted());

        // internal compressor must be non‑null and configured for NONE compression
        assertNotNull("Compressor should be created", getPrivateField(policy, "compressor"));
        CompressionMode mode = policy.getCompressionMode();
        assertEquals("Compression mode should be NONE for pattern without suffix",
                CompressionMode.NONE, mode);
    }

    @Test
    public void testGetActiveFileNameWhenParentFilePropertyIsNull() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.start();

        // No parent appender is attached, therefore getParentsRawFileProperty() returns null.
        String activeFileName = policy.getActiveFileName();
        assertNotNull("Active file name must never be null", activeFileName);
        // The name must contain the pattern's date placeholder expansion (e.g. "2023-01-01")
        // Since we cannot predict the exact date, we only assert that the name ends with ".log"
        assertTrue("Active file name should end with .log", activeFileName.endsWith(".log"));
    }

    @Test
    public void testSetAndGetMaxHistory() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.setMaxHistory(5);
        assertEquals(5, policy.getMaxHistory());

        // Changing the value again
        policy.setMaxHistory(0);
        assertEquals(0, policy.getMaxHistory());
    }

    @Test
    public void testSetAndGetCleanHistoryOnStart() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        assertFalse("Default should be false", policy.isCleanHistoryOnStart());

        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart());

        policy.setCleanHistoryOnStart(false);
        assertFalse(policy.isCleanHistoryOnStart());
    }

    @Test
    public void testSetTotalSizeCapUpdatesInternalField() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        FileSize cap = new FileSize(10L * FileSize.KB_COEFFICIENT);
        policy.setTotalSizeCap(cap);

        // Use reflection to read the private field and verify the value
        FileSize stored = (FileSize) getPrivateField(policy, "totalSizeCap");
        assertNotNull(stored);
        assertEquals(cap.getSize(), stored.getSize());
    }

    @Test
    public void testToStringContainsClassNameAndHashCode() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        String s = policy.toString();
        assertTrue(s.startsWith("c.q.l.core.rolling.TimeBasedRollingPolicy@"));
        // the part after '@' must be the hash code in decimal
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertEquals(Integer.toString(policy.hashCode()), hashPart);
    }

    @Test
    public void testIsTriggeringEventDelegatesToUnderlyingPolicy() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.start();

        // The default TimeBasedFileNamingAndTriggeringPolicy returns false for any event
        File dummyFile = new File("dummy.log");
        boolean result = policy.isTriggeringEvent(dummyFile, "some event");
        assertFalse("Default triggering policy should return false", result);
    }

    @Test
    public void testRolloverDoesNotThrowWhenArchiveRemoverIsNull() throws Exception {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        // Force the internal time‑based policy to a simple stub that returns a known file name.
        // The library provides DefaultTimeBasedFileNamingAndTriggeringPolicy which we use.
        policy.start();

        // Ensure archiveRemover is null (maxHistory is UNBOUNDED by default)
        assertNull("archiveRemover should be null when maxHistory is unbounded",
                getPrivateField(policy, "archiveRemover"));

        // rollover should complete without throwing any exception
        policy.rollover();
    }

    // -------------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testStartWithCompressionPatternInitialisesZipEntryPattern() {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        // Adding .gz suffix forces ZIP compression mode to be NONE? Actually .gz -> GZ.
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        policy.start();

        CompressionMode mode = policy.getCompressionMode();
        assertEquals("Compression mode should be GZ for .gz suffix", CompressionMode.GZ, mode);

        // When compression mode is GZ, zipEntryFileNamePattern is NOT created (only for ZIP)
        // Verify that the private field zipEntryFileNamePattern stays null
        Object zipPattern = getPrivateField(policy, "zipEntryFileNamePattern");
        assertNull("zipEntryFileNamePattern should be null for GZ mode", zipPattern);
    }

    @Test
    public void testWaitForAsynchronousJobToStopHandlesNullFutureGracefully() throws Exception {
        TimeBasedRollingPolicy<String> policy = createPolicy();
        // Directly invoke the private helper via reflection – it must not throw NPE.
        invokePrivateMethod(policy, "waitForAsynchronousJobToStop", new Class[]{Future.class, String.class},
                new Object[]{null, "dummy"});
        // No exception means the test passes.
    }

    // -------------------------------------------------------------------------
    // 4.  Utility reflection helpers (allowed – they use only java.lang.reflect)
    // -------------------------------------------------------------------------

    /** Retrieves a private field value using reflection. */
    private Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Invokes a private method using reflection. */
    private Object invokePrivateMethod(Object target, String methodName, Class<?>[] paramTypes, Object[] args) {
        try {
            java.lang.reflect.Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
