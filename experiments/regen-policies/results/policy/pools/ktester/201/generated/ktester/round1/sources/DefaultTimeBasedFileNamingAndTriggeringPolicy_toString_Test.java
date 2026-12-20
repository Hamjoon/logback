package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;

class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_Test {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<String> policy;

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
        // given: policy is already instantiated in @BeforeEach
        // when: calling toString()
        String result = policy.toString();
        // then: verify the constant string is returned
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result, "DefaultTimeBasedFileNamingAndTriggeringPolicy.toString() should return the expected constant");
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
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result1, "First instance should return the expected constant");
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result2, "Second instance should return the same expected constant");
    }

    /**
     * The constant must be returned even before the policy is started.
     */
    @Test
    void toStringBeforeStart() {
        // when
        String result = policy.toString();
        // then
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result, "toString() before start() should return the expected constant");
    }

    /**
     * Repeated calls to {@code start()} must not affect the {@code toString()} output.
     */
    @Test
    void toStringAfterMultipleStarts() {
        // when: invoke start several times
        policy.start();
        // second call – should be a no‑op
        policy.start();
        // third call
        policy.start();
        // then: toString must still return the constant
        String result = policy.toString();
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result, "toString() after multiple start() calls should remain unchanged");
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
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result, "toString() after isTriggeringEvent() should still return the expected constant");
    }
}
