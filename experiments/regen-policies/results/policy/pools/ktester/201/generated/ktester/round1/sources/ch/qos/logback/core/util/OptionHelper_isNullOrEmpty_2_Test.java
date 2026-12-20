package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OptionHelper_isNullOrEmpty_2_Test {

    @Test
    @DisplayName("isNullOrEmpty should return true for a null array")
    void returnsTrueWhenArrayIsNull() {
        // given
        Object[] array = null;
        // when
        boolean result = OptionHelper.isNullOrEmpty(array);
        // then
        assertTrue(result, "Expected true when the array reference is null");
    }

    @Test
    @DisplayName("isNullOrEmpty should return true for an empty array")
    void returnsTrueWhenArrayIsEmpty() {
        // given
        Object[] array = new Object[0];
        // when
        boolean result = OptionHelper.isNullOrEmpty(array);
        // then
        assertTrue(result, "Expected true when the array length is zero");
    }

    @Test
    @DisplayName("isNullOrEmpty should return false for a non‑empty array")
    void returnsFalseWhenArrayIsNonEmpty() {
        // given
        Object[] array = new Object[] { "element1", "element2" };
        // when
        boolean result = OptionHelper.isNullOrEmpty(array);
        // then
        assertFalse(result, "Expected false when the array contains elements");
    }

    @Test
    @DisplayName("isNullOrEmpty should return false for a non‑empty array that contains null elements")
    void returnsFalseWhenArrayContainsNullElements() {
        // given
        Object[] array = new Object[] { null, null };
        // when
        boolean result = OptionHelper.isNullOrEmpty(array);
        // then
        assertFalse(result, "Expected false when the array length is > 0 even if its elements are null");
    }

    @Test
    @DisplayName("isNullOrEmpty should return false for a single‑element array")
    void returnsFalseWhenArrayHasSingleElement() {
        // given
        Object[] array = new Object[] { "onlyOne" };
        // when
        boolean result = OptionHelper.isNullOrEmpty(array);
        // then
        assertFalse(result, "Expected false for an array with a single element");
    }
}
