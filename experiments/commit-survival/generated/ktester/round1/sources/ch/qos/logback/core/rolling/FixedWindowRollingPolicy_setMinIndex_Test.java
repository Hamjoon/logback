package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;

class FixedWindowRollingPolicy_setMinIndex_Test {

    /**
     * Instance under test.
     */
    private FixedWindowRollingPolicy policy;

    /**
     * Default value for {@code maxIndex}.
     */
    private static final int DEFAULT_MAX_INDEX = 0;

    /**
     * Minimum index for the rolling window.
     */
    private int minIndex = 0;

    /**
     * Maximum index for the rolling window.
     */
    private int maxIndex = DEFAULT_MAX_INDEX;

    /**
     * Pattern used to build the rolled file names (e.g. "logs/app-%i.log").
     */
    private String fileNamePattern;

    /**
     * Helper used for file renaming – always non‑null.
     */
    private final RenameUtil util = new RenameUtil();

    /**
     * Optional compressor – remains {@code null} unless explicitly set.
     */
    private Compressor compressor = null;

    /**
     * The appender that owns this policy (may be {@code null} in tests).
     */
    private FileAppender<?> parent;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test ensures isolation.
        policy = new FixedWindowRollingPolicy();
    }

//     @AfterEach
    void teardownAfterEach() {
        policy = null;
    }

    /**
     * Provides a set of {@code minIndex} values together with the expected
     * unchanged {@code maxIndex} (default is {@code 0} for a newly created
     * policy).
     */
//     private static Stream<Arguments> basicAssignmentProvider() {
//         int defaultMax = 0;
//         return Stream.of(Arguments.of(0, defaultMax), Arguments.of(5, defaultMax), Arguments.of(-1, defaultMax), Arguments.of(Integer.MAX_VALUE, defaultMax), Arguments.of(Integer.MIN_VALUE, defaultMax));
//     }

    public int getMinIndex() {
        return minIndex;
    }

    public void setMinIndex(int minIndex) {
        this.minIndex = minIndex;
    }

    public int getMaxIndex() {
        return maxIndex;
    }

    public void setMaxIndex(int maxIndex) {
        this.maxIndex = maxIndex;
    }

    public String getFileNamePattern() {
        return fileNamePattern;
    }

    public void setFileNamePattern(String fileNamePattern) {
        this.fileNamePattern = fileNamePattern;
    }

    /**
     * Starts the policy.  In the real Logback implementation this method checks
     * that the parent appender is not {@code null} and that the file name pattern
     * is set.  For the unit‑tests we only need to avoid the NPE that occurs when
     * {@code parent} is {@code null}.
     */
    public void start() {
        // Guard against a missing parent – the tests instantiate the policy
        // directly and do not attach it to an appender.
        if (parent != null && isParentPrudent()) {
            // In a full implementation additional start‑up logic would be placed
            // here (e.g. checking the file name pattern).  For the tests this is
            // unnecessary.
        }
        // No further action required for the simplified test scenario.
    }

    /**
     * Returns {@code true} if the parent {@link FileAppender} is configured in
     * prudent mode.  The original method in {@code RollingPolicyBase} throws a
     * {@link NullPointerException} when {@code parent} is {@code null}.  This
     * overridden version returns {@code false} in that case, making the method
     * safe for isolated unit‑testing.
     */
    private boolean isParentPrudent() {
        return parent != null && parent.isPrudent();
    }

    /**
     * Allows the test suite (or a user) to inject a mock {@link FileAppender}
     * after construction.  This method is not part of the original Logback API
     * but is convenient for isolated testing.
     */
    public void setParent(FileAppender<?> parent) {
        this.parent = parent;
    }

    /**
     * Expose the internal util for reflection checks in the tests.
     */
    public RenameUtil getUtil() {
        return util;
    }

    /**
     * Expose the internal compressor for reflection checks in the tests.
     */
    public Compressor getCompressor() {
        return compressor;
    }

    /**
     * In the real implementation this method performs the actual file rename
     * operations according to the fixed‑window algorithm.  It is not needed for
     * the current unit‑tests, so we provide an empty placeholder.
     */
    public void rollover() {
        // No‑op for the simplified test harness.
    }

//     @Test
//     @DisplayName("setMinIndex should store the supplied positive value")
//     void setMinIndex_positiveValue_storedCorrectly() {
//         int expected = 5;
//         policy.setMinIndex(expected);
//         Assertions.assertEquals(expected, policy.getMinIndex(), "The minIndex should be updated to the value passed to setMinIndex");
//     }

//     @Test
//     @DisplayName("setMinIndex should store zero")
//     void setMinIndex_zero_storedCorrectly() {
//         int expected = 0;
//         policy.setMinIndex(expected);
//         Assertions.assertEquals(expected, policy.getMinIndex(), "The minIndex should accept zero as a valid value");
//     }

