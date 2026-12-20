package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RollingPolicyBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>compression mode detection (gz, zip, xz, none)</li>
 *   <li>fallback handling when XZ library is unavailable</li>
 *   <li>setter / getter for the file name pattern string</li>
 *   <li>LifeCycle behaviour (start / stop / isStarted)</li>
 *   <li>parent‑related helpers (isParentPrudent, getParentsRawFileProperty)</li>
 *   <li>error path of the private {@code replaceSuffix} helper</li>
 * </ul>
 *
 * No external mocking frameworks are used – a concrete test subclass of the
 * abstract {@link RollingPolicyBase} is created locally, and real
 * {@link FileAppender} instances are employed.
 */
public class RollingPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract RollingPolicyBase.
     * Only the abstract methods required by the interface are stubbed.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op – not needed for the tests
        }

        @Override
        public String getActiveFileName() {
            return null; // not used in the current test suite
        }
    }

    private TestRollingPolicy policy;

    @Before
    public void setUp() {
        policy = new TestRollingPolicy();
        // provide a simple context – ContextBase is a concrete implementation
        // shipped with logback‑core and does not require any special setup.
        policy.setContext(new ContextBase());
    }

    /* --------------------------------------------------------------------- */
    /*  Helper to invoke protected / private methods via reflection          */
    private static Object invoke(Method m, Object target, Object... args) {
        try {
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for determineCompressionMode()                                 */
    @Test
    public void testDetermineCompressionMode_Gz() throws Exception {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.gz");
        Method m = RollingPolicyBase.class.getDeclaredMethod("determineCompressionMode");
        invoke(m, policy);
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_Zip() throws Exception {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.zip");
        Method m = RollingPolicyBase.class.getDeclaredMethod("determineCompressionMode");
        invoke(m, policy);
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_Xz() throws Exception {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.xz");
        Method m = RollingPolicyBase.class.getDeclaredMethod("determineCompressionMode");
        invoke(m, policy);
        assertEquals(CompressionMode.XZ, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_None() throws Exception {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        Method m = RollingPolicyBase.class.getDeclaredMethod("determineCompressionMode");
        invoke(m, policy);
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for adjustCompressionModeAndFileNamePatternStrIfNecessary()   */
    @Test
    public void testAdjustCompressionMode_XzLibraryMissingFallback() throws Exception {
        // Force XZ mode
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.xz");
        Method detect = RollingPolicyBase.class.getDeclaredMethod("determineCompressionMode");
        invoke(detect, policy);
        assertEquals(CompressionMode.XZ, policy.getCompressionMode());

        // Adjust – will fallback to GZ if XZ library is not on the classpath.
        Method adjust = RollingPolicyBase.class.getDeclaredMethod(
                "adjustCompressionModeAndFileNamePatternStrIfNecessary");
        invoke(adjust, policy);

        CompressionMode resultingMode = policy.getCompressionMode();
        String pattern = policy.getFileNamePattern();

        // Two acceptable outcomes:
        //   1) XZ library present → mode stays XZ and pattern unchanged
        //   2) Library absent   → mode becomes GZ and suffix is replaced
        if (resultingMode == CompressionMode.XZ) {
            assertTrue("Pattern should still end with .xz when XZ is available",
                    pattern.endsWith(CompressionMode.XZ_SUFFIX));
        } else {
            assertEquals("When XZ is unavailable the mode must fall back to GZ",
                    CompressionMode.GZ, resultingMode);
            assertTrue("Pattern suffix must be replaced with .gz",
                    pattern.endsWith(CompressionMode.GZ_SUFFIX));
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Simple getters / setters                                            */
    @Test
    public void testSetAndGetFileNamePattern() {
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
        assertEquals(pattern, policy.getFileNamePattern());
    }

    @Test
    public void testGetCompressionMode_DefaultIsNone() {
        // The field is initialised to NONE; no call to determineCompressionMode yet.
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    /* --------------------------------------------------------------------- */
    /*  LifeCycle methods                                                    */
    @Test
    public void testStartStopIsStarted() {
        assertFalse(policy.isStarted());
        policy.start();
        assertTrue(policy.isStarted());
        policy.stop();
        assertFalse(policy.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  Parent handling methods                                              */
    @Test
    public void testParentPrudentAndRawFileProperty() {
        // Prepare a real FileAppender; it needs a context.
        FileAppender<String> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile("target/parent.log");
        appender.setPrudent(true);   // enable prudent mode
        appender.start();

        // Attach the appender to the policy.
        policy.setParent(appender);

        // Verify the delegating helpers.
        assertTrue("Policy should report parent is prudent", policy.isParentPrudent());
        assertEquals("rawFileProperty must be forwarded unchanged",
                appender.rawFileProperty(), policy.getParentsRawFileProperty());

        // Clean up
        appender.stop();
    }

    /* --------------------------------------------------------------------- */
    /*  Private helper replaceSuffix – exercised via reflection               */
    @Test
    public void testReplaceSuffix_Success() throws Exception {
        Method replace = RollingPolicyBase.class.getDeclaredMethod(
                "replaceSuffix", String.class, String.class, String.class);
        String result = (String) invoke(replace, policy,
                "myfile.log.gz", CompressionMode.GZ_SUFFIX, CompressionMode.ZIP_SUFFIX);
        assertEquals("myfile.log.zip", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReplaceSuffix_FailureWhenSuffixDoesNotMatch() throws Exception {
        Method replace = RollingPolicyBase.class.getDeclaredMethod(
                "replaceSuffix", String.class, String.class, String.class);
        // The input does NOT end with the supplied existing suffix → should throw.
        invoke(replace, policy,
                "myfile.log.gz", CompressionMode.ZIP_SUFFIX, CompressionMode.GZ_SUFFIX);
    }
}
