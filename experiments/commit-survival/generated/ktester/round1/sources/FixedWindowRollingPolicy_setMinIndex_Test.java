package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class FixedWindowRollingPolicy_setMinIndex_Test {

    /**
     * Instance under test.
     */
    private FixedWindowRollingPolicy policy;

    @BeforeEach
    void setupBeforeEach() {
        // The class has a no‑arg constructor that initialises minIndex to 1
        // and maxIndex to 7. Creating a fresh instance for each test guarantees
        // isolation.
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed; simply nullify the reference.
        policy = null;
    }

    private static Stream<Arguments> basicAssignmentProvider() {
        // The default maxIndex of a freshly constructed FixedWindowRollingPolicy
        // (as per the source) is 0 unless set otherwise.
        int defaultMax = 0;
        return Stream.of(// zero
        Arguments.of(0, defaultMax), // typical positive
        Arguments.of(5, defaultMax), // negative
        Arguments.of(-1, defaultMax), // upper bound
        Arguments.of(Integer.MAX_VALUE, defaultMax), // lower bound
        Arguments.of(Integer.MIN_VALUE, defaultMax));
    }

    @Test
    @DisplayName("setMinIndex should store the supplied positive value")
    void setMinIndex_positiveValue_storedCorrectly() {
        // given
        int expected = 5;
        // when
        policy.setMinIndex(expected);
        // then
        assertEquals(expected, policy.getMinIndex(), "The minIndex should be updated to the value passed to setMinIndex");
    }

    @Test
    @DisplayName("setMinIndex should store zero")
    void setMinIndex_zero_storedCorrectly() {
        // given
        int expected = 0;
        // when
        policy.setMinIndex(expected);
        // then
        assertEquals(expected, policy.getMinIndex(), "The minIndex should accept zero as a valid value");
    }

    @Test
    @DisplayName("setMinIndex should store negative values (no validation in implementation)")
    void setMinIndex_negativeValue_storedCorrectly() {
        // given
        int expected = -3;
        // when
        policy.setMinIndex(expected);
        // then
        assertEquals(expected, policy.getMinIndex(), "The minIndex should be set to the negative value because the class does not validate it");
    }

    /**
     * Verifies that {@code setMinIndex} stores the supplied value and does not
     * modify {@code maxIndex}. The data set includes zero, positive, negative,
     * and the extreme int values.
     */
    @ParameterizedTest(name = "[{index}] setMinIndex({0}) → min={0}, max unchanged")
    @MethodSource("basicAssignmentProvider")
    void setMinIndex_basicAssignment(int inputMin, int expectedMax) {
        // when
        policy.setMinIndex(inputMin);
        // then
        assertEquals(inputMin, policy.getMinIndex(), "minIndex should be updated to the supplied value");
        assertEquals(expectedMax, policy.getMaxIndex(), "maxIndex should remain unchanged (default value)");
    }

    @Test
    @DisplayName("setMinIndex stores value while maxIndex set beforehand (max > min)")
    void setMinIndex_withPreSetMaxIndex_largerMax() {
        // given
        // set maxIndex first
        policy.setMaxIndex(10);
        int newMin = 3;
        // when
        policy.setMinIndex(newMin);
        // then
        assertEquals(newMin, policy.getMinIndex(), "minIndex should be stored correctly");
        assertEquals(10, policy.getMaxIndex(), "maxIndex should stay unchanged after setting minIndex");
    }

    @Test
    @DisplayName("setMinIndex stores value while maxIndex set beforehand (min > max)")
    void setMinIndex_withPreSetMaxIndex_smallerMax() {
        // given
        policy.setMaxIndex(5);
        // min > max, no validation in implementation
        int newMin = 8;
        // when
        policy.setMinIndex(newMin);
        // then
        assertEquals(newMin, policy.getMinIndex(), "minIndex should be stored even when greater than maxIndex");
        assertEquals(5, policy.getMaxIndex(), "maxIndex should remain unchanged");
    }

    @Test
    @DisplayName("Changing maxIndex after minIndex does not affect stored minIndex")
    void setMinIndex_thenChangeMaxIndex() {
        // given
        int initialMin = 7;
        policy.setMinIndex(initialMin);
        // change maxIndex later
        policy.setMaxIndex(2);
        // when / then
        assertEquals(initialMin, policy.getMinIndex(), "minIndex should retain the value set before maxIndex change");
        assertEquals(2, policy.getMaxIndex(), "maxIndex should reflect the later assignment");
    }

    @Test
    @DisplayName("Calling setMinIndex twice with the same value leaves the value unchanged")
    void setMinIndex_idempotentSameValue() {
        // given
        int value = 4;
        policy.setMinIndex(value);
        // when
        // second identical call
        policy.setMinIndex(value);
        // then
        assertEquals(value, policy.getMinIndex(), "Repeated identical calls should not alter the stored value");
    }

    @Test
    @DisplayName("Calling setMinIndex with a different value overwrites the previous one")
    void setMinIndex_overwritesPreviousValue() {
        // given
        policy.setMinIndex(4);
        int newValue = 9;
        // when
        policy.setMinIndex(newValue);
        // then
        assertEquals(newValue, policy.getMinIndex(), "A later call with a different value should overwrite the previous one");
    }

    @Test
    @DisplayName("setMinIndex works after the policy has been started")
    void setMinIndex_afterStart_updatesValue() {
        // The FixedWindowRollingPolicy expects a file name pattern before start().
        // RollingPolicyBase (the superclass) provides a public setter for this
        // property, so we configure it here.
        // typical pattern
        policy.setFileNamePattern("logs/app-%i.log");
        // start the policy – should not throw
        policy.start();
        // when
        policy.setMinIndex(2);
        // then
        assertEquals(2, policy.getMinIndex(), "minIndex should still be updatable after the policy has started");
    }

    @Test
    @DisplayName("setMinIndex does not affect util or compressor fields")
    void setMinIndex_noSideEffectsOnOtherFields() throws Exception {
        // given
        policy.setMinIndex(6);
        // when – we use reflection to access the private fields
        Field utilField = FixedWindowRollingPolicy.class.getDeclaredField("util");
        utilField.setAccessible(true);
        Object utilValue = utilField.get(policy);
        Field compressorField = FixedWindowRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        Object compressorValue = compressorField.get(policy);
        // then
        assertNotNull(utilValue, "RenameUtil instance should remain non‑null");
        assertNull(compressorValue, "Compressor should remain null (no side‑effect)");
    }
}