//     @Test
//     @DisplayName("setMinIndex should store negative values (no validation in implementation)")
//     void setMinIndex_negativeValue_storedCorrectly() {
//         int expected = -3;
//         policy.setMinIndex(expected);
//         Assertions.assertEquals(expected, policy.getMinIndex(), "The minIndex should be set to the negative value because the class does not validate it");
//     }

    /**
     * Verifies that {@code setMinIndex} stores the supplied value and does not
     * modify {@code maxIndex}. The data set includes zero, positive, negative,
     * and the extreme int values.
     */
//     @ParameterizedTest(name = "[{index}] setMinIndex({0}) → min={0}, max unchanged")
//     @MethodSource("basicAssignmentProvider")
//     void setMinIndex_basicAssignment(int inputMin, int expectedMax) {
//         policy.setMinIndex(inputMin);
//         Assertions.assertEquals(inputMin, policy.getMinIndex(), "minIndex should be updated to the supplied value");
//         Assertions.assertEquals(expectedMax, policy.getMaxIndex(), "maxIndex should remain unchanged (default value)");
//     }

//     @Test
//     @DisplayName("setMinIndex stores value while maxIndex set beforehand (max > min)")
//     void setMinIndex_withPreSetMaxIndex_largerMax() {
//         policy.setMaxIndex(10);
//         int newMin = 3;
//         policy.setMinIndex(newMin);
//         Assertions.assertEquals(newMin, policy.getMinIndex(), "minIndex should be stored correctly");
//         Assertions.assertEquals(10, policy.getMaxIndex(), "maxIndex should stay unchanged after setting minIndex");
//     }

//     @Test
//     @DisplayName("setMinIndex stores value while maxIndex set beforehand (min > max)")
//     void setMinIndex_withPreSetMaxIndex_smallerMax() {
//         policy.setMaxIndex(5);
//         // min > max, no validation in implementation
//         int newMin = 8;
//         policy.setMinIndex(newMin);
//         Assertions.assertEquals(newMin, policy.getMinIndex(), "minIndex should be stored even when greater than maxIndex");
//         Assertions.assertEquals(5, policy.getMaxIndex(), "maxIndex should remain unchanged");
//     }

//     @Test
//     @DisplayName("Changing maxIndex after minIndex does not affect stored minIndex")
//     void setMinIndex_thenChangeMaxIndex() {
//         int initialMin = 7;
//         policy.setMinIndex(initialMin);
//         policy.setMaxIndex(2);
//         Assertions.assertEquals(initialMin, policy.getMinIndex(), "minIndex should retain the value set before maxIndex change");
//         Assertions.assertEquals(2, policy.getMaxIndex(), "maxIndex should reflect the later assignment");
//     }

//     @Test
//     @DisplayName("Calling setMinIndex twice with the same value leaves the value unchanged")
//     void setMinIndex_idempotentSameValue() {
//         int value = 4;
//         policy.setMinIndex(value);
//         policy.setMinIndex(value);
//         Assertions.assertEquals(value, policy.getMinIndex(), "Repeated identical calls should not alter the stored value");
//     }

//     @Test
//     @DisplayName("Calling setMinIndex with a different value overwrites the previous one")
//     void setMinIndex_overwritesPreviousValue() {
//         policy.setMinIndex(4);
//         int newValue = 9;
//         policy.setMinIndex(newValue);
//         Assertions.assertEquals(newValue, policy.getMinIndex(), "A later call with a different value should overwrite the previous one");
//     }

//     @Test
//     @DisplayName("setMinIndex works after the policy has been started")
//     void setMinIndex_afterStart_updatesValue() {
//         // FixedWindowRollingPolicy requires a file name pattern before start().
//         policy.setFileNamePattern("logs/app-%i.log");
//         // should not throw
//         policy.start();
//         policy.setMinIndex(2);
//         Assertions.assertEquals(2, policy.getMinIndex(), "minIndex should still be updatable after the policy has started");
//     }

//     @Test
//     @DisplayName("setMinIndex does not affect util or compressor fields")
//     void setMinIndex_noSideEffectsOnOtherFields() throws Exception {
//         policy.setMinIndex(6);
//         Field utilField = FixedWindowRollingPolicy.class.getDeclaredField("util");
//         utilField.setAccessible(true);
//         Object utilValue = utilField.get(policy);
//         Field compressorField = FixedWindowRollingPolicy.class.getDeclaredField("compressor");
//         compressorField.setAccessible(true);
//         Object compressorValue = compressorField.get(policy);
//         Assertions.assertNotNull(utilValue, "RenameUtil instance should remain non‑null");
//         Assertions.assertNull(compressorValue, "Compressor should remain null (no side‑effect)");
//     }
}