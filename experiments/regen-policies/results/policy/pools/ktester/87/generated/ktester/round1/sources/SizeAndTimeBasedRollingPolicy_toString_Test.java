package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.function.Consumer;
import java.util.stream.Stream;

class SizeAndTimeBasedRollingPolicy_toString_Test {

    private SizeAndTimeBasedRollingPolicy<Object> policy;

    /**
     * Simple holder for a test scenario.
     */
    private static class Scenario {

        final String name;

        final Consumer<SizeAndTimeBasedRollingPolicy<Object>> action;

        Scenario(String name, Consumer<SizeAndTimeBasedRollingPolicy<Object>> action) {
            this.name = name;
            this.action = action;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The class under test has a public no‑arg constructor (inherited from
        // TimeBasedRollingPolicy). No additional configuration is needed for
        // the toString() behavior.
        policy = new SizeAndTimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        policy = null;
    }

    /**
     * Supplies the three scenarios described in the JSON test cases.
     */
    private static Stream<Scenario> toStringScenarios() {
        return Stream.of(new Scenario("default instance", p -> {
            /* nothing */
        }), new Scenario("after setting maxFileSize", p -> {
            // The actual size value does not matter for toString().
            FileSize mockSize = Mockito.mock(FileSize.class);
            p.setMaxFileSize(mockSize);
        }), new Scenario("after start()", p -> p.start()));
    }

    @Test
    void toString_ShouldReturnExpectedPattern() {
        // given
        String expectedPrefix = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@";
        int expectedHash = policy.hashCode();
        // when
        String actual = policy.toString();
        // then
        assertNotNull(actual, "toString() must not return null");
        assertTrue(actual.startsWith(expectedPrefix), "toString() should start with the expected prefix");
        assertEquals(expectedPrefix + expectedHash, actual, "toString() should concatenate the prefix with the object's hashCode");
    }

    @Test
    void toString_DifferentInstancesHaveDifferentHashCodes() {
        // given
        SizeAndTimeBasedRollingPolicy<Object> anotherPolicy = new SizeAndTimeBasedRollingPolicy<>();
        // when
        String first = policy.toString();
        String second = anotherPolicy.toString();
        // then
        assertNotEquals(first, second, "Two distinct instances should produce different toString() values because their hashCodes differ");
    }

    @ParameterizedTest(name = "toString format – {0}")
    @MethodSource("toStringScenarios")
    void toString_ShouldReturnPrefixAndHashRegardlessOfState(Scenario scenario) {
        // Apply the scenario‑specific state manipulation.
        scenario.action.accept(policy);
        // Expected format components.
        String expectedPrefix = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@";
        int expectedHash = policy.hashCode();
        // Exercise the method under test.
        String actual = policy.toString();
        // Verify contract.
        assertNotNull(actual, "toString() must not return null");
        assertTrue(actual.startsWith(expectedPrefix), () -> "toString() should start with the expected prefix for scenario: " + scenario.name);
        assertEquals(expectedPrefix + expectedHash, actual, () -> "toString() should concatenate the prefix with the object's hashCode for scenario: " + scenario.name);
    }

    @Test
    void toString_MultipleCallsReturnIdenticalResult() {
        // First invocation.
        String first = policy.toString();
        // Second invocation on the same object.
        String second = policy.toString();
        assertEquals(first, second, "Consecutive calls to toString() on the same instance must return identical strings (hashCode is stable)");
    }
}
