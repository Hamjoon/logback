package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class RollingPolicyBaseTest {

    /** 
     * Minimal concrete implementation of the abstract {@link RollingPolicyBase}
     * so that we can instantiate it and exercise its protected behaviour.
     */
    private static class ConcreteRollingPolicy extends RollingPolicyBase {

        @Override
        public void rollover() {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return null; // not needed for the tests
        }

        /** expose the protected {@code determineCompressionMode} for testing */
        void invokeDetermineCompressionMode() {
            determineCompressionMode();
        }
    }

    private ConcreteRollingPolicy policy;

    @Before
    public void setUp() {
        policy = new ConcreteRollingPolicy();
    }

    /**--------------------------------------------------------------------
     *  Public method list (extracted from the source)
     *--------------------------------------------------------------------*
     * void setFileNamePattern(String fnp)
     * String getFileNamePattern()
     * CompressionMode getCompressionMode()
     * boolean isStarted()
     * void start()
     * void stop()
     * void setParent(FileAppender<?> appender)
     * boolean isParentPrudent()
     * String getParentsRawFileProperty()
     *--------------------------------------------------------------------*/

    // --------------------------------------------------------------------
    // Basic behaviour tests
    // --------------------------------------------------------------------
    @Test
    public void testSetAndGetFileNamePattern() {
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
        assertEquals(pattern, policy.getFileNamePattern());
    }

    @Test
    public void testDefaultCompressionModeIsNone() {
        // before any determination the default should be NONE
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testStartAndStopToggleStartedFlag() {
        assertFalse(policy.isStarted());
        policy.start();
        assertTrue(policy.isStarted());
        policy.stop();
        assertFalse(policy.isStarted());
    }

    // --------------------------------------------------------------------
    // Compression mode determination tests (protected method exercised via subclass)
    // --------------------------------------------------------------------
    @Test
    public void testDetermineCompressionModeGz() {
        policy.setFileNamePattern("archive/log-%d{yyyy-MM-dd}.log.gz");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionModeZip() {
        policy.setFileNamePattern("archive/log-%d{yyyy-MM-dd}.log.zip");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionModeNoneWhenNoExtension() {
        policy.setFileNamePattern("archive/log-%d{yyyy-MM-dd}.log");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionModeNoneWhenEmptyString() {
        policy.setFileNamePattern("");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test(expected = NullPointerException.class)
    public void testDetermineCompressionModeThrowsNPEWhenPatternIsNull() {
        policy.setFileNamePattern(null);
        // This should raise NPE because endsWith is invoked on a null reference
        policy.invokeDetermineCompressionMode();
    }

    // --------------------------------------------------------------------
    // Parent related tests
    // --------------------------------------------------------------------
    private FileAppender<Object> createFileAppender(boolean prudent) {
        FileAppender<Object> appender = new FileAppender<>();
        // The FileAppender needs a Context; we can give it a minimal stub.
        appender.setContext(new ContextAwareBase() {}.getContext()); // returns null but is acceptable for these calls
        appender.setPrudent(prudent);
        // Setting a file ensures rawFileProperty() has a sensible value
        appender.setFile("dummy.log");
        return appender;
    }

    @Test
    public void testSetParentAndIsParentPrudentTrue() {
        FileAppender<Object> appender = createFileAppender(true);
        policy.setParent(appender);
        assertTrue(policy.isParentPrudent());
    }

    @Test
    public void testSetParentAndIsParentPrudentFalse() {
        FileAppender<Object> appender = createFileAppender(false);
        policy.setParent(appender);
        assertFalse(policy.isParentPrudent());
    }

    @Test
    public void testGetParentsRawFilePropertyMatchesAppender() {
        FileAppender<Object> appender = createFileAppender(false);
        policy.setParent(appender);
        assertEquals(appender.rawFileProperty(), policy.getParentsRawFileProperty());
    }

    @Test(expected = NullPointerException.class)
    public void testIsParentPrudentThrowsWhenParentNotSet() {
        // No parent assigned – isParentPrudent should NPE
        policy.isParentPrudent();
    }

    @Test(expected = NullPointerException.class)
    public void testGetParentsRawFilePropertyThrowsWhenParentNotSet() {
        // No parent assigned – getParentsRawFileProperty should NPE
        policy.getParentsRawFileProperty();
    }
}
