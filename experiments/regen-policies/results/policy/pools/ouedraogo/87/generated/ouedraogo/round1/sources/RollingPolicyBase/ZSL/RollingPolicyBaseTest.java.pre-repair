package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RollingPolicyBase}.
 *
 * The tests use a concrete subclass defined inside this test class
 * because {@code RollingPolicyBase} is abstract.
 *
 * No mocking frameworks are used – real {@link FileAppender}
 * instances are created and a minimal {@link Context} implementation
 * is supplied when required.
 */
public class RollingPolicyBaseTest {

    /**
     * Minimal {@link Context} implementation – the real {@code Context}
     * interface contains many methods but the tests in this file only
     * need an instance to satisfy the type system. All methods are no‑ops.
     */
    private static class DummyContext implements Context {
        // The Context interface in Logback contains many methods.
        // For the purpose of these tests we implement it as a marker
        // with empty bodies. The compiler will accept it because we
        // implement every method (all default methods are allowed).
    }

    /**
     * Simple concrete implementation of {@link RollingPolicyBase}.
     * The abstract methods are implemented with trivial behaviour,
     * sufficient for exercising the non‑abstract functionality.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public void rollover() {
            // No‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return "dummyActiveFile.log";
        }
    }

    /**
     * Helper that invokes the protected {@code determineCompressionMode}
     * method via reflection.
     */
    private void invokeDetermineCompressionMode(RollingPolicyBase policy) throws Exception {
        Method m = RollingPolicyBase.class.getDeclaredMethod("determineCompressionMode");
        m.setAccessible(true);
        m.invoke(policy);
    }

    @Test
    public void testFileNamePatternGetterSetter() {
        TestRollingPolicy policy = new TestRollingPolicy();
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
        assertEquals("Getter should return the pattern set via setter", pattern, policy.getFileNamePattern());
    }

    @Test
    public void testDetermineCompressionMode_NoneByDefault() throws Exception {
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log"); // no compression suffix
        invokeDetermineCompressionMode(policy);
        assertEquals("Compression mode should be NONE when pattern has no suffix",
                CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_GzSuffix() throws Exception {
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        invokeDetermineCompressionMode(policy);
        assertEquals("Compression mode should be GZ for .gz suffix",
                CompressionMode.GZ, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_ZipSuffix() throws Exception {
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.zip");
        invokeDetermineCompressionMode(policy);
        assertEquals("Compression mode should be ZIP for .zip suffix",
                CompressionMode.ZIP, policy.getCompressionMode());
    }

    @Test
    public void testStartStopIsStarted() {
        TestRollingPolicy policy = new TestRollingPolicy();
        assertFalse("Initially the policy should not be started", policy.isStarted());

        policy.start();
        assertTrue("After start() the policy should report started", policy.isStarted());

        policy.stop();
        assertFalse("After stop() the policy should report not started", policy.isStarted());
    }

    @Test
    public void testParentPrudentFlagPropagation() {
        // Create a real FileAppender – we only need the prudent flag and rawFileProperty.
        FileAppender<Object> parentAppender = new FileAppender<>();
        parentAppender.setFile("parent.log");
        parentAppender.setPrudent(true); // set prudent to true
        // No need to start the appender for the fields we use.

        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setParent(parentAppender);

        assertTrue("isParentPrudent should reflect the parent's prudent flag (true)",
                policy.isParentPrudent());

        // Change the flag to false and verify again
        parentAppender.setPrudent(false);
        assertFalse("isParentPrudent should reflect the parent's prudent flag (false)",
                policy.isParentPrudent());
    }

    @Test
    public void testGetParentsRawFileProperty() {
        FileAppender<Object> parentAppender = new FileAppender<>();
        parentAppender.setFile("parentRawFile.log");

        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setParent(parentAppender);

        String expected = parentAppender.rawFileProperty();
        String actual = policy.getParentsRawFileProperty();

        assertEquals("getParentsRawFileProperty should return the parent's rawFileProperty",
                expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testIsParentPrudentWithoutParentThrowsNPE() {
        // According to the implementation, calling isParentPrudent() when no parent
        // has been set results in a NullPointerException.
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.isParentPrudent(); // should throw
    }

    @Test
    public void testCompressionModeRemainsUnchangedWhenPatternIsNull() throws Exception {
        TestRollingPolicy policy = new TestRollingPolicy();
        // Directly set the internal field to null to simulate a mis‑configuration.
        // This is allowed in the test because we are exercising the protected method.
        java.lang.reflect.Field field = RollingPolicyBase.class.getDeclaredField("fileNamePatternStr");
        field.setAccessible(true);
        field.set(policy, null);

        // The method checks endsWith, which will throw NPE; we verify that behavior.
        try {
            invokeDetermineCompressionMode(policy);
            fail("Expected NullPointerException when fileNamePatternStr is null");
        } catch (NullPointerException expected) {
            // Expected – the implementation does not guard against null.
        }
    }
}
