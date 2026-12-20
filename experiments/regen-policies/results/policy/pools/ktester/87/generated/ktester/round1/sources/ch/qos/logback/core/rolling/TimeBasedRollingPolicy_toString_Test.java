package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_toString_Test {

    private TimeBasedRollingPolicy<Object> policy;

    /**
     * Simple subclass used for the subclass‑related test cases.
     */
    static class MyPolicy extends TimeBasedRollingPolicy<Object> {
        // No additional behaviour – inherits toString() unchanged
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and give it a proper Logback context.
        policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        // The TimeBasedRollingPolicy requires a file name pattern before it can be started.
        // Providing a harmless pattern satisfies the internal validation without affecting
        // the aspects we are testing (the toString() representation).
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects
        if (policy != null) {
            policy.stop();
        }
    }

    @Test
    void toString_ShouldReturnClassNameAndHashCode() {
        // when
        String result = policy.toString();
        // then
        String expectedPrefix = "c.q.l.core.rolling.TimeBasedRollingPolicy@";
        assertTrue(result.startsWith(expectedPrefix), "toString() should start with the expected prefix");
        String expected = expectedPrefix + policy.hashCode();
        assertEquals(expected, result, "toString() should contain the exact hashCode of the instance");
    }

    @Test
    void toString_TwoDifferentInstancesProduceDifferentValues() {
        // given
        TimeBasedRollingPolicy<Object> other = new TimeBasedRollingPolicy<>();
        other.setContext(new ContextBase());
        other.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // when
        String first = policy.toString();
        String second = other.toString();
        // then
        assertNotEquals(first, second, "Two distinct instances must have different hashCodes in their toString()");
        // clean‑up
        other.stop();
    }

    @Test
    void toString_ConsistentAcrossMultipleCalls() {
        // when
        String first = policy.toString();
        String second = policy.toString();
        String third = policy.toString();
        // then
        assertEquals(first, second, "Subsequent calls must return the same string");
        assertEquals(first, third, "Subsequent calls must return the same string");
    }

    @Test
    void toString_UnchangedAfterStartAndStop() {
        // capture original representation
        String before = policy.toString();
        // lifecycle transitions
        policy.start();
        policy.stop();
        // verify stability
        String after = policy.toString();
        assertEquals(before, after, "toString() must remain unchanged after start() and stop()");
    }

    @Test
    void toString_UnchangedAfterMultipleStartStopCycles() {
        String original = policy.toString();
        for (int i = 0; i < 3; i++) {
            policy.start();
            policy.stop();
        }
        assertEquals(original, policy.toString(), "toString() must stay identical after repeated start/stop cycles");
    }

    @Test
    void toString_SubclassUsesHardCodedPrefix() {
        MyPolicy sub = new MyPolicy();
        sub.setContext(new ContextBase());
        try {
            // The subclass also needs a file name pattern before any start/stop,
            // but toString() does not depend on it, so we set it for safety.
            sub.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
            String result = sub.toString();
            String expectedPrefix = "c.q.l.core.rolling.TimeBasedRollingPolicy@";
            assertTrue(result.startsWith(expectedPrefix), "Subclass should still use the hard‑coded class prefix");
            assertEquals(expectedPrefix + sub.hashCode(), result, "HashCode part must correspond to the subclass instance");
        } finally {
            sub.stop();
        }
    }

    @Test
    void toString_TwoSubclassInstancesDiffer() {
        MyPolicy first = new MyPolicy();
        MyPolicy second = new MyPolicy();
        first.setContext(new ContextBase());
        second.setContext(new ContextBase());
        try {
            first.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
            second.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
            assertNotEquals(first.toString(), second.toString(), "Each subclass instance must have its own hashCode in toString()");
        } finally {
            first.stop();
            second.stop();
        }
    }

    @Test
    void toString_UnchangedAfterSettingMaxHistory() {
        String before = policy.toString();
        policy.setMaxHistory(10);
        assertEquals(before, policy.toString(), "Changing maxHistory must not affect toString()");
    }

    @Test
    void toString_UnchangedAfterSettingTotalSizeCap() {
        String before = policy.toString();
        policy.setTotalSizeCap(new FileSize(1024L));
        assertEquals(before, policy.toString(), "Changing totalSizeCap must not affect toString()");
    }

    @Test
    void toString_UnchangedAfterAssigningCustomNamingPolicy(@Mock TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy) {
        String before = policy.toString();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        assertEquals(before, policy.toString(), "Assigning a custom TimeBasedFileNamingAndTriggeringPolicy must not affect toString()");
    }
}
