package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TagUtil_unifiedTag_Test {

    @Mock
    private Model // mock of the dependency
    model;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference
        reset(model);
    }

    private static Stream<Arguments> provideUppercaseTags() {
        return Stream.of(Arguments.of("Hello", "hello"), Arguments.of("A", "a"), Arguments.of("World", "world"), // Unicode uppercase
        Arguments.of("Äbc", "äbc"));
    }

    private static Stream<Arguments> provideLowercaseTags() {
        return Stream.of(Arguments.of("hello", "hello"), Arguments.of("h", "h"), // German sharp‑s (lowercase)
        Arguments.of("ßabc", "ßabc"));
    }

    private static Stream<Arguments> provideNonLetterTags() {
        return Stream.of(Arguments.of("1abc", "1abc"), Arguments.of("#Tag", "#Tag"), // leading whitespace
        Arguments.of(" abc", " abc"));
    }

    private static Stream<Arguments> provideMixedCaseTags() {
        return Stream.of(// first char already lower
        Arguments.of("hELLO", "hELLO"), // first char upper, rest unchanged
        Arguments.of("AHELLO", "aHELLO"));
    }

    @Test
    void unifiedTag_ShouldConvertFirstCharToLowerCase_WhenUpperCase() {
        // given
        when(model.getTag()).thenReturn("HelloWorld");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("helloWorld", result);
        verify(model, times(1)).getTag();
    }

    @Test
    void unifiedTag_ShouldReturnOriginalTag_WhenFirstCharIsNotUpperCase() {
        // given
        when(model.getTag()).thenReturn("alreadyLower");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("alreadyLower", result);
        verify(model, times(1)).getTag();
    }

    @Test
    void unifiedTag_ShouldHandleSingleCharacterTag() {
        // given
        when(model.getTag()).thenReturn("A");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("a", result);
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

    /* -------------------------------------------------------------
     *  Non‑letter first character handling
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] tag=''{0}'' → expected=''{1}''")
    @MethodSource("provideNonLetterTags")
    void unifiedTag_ShouldReturnOriginalTag_WhenFirstCharIsNonLetter(String tag, String expected) {
        // given
        when(model.getTag()).thenReturn(tag);
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals(expected, result);
        verify(model, times(1)).getTag();
    }

    /* -------------------------------------------------------------
     *  Mixed case after first character handling
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] tag=''{0}'' → expected=''{1}''")
    @MethodSource("provideMixedCaseTags")
    void unifiedTag_ShouldHandleMixedCaseCorrectly(String tag, String expected) {
        // given
        when(model.getTag()).thenReturn(tag);
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals(expected, result);
        verify(model, times(1)).getTag();
    }

    /* -------------------------------------------------------------
     *  Empty string handling – expect StringIndexOutOfBoundsException
     * ------------------------------------------------------------- */
    @Test
    void unifiedTag_ShouldThrowStringIndexOutOfBoundsException_WhenTagIsEmpty() {
        // given
        when(model.getTag()).thenReturn("");
        // when / then
        assertThrows(StringIndexOutOfBoundsException.class, () -> TagUtil.unifiedTag(model));
        verify(model, times(1)).getTag();
    }

    /* -------------------------------------------------------------
     *  Null tag handling – expect NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void unifiedTag_ShouldThrowNullPointerException_WhenTagIsNull() {
        // given
        when(model.getTag()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> TagUtil.unifiedTag(model));
        verify(model, times(1)).getTag();
    }

    /* -------------------------------------------------------------
     *  Null model handling – expect NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void unifiedTag_ShouldThrowNullPointerException_WhenModelIsNull() {
        // when / then
        assertThrows(NullPointerException.class, () -> TagUtil.unifiedTag(null));
        // No interaction with the mock is expected
    }
}
