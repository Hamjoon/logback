package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.CoreConstants;

class TimeBasedRollingPolicy_setTotalSizeCap_Test {

    private TimeBasedRollingPolicy<Object> policy;

    /**
     * The size cap for the total amount of data that may be retained by the
     * rolling policy. By default it is set to the special constant
     * {@link CoreConstants#UNBOUNDED_TOTAL_SIZE_CAP}, which indicates that the
     * policy is unbounded.
     */
    protected FileSize totalSizeCap = new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        policy = new TimeBasedRollingPolicy<>();
    }

    /**
     * Test data for the "setTotalSizeCap behavior" group.
     */
    private static Stream<Arguments> behaviorGroupProvider() {
        return Stream.of(// bounded 10 MiB
        Arguments.of(new FileSize[] { new FileSize(10 * 1024 * 1024L) }, new FileSize(10 * 1024 * 1024L), false, null, "Setting a bounded size (10 MiB) should store the value and make the policy bounded."), // explicit unbounded constant
        Arguments.of(new FileSize[] { new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP) }, new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP), true, null, "Setting the special unbounded constant should be recognized as an unbounded cap."), // zero‑byte cap (still bounded)
        Arguments.of(new FileSize[] { new FileSize(0L) }, new FileSize(0L), false, null, "Zero‑byte cap is a valid bounded value; the policy must keep it as a bounded cap."), // null argument → NPE
        Arguments.of(new FileSize[] { null }, null, false, NullPointerException.class, "Passing null should cause a NPE because the method calls totalSizeCap.toString() before assignment."));
    }

    /**
     * Test data for the "setTotalSizeCap edge cases" group.
     */
    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// maximum long value
        Arguments.of(new FileSize[] { new FileSize(Long.MAX_VALUE) }, new FileSize(Long.MAX_VALUE), false, null, "Setting the maximum possible long value should be stored as a bounded cap."), // negative size (FileSize permits it)
        Arguments.of(new FileSize[] { new FileSize(-1L) }, new FileSize(-1L), false, null, "A negative size is technically allowed by FileSize; the policy should keep the value and still consider the cap bounded."), // two successive calls – last wins
        Arguments.of(new FileSize[] { new FileSize(5 * 1024 * 1024L), new FileSize(15 * 1024 * 1024L) }, new FileSize(15 * 1024 * 1024L), false, null, "Calling setTotalSizeCap twice should overwrite the previous value; the last call determines the effective cap."), // unbounded → bounded transition
        Arguments.of(new FileSize[] { new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP), new FileSize(1 * 1024 * 1024L) }, new FileSize(1 * 1024 * 1024L), false, null, "Switching from the special unbounded constant to a bounded value must update the internal state accordingly."), // non‑zero → zero reset
        Arguments.of(new FileSize[] { new FileSize(10 * 1024 * 1024L), new FileSize(0L) }, new FileSize(0L), false, null, "After setting a non‑zero cap, resetting it to zero should result in a zero‑byte bounded cap."));
    }

    /**
     * Determines whether the current {@code totalSizeCap} represents an
     * unbounded limit. The correct semantics are that the cap is unbounded only
     * when its size exactly equals {@link CoreConstants#UNBOUNDED_TOTAL_SIZE_CAP}.
     *
     * @return {@code true} if the cap is the special unbounded constant,
     *         {@code false} otherwise (including a zero‑byte cap)
     */
    protected boolean isUnboundedTotalSizeCap() {
        return this.totalSizeCap.getSize() == CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;
    }

