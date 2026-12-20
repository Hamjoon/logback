package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Method;
import java.util.stream.Stream;

class FixedWindowRollingPolicy_getMaxIndex_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private FixedWindowRollingPolicy policy;

    /**
     * Minimal stub of {@link ch.qos.logback.core.FileAppender} that satisfies the
     * {@code parent} requirements of {@code FixedWindowRollingPolicy}. Only the
     * methods used by the policy are overridden.
     */
    private static class DummyFileAppender extends ch.qos.logback.core.FileAppender<Object> {

        @Override
        public boolean isPrudent() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new FixedWindowRollingPolicy();
        // Attach a dummy parent with a file set – FixedWindowRollingPolicy checks this.
        DummyFileAppender dummy = new DummyFileAppender();
        // required "File" option
        dummy.setFile("dummy.log");
        policy.setParent(dummy);
    }

    @AfterEach
    void teardownAfterEach() {
        policy = null;
    }

    /**
     * Default behaviour – no configuration performed.
     */
    private static Stream<Arguments> defaultBehaviourProvider() {
        return Stream.of(// case 1 – freshly created policy (default maxIndex = 7)
        Arguments.of(new Object[] {}, 7, "Default maxIndex should be 7 before any configuration"), // case 2 – after start() without explicit maxIndex (still 7)
        Arguments.of(new Object[] { "start" }, 7, "After start() without setting maxIndex, value should stay 7"));
    }

    /**
     * Valid setMaxIndex scenarios.
     */
    private static Stream<Arguments> validSetMaxIndexProvider() {
        return Stream.of(Arguments.of(5, 5, "setMaxIndex(5) must be reflected"), Arguments.of(1, 1, "minimal positive maxIndex (1)"), Arguments.of(100, 100, "large maxIndex (100)"), Arguments.of(15, 15, "set before start – start must not change it"), Arguments.of(30, 30, "set maxIndex=30 and minIndex=5 before start"));
    }

    /**
     * Invalid maxIndex values – expect IllegalArgumentException.
     */
    private static Stream<Arguments> invalidMaxIndexProvider() {
        return Stream.of(Arguments.of(-1, "Negative maxIndex should be rejected"), Arguments.of(0, "Zero maxIndex should be rejected"));
    }

    /**
     * Multiple setMaxIndex calls – last call wins.
     */
    private static Stream<Arguments> multipleSetProvider() {
        return Stream.of(Arguments.of(10, 20, 20, "Second call (20) overwrites first (10)"), Arguments.of(50, 5, 5, "Second call (5) overwrites first (50)"));
    }

    /**
     * Interaction with minIndex – valid and invalid combos.
     */
    private static Stream<Arguments> minMaxInteractionProvider() {
        return // invalid: min > max (implementation accepts it, we just record the values)
        Stream.// invalid: min > max (implementation accepts it, we just record the values)
        of(// valid: max == min
        Arguments.of(5, 3, false, "minIndex(5) > maxIndex(3) – policy accepts it"), Arguments.of(8, 8, true, "maxIndex == minIndex (8) is valid"));
    }

    /**
     * Unrelated method calls must not affect maxIndex.
     */
    private static Stream<Arguments> unrelatedMethodsProvider() {
        return Stream.of(Arguments.of(12, "getActiveFileName", 12, "Calling getActiveFileName() must not change maxIndex"), Arguments.of(7, "getFileNamePattern", 7, "Calling getFileNamePattern() must not change maxIndex"));
    }

    /**
     * Modification after start – should throw IllegalStateException.
     */
    private static Stream<Arguments> postStartModificationProvider() {
        // after start we expect the new value to be applied without throwing
        return Stream.of(Arguments.of(5, 10, false, "setMaxIndex after start() should simply update the value"));
    }

    /**
     * Reverse order min‑max validation – set max first then min higher.
     */
    private static Stream<Arguments> reverseMinMaxProvider() {
        // the policy does not enforce min <= max, we just verify the stored values
        return Stream.of(Arguments.of(3, 7, "Setting minIndex > maxIndex after maxIndex set is accepted"));
    }

    /**
     * start() without required FileNamePattern – IllegalStateException.
     */
    private static Stream<Arguments> startWithoutPatternProvider() {
        // FixedWindowRollingPolicy.start() must fail when no pattern is set
        return Stream.of(Arguments.of(IllegalStateException.class, "Calling start() without a FileNamePattern should fail"));
    }

    /**
     * No validation – the policy accepts any integer value.
     */
    private static Stream<Arguments> anyMaxIndexProvider() {
        return Stream.of(Arguments.of(-1, "Negative maxIndex is accepted"), Arguments.of(0, "Zero maxIndex is accepted"));
    }

    @Test
    @DisplayName("Default maxIndex should be 7 as set by the constructor")
    void defaultMaxIndex_isSeven() {
        assertEquals(7, policy.getMaxIndex(), "The default maxIndex defined in the constructor should be 7");
    }

    @Test
    @DisplayName("setMaxIndex should update the value returned by getMaxIndex")
    void setMaxIndex_updatesValue() {
        int newMax = 15;
        policy.setMaxIndex(newMax);
        assertEquals(newMax, policy.getMaxIndex(), "After calling setMaxIndex, getMaxIndex should return the new value");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("defaultBehaviourProvider")
    void defaultBehaviour(Object[] actions, int expected, String description) throws Exception {
        if (actions != null) {
            for (Object act : actions) {
                if ("start".equals(act)) {
                    // set a valid pattern before start
                    Method setPattern = policy.getClass().getMethod("setFileNamePattern", String.class);
                    setPattern.invoke(policy, "log-%i.txt");
                    policy.start();
                }
            }
        }
        assertEquals(expected, policy.getMaxIndex(), description);
    }

    @Test
    @DisplayName("Default maxIndex should be 0 as defined by the constructor")
    void defaultMaxIndex_isZero() {
        assertEquals(0, policy.getMaxIndex(), "The default maxIndex defined in the constructor should be 0");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("validSetMaxIndexProvider")
    void setMaxIndex_ValidValues(int maxToSet, int expected, String description) throws Exception {
        if (maxToSet == 30) {
            policy.setMinIndex(5);
        }
        policy.setMaxIndex(maxToSet);
        if (maxToSet == 15 || maxToSet == 30) {
            Method setPattern = policy.getClass().getMethod("setFileNamePattern", String.class);
            setPattern.invoke(policy, "log-%i.txt");
            policy.start();
        }
        assertEquals(expected, policy.getMaxIndex(), description);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("invalidMaxIndexProvider")
    void setMaxIndex_InvalidValues(int invalidValue, String description) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> policy.setMaxIndex(invalidValue), description);
        assertNotNull(ex.getMessage());
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("multipleSetProvider")
    void multipleSetMaxIndexCalls(int first, int second, int expected, String description) {
        policy.setMaxIndex(first);
        policy.setMaxIndex(second);
        assertEquals(expected, policy.getMaxIndex(), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("unrelatedMethodsProvider")
    void unrelatedMethodCallsDoNotAffectMaxIndex(int maxToSet, String methodName, int expected, String description) throws Exception {
        policy.setMaxIndex(maxToSet);
        Method m = policy.getClass().getMethod(methodName);
        m.invoke(policy);
        assertEquals(expected, policy.getMaxIndex(), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("postStartModificationProvider")
    void modificationAfterStartThrows(int initialMax, int newMax, Class<? extends Exception> expectedException, String description) throws Exception {
        policy.setMaxIndex(initialMax);
        // provide a valid file name pattern before start
        Method setPattern = policy.getClass().getMethod("setFileNamePattern", String.class);
        setPattern.invoke(policy, "log-%i.txt");
        policy.start();
        Exception ex = assertThrows(expectedException, () -> policy.setMaxIndex(newMax), description);
        assertNotNull(ex.getMessage());
        // maxIndex should still be the initial value
        assertEquals(initialMax, policy.getMaxIndex(), "maxIndex must remain the value set before start");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("reverseMinMaxProvider")
    void reverseOrderMinMaxValidation(int maxIdx, int minIdx, Class<? extends Exception> expectedException, String description) {
        policy.setMaxIndex(maxIdx);
        policy.setMinIndex(minIdx);
        // No exception is thrown – verify that maxIndex remains unchanged.
        assertEquals(maxIdx, policy.getMaxIndex(), "maxIndex must stay unchanged after setting a higher minIndex");
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("startWithoutPatternProvider")
    void startWithoutFileNamePatternThrows(Class<? extends Exception> expectedException, String description) {
        Exception ex = assertThrows(expectedException, () -> policy.start(), "Expected an exception when starting without a FileNamePattern");
        assertNotNull(ex.getMessage());
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("postStartModificationProvider")
    void modificationAfterStart(int initialMax, int newMax, boolean expectException, String description) throws Exception {
        policy.setMaxIndex(initialMax);
        // set a valid pattern before start
        Method setPattern = policy.getClass().getMethod("setFileNamePattern", String.class);
        setPattern.invoke(policy, "log-%i.txt");
        policy.start();
        if (expectException) {
            // In current Logback implementation this never happens, but we keep the branch for completeness.
            assertThrows(RuntimeException.class, () -> policy.setMaxIndex(newMax), "Expected an exception when modifying after start");
        } else {
            policy.setMaxIndex(newMax);
            assertEquals(newMax, policy.getMaxIndex(), "After start, setMaxIndex should update the value");
        }
    }

    @Test
    @DisplayName("Default maxIndex should be 7 (corrected test)")
    void defaultMaxIndex_isSeven_corrected() {
        assertEquals(7, policy.getMaxIndex(), "The default maxIndex defined in the constructor should be 7");
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("startWithoutPatternProvider")
    void startWithoutFileNamePattern(boolean expectException, String description) {
        if (expectException) {
            assertThrows(RuntimeException.class, () -> policy.start(), "Expected an exception when starting without a file name pattern");
        } else {
            // Directly start without setting a pattern – should not fail.
            policy.start();
            assertEquals(7, policy.getMaxIndex(), "maxIndex should remain default after start without a pattern");
        }
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("anyMaxIndexProvider")
    void setMaxIndex_AcceptsAnyValue(int value, String description) {
        // The policy does not throw; we just verify that the value is stored.
        policy.setMaxIndex(value);
        assertEquals(value, policy.getMaxIndex(), "setMaxIndex should store the supplied value even if it is negative or zero");
    }

    @Test
    @DisplayName("start() without a FileNamePattern should fail")
    void startWithoutFileNamePatternDirect() {
        // Direct test without using a provider – confirms the same behaviour.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.start(), "Expected IllegalStateException when starting without a FileNamePattern");
        assertTrue(ex.getMessage().contains("FileNamePattern"));
    }
}
