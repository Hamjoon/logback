package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class RollingPolicyBaseTest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate the abstract class and exercise its protected logic.
     */
    private static class SimpleRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    /**
     * Helper that invokes the protected {@code determineCompressionMode()} method
     * via reflection.
     */
    private void invokeDetermineCompressionMode(RollingPolicyBase rp) throws Exception {
        Method m = RollingPolicyBase.class.getDeclaredMethod("determineCompressionMode");
        m.setAccessible(true);
        m.invoke(rp);
    }

    /* --------------------------------------------------------------
     *  Tests for compression mode detection
     * -------------------------------------------------------------- */

    @Test
    public void compressionModeDetectedAsGz() throws Exception {
        SimpleRollingPolicy rp = new SimpleRollingPolicy();
        rp.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.gz"); // ends with .gz
        invokeDetermineCompressionMode(rp);
        assertEquals(CompressionMode.GZ, rp.getCompressionMode());
    }

    @Test
    public void compressionModeDetectedAsZip() throws Exception {
        SimpleRollingPolicy rp = new SimpleRollingPolicy();
        rp.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.zip"); // ends with .zip
        invokeDetermineCompressionMode(rp);
        assertEquals(CompressionMode.ZIP, rp.getCompressionMode());
    }

    @Test
    public void compressionModeDetectedAsNoneWhenNoSuffix() throws Exception {
        SimpleRollingPolicy rp = new SimpleRollingPolicy();
        rp.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log"); // no compression suffix
        invokeDetermineCompressionMode(rp);
        assertEquals(CompressionMode.NONE, rp.getCompressionMode());
    }

    @Test
    public void compressionModeFallsBackToNoneWhenPatternIsEmpty() throws Exception {
        SimpleRollingPolicy rp = new SimpleRollingPolicy();
        rp.setFileNamePattern(""); // empty string
        invokeDetermineCompressionMode(rp);
        assertEquals(CompressionMode.NONE, rp.getCompressionMode());
    }

    /* --------------------------------------------------------------
     *  Tests for file name pattern getters / setters
     * -------------------------------------------------------------- */

    @Test
    public void fileNamePatternSetterGetterWork() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy();
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        rp.setFileNamePattern(pattern);
        assertEquals(pattern, rp.getFileNamePattern());
    }

    /* --------------------------------------------------------------
     *  Tests for LifeCycle behaviour (start / stop / isStarted)
     * -------------------------------------------------------------- */

    @Test
    public void startSetsStartedFlag() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy();
        assertFalse(rp.isStarted());
        rp.start();
        assertTrue(rp.isStarted());
    }

    @Test
    public void stopClearsStartedFlag() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy();
        rp.start();
        assertTrue(rp.isStarted());
        rp.stop();
        assertFalse(rp.isStarted());
    }

    /* --------------------------------------------------------------
     *  Tests for parent handling (prudent flag & raw file property)
     * -------------------------------------------------------------- */

    @Test
    public void parentPrudentFlagIsPropagated() {
        // Build a real FileAppender – use ContextBase which is the standard implementation
        ContextBase context = new ContextBase();
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile("target/test.log");
        appender.setPrudent(true);
        appender.start();

        SimpleRollingPolicy rp = new SimpleRollingPolicy();
        rp.setParent(appender);

        // The rolling policy should report the same prudent flag as the parent
        assertTrue(rp.isParentPrudent());

        // Change the flag on the parent and verify the rolling policy sees the change
        appender.setPrudent(false);
        assertFalse(rp.isParentPrudent());

        appender.stop();
    }

    @Test
    public void parentRawFilePropertyIsReturned() {
        ContextBase context = new ContextBase();
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile("target/rawFile.log");
        appender.start();

        SimpleRollingPolicy rp = new SimpleRollingPolicy();
        rp.setParent(appender);

        String expected = appender.rawFileProperty();
        String actual = rp.getParentsRawFileProperty();

        assertEquals(expected, actual);

        appender.stop();
    }

    /* --------------------------------------------------------------
     *  Defensive test – calling isParentPrudent before a parent is set
     * -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void isParentPrudentThrowsWhenParentNotSet() {
        SimpleRollingPolicy rp = new SimpleRollingPolicy();
        // No parent set – should raise NPE because the implementation dereferences parent
        rp.isParentPrudent();
    }
}
