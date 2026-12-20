package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingPolicyBaseTest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} so that we can
     * instantiate it and invoke the protected logic.
     */
    private static class ConcreteRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        /** expose the protected {@code determineCompressionMode()} for testing */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }
    }

    @Test
    public void testFileNamePatternGetterSetter() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        assertNull("initial pattern should be null", policy.getFileNamePattern());

        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
        assertEquals("setter should store the exact string", pattern, policy.getFileNamePattern());
    }

    @Test
    public void testCompressionModeDetection_gz() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.setFileNamePattern("archive-%d{yyyy-MM-dd}.log.gz");
        policy.invokeDetermineCompressionMode();

        assertEquals("Pattern ending with .gz must yield GZ compression",
                CompressionMode.GZ, policy.getCompressionMode());
    }

    @Test
    public void testCompressionModeDetection_zip() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.setFileNamePattern("archive-%d{yyyy-MM-dd}.log.zip");
        policy.invokeDetermineCompressionMode();

        assertEquals("Pattern ending with .zip must yield ZIP compression",
                CompressionMode.ZIP, policy.getCompressionMode());
    }

    @Test
    public void testCompressionModeDetection_none() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.setFileNamePattern("plain-log-%d{yyyy-MM-dd}.log");
        policy.invokeDetermineCompressionMode();

        assertEquals("Pattern without recognised suffix must yield NONE compression",
                CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testStartStopLifecycle() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();

        assertFalse("Initially not started", policy.isStarted());

        policy.start();
        assertTrue("After start() should be started", policy.isStarted());

        policy.stop();
        assertFalse("After stop() should not be started", policy.isStarted());
    }

    @Test
    public void testParentInteraction_prudentFlag() {
        // Build a real FileAppender – it does not need a real Context for this test.
        FileAppender<Object> appender = new FileAppender<>();
        // The default prudent flag is false; we explicitly set it to true.
        appender.setPrudent(true);

        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.setParent(appender);

        assertTrue("isParentPrudent() must reflect the appender's prudent flag",
                policy.isParentPrudent());
    }

    @Test
    public void testParentInteraction_rawFileProperty() {
        FileAppender<Object> appender = new FileAppender<>();
        // The rawFileProperty() method returns the value of the "File" property.
        // We set a file name to have a deterministic, non‑null result.
        appender.setFile("target/test-output.log");

        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.setParent(appender);

        assertEquals("getParentsRawFileProperty() must return the appender's file name",
                "target/test-output.log", policy.getParentsRawFileProperty());
    }

    @Test(expected = NullPointerException.class)
    public void testIsParentPrudent_withoutParent_throwsNPE() {
        // The contract of RollingPolicyBase does not guard against a missing parent.
        // This test confirms the current behaviour (NPE) – useful as documentation.
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.isParentPrudent(); // should throw NPE
    }

    @Test(expected = NullPointerException.class)
    public void testGetParentsRawFileProperty_withoutParent_throwsNPE() {
        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();
        policy.getParentsRawFileProperty(); // should throw NPE
    }
}
