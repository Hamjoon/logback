package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingPolicyBaseTest {

    /**
     * Minimal concrete subclass of {@link RollingPolicyBase} that exposes the
     * protected {@code determineCompressionMode()} method for testing.
     */
    private static class ConcreteRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for test
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        /** Expose the protected method so the test can invoke it directly. */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }
    }

    /** Helper to create a ready‑to‑use {@link FileAppender}. */
    private static FileAppender<Object> createFileAppender(String fileName, boolean prudent) {
        FileAppender<Object> appender = new FileAppender<>();
        // The FileAppender does not require a Context for the methods used in this test.
        appender.setFile(fileName);
        appender.setPrudent(prudent);
        // start the appender so that internal state is consistent
        appender.start();
        return appender;
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for file‑name‑pattern setters / getters                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void setAndGetFileNamePattern_ShouldReturnSameValue() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";

        policy.setFileNamePattern(pattern);
        assertEquals("Getter must return the pattern set via setter", pattern,
                policy.getFileNamePattern());
    }

    @Test
    public void getCompressionMode_DefaultIsNone() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        // No pattern has been set yet – default compression mode must be NONE
        assertEquals("Default compression mode must be NONE", CompressionMode.NONE,
                policy.getCompressionMode());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for determineCompressionMode (protected)                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void determineCompressionMode_GzExtension_ShouldSelectGz() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        policy.invokeDetermineCompressionMode();

        assertEquals("Pattern ending with .gz must select GZ compression",
                CompressionMode.GZ, policy.getCompressionMode());
    }

    @Test
    public void determineCompressionMode_ZipExtension_ShouldSelectZip() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.setFileNamePattern("logs/archive-%d{yyyy-MM-dd}.zip");
        policy.invokeDetermineCompressionMode();

        assertEquals("Pattern ending with .zip must select ZIP compression",
                CompressionMode.ZIP, policy.getCompressionMode());
    }

    @Test
    public void determineCompressionMode_NoExtension_ShouldSelectNone() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.invokeDetermineCompressionMode();

        assertEquals("Pattern without .gz or .zip must select NONE compression",
                CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test(expected = NullPointerException.class)
    public void determineCompressionMode_NullPattern_ShouldThrowNPE() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        // setFileNamePattern(null) will store a null reference
        policy.setFileNamePattern(null);
        // The protected method will call endsWith on a null reference and throw NPE
        policy.invokeDetermineCompressionMode();
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for LifeCycle methods (start / stop / isStarted)               */
    /* --------------------------------------------------------------------- */

    @Test
    public void start_ShouldMarkPolicyAsStarted() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        assertFalse("Initially the policy must not be started", policy.isStarted());

        policy.start();
        assertTrue("After start() the policy must be marked as started", policy.isStarted());
    }

    @Test
    public void stop_ShouldMarkPolicyAsStopped() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.start(); // ensure it is started first
        policy.stop();
        assertFalse("After stop() the policy must be marked as not started", policy.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for parent handling (setParent, isParentPrudent, getParentsRawFileProperty) */
    /* --------------------------------------------------------------------- */

    @Test
    public void setParent_And_IsParentPrudent_ShouldReflectAppenderState() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();

        FileAppender<Object> appender = createFileAppender("target/test.log", false);
        policy.setParent(appender);
        assertFalse("Prudent flag is false by default", policy.isParentPrudent());

        // Change the underlying appender's prudent flag and verify the policy sees the change
        appender.setPrudent(true);
        assertTrue("Policy must reflect the updated prudent flag of its parent", policy.isParentPrudent());
    }

    @Test
    public void getParentsRawFileProperty_ShouldReturnAppenderRawFileProperty() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();

        String filePath = "target/parentRaw.log";
        FileAppender<Object> appender = createFileAppender(filePath, false);
        policy.setParent(appender);

        // rawFileProperty() returns the file name set via setFile()
        assertEquals("rawFileProperty must match the file set on the parent appender",
                filePath, policy.getParentsRawFileProperty());
    }

    @Test(expected = NullPointerException.class)
    public void isParentPrudent_WithoutParent_ShouldThrowNPE() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        // No parent set – calling isParentPrudent() must result in NPE as per implementation
        policy.isParentPrudent();
    }

    @Test(expected = NullPointerException.class)
    public void getParentsRawFileProperty_WithoutParent_ShouldThrowNPE() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        // No parent set – calling getParentsRawFileProperty() must result in NPE
        policy.getParentsRawFileProperty();
    }
}
