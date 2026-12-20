package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TagUtil_unifiedTag_Test {

    @Mock
    private Model // mock of the dependency
    model;

    // for manual mock cleanup (optional)
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the @Mock fields (MockitoExtension already does this,
        // but keeping the reference allows explicit close in @AfterEach if desired).
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the mock to avoid interaction bleed‑over between tests.
        reset(model);
        // Close the mock context (helps with strict stubbing in newer Mockito versions).
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Provides a stream of arguments covering normal returns as well as
     * expected exception scenarios.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>the tag string to be returned by {@code Model#getTag()} (null if the model itself is null)</li>
     *   <li>the expected outcome – either a {@link String} (normal case) or a {@link Class}
     *       representing the exception that should be thrown</li>
     *   <li>a textual description (used as the display name of the parameterised test)</li>
     *   <li>a {@code boolean} indicating whether the {@code Model} argument itself should be {@code null}</li>
     * </ul>
     * </p>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> unifiedTagProvider() {
        return Stream.of(// Uppercase first character
        arguments("Hello", "hello", "Uppercase first character – \"Hello\" → \"hello\"", false), arguments("A", "a", "Uppercase single‑character tag – \"A\" → \"a\"", false), arguments("XMLParser", "xMLParser", "Uppercase first character with subsequent capitals – \"XMLParser\" → \"xMLParser\"", false), // Non‑uppercase first character
        arguments("world", "world", "Already lower‑case – \"world\" stays unchanged", false), arguments("1test", "1test", "Digit as first character – unchanged", false), arguments("!exclaim", "!exclaim", "Punctuation as first character – unchanged", false), // Edge cases / exceptions
        arguments("", StringIndexOutOfBoundsException.class, "Empty string – charAt(0) throws StringIndexOutOfBoundsException", false), arguments(null, NullPointerException.class, "Tag is null – dereferencing throws NullPointerException", false), // Unicode uppercase first character
        arguments("Äpfel", "äpfel", "German capital A with umlaut – lower‑cased correctly", false), arguments("Éclair", "éclair", "Latin capital E with acute – lower‑cased correctly", false), arguments("Ωmega", "ωmega", "Greek capital Omega – lower‑cased correctly", false), // Titlecase first character
        arguments("ǅen", "ǆen", "Titlecase character (ǅ) – lower‑cased to ǆ", false), // Whitespace or control first character
        arguments(" hello", " hello", "Leading space – unchanged", false), arguments("\tTabStart", "\tTabStart", "Leading tab – unchanged", false), // Non‑letter first character that is not covered yet
        arguments("ßtest", "ßtest", "German sharp‑s (lowercase) – unchanged", false), // Surrogate pair (emoji) as first character
        arguments("😀smile", "😀smile", "Emoji as first character – unchanged", false), // Lowercase single‑character tag
        arguments("b", "b", "Single lower‑case character – unchanged", false), // Null model argument
        arguments(null, NullPointerException.class, "Null model argument – invoking getTag() throws NullPointerException", true));
    }

    @Test
    void whenTagStartsWithUpperCase_thenFirstCharIsLowerCased() {
        // given
        when(model.getTag()).thenReturn("HelloWorld");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("helloWorld", result, "The first character should be lower‑cased while the rest stays unchanged");
        // ensure interaction
        verify(model, times(1)).getTag();
    }

    @Test
    void whenTagStartsWithLowerCase_thenTagIsReturnedUnchanged() {
        // given
        when(model.getTag()).thenReturn("logback");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("logback", result, "Tag that already starts with a lower‑case letter must be returned as‑is");
        verify(model, times(1)).getTag();
    }

    @Test
    void whenTagIsSingleUpperCaseLetter_thenItIsLowerCased() {
        // given
        when(model.getTag()).thenReturn("A");
        // when
        String result = TagUtil.unifiedTag(model);
        // then
        assertEquals("a", result);
        verify(model, times(1)).getTag();
    }

    @Test
    void whenTagIsEmptyString_thenStringIndexOutOfBoundsExceptionIsThrown() {
        // given
        when(model.getTag()).thenReturn("");
        // when / then
        assertThrows(StringIndexOutOfBoundsException.class, () -> TagUtil.unifiedTag(model), "Calling unifiedTag with an empty tag should throw StringIndexOutOfBoundsException");
        verify(model, times(1)).getTag();
    }

    @Test
    void whenTagIsNull_thenNullPointerExceptionIsThrown() {
        // given
        when(model.getTag()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> TagUtil.unifiedTag(model), "Calling unifiedTag with a null tag should throw NullPointerException");
        verify(model, times(1)).getTag();
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("unifiedTagProvider")
    void unifiedTag_behaviour(String tag, Object expected, String description, boolean modelIsNull) {
        // Arrange ----------------------------------------------------
        Model modelInstance = modelIsNull ? null : mock(Model.class);
        if (!modelIsNull) {
            // Stub getTag() to return the supplied tag (which may itself be null)
            when(modelInstance.getTag()).thenReturn(tag);
        }
        // Act & Assert -----------------------------------------------
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> TagUtil.unifiedTag(modelInstance), description);
        } else {
            // Expected a normal string result
            String result = TagUtil.unifiedTag(modelInstance);
            assertEquals(expected, result, description);
        }
        // Verify interaction (only when a real mock was used)
        if (!modelIsNull) {
            verify(modelInstance, times(1)).getTag();
        }
    }
}
