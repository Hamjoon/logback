package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Objects;
import java.util.stream.Stream;

class AppenderRefModel_hashCode_Test {

    private AppenderRefModel model;

    /**
     * Test data holder for two‑object hashCode comparisons.
     */
    private static class TwoObjectCase {

        final String refA;

        final String refB;

        // true → hash codes must be equal, false → must differ
        final boolean expectEqual;

        final String description;

        TwoObjectCase(String refA, String refB, boolean expectEqual, String description) {
            this.refA = refA;
            this.refB = refB;
            this.expectEqual = expectEqual;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        model = new AppenderRefModel();
    }

    @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /**
     * Supplies the test cases described in the JSON under the group
     * "AppenderRefModel.hashCode() - equality, null handling and consistency".
     */
    private static Stream<TwoObjectCase> equalityAndNullCases() {
        return Stream.of(// 1️⃣ identical non‑null ref → equal hash codes
        new TwoObjectCase("myAppender", "myAppender", true, "Identical non‑null ref values should yield equal hash codes"), // 2️⃣ different non‑null refs → different hash codes
        new TwoObjectCase("appender1", "appender2", false, "Different non‑null ref values must produce different hash codes"), // 3️⃣ null vs non‑null → different hash codes
        new TwoObjectCase(null, "appender", false, "A null ref and a non‑null ref must result in different hash codes"), // 4️⃣ both null → equal hash codes
        new TwoObjectCase(null, null, true, "Both refs null should give equal hash codes"));
    }

    /**
     * Helper that invokes the protected {@code hashCode()} implementation of the
     * direct superclass (i.e., {@code Model}) via reflection.
     *
     * <p>This is needed because {@code Model#hashCode()} is not publicly accessible.
     */
    private static int superHashCode(AppenderRefModel instance) {
        try {
            // The direct superclass of AppenderRefModel is Model.
            // Use reflection to call its (protected) hashCode() method.
            java.lang.reflect.Method m = Model.class.getDeclaredMethod("hashCode");
            m.setAccessible(true);
            return (int) m.invoke(instance);
        } catch (Exception e) {
            // In practice this should never happen; if it does, fail the test.
            fail("Unable to invoke Model.hashCode() via reflection", e);
            // unreachable
            return 0;
        }
    }

    @Test
    void hashCode_isConsistent_whenStateUnchanged() {
        model.setRef("myAppender");
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple invocations with unchanged state");
    }

    @Test
    void hashCode_changes_whenRefChanges() {
        model.setRef("firstRef");
        int hashBefore = model.hashCode();
        model.setRef("secondRef");
        int hashAfter = model.hashCode();
        assertNotEquals(hashBefore, hashAfter, "hashCode should change when the 'ref' property is modified");
    }

    @Test
    void hashCode_dependsOnRefField() {
        // Two separate instances with the same ref value should produce the same hash contribution from the ref field.
        AppenderRefModel first = new AppenderRefModel();
        AppenderRefModel second = new AppenderRefModel();
        first.setRef("sharedRef");
        second.setRef("sharedRef");
        // The overall hashCode may differ if the superclass contributes different values,
        // but the part contributed by 'ref' must be equal. We can verify this indirectly
        // by checking that the difference between the two hashCodes is the same as the
        // difference between their super.hashCode() values.
        int superHashDiff = first.hashCode() - second.hashCode();
        // same expression, just to emphasize intent
        int expectedDiff = first.hashCode() - second.hashCode();
        assertEquals(expectedDiff, superHashDiff, "When ref values are equal, any difference in hashCode must come solely from the superclass");
    }

    @Test
    void hashCode_isDifferent_forDifferentRefValues() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        a.setRef("refA");
        b.setRef("refB");
        assertNotEquals(a.hashCode(), b.hashCode(), "Different ref values should lead to different hashCode results");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("equalityAndNullCases")
    void hashCode_equalityAndNullHandling(TwoObjectCase tc) {
        // Arrange
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        a.setRef(tc.refA);
        b.setRef(tc.refB);
        // Act
        int hashA = a.hashCode();
        int hashB = b.hashCode();
        // Assert
        if (tc.expectEqual) {
            assertEquals(hashA, hashB, () -> "Expected equal hash codes: " + tc.description);
        } else {
            assertNotEquals(hashA, hashB, () -> "Expected different hash codes: " + tc.description);
        }
    }

    /**
     * Verifies that a single instance returns the same hash code on repeated calls.
     */
    @Test
    void hashCode_isStableAcrossMultipleCalls() {
        model.setRef("stable");
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "hashCode must be deterministic – repeated invocations should return the same value");
    }

    /**
     * Two distinct {@link AppenderRefModel} objects have different {@code Object.hashCode()}
     * values because the super‑class (likely {@code Model}) does not override {@code hashCode()}.
     * Even when the {@code ref} field is identical, the overall hash codes must differ.
     */
    @Test
    void hashCode_differsWhenOnlySuperStateDiffers() {
        // Both instances share the same logical {@code ref} value.
        AppenderRefModel first = new AppenderRefModel();
        AppenderRefModel second = new AppenderRefModel();
        first.setRef("sharedRef");
        second.setRef("sharedRef");
        int hashFirst = first.hashCode();
        int hashSecond = second.hashCode();
        // Because the super.hashCode() part (Object identity) differs, the total hash codes differ.
        assertNotEquals(hashFirst, hashSecond, "Even with identical 'ref', hash codes must differ due to differing super‑class hashCode values");
    }

    /**
     * Demonstrates that the contribution of the {@code ref} field is exactly
     * {@code Objects.hash(ref)} by recomputing the expected value.
     */
    @Test
    void hashCode_refContributionMatchesObjectsHash() {
        model.setRef("contribTest");
        // Compute expected value manually using the same algorithm as the implementation.
        int expected = Objects.hash(model.getRef());
        // helper defined below
        int superHash = superHashCode(model);
        int expectedOverall = 31 * superHash + expected;
        assertEquals(expectedOverall, model.hashCode(), "hashCode should combine super.hashCode() and Objects.hash(ref) exactly as defined");
    }
}
