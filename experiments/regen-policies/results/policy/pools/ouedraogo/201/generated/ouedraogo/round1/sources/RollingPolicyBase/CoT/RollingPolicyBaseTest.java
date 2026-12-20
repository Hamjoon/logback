package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RollingPolicyBase}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Public getters / setters</li>
 *   <li>Lifecycle methods (start / stop)</li>
 *   <li>Parent handling (prudent flag & raw file property)</li>
 *   <li>Compression mode detection (determineCompressionMode)</li>
 *   <li>Compression‑mode fallback when XZ library is missing (adjustCompressionModeAndFileNamePatternStrIfNecessary)</li>
 *   <li>Private suffix‑replacement logic (replaceSuffix) – exercised via reflection.</li>
 *   <li>Edge‑case handling such as null pattern strings.</li>
 * </ul>
 */
public class RollingPolicyBaseTest {

    /**
     * Minimal concrete subclass of the abstract {@link RollingPolicyBase}
     * exposing the protected methods that need to be tested.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        // --------------------------------------------------------------------
        // Abstract methods from RollingPolicy – simple no‑op implementations
        // --------------------------------------------------------------------
        @Override
        public void rollover() {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        // --------------------------------------------------------------------
        // Public wrappers for protected methods so they can be invoked from tests
        // --------------------------------------------------------------------
        public void invokeDetermineCompressionMode() {
            determineCompressionMode();
        }

        public void invokeAdjustCompressionModeAndFileNamePatternStrIfNecessary() {
            adjustCompressionModeAndFileNamePatternStrIfNecessary();
        }
    }

    /**
     * Helper to create a {@link TestRollingPolicy} instance with a fresh
     * {@link Context}. The {@link ContextAwareBase} super‑class requires a
     * context for status handling; a simple {@link ContextBase} is sufficient.
     */
    private TestRollingPolicy createPolicy() {
        TestRollingPolicy policy = new TestRollingPolicy();
        Context ctx = new ContextBase();
        policy.setContext(ctx);
        return policy;
    }

    // ------------------------------------------------------------------------
    // 1.  Public getters / setters
    // ------------------------------------------------------------------------
    @Test
    public void testSetAndGetFileNamePattern() {
        TestRollingPolicy policy = createPolicy();
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(pattern);
        assertEquals("Getter should return the pattern set via setter", pattern,
                policy.getFileNamePattern());
    }

