package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link RollingPolicyBase}
     * used only for testing the protected and public behaviour of the base class.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op for tests
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        /** Expose the protected {@code determineCompressionMode} for testing. */
        public void invokeDetermineCompressionMode() {
            determineCompressionMode();
        }
    }

    /* ---------------------------------------------------------------
     *  Tests for file‑name‑pattern handling and compression mode logic
     * --------------------------------------------------------------- */

    @Test
    public void defaultCompressionModeIsNone() {
        TestRollingPolicy rp = new TestRollingPolicy();
        // before any pattern is set the mode must be the default NONE
        assertEquals(CompressionMode.NONE, rp.getCompressionMode());
    }

    @Test
    public void setAndGetFileNamePattern() {
        TestRollingPolicy rp = new TestRollingPolicy();
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        rp.setFileNamePattern(pattern);
        assertEquals(pattern, rp.getFileNamePattern());
    }

    @Test
    public void determineCompressionMode_NoneWhenNoExtension() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        rp.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, rp.getCompressionMode());
    }

    @Test
    public void determineCompressionMode_GzWhenEndsWithGz() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        rp.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, rp.getCompressionMode());
    }

    @Test
    public void determineCompressionMode_ZipWhenEndsWithZip() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.zip");
        rp.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, rp.getCompressionMode());
    }

    @Test(expected = NullPointerException.class)
    public void determineCompressionMode_ThrowsNPEWhenPatternIsNull() {
        TestRollingPolicy rp = new TestRollingPolicy();
        // deliberately set a null pattern – the protected method will NPE
        rp.setFileNamePattern(null);
        rp.invokeDetermineCompressionMode();
    }

    /* ---------------------------------------------------------------
     *  Lifecycle tests (start / stop / isStarted)
     * --------------------------------------------------------------- */

    @Test
    public void startSetsStartedTrue() {
        TestRollingPolicy rp = new TestRollingPolicy();
        assertFalse(rp.isStarted());
        rp.start();
        assertTrue(rp.isStarted());
    }

    @Test
    public void stopResetsStartedFlag() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.start();
        assertTrue(rp.isStarted());
        rp.stop();
        assertFalse(rp.isStarted());
    }

    /* ---------------------------------------------------------------
     *  Parent appender interaction tests
     * --------------------------------------------------------------- */

    @Test
    public void setParent_AllowsAccessToParentProperties() {
        // create a real FileAppender – we do not write any file, only use its API
        FileAppender<String> parent = new FileAppender<>();
        parent.setFile("target/test-parent.log");   // any path, file is not created
        parent.start();                            // required before querying properties

        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setParent(parent);

        // by default the appender is not prudent
        assertFalse(rp.isParentPrudent());

        // rawFileProperty should be delegated unchanged
        assertEquals(parent.rawFileProperty(), rp.getParentsRawFileProperty());

        // switch to prudent mode and verify the delegation reflects it
        parent.setPrudent(true);
        assertTrue(rp.isParentPrudent());
    }

    @Test
    public void parentPrudentFlagReflectsChangesAfterSettingParent() {
        FileAppender<String> parent = new FileAppender<>();
        parent.setFile("target/prudent-test.log");
        parent.start();

        TestRollingPolicy rp = new TestRollingPolicy();
        // initially not prudent
        assertFalse(parent.isPrudent());

        // change prudent flag BEFORE setting the parent
        parent.setPrudent(true);
        rp.setParent(parent);
        assertTrue(rp.isParentPrudent());

        // change flag AFTER setting the parent and verify dynamic view
        parent.setPrudent(false);
        assertFalse(rp.isParentPrudent());
    }

    /* ---------------------------------------------------------------
     *  Miscellaneous sanity checks
     * --------------------------------------------------------------- */

    @Test
    public void multipleStartStopCyclesMaintainCorrectState() {
        TestRollingPolicy rp = new TestRollingPolicy();
        for (int i = 0; i < 3; i++) {
            rp.start();
            assertTrue(rp.isStarted());
            rp.stop();
            assertFalse(rp.isStarted());
        }
    }
}
