package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingPolicyBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link RollingPolicyBase}
     * so that we can exercise its protected and public behaviour.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public void rollover() throws RolloverFailure {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        /** expose the protected method for the test suite */
        void invokeDetermineCompressionMode() {
            determineCompressionMode();
        }
    }

    @Test
    public void testFileNamePatternGetterSetter() {
        TestRollingPolicy rp = new TestRollingPolicy();
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        rp.setFileNamePattern(pattern);
        assertEquals("The getter must return the exact string set via the setter",
                pattern, rp.getFileNamePattern());
    }

    @Test
    public void testDetermineCompressionModeGz() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("mylogfile.gz");
        rp.invokeDetermineCompressionMode();
        assertEquals("Pattern ending with .gz must select GZ compression",
                CompressionMode.GZ, rp.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionModeZip() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("archive-2022.zip");
        rp.invokeDetermineCompressionMode();
        assertEquals("Pattern ending with .zip must select ZIP compression",
                CompressionMode.ZIP, rp.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionModeNone() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("plain-log.txt");
        rp.invokeDetermineCompressionMode();
        assertEquals("Any pattern not ending with .gz or .zip must result in NO compression",
                CompressionMode.NONE, rp.getCompressionMode());
    }

    @Test
    public void testLifecycleStartStop() {
        TestRollingPolicy rp = new TestRollingPolicy();
        assertFalse("Initially the policy must not be started", rp.isStarted());

        rp.start();
        assertTrue("After start() the policy must report started", rp.isStarted());

        rp.stop();
        assertFalse("After stop() the policy must report not started", rp.isStarted());
    }

    @Test
    public void testParentPrudentFlagAndRawFileProperty() {
        // Create a real FileAppender (no need for a full context – the methods we use
        // do not depend on it).
        FileAppender<Object> appender = new FileAppender<>();

        // Verify behaviour when the parent is *prudent*.
        appender.setPrudent(true);
        TestRollingPolicy rpPrudent = new TestRollingPolicy();
        rpPrudent.setParent(appender);
        assertTrue("isParentPrudent() must reflect the parent's prudent flag", rpPrudent.isParentPrudent());
        assertEquals("getParentsRawFileProperty() must delegate to the parent",
                appender.rawFileProperty(), rpPrudent.getParentsRawFileProperty());

        // Verify behaviour when the parent is *not* prudent.
        appender.setPrudent(false);
        TestRollingPolicy rpNonPrudent = new TestRollingPolicy();
        rpNonPrudent.setParent(appender);
        assertFalse("isParentPrudent() must reflect the parent's prudent flag when false",
                rpNonPrudent.isParentPrudent());
        assertEquals("rawFileProperty() must still be delegated correctly",
                appender.rawFileProperty(), rpNonPrudent.getParentsRawFileProperty());
    }
}
