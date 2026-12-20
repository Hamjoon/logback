package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RollingPolicyBaseTest {

    /**
     * Minimal concrete subclass of {@link RollingPolicyBase} exposing the
     * protected methods that need to be tested.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // expose protected methods for testing
        public void determineCompressionModePublic() {
            determineCompressionMode();
        }

        public void adjustCompressionModeAndFileNamePatternStrIfNecessaryPublic() {
            adjustCompressionModeAndFileNamePatternStrIfNecessary();
        }

        public String replaceSuffixPublic(String input, String existing, String replacement) {
            // use reflection to call the private method
            try {
                java.lang.reflect.Method m = RollingPolicyBase.class
                        .getDeclaredMethod("replaceSuffix", String.class, String.class, String.class);
                m.setAccessible(true);
                return (String) m.invoke(this, input, existing, replacement);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // abstract methods from RollingPolicy
        @Override
        public void rollover() {
            // no‑op for test
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    /* ----------------------------------------------------------------------
     *  1.  Public getter / setter tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetFileNamePattern() {
        TestRollingPolicy rp = new TestRollingPolicy();
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        rp.setFileNamePattern(pattern);
        assertEquals(pattern, rp.getFileNamePattern());
    }

    @Test
    public void testGetCompressionModeDefault() {
        TestRollingPolicy rp = new TestRollingPolicy();
        // default is NONE
        assertEquals(CompressionMode.NONE, rp.getCompressionMode());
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

    /* ----------------------------------------------------------------------
     *  2.  Compression mode determination
     * ---------------------------------------------------------------------- */

    @Test
    public void testDetermineCompressionModeGz() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logfile-%d{yyyy-MM-dd}.log.gz");
        rp.determineCompressionModePublic();
        assertEquals(CompressionMode.GZ, rp.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionModeZip() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logfile-%d{yyyy-MM-dd}.log.zip");
        rp.determineCompressionModePublic();
        assertEquals(CompressionMode.ZIP, rp.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionModeXz() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logfile-%d{yyyy-MM-dd}.log.xz");
        rp.determineCompressionModePublic();
        assertEquals(CompressionMode.XZ, rp.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionModeNone() {
        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setFileNamePattern("logfile-%d{yyyy-MM-dd}.log");
        rp.determineCompressionModePublic();
        assertEquals(CompressionMode.NONE, rp.getCompressionMode());
    }

    /* ----------------------------------------------------------------------
     *  3.  replaceSuffix (private) – exercised via reflection
     * ---------------------------------------------------------------------- */

    @Test
    public void testReplaceSuffixSuccess() {
        TestRollingPolicy rp = new TestRollingPolicy();
        String result = rp.replaceSuffixPublic("file.log.gz", CompressionMode.GZ_SUFFIX, CompressionMode.ZIP_SUFFIX);
        assertEquals("file.log.zip", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReplaceSuffixFailure() {
        TestRollingPolicy rp = new TestRollingPolicy();
        // input does NOT end with the supplied existing suffix → IllegalArgumentException
        rp.replaceSuffixPublic("file.log.gz", CompressionMode.XZ_SUFFIX, CompressionMode.GZ_SUFFIX);
    }

    /* ----------------------------------------------------------------------
     *  4.  adjustCompressionModeAndFileNamePatternStrIfNecessary
     * ---------------------------------------------------------------------- */

    @Test
    public void testAdjustCompressionModeWhenXZLibraryMissing() throws Exception {
        TestRollingPolicy rp = new TestRollingPolicy();

        // force the internal state to XZ compression
        rp.compressionMode = CompressionMode.XZ;
        rp.fileNamePatternStr = "logfile-%d{yyyy-MM-dd}.log.xz";

        rp.adjustCompressionModeAndFileNamePatternStrIfNecessaryPublic();

        // If the XZ library is NOT on the classpath (the usual case), the policy
        // must fall back to GZ and the suffix must be changed.
        if (rp.compressionMode == CompressionMode.GZ) {
            assertThat(rp.fileNamePatternStr, endsWith(CompressionMode.GZ_SUFFIX));
        } else {
            // If the library *is* present, the mode stays XZ and the suffix stays .xz
            assertEquals(CompressionMode.XZ, rp.compressionMode);
            assertThat(rp.fileNamePatternStr, endsWith(CompressionMode.XZ_SUFFIX));
        }
    }

    /* ----------------------------------------------------------------------
     *  5.  Parent handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testParentPrudentFlagAndRawFileProperty() {
        // create a FileAppender and configure it
        FileAppender<Object> appender = new FileAppender<>();
        appender.setPrudent(true); // set prudent mode

        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setParent(appender);

        // isParentPrudent should delegate to the appender
        assertTrue(rp.isParentPrudent());

        // raw file property should be delegated unchanged
        assertEquals(appender.rawFileProperty(), rp.getParentsRawFileProperty());
    }

    @Test
    public void testParentNonPrudent() {
        FileAppender<Object> appender = new FileAppender<>();
        appender.setPrudent(false);

        TestRollingPolicy rp = new TestRollingPolicy();
        rp.setParent(appender);

        assertFalse(rp.isParentPrudent());
        assertEquals(appender.rawFileProperty(), rp.getParentsRawFileProperty());
    }
}