    @Test
    public void testGetCompressionMode_Default() {
        TestRollingPolicy policy = createPolicy();
        // default is NONE
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testIsStarted_Lifecycle() {
        TestRollingPolicy policy = createPolicy();
        assertFalse("Initially not started", policy.isStarted());
        policy.start();
        assertTrue("After start() it should be started", policy.isStarted());
        policy.stop();
        assertFalse("After stop() it should not be started", policy.isStarted());
    }

    // ------------------------------------------------------------------------
    // 2.  Parent handling
    // ------------------------------------------------------------------------
    @Test
    public void testSetParent_AndIsParentPrudent() {
        TestRollingPolicy policy = createPolicy();

        FileAppender<Object> appender = new FileAppender<>();
        // Minimal configuration – a real file is not written during the test
        appender.setContext(policy.getContext());
        appender.setFile("dummy.log");
        appender.start();

        // By default the appender is non‑prudent
        assertFalse("Default prudent flag is false", appender.isPrudent());

        policy.setParent(appender);
        assertFalse("Policy should reflect non‑prudent parent", policy.isParentPrudent());

        // Switch to prudent mode and verify the change is visible through the policy
        appender.setPrudent(true);
        assertTrue("After setting prudent, policy should see true", policy.isParentPrudent());
    }

    @Test
    public void testGetParentsRawFileProperty() {
        TestRollingPolicy policy = createPolicy();

        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(policy.getContext());
        appender.setFile("myfile.log");
        appender.start();

        policy.setParent(appender);
        // rawFileProperty() returns the name of the configuration property that holds the file name.
        // For a FileAppender it is defined as "FILE".
        assertEquals("FILE", policy.getParentsRawFileProperty());
    }

    // ------------------------------------------------------------------------
    // 3.  Compression mode detection (determineCompressionMode)
    // ------------------------------------------------------------------------
    @Test
    public void testDetermineCompressionMode_GZ() {
        TestRollingPolicy policy = createPolicy();
        policy.setFileNamePattern("logs/app.log.gz");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_ZIP() {
        TestRollingPolicy policy = createPolicy();
        policy.setFileNamePattern("logs/app.log.zip");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_XZ() {
        TestRollingPolicy policy = createPolicy();
        policy.setFileNamePattern("logs/app.log.xz");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.XZ, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_None() {
        TestRollingPolicy policy = createPolicy();
        policy.setFileNamePattern("logs/app.log");
        policy.invokeDetermineCompressionMode();
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test(expected = NullPointerException.class)
    public void testDetermineCompressionMode_NullPattern() {
        TestRollingPolicy policy = createPolicy();
        // deliberately leave fileNamePatternStr null
        policy.invokeDetermineCompressionMode(); // should throw NPE because endsWith is invoked on null
    }

    // ------------------------------------------------------------------------
    // 4.  adjustCompressionModeAndFileNamePatternStrIfNecessary
    // ------------------------------------------------------------------------
    @Test
    public void testAdjustCompressionModeWhenXZLibraryMissing() throws Exception {
        TestRollingPolicy policy = createPolicy();

        // Simulate a situation where the pattern ends with .xz and the XZ library is *not* loadable.
        // The test environment used by the kata does not contain the XZ library, therefore the
        // fallback to GZ is expected.
        policy.setFileNamePattern("logs/app.log.xz");
        policy.invokeDetermineCompressionMode(); // sets mode to XZ
        assertEquals("Pre‑condition: mode must be XZ", CompressionMode.XZ, policy.getCompressionMode());

        // invoke the adjustment logic
        policy.invokeAdjustCompressionModeAndFileNamePatternStrIfNecessary();

        // After adjustment we expect GZ mode and the suffix to be replaced.
        assertEquals("When XZ library is missing we fall back to GZ",
                CompressionMode.GZ, policy.getCompressionMode());
        assertTrue("Pattern suffix must be replaced with .gz",
                policy.getFileNamePattern().endsWith(CompressionMode.GZ_SUFFIX));
    }

    // ------------------------------------------------------------------------
    // 5.  Private replaceSuffix – exercised via reflection
    // ------------------------------------------------------------------------
    @Test
    public void testReplaceSuffix_Valid() throws Exception {
        TestRollingPolicy policy = createPolicy();

        // Use reflection to obtain the private method
        java.lang.reflect.Method m = RollingPolicyBase.class.getDeclaredMethod(
                "replaceSuffix", String.class, String.class, String.class);
        m.setAccessible(true);

        String original = "logs/app.log.xz";
        String result = (String) m.invoke(policy, original,
                CompressionMode.XZ_SUFFIX, CompressionMode.GZ_SUFFIX);
        assertEquals("logs/app.log.gz", result);
    }

    @Test
    public void testReplaceSuffix_InvalidSuffix_Throws() throws Exception {
        TestRollingPolicy policy = createPolicy();

        java.lang.reflect.Method m = RollingPolicyBase.class.getDeclaredMethod(
                "replaceSuffix", String.class, String.class, String.class);
        m.setAccessible(true);

        String original = "logs/app.log.gz";

        try {
            m.invoke(policy, original,
                    CompressionMode.XZ_SUFFIX, CompressionMode.GZ_SUFFIX);
            fail("Expected IllegalArgumentException because suffix does not match");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue("Cause must be IllegalArgumentException",
                    ite.getCause() instanceof IllegalArgumentException);
        }
    }

    // ------------------------------------------------------------------------
    // 6.  Edge cases for getters when not set
    // ------------------------------------------------------------------------
    @Test
    public void testGetFileNamePattern_WhenNotSet_ReturnsNull() {
        TestRollingPolicy policy = createPolicy();
        assertNull("If not set, getter should return null", policy.getFileNamePattern());
    }
}
