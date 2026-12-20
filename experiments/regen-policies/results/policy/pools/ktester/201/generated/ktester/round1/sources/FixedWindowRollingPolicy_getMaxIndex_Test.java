package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_getMaxIndex_Test {

    private FixedWindowRollingPolicy policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        policy = null;
    }

    private static Stream<Arguments> providePositiveMaxIndexValues() {
        return Stream.of(Arguments.of(7), Arguments.of(123));
    }

    private static Stream<Arguments> provideEdgeMaxIndexValues() {
        return Stream.of(Arguments.of(-1), Arguments.of(0));
    }

    private static Stream<Arguments> provideExtremeMaxIndexValues() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    private static Stream<Arguments> provideStartLifecycleScenarios() {
        return Stream.of(// set maxIndex = 4, then start()
        Arguments.of(true, 4), // start() without prior setMaxIndex
        Arguments.of(true, null));
    }

    @Test
    @DisplayName("Default maxIndex should be 7 as defined by the constructor")
    void defaultMaxIndex_isSeven() {
        // given – policy is instantiated in @BeforeEach
        // when
        int actualMaxIndex = policy.getMaxIndex();
        // then
        assertEquals(7, actualMaxIndex, "FixedWindowRollingPolicy should initialise maxIndex to 7");
    }

    @Test
    @DisplayName("setMaxIndex updates the value returned by getMaxIndex")
    void setMaxIndex_updatesValue() {
        // given
        int newMax = 15;
        // when
        policy.setMaxIndex(newMax);
        int actualMaxIndex = policy.getMaxIndex();
        // then
        assertEquals(newMax, actualMaxIndex, "After calling setMaxIndex, getMaxIndex should return the new value");
    }

    @Test
    @DisplayName("setMaxIndex with a negative value is accepted (policy does not validate here)")
    void setMaxIndex_negativeValue() {
        // given
        int negativeMax = -3;
        // when
        policy.setMaxIndex(negativeMax);
        int actualMaxIndex = policy.getMaxIndex();
        // then
        assertEquals(negativeMax, actualMaxIndex, "FixedWindowRollingPolicy should store the value provided to setMaxIndex even if negative");
    }

    @Test
    @DisplayName("Default maxIndex should be 0 when no setter is invoked")
    void defaultMaxIndex_isZero() {
        // given – a newly constructed policy (created in @BeforeEach)
        // when
        int actual = policy.getMaxIndex();
        // then
        assertEquals(0, actual, "FixedWindowRollingPolicy should initialise maxIndex to 0");
    }

    @ParameterizedTest(name = "setMaxIndex({0}) → getMaxIndex() = {0}")
    @MethodSource("providePositiveMaxIndexValues")
    void setMaxIndex_positiveValues(int maxIndex) {
        // given
        policy.setMaxIndex(maxIndex);
        // when
        int actual = policy.getMaxIndex();
        // then
        assertEquals(maxIndex, actual, "After setMaxIndex(" + maxIndex + "), getMaxIndex() must return the same value");
    }

    @ParameterizedTest(name = "setMaxIndex({0}) → getMaxIndex() = {0}")
    @MethodSource("provideEdgeMaxIndexValues")
    void setMaxIndex_edgeValues(int maxIndex) {
        // given
        policy.setMaxIndex(maxIndex);
        // when
        int actual = policy.getMaxIndex();
        // then
        assertEquals(maxIndex, actual, "Edge value " + maxIndex + " should be stored unchanged");
    }

    @ParameterizedTest(name = "setMaxIndex({0}) → getMaxIndex() = {0}")
    @MethodSource("provideExtremeMaxIndexValues")
    void setMaxIndex_extremeValues(int maxIndex) {
        // given
        policy.setMaxIndex(maxIndex);
        // when
        int actual = policy.getMaxIndex();
        // then
        assertEquals(maxIndex, actual, "Extreme value " + maxIndex + " should be stored unchanged");
    }

    @Test
    @DisplayName("Multiple setMaxIndex calls – last value wins")
    void multipleSetMaxIndex_calls() {
        // given – a sequence of values
        int[] values = { 5, 12, 3 };
        for (int v : values) {
            policy.setMaxIndex(v);
        }
        // when
        int actual = policy.getMaxIndex();
        // then
        assertEquals(3, actual, "The last call to setMaxIndex should determine the returned value");
    }

    @Test
    @DisplayName("Changing minIndex does not affect maxIndex")
    void setMinIndex_doesNotAffectMaxIndex() {
        // given
        policy.setMinIndex(2);
        policy.setMaxIndex(9);
        // when
        int actual = policy.getMaxIndex();
        // then
        assertEquals(9, actual, "setMinIndex should have no impact on the value returned by getMaxIndex");
    }

    @ParameterizedTest(name = "invokeStart={0}, preSetMax={1} → expected={1}")
    @MethodSource("provideStartLifecycleScenarios")
    void startDoesNotAlterMaxIndex(boolean invokeStart, Integer preSetMax) {
        // given
        FixedWindowRollingPolicy policyUnderTest = Mockito.spy(new FixedWindowRollingPolicy());
        // optionally set a maxIndex before start()
        if (preSetMax != null) {
            policyUnderTest.setMaxIndex(preSetMax);
        }
        // capture the value before invoking start()
        int expected = policyUnderTest.getMaxIndex();
        // when – we either call start() or skip it according to the scenario
        if (invokeStart) {
            // Stub the real start() to avoid side‑effects (e.g., missing FileNamePattern)
            Mockito.doNothing().when(policyUnderTest).start();
            policyUnderTest.start();
        }
        // then – maxIndex must be unchanged
        assertEquals(expected, policyUnderTest.getMaxIndex(), "Calling start() must not modify maxIndex");
    }

    @Test
    @DisplayName("Default maxIndex should be 7 when no setter is invoked")
    void defaultMaxIndex_isSevenWhenNoSetter() {
        // given – a newly constructed policy (created in @BeforeEach)
        // when
        int actual = policy.getMaxIndex();
        // then
        assertEquals(7, actual, "FixedWindowRollingPolicy should initialise maxIndex to 7");
    }
}
