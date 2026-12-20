package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingPolicyBaseTest {

    /** 
     * Minimal concrete implementation of the abstract RollingPolicyBase so that we can
     * instantiate it and expose the protected {@code determineCompressionMode()} method.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        /** expose the protected method for test purposes */
        void invokeDetermineCompressionMode() {
            determineCompressionMode();
        }
    }

    private TestRollingPolicy policy;

    @Before
    public void setUp() {
        policy = new TestRollingPolicy();
    }

    // -------------------------------------------------------------------------
    //  Public getters / setters
    // -------------------------------------------------------------------------

    @Test
    public void testSetAndGetFileNamePattern() {
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(pattern);
        assertEquals(pattern, policy.getFileNamePattern());
    }

    @Test
    public void testGetCompressionMode_DefaultIsNone() {
        // No pattern set yet – default should be NONE
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    // -------------------------------------------------------------------------
    //  Compression mode detection (protected method exercised via subclass)
    // -------------------------------------------------------------------------

    @Test
    public void testDetermineCompressionMode_Gz() {
        policy.setFileNamePattern("mylog-%d{yyyy-MM-dd}.log.gz");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_Zip() {
        policy.setFileNamePattern("archive-%d{yyyy-MM-dd}.log.zip");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_None() {
        policy.setFileNamePattern("plain-log-%d{yyyy-MM-dd}.log");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_CaseSensitive() {
        // ".GZ" should NOT be recognised because endsWith is case‑sensitive
        policy.setFileNamePattern("upper-case.gz".toUpperCase()); // becomes "UPPER-CASE.GZ"
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test(expected = NullPointerException.class)
    public void testDetermineCompressionMode_NullPatternThrowsNPE() {
        policy.setFileNamePattern(null);
        // The protected method will call endsWith on a null reference → NPE
        policy.invokeDetermineCompressionMode();
    }

    // -------------------------------------------------------------------------
    //  Life‑cycle (start / stop)
    // -------------------------------------------------------------------------

    @Test
    public void testStartSetsStartedTrue() {
        assertFalse(policy.isStarted());
        policy.start();
        assertTrue(policy.isStarted());
    }

    @Test
    public void testStopSetsStartedFalse() {
        policy.start();
        assertTrue(policy.isStarted());
        policy.stop();
        assertFalse(policy.isStarted());
    }

    // -------------------------------------------------------------------------
    //  Parent handling
    // -------------------------------------------------------------------------

    @Test
    public void testIsParentPrudent_True() {
        FileAppender<Object> appender = new FileAppender<>();
        appender.setPrudent(true);
        policy.setParent(appender);
        assertTrue(policy.isParentPrudent());
    }

    @Test
    public void testIsParentPrudent_False() {
        FileAppender<Object> appender = new FileAppender<>();
        appender.setPrudent(false);
        policy.setParent(appender);
        assertFalse(policy.isParentPrudent());
    }

    @Test
    public void testGetParentsRawFileProperty_NotNull() {
        FileAppender<Object> appender = new FileAppender<>();
        // Assign a file so that rawFileProperty has a meaningful value
        appender.setFile("test.log");
        policy.setParent(appender);
        String rawProp = policy.getParentsRawFileProperty();
        assertNotNull("rawFileProperty should not be null after parent is set", rawProp);
    }

    @Test(expected = NullPointerException.class)
    public void testIsParentPrudent_NoParentThrowsNPE() {
        // Calling before a parent is set should result in NPE (parent is null)
        policy.isParentPrudent();
    }

    @Test(expected = NullPointerException.class)
    public void testGetParentsRawFileProperty_NoParentThrowsNPE() {
        policy.getParentsRawFileProperty();
    }
}
