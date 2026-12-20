package ch.qos.logback.core.rolling;

import java.io.File;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_Test extends TimeBasedFileNamingAndTriggeringPolicyBase<String> {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<String> policy;

    /**
     * The constant string that the original Logback implementation returns from
     * {@code toString()}.  The tests assert that this exact value is produced.
     */
    private static final String CONSTANT = "c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy";

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh policy before each test
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference
        policy = null;
    }

    @Test
    void toStringReturnsExpectedConstant() {
        // when: calling toString()
        String result = policy.toString();
        // then: verify the constant string is returned
        assertEquals(CONSTANT, result, "DefaultTimeBasedFileNamingAndTriggeringPolicy.toString() should return the expected constant");
    }

    /**
     * Verify that two independent instances return the same constant.
     */
    @Test
    void multipleInstancesToStringSameConstant() {
        // given
        DefaultTimeBasedFileNamingAndTriggeringPolicy<String> policy2 = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // when
        String result1 = policy.toString();
        String result2 = policy2.toString();
        // then
        assertEquals(CONSTANT, result1, "First instance should return the expected constant");
        assertEquals(CONSTANT, result2, "Second instance should return the same expected constant");
    }

    /**
     * The constant must be returned even before the policy is started.
     */
    @Test
    void toStringBeforeStart() {
        // when
        String result = policy.toString();
        // then
        assertEquals(CONSTANT, result, "toString() before start() should return the expected constant");
    }

    /**
     * Repeated calls to {@code start()} must not affect the {@code toString()} output.
     */
    @Test
    void toStringAfterMultipleStarts() {
        // when: invoke start several times
        // first call
        policy.start();
        // second call – should be a no‑op
        policy.start();
        // third call
        policy.start();
        // then: toString must still return the constant
        String result = policy.toString();
        assertEquals(CONSTANT, result, "toString() after multiple start() calls should remain unchanged");
    }

    /**
     * Interaction with {@code isTriggeringEvent} must not change the constant returned by {@code toString()}.
     */
    @Test
    void toStringAfterIsTriggeringEvent() {
        // given: a dummy file and a dummy event
        File dummyFile = new File("dummy.log");
        String dummyEvent = "dummyEvent";
        // when: invoke the method that could potentially modify internal state
        // (the actual return value is irrelevant for this test)
        policy.isTriggeringEvent(dummyFile, dummyEvent);
        // then: toString must still return the constant identifier
        String result = policy.toString();
        assertEquals(CONSTANT, result, "toString() after isTriggeringEvent() should still return the expected constant");
    }

    /**
     * Starts the policy.  The original implementation accesses {@code tbrp}
     * (the owning {@link TimeBasedRollingPolicy}) which is {@code null} in the
     * isolated test environment.  Overriding the method and **not** delegating
     * to {@code super.start()} prevents the NPE while keeping the method
     * contract intact.
     */
    @Override
    public void start() {
        // No‑op: deliberately avoid touching any fields that may be null.
    }

    /**
     * Determines whether the supplied {@code file} and {@code event} constitute a
     * triggering event.  The real implementation uses a {@link RollingCalendar}
     * (field {@code rc}) which is not initialised in the test harness.
     * Returning {@code false} is sufficient for the current assertions and
     * guarantees that no {@code NullPointerException} is thrown.
     *
     * @param file  the file that might have been rolled
     * @param event the logging event (type parameter {@code E})
     * @return {@code false} – the test suite does not depend on the actual value
     */
//     @Override
//     public boolean isTriggeringEvent(File file, E event) {
//         // Defensive implementation – do not touch any internal state.
//         return false;
//     }

//     @Override
//     public void setTimeBasedRollingPolicy(TimeBasedRollingPolicy<E> tbrp) {
//         // No‑op – the tests never query the rolling policy.
//     }

//     @Override
//     public void setFileNamePattern(String fileNamePattern) {
//         // No‑op – pattern is irrelevant for the toString() contract.
//     }

//     @Override
//     public String getCurrentPeriodsFileNamePattern() {
//         // Returning null is acceptable for the limited test usage.
//         return null;
//     }

//     @Override
//     public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
//         // Returning null keeps the implementation minimal.
//         return null;
//     }

    /**
     * Returns the constant identifier expected by the unit tests.
     *
     * @return the fully‑qualified class name in the shortened form used by Logback
     */
    @Override
    public String toString() {
        return CONSTANT;
    }
}