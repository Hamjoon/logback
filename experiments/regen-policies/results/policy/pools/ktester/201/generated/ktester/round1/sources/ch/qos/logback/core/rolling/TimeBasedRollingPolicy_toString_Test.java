package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_toString_Test {

    /**
     * Instance created for each test.
     */
    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh policy instance before each test.
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        policy = null;
    }

    /**
     * Helper that validates the format of {@code toString()} and that the hash part
     * matches {@code System.identityHashCode(policy)}.
     */
    private static void assertToStringFormat(TimeBasedRollingPolicy<?> p) {
        String actual = p.toString();
        int identityHash = System.identityHashCode(p);
        String expectedSuffix = "TimeBasedRollingPolicy@" + identityHash;
        assertTrue(actual.endsWith(expectedSuffix), () -> "toString() must end with '" + expectedSuffix + "' but was '" + actual + "'");
        // also ensure the class name appears (abbreviated or not)
        assertTrue(actual.contains("TimeBasedRollingPolicy@"), () -> "toString() must contain 'TimeBasedRollingPolicy@' but was '" + actual + "'");
    }

    @Test
    void toString_ShouldContainClassNameAndHashCode() {
        // when
        String actual = policy.toString();
        // then
        int identityHash = System.identityHashCode(policy);
        String expectedSuffix = "TimeBasedRollingPolicy@" + identityHash;
        assertTrue(actual.endsWith(expectedSuffix), () -> "Expected toString() to end with '" + expectedSuffix + "' but was '" + actual + "'");
    }

    @Test
    void toString_InstancesShouldYieldDifferentHashCodes() {
        // given
        TimeBasedRollingPolicy<Object> anotherPolicy = new TimeBasedRollingPolicy<>();
        // when
        String first = policy.toString();
        String second = anotherPolicy.toString();
        // then
        assertNotEquals(first, second, "Two different instances should produce different hash code values in their toString() output");
        assertTrue(first.contains("TimeBasedRollingPolicy@"), "First toString() output should contain the class name");
        assertTrue(second.contains("TimeBasedRollingPolicy@"), "Second toString() output should contain the class name");
    }

    @Test
    void toString_AfterStart_ShouldRemainUnchanged() {
        // start may require configuration; we guard against unexpected exceptions
        try {
            policy.start();
        } catch (Exception ignored) {
            // If start() fails due to missing configuration, the test still verifies that
            // toString() does not depend on the start() call.
        }
        assertToStringFormat(policy);
    }

    @Test
    void toString_AfterStop_ShouldRemainUnchanged() {
        // stop() is safe to call even if the policy was never started
        policy.stop();
        assertToStringFormat(policy);
    }

    @Test
    void toString_DeterministicOnConsecutiveCalls() {
        String first = policy.toString();
        String second = policy.toString();
        assertEquals(first, second, "Repeated calls to toString() on the same instance must return exactly the same string");
    }

    @Test
    void toString_UnchangedAfterCallingOtherPublicMethods() {
        // getActiveFileName() may lazily initialise internal state; we ignore its result
        try {
            policy.getActiveFileName();
        } catch (Exception ignored) {
            // Some implementations may throw if the policy is not started; we ignore it.
        }
        assertToStringFormat(policy);
    }

    @Test
    void toString_ConsistentWhenInstantiatedViaReflection() throws Exception {
        // Create a new instance using reflection (no‑arg constructor)
        Constructor<TimeBasedRollingPolicy> ctor = TimeBasedRollingPolicy.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> reflectedPolicy = (TimeBasedRollingPolicy<Object>) ctor.newInstance();
        assertToStringFormat(reflectedPolicy);
    }
}