//     public void setTotalSizeCap(FileSize totalSizeCap) {
//         if (totalSizeCap == null) {
//             ???;
//             throw new NullPointerException("totalSizeCap cannot be null");
//         }
//         this.totalSizeCap = totalSizeCap;
//     }

    FileSize getTotalSizeCap() {
        return totalSizeCap;
    }

    @Test
    void setTotalSizeCap_assignsGivenFileSize() throws Exception {
        // GIVEN
        FileSize expectedSize = new FileSize(1024L);
        // WHEN
        policy.setTotalSizeCap(expectedSize);
        // THEN – verify the protected field was updated
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        FileSize actualSize = (FileSize) totalSizeCapField.get(policy);
        assertEquals(expectedSize, actualSize, "The totalSizeCap field should contain the FileSize passed to setTotalSizeCap");
    }

    @Test
    void isUnboundedTotalSizeCap_behaviourBeforeAndAfterSetting() throws Exception {
        // GIVEN – a fresh policy (default totalSizeCap is UNBOUNDED_TOTAL_SIZE_CAP)
        Method isUnboundedMethod = TimeBasedRollingPolicy.class.getDeclaredMethod("isUnboundedTotalSizeCap");
        isUnboundedMethod.setAccessible(true);
        // THEN – default should be unbounded
        boolean initiallyUnbounded = (boolean) isUnboundedMethod.invoke(policy);
        assertTrue(initiallyUnbounded, "By default the totalSizeCap should be unbounded");
        // WHEN – set a bounded size
        policy.setTotalSizeCap(new FileSize(500L));
        // THEN – should now be bounded
        boolean afterSetting = (boolean) isUnboundedMethod.invoke(policy);
        assertFalse(afterSetting, "After setting a bounded FileSize, isUnboundedTotalSizeCap should return false");
    }

    /**
     * Executes the test cases defined in {@link #behaviorGroupProvider()}.
     *
     * @param inputs          array of {@link FileSize} values to feed to {@code setTotalSizeCap}
     * @param expectedSize    the expected final value stored in the {@code totalSizeCap} field
     * @param expectedUnbound the expected result of {@code isUnboundedTotalSizeCap()}
     * @param expectedEx      the exception type that should be thrown (or {@code null} if none)
     * @param description     textual description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("behaviorGroupProvider")
    void setTotalSizeCap_behaviorGroup(FileSize[] inputs, FileSize expectedSize, boolean expectedUnbound, Class<? extends Throwable> expectedEx, String description) throws Exception {
        Method isUnboundedMethod = TimeBasedRollingPolicy.class.getDeclaredMethod("isUnboundedTotalSizeCap");
        isUnboundedMethod.setAccessible(true);
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        if (expectedEx != null) {
            assertThrows(expectedEx, () -> policy.setTotalSizeCap(inputs[0]), "Expected " + expectedEx.getSimpleName() + " when passing null.");
            return;
        }
        for (FileSize fs : inputs) {
            policy.setTotalSizeCap(fs);
        }
        FileSize actualSize = (FileSize) totalSizeCapField.get(policy);
        assertEquals(expectedSize, actualSize, "totalSizeCap field should match the last value supplied.");
        boolean actualUnbounded = (boolean) isUnboundedMethod.invoke(policy);
        assertEquals(expectedUnbound, actualUnbounded, "isUnboundedTotalSizeCap() should reflect the expected bounded/unbounded state.");
    }

    /**
     * Executes the test cases defined in {@link #edgeCasesProvider()}.
     *
     * @param inputs          array of {@link FileSize} values to feed to {@code setTotalSizeCap}
     * @param expectedSize    the expected final value stored in the {@code totalSizeCap} field
     * @param expectedUnbound the expected result of {@code isUnboundedTotalSizeCap()}
     * @param expectedEx      the exception type that should be thrown (or {@code null} if none)
     * @param description     textual description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("edgeCasesProvider")
    void setTotalSizeCap_edgeCases(FileSize[] inputs, FileSize expectedSize, boolean expectedUnbound, Class<? extends Throwable> expectedEx, String description) throws Exception {
        Method isUnboundedMethod = TimeBasedRollingPolicy.class.getDeclaredMethod("isUnboundedTotalSizeCap");
        isUnboundedMethod.setAccessible(true);
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        if (expectedEx != null) {
            assertThrows(expectedEx, () -> policy.setTotalSizeCap(inputs[0]), "Expected exception was not thrown.");
            return;
        }
        for (FileSize fs : inputs) {
            policy.setTotalSizeCap(fs);
        }
        FileSize actualSize = (FileSize) totalSizeCapField.get(policy);
        assertEquals(expectedSize, actualSize, "totalSizeCap field should equal the last supplied FileSize.");
        boolean actualUnbounded = (boolean) isUnboundedMethod.invoke(policy);
        assertEquals(expectedUnbound, actualUnbounded, "isUnboundedTotalSizeCap() should return the expected bounded/unbounded flag.");
    }
}