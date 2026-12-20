package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class TimeBasedRollingPolicy_setTotalSizeCap_Test {

    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        policy = new TimeBasedRollingPolicy<>();
    }

    /**
     * Test data for the "setTotalSizeCap behavior" group.
     */
    private static Stream<Arguments> behaviorGroupProvider() {
        return Stream.of(// 1️⃣ bounded 10 MiB
        Arguments.of(new FileSize[] { new FileSize(10 * 1024 * 1024L) }, new FileSize(10 * 1024 * 1024L), false, null, "Setting a bounded size (10 MiB) should store the value and make the policy bounded."), // 2️⃣ explicit unbounded constant
        Arguments.of(new FileSize[] { new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP) }, new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP), true, null, "Setting the special unbounded constant should be recognized as an unbounded cap."), // 3️⃣ zero‑byte cap (still bounded)
        Arguments.of(new FileSize[] { new FileSize(0L) }, new FileSize(0L), false, null, "Zero‑byte cap is a valid bounded value; the policy must keep it as a bounded cap."), // 4️⃣ null argument → NPE
        Arguments.of(new FileSize[] { null }, null, false, NullPointerException.class, "Passing null should cause a NPE because the method calls totalSizeCap.toString() before assignment."));
    }

    /**
     * Test data for the "setTotalSizeCap edge cases" group.
     */
    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// 1️⃣ maximum long value
        Arguments.of(new FileSize[] { new FileSize(Long.MAX_VALUE) }, new FileSize(Long.MAX_VALUE), false, null, "Setting the maximum possible long value should be stored as a bounded cap."), // 2️⃣ negative size (FileSize permits it)
        Arguments.of(new FileSize[] { new FileSize(-1L) }, new FileSize(-1L), false, null, "A negative size is technically allowed by FileSize; the policy should keep the value and still consider the cap bounded."), // 3️⃣ two successive calls – last wins
        Arguments.of(new FileSize[] { new FileSize(5 * 1024 * 1024L), new FileSize(15 * 1024 * 1024L) }, new FileSize(15 * 1024 * 1024L), false, null, "Calling setTotalSizeCap twice should overwrite the previous value; the last call determines the effective cap."), // 4️⃣ unbounded → bounded transition
        Arguments.of(new FileSize[] { new FileSize(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP), new FileSize(1 * 1024 * 1024L) }, new FileSize(1 * 1024 * 1024L), false, null, "Switching from the special unbounded constant to a bounded value must update the internal state accordingly."), // 5️⃣ non‑zero → zero reset
        Arguments.of(new FileSize[] { new FileSize(10 * 1024 * 1024L), new FileSize(0L) }, new FileSize(0L), false, null, "After setting a non‑zero cap, resetting it to zero should result in a zero‑byte bounded cap."));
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
        // Use reflection to obtain the private helper method once
        Method isUnboundedMethod = TimeBasedRollingPolicy.class.getDeclaredMethod("isUnboundedTotalSizeCap");
        isUnboundedMethod.setAccessible(true);
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        // If an exception is expected, the first (and only) call should throw it.
        if (expectedEx != null) {
            assertThrows(expectedEx, () -> policy.setTotalSizeCap(inputs[0]), "Expected " + expectedEx.getSimpleName() + " when passing null.");
            return;
        }
        // Apply each input sequentially (covers single‑call and multi‑call scenarios)
        for (FileSize fs : inputs) {
            policy.setTotalSizeCap(fs);
        }
        // Verify the stored field value
        FileSize actualSize = (FileSize) totalSizeCapField.get(policy);
        assertEquals(expectedSize, actualSize, "totalSizeCap field should match the last value supplied.");
        // Verify the unbounded helper result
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
        // Reflection setup (same as above)
        Method isUnboundedMethod = TimeBasedRollingPolicy.class.getDeclaredMethod("isUnboundedTotalSizeCap");
        isUnboundedMethod.setAccessible(true);
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        if (expectedEx != null) {
            // For completeness – currently no edge case expects an exception,
            // but the pattern is kept for future extensions.
            assertThrows(expectedEx, () -> policy.setTotalSizeCap(inputs[0]), "Expected exception was not thrown.");
            return;
        }
        // Apply all inputs in order
        for (FileSize fs : inputs) {
            policy.setTotalSizeCap(fs);
        }
        // Assert final state
        FileSize actualSize = (FileSize) totalSizeCapField.get(policy);
        assertEquals(expectedSize, actualSize, "totalSizeCap field should equal the last supplied FileSize.");
        boolean actualUnbounded = (boolean) isUnboundedMethod.invoke(policy);
        assertEquals(expectedUnbound, actualUnbounded, "isUnboundedTotalSizeCap() should return the expected bounded/unbounded flag.");
    }
}
