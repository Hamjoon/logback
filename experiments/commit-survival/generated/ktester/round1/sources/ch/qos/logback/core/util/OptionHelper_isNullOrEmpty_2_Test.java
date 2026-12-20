package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OptionHelper_isNullOrEmpty_2_Test {

    /**
     * Supplies the arguments for {@link #testIsNullOrEmptyParameterized(Object[], boolean, String)}.
     *
     * <p>Each {@link Arguments} entry mirrors a JSON test case, constructing the
     * appropriate array instance (including reflection‑based creation) and the
     * expected boolean result.</p>
     */
    private static Stream<Arguments> provideIsNullOrEmptyCases() {
        return Stream.of(// 1. null reference
        Arguments.of(null, true, "When the input array reference is null, the method should return true."), // 2. empty Object[]
        Arguments.of(new Object[0], true, "When the input array is instantiated but has length 0, the method should return true."), // 3. mixed content, length > 0
        Arguments.of(new Object[] { "a", 1, null }, false, "When the input array contains elements (including null elements) and length > 0, the method should return false."), // 4. single null element
        Arguments.of(new Object[] { null }, false, "Array with a single null element has length 1, so the method should return false."), // 5. single non‑null element
        Arguments.of(new Object[] { "test" }, false, "Array with a single non‑null element (length 1) should return false."), // 6. empty String[]
        Arguments.of(new String[0], true, "An empty String[] (covariant to Object[]) has length 0, expecting true."), // 7. non‑empty String[]
        Arguments.of(new String[] { "x", "y" }, false, "A non‑empty String[] (length 2) should return false."), // 8. empty two‑dimensional Object array (Object[][]) – length 0
        Arguments.of(new Object[0][0], true, "An empty two‑dimensional Object array (Object[][]) has length 0, expecting true."), // 9. non‑empty two‑dimensional Object array – length 2
        Arguments.of(new Object[][] { { "a", "b" }, { "c" } }, false, "A non‑empty two‑dimensional Object array (length 2) should return false."), // 10. empty array created via reflection
        Arguments.of((Object[]) Array.newInstance(Object.class, 0), true, "An empty array created via reflection has length 0, expecting true."), // 11. non‑empty array created via reflection (length 3)
        Arguments.of((Object[]) Array.newInstance(Object.class, 3), false, "A non‑empty array created via reflection (length 3) should return false."));
    }

    @Test
    @DisplayName("isNullOrEmpty should return true for a null array")
    void testNullArray() {
        Object[] array = null;
        assertTrue(OptionHelper.isNullOrEmpty(array), "Expected true when the input array is null");
    }

    @Test
    @DisplayName("isNullOrEmpty should return true for an empty array")
    void testEmptyArray() {
        Object[] array = new Object[0];
        assertTrue(OptionHelper.isNullOrEmpty(array), "Expected true when the input array has length 0");
    }

    @Test
    @DisplayName("isNullOrEmpty should return false for a non‑empty array")
    void testNonEmptyArray() {
        Object[] array = new Object[] { "a", "b", "c" };
        assertFalse(OptionHelper.isNullOrEmpty(array), "Expected false when the input array contains elements");
    }

    @Test
    @DisplayName("isNullOrEmpty should ignore array contents and only consider length")
    void testArrayWithNullElements() {
        Object[] array = new Object[] { null, null };
        assertFalse(OptionHelper.isNullOrEmpty(array), "Expected false because the array length is > 0 even though elements are null");
    }

    @Test
    @DisplayName("isNotEmtpy should be the logical negation of isNullOrEmpty")
    void testIsNotEmtpyOpposite() {
        Object[] nullArray = null;
        Object[] emptyArray = new Object[0];
        Object[] nonEmptyArray = new Object[] { "x" };
        assertFalse(OptionHelper.isNotEmtpy(nullArray), "isNotEmtpy should return false for null array");
        assertFalse(OptionHelper.isNotEmtpy(emptyArray), "isNotEmtpy should return false for empty array");
        assertTrue(OptionHelper.isNotEmtpy(nonEmptyArray), "isNotEmtpy should return true for non‑empty array");
    }

    /**
     * Parameterized test that iterates over all cases described in the JSON
     * test data. The {@code description} argument is used as the display name
     * for each invocation, making the test report self‑documenting.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideIsNullOrEmptyCases")
    @DisplayName("isNullOrEmpty – parameterized scenarios")
    void testIsNullOrEmptyParameterized(Object[] array, boolean expected, String description) {
        assertEquals(expected, OptionHelper.isNullOrEmpty(array), () -> "Failed case: " + description);
    }
}
