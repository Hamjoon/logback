package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link RollingPolicyBase}.
 *
 * Because {@code RollingPolicyBase} is abstract we provide a minimal concrete
 * implementation inside the test class. The implementation only fulfills the
 * abstract contract – it does not add any behaviour.
 */
public class RollingPolicyBaseTest {

    /** Minimal concrete subclass used only for testing the protected members. */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public void rollover() throws RolloverFailure {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return null; // not needed for the current tests
        }

        /** Expose the protected {@code determineCompressionMode} for testing. */
        public void invokeDetermineCompressionMode() {
            determineCompressionMode();
        }
    }

    /** Helper to create a fresh instance for each test. */
    private TestRollingPolicy createPolicy() {
        return new TestRollingPolicy();
    }

    /* -------------------------------------------------
     *  Tests for file name pattern handling & compression
     * ------------------------------------------------- */

    @Test
    public void testSetAndGetFileNamePattern() {
        TestRollingPolicy policy = createPolicy();
        String pattern = "log-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
        assertEquals("Getter should return the pattern that was set",
                pattern, policy.getFileNamePattern());
    }

    @Test
    public void testCompressionModeNoneWhenNoSuffix() {
        TestRollingPolicy policy = createPolicy();
        policy.setFileNamePattern("application.log");
        policy.invokeDetermineCompressionMode();
        assertEquals("Default compression mode must be NONE",
                CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testCompressionModeGzWhenPatternEndsWithGz() {
        TestRollingPolicy policy = createPolicy();
        policy.setFileNamePattern("application.log.gz");
        policy.invokeDetermineCompressionMode();
        assertEquals("Pattern ending with .gz should select GZ compression",
                CompressionMode.GZ, policy.getCompressionMode());
    }

    @Test
    public void testCompressionModeZipWhenPatternEndsWithZip() {
        TestRollingPolicy policy = createPolicy();
        policy.setFileNamePattern("application.log.zip");
        policy.invokeDetermineCompressionMode();
        assertEquals("Pattern ending with .zip should select ZIP compression",
                CompressionMode.ZIP, policy.getCompressionMode());
    }

    @Test(expected = NullPointerException.class)
    public void testDetermineCompressionModeWithNullPatternThrowsNPE() {
        TestRollingPolicy policy = createPolicy();
        policy.setFileNamePattern(null); // will set internal field to null
        policy.invokeDetermineCompressionMode(); // endsWith on null → NPE
    }

    /* -------------------------------------------------
     *  Lifecycle (start/stop) tests
     * ------------------------------------------------- */

    @Test
    public void testLifecycleStartAndStop() {
        TestRollingPolicy policy = createPolicy();
        assertFalse("Policy should be stopped initially", policy.isStarted());

        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());
    }

    /* -------------------------------------------------
     *  Parent appender related tests
     * ------------------------------------------------- */

    @Test
    public void testParentPrudentAndRawFilePropertyWhenParentIsSet() {
        TestRollingPolicy policy = createPolicy();
        FileAppender<Object> appender = new FileAppender<>();

        // By default a newly instantiated FileAppender is non‑prudent
        // and its rawFileProperty() returns a non‑null string (the constant
        // "FILE" in the real implementation). We only assert that the calls
        // succeed and return expected boolean/value.
        policy.setParent(appender);

        assertFalse("Default FileAppender is not prudent", policy.isParentPrudent());
        assertNotNull("rawFileProperty() must not return null", policy.getParentsRawFileProperty());
    }

    @Test(expected = NullPointerException.class)
    public void testIsParentPrudentWithoutParentThrowsNPE() {
        TestRollingPolicy policy = createPolicy();
        // No parent set – the implementation dereferences 'parent' directly.
        policy.isParentPrudent();
    }

    @Test(expected = NullPointerException.class)
    public void testGetParentsRawFilePropertyWithoutParentThrowsNPE() {
        TestRollingPolicy policy = createPolicy();
        // No parent set – should throw NPE as per current implementation.
        policy.getParentsRawFileProperty();
    }

    /* -------------------------------------------------
     *  Additional sanity checks
     * ------------------------------------------------- */

    @Test
    public void testCompressionModeRemainsUnchangedUntilDetermineCalled() {
        TestRollingPolicy policy = createPolicy();
        // default is NONE
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());

        // Change pattern but do NOT invoke determineCompressionMode()
        policy.setFileNamePattern("file.log.gz");
        // compressionMode should still be NONE because the protected method hasn't run yet
        assertEquals("Compression mode should stay NONE until determineCompressionMode() is called",
                CompressionMode.NONE, policy.getCompressionMode());

        // Now invoke and verify change
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());
    }
}
