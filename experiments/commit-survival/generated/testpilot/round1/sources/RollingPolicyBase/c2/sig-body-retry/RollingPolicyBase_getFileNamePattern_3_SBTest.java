package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link RollingPolicyBase#getFileNamePattern()}.
 */
public class RollingPolicyBase_getFileNamePattern_3_SBTest {

    /**
     * Verifies that {@code getFileNamePattern()} returns {@code null}
     * before a pattern is set and returns the exact string that was
     * supplied via {@code setFileNamePattern(String)} afterwards.
     */
    @Test
    public void testGetFileNamePattern() {
        // Minimal concrete subclass of the abstract RollingPolicyBase
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public void rollover() {
                // no‑op
            }

            @Override
            public void setParent(FileAppender parent) {
                // no‑op
            }

            @Override
            public FileAppender getParent() {
                return null;
            }
        };

        // 1. Default state – no pattern has been set yet.
        assertNull("File name pattern should be null before being set",
                policy.getFileNamePattern());

        // 2. Set a concrete pattern and verify the getter returns it.
        String expectedPattern = "test-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(expectedPattern);

        // Classic JUnit assertion
        assertEquals("Getter should return the pattern that was set",
                expectedPattern, policy.getFileNamePattern());

        // Hamcrest style assertion – demonstrates alternative matcher usage
        assertThat("Getter should match the expected pattern",
                policy.getFileNamePattern(),
                Matchers.equalTo(expectedPattern));
    }
}
