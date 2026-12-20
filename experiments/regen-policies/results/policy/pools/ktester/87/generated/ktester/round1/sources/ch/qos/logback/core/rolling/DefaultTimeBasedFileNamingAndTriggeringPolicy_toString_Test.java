import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_Test {

//     private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    /**
     * Simple custom event class used for generic‑type tests.
     */
    static class MyEvent {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the policy instance before each test
//         policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical
        policy = null;
    }

    @Test
    void toStringReturnsExpectedString() {
        String result = policy.toString();
        assertEquals("ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result, "toString() should return the fully‑qualified class identifier");
    }

    /**
     * Verify that a newly created policy returns the exact constant string.
     */
    @Test
    void toString_ReturnsExpectedConstant() {
        String result = policy.toString();
        assertEquals("ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result, "toString() should return the fully‑qualified class identifier");
    }

    /**
     * Call {@code toString()} repeatedly on the same instance and ensure the result
     * never changes.
     */
    @Test
    void toString_IsConsistentAcrossMultipleCalls() {
        final String expected = "ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy";
        for (int i = 0; i < 5; i++) {
            String result = policy.toString();
            assertEquals(expected, result, "toString() must be consistent on call #" + (i + 1));
        }
    }

    /**
     * After invoking {@code start()} (which may initialise internal state) the
     * {@code toString()} result must remain unchanged.
     */
    @Test
    void toString_AfterStartDoesNotChange() {
        // start may set up internal fields – we just ensure it does not affect toString()
        policy.start();
        String result = policy.toString();
        assertEquals("ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result, "toString() must remain constant after start()");
    }

    /**
     * The generic type parameter of the policy must not influence the {@code toString()}
     * output. We instantiate the policy with several different type arguments.
     */
//     @Test
//     void toString_WithDifferentGenericTypes() {
//         DefaultTimeBasedFileNamingAndTriggeringPolicy<String> stringPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
//         DefaultTimeBasedFileNamingAndTriggeringPolicy<Integer> intPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
//         DefaultTimeBasedFileNamingAndTriggeringPolicy<MyEvent> customPolicy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
//         String expected = "ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy";
//         assertEquals(expected, stringPolicy.toString(), "toString() should be independent of generic type (String)");
//         assertEquals(expected, intPolicy.toString(), "toString() should be independent of generic type (Integer)");
//         assertEquals(expected, customPolicy.toString(), "toString() should be independent of generic type (custom)");
//     }

    /**
     * Even when the policy has never been started or used, {@code toString()}
     * must never return {@code null} and must not throw any exception.
     */
    @Test
    void toString_NullSafety() {
        assertDoesNotThrow(() -> {
            String result = policy.toString();
            assertNotNull(result, "toString() must not return null");
            assertEquals("ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result, "toString() must return the expected constant even when never started");
        });
    }
}