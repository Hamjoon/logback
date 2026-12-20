package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TagUtil_unifiedTag_Test {

    @Mock
    Model // mock of the Model dependency
    model;

    /**
     * Supplies normal test data:
     * - Upper‑case first character → lower‑cased first character, rest unchanged.
     * - Already lower‑case first character → unchanged.
     * - Single character cases for both upper and lower case.
     */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// typical mixed case
        arguments("Test", "test"), // already lower case
        arguments("test", "test"), // single upper‑case character
        arguments("T", "t"), // single lower‑case character
        arguments("t", "t"));
    }

    @Test
    void unifiedTag_ShouldConvertFirstCharToLowerCase_WhenTagStartsWithUpperCase() {
        // given
        when(model.getTag()).thenReturn("HelloWorld");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("helloWorld", result);
        verify(model, times(1)).getTag();
    }

    @Test
    void unifiedTag_ShouldReturnTagUnchanged_WhenTagStartsWithLowerCase() {
        // given
        when(model.getTag()).thenReturn("logbackConfig");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("logbackConfig", result);
        verify(model, times(1)).getTag();
    }

    @Test
    void unifiedTag_ShouldReturnEmptyString_WhenTagIsEmpty() {
        // given
        when(model.getTag()).thenReturn("");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("", result);
        verify(model, times(1)).getTag();
    }

    @Test
    void unifiedTag_ShouldHandleSingleCharacterUpperCase() {
        // given
        when(model.getTag()).thenReturn("A");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("a", result);
        verify(model, times(1)).getTag();
    }

    @Test
    void unifiedTag_ShouldHandleSingleCharacterLowerCase() {
        // given
        when(model.getTag()).thenReturn("z");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("z", result);
        verify(model, times(1)).getTag();
    }

    /* -------------------------------------------------------------
     * Normal (non‑exceptional) scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] tag=''{0}'' → expected=''{1}''")
    @MethodSource("normalCasesProvider")
    void unifiedTag_ShouldReturnExpectedResult_ForVariousTags(String tag, String expected) {
        // given: the mock model returns the supplied tag
        when(model.getTag()).thenReturn(tag);
        // when: the method under test is invoked
        String result = TagUtil.unifiedTag(model);
        // then: the result matches the expectation and the mock was used exactly once
        assertEquals(expected, result, "Unified tag did not match expected value");
        verify(model, times(1)).getTag();
        // reset mock for next iteration (not strictly necessary because each test gets a fresh mock)
        reset(model);
    }

    @Test
    void unifiedTag_ShouldThrowNullPointerException_WhenModelIsNull() {
        // given: a null model reference
        Model nullModel = null;
        // when/then: invoking the method should throw NPE
        assertThrows(NullPointerException.class, () -> TagUtil.unifiedTag(nullModel), "Expected NullPointerException when model is null");
    }

    @Test
    void unifiedTag_ShouldThrowNullPointerException_WhenTagIsNull() {
        // given: model returns null for getTag()
        when(model.getTag()).thenReturn(null);
        // when/then: invoking the method should throw NPE because of charAt on null
        assertThrows(NullPointerException.class, () -> TagUtil.unifiedTag(model), "Expected NullPointerException when tag is null");
        verify(model, times(1)).getTag();
    }

    @Test
    void unifiedTag_ShouldThrowStringIndexOutOfBoundsException_WhenTagIsEmpty() {
        // given: model returns an empty string
        when(model.getTag()).thenReturn("");
        // when/then: charAt(0) on empty string throws StringIndexOutOfBoundsException
        assertThrows(StringIndexOutOfBoundsException.class, () -> TagUtil.unifiedTag(model), "Expected StringIndexOutOfBoundsException when tag is empty");
        verify(model, times(1)).getTag();
    }
}
