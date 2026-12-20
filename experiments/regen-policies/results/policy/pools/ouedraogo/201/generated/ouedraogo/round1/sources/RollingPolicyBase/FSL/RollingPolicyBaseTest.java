package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingPolicyBaseTest {

    /**
     * Minimal concrete subclass that simply exposes the protected methods we want
     * to test.  The abstract {@link RollingPolicy} methods are given no‑op
     * implementations because they are irrelevant for the unit tests.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        /** expose {@code determineCompressionMode()} for testing */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        /** expose {@code adjustCompressionModeAndFileNamePatternStrIfNecessary()} for testing */
        void invokeAdjustCompressionModeAndFileNamePatternStrIfNecessary() {
            super.adjustCompressionModeAndFileNamePatternStrIfNecessary();
        }
    }

    /* -------------------------------------------------------------
     *  Tests for determineCompressionMode()
     * ------------------------------------------------------------- */

    @Test
    public void testDetermineCompressionMode_GzSuffix() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logs/app.log.gz");
        rp.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, rp.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_ZipSuffix() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logs/app.log.zip");
        rp.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, rp.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_XzSuffix() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logs/app.log.xz");
        rp.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.XZ, rp.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_NoSuffix() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logs/app.log");
        rp.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, rp.getCompressionMode());
    }

    /* -------------------------------------------------------------
     *  Tests for adjustCompressionModeAndFileNamePatternStrIfNecessary()
     * ------------------------------------------------------------- */

    @Test
    public void testAdjustCompressionMode_XzLibraryMissing_FallbackToGz() {
        TestRollingPolicy rp = new TestRollingPolicy();

        // Prepare a pattern that ends with .xz and force the compression mode to XZ
        rp.setFileNamePattern("logs/app.log.xz");
        rp.invokeDetermineCompressionMode(); // sets mode to XZ
        assertEquals(CompressionMode.XZ, rp.getCompressionMode());

        // The XZ library is *not* present in the execution environment of the tests.
        // Therefore the method should fall back to GZ and replace the suffix.
        rp.invokeAdjustCompressionModeAndFileNamePatternStrIfNecessary();

        assertEquals(CompressionMode.GZ, rp.getCompressionMode());
        assertTrue(rp.getFileNamePattern().endsWith(CompressionMode.GZ_SUFFIX));
        assertFalse(rp.getFileNamePattern().endsWith(CompressionMode.XZ_SUFFIX));
    }

    @Test
    public void testAdjustCompressionMode_NotXZ_NoChange() {
        TestRollingPolicy rp = new TestRollingPolicy();

        rp.setFileNamePattern("logs/app.log.gz");
        rp.invokeDetermineCompressionMode(); // sets mode to GZ
        rp.invokeAdjustCompressionModeAndFileNamePatternStrIfNecessary();

        // Mode stays GZ and pattern is untouched
        assertEquals(CompressionMode.GZ, rp.getCompressionMode());
        assertEquals("logs/app.log.gz", rp.getFileNamePattern());
    }

    /* -------------------------------------------------------------
     *  Tests for simple getters / setters
     * ------------------------------------------------------------- */

    @Test
    public void testFileNamePatternGetterSetter() {
        TestRollingPolicy rp = new TestRollingPolicy();
        String pattern = "some/dir/%d{yyyy-MM-dd}.log";
        rp.setFileNamePattern(pattern);
        assertEquals(pattern, rp.getFileNamePattern());
    }

    @Test
    public void testCompressionModeGetter() {
        TestRollingPolicy rp = new TestRollingPolicy();
        // default is NONE
        assertEquals(CompressionMode.NONE, rp.getCompressionMode());

        rp.setFileNamePattern("a/b/c.zip");
        rp.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, rp.getCompressionMode());
    }

    @Test
    public void testStartStopIsStarted() {
        TestRollingPolicy rp = new TestRollingPolicy();

        assertFalse(rp.isStarted());

        rp.start();
        assertTrue(rp.isStarted());

        rp.stop();
        assertFalse(rp.isStarted());
    }

    /* -------------------------------------------------------------
     *  Tests for parent handling
     * ------------------------------------------------------------- */

    @Test
    public void testParentPrudentFlagPropagation() {
        TestRollingPolicy rp = new TestRollingPolicy();

        FileAppender<Object> appender = new FileAppender<>();
        // The default prudent flag is false; we turn it on explicitly.
        appender.setPrudent(true);
        rp.setParent(appender);

        assertTrue(rp.isParentPrudent());
    }

    @Test
    public void testGetParentsRawFileProperty() {
        TestRollingPolicy rp = new TestRollingPolicy();

        FileAppender<Object> appender = new FileAppender<>();
        // Set a file name – the rawFileProperty() returns the same value.
        appender.setFile("target/test.log");
        rp.setParent(appender);

        assertEquals("target/test.log", rp.getParentsRawFileProperty());
    }
}
