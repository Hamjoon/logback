package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OptionHelper_isNotEmtpy_Test {

    /**
     * Simple POJO used to simulate user‑defined objects in the test data.
     * Equality is based on the {@code id} field to keep the class lightweight.
     */
    private static final class CustomObject {

        private final int id;

        CustomObject(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObject))
                return false;
            CustomObject that = (CustomObject) o;
            return this.id == that.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "CustomObject{id=" + id + '}';
        }
    }

    /**
     * Provides the additional edge‑case inputs together with the expected
     * result. Each {@link Arguments} element contains:
     * <ul>
     *   <li>the {@code Object[]} to pass to {@code isNotEmtpy}</li>
     *   <li>the expected boolean outcome</li>
     *   <li>a short description used as the assertion message</li>
     * </ul>
     */
    static Stream<Arguments> additionalEdgeCases() {
        // 1. Array of length 1 whose sole element is null
        Object[] case1 = new Object[] { null };
        // 2. Mixed‑type array containing null, a String and an Integer
        Object[] case2 = new Object[] { null, "text", 42 };
        // 3. Object[] that holds other arrays (primitive int[] and String[])
        int[] intArray = new int[] { 1, 2, 3 };
        String[] strArray = new String[] { "a", "b" };
        Object[] case3 = new Object[] { intArray, strArray };
        // 4. Array containing user‑defined objects
        CustomObject obj1 = new CustomObject(1);
        CustomObject obj2 = new CustomObject(2);
        Object[] case4 = new Object[] { obj1, obj2 };
        // 5. Relatively large array (20 elements)
        Object[] case5 = new Object[20];
        for (int i = 0; i < 20; i++) {
            case5[i] = "elem" + (i + 1);
        }
        return Stream.of(Arguments.of(case1, true, "Array of length 1 with a null element should be non‑empty"), Arguments.of(case2, true, "Mixed‑type array (null, String, Integer) should be non‑empty"), Arguments.of(case3, true, "Array holding other arrays should be non‑empty"), Arguments.of(case4, true, "Array of custom objects should be non‑empty"), Arguments.of(case5, true, "Large array (20 elements) should be non‑empty"));
    }

    @Test
    @DisplayName("isNotEmtpy should return false for a null array")
    void shouldReturnFalseWhenArrayIsNull() {
        // given
        Object[] array = null;
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        assertFalse(result, "Expected false when the array is null");
    }

    @Test
    @DisplayName("isNotEmtpy should return false for an empty array")
    void shouldReturnFalseWhenArrayIsEmpty() {
        // given
        Object[] array = new Object[0];
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        assertFalse(result, "Expected false when the array has length 0");
    }

    @Test
    @DisplayName("isNotEmtpy should return true for a non‑empty array")
    void shouldReturnTrueWhenArrayHasElements() {
        // given
        Object[] array = new Object[] { "element" };
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        assertTrue(result, "Expected true when the array contains at least one element");
    }

    @Test
    @DisplayName("isNotEmtpy should return true for an array containing only null elements")
    void shouldReturnTrueWhenArrayContainsOnlyNulls() {
        // given
        Object[] array = new Object[] { null, null };
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        assertTrue(result, "Expected true when the array length > 0 even if all elements are null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalEdgeCases")
    @DisplayName("OptionHelper.isNotEmtpy(Object[]) – additional edge cases")
    void shouldHandleAdditionalEdgeCases(Object[] array, boolean expected, String description) {
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        assertEquals(expected, result, description);
    }
}