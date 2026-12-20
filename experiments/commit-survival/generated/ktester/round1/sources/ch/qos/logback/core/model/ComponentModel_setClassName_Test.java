package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ComponentModel_setClassName_Test {

    /**
     * Instance under test – created fresh before each test method.
     */
    private ComponentModel componentModel;

    @BeforeEach
    void setupBeforeEach() {
        // ComponentModel has a no‑arg constructor inherited from Model,
        // so we can instantiate it directly.
        componentModel = new ComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps GC in large test suites.
        componentModel = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// typical non‑empty class name
        Arguments.of("com.example.MyComponent", "com.example.MyComponent"), // empty string should be stored unchanged
        Arguments.of("", ""), // null should be stored as null
        Arguments.of(null, null));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of("   leadingSpace"), Arguments.of("trailingSpace   "), Arguments.of("  both sides  "));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("com.example.MyComponent$Inner$1"), Arguments.of("com.example.My-Component_2"), Arguments.of("com.example.MyComponent!@#"));
    }

    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(// Chinese characters
        Arguments.of("com.example.测试组件"), // Emoji (😀) followed by regular text
        Arguments.of("\uD83D\uDE00EmojiComponent"));
    }

    @Test
    @DisplayName("setClassName stores the provided value and getClassName returns it")
    void shouldStoreClassName() {
        // GIVEN
        String expectedClassName = "com.example.MyComponent";
        // WHEN
        componentModel.setClassName(expectedClassName);
        // THEN
        assertEquals(expectedClassName, componentModel.getClassName(), "The class name returned by getClassName() should match the value set via setClassName()");
    }

    @Test
    @DisplayName("setClassName accepts null and getClassName returns null")
    void shouldAcceptNullClassName() {
        // GIVEN
        String expectedClassName = null;
        // WHEN
        componentModel.setClassName(expectedClassName);
        // THEN
        assertNull(componentModel.getClassName(), "When null is supplied to setClassName, getClassName should return null");
    }

    @Test
    @DisplayName("subsequent calls to setClassName overwrite previous value")
    void subsequentCallsOverwritePreviousValue() {
        // GIVEN
        String firstValue = "first.Value";
        String secondValue = "second.Value";
        // WHEN
        componentModel.setClassName(firstValue);
        componentModel.setClassName(secondValue);
        // THEN
        assertEquals(secondValue, componentModel.getClassName(), "The most recent call to setClassName should determine the stored value");
    }

    /**
     * Basic functionality: typical, empty and null values.
     */
    @ParameterizedTest(name = "{index} => className={0}, expected={1}")
    @MethodSource("basicFunctionalityProvider")
    @DisplayName("setClassName stores the provided value and getClassName returns it")
    void shouldStoreClassName_basicFunctionality(String className, String expected) {
        // WHEN
        componentModel.setClassName(className);
        // THEN
        assertEquals(expected, componentModel.getClassName(), "The class name returned by getClassName() should match the value set via setClassName()");
    }

    /**
     * Whitespace handling: leading, trailing and both‑sided spaces must be preserved.
     */
    @ParameterizedTest(name = "{index} => className=\"{0}\"")
    @MethodSource("whitespaceProvider")
    @DisplayName("setClassName preserves whitespace")
    void shouldPreserveWhitespace(String className) {
        // WHEN
        componentModel.setClassName(className);
        // THEN
        assertEquals(className, componentModel.getClassName(), "Whitespace should be stored unchanged");
    }

    /**
     * Special characters: dollar signs, hyphens, underscores and punctuation are accepted as‑is.
     */
    @ParameterizedTest(name = "{index} => className=\"{0}\"")
    @MethodSource("specialCharactersProvider")
    @DisplayName("setClassName accepts special characters")
    void shouldAcceptSpecialCharacters(String className) {
        // WHEN
        componentModel.setClassName(className);
        // THEN
        assertEquals(className, componentModel.getClassName(), "Special characters should be stored without validation");
    }

    /**
     * Large input: a very long string (several thousand characters) should be stored unchanged.
     */
    @Test
    @DisplayName("setClassName stores a very long class name without truncation")
    void shouldStoreVeryLongClassName() {
        // GIVEN: generate a string of 5000 'a' characters
        StringBuilder sb = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longClassName = sb.toString();
        // WHEN
        componentModel.setClassName(longClassName);
        // THEN
        assertEquals(longClassName, componentModel.getClassName(), "The long class name should be stored exactly as supplied");
    }

    /**
     * Unicode handling: non‑ASCII characters and emoji must be preserved.
     */
    @ParameterizedTest(name = "{index} => className=\"{0}\"")
    @MethodSource("unicodeProvider")
    @DisplayName("setClassName accepts Unicode characters")
    void shouldAcceptUnicodeCharacters(String className) {
        // WHEN
        componentModel.setClassName(className);
        // THEN
        assertEquals(className, componentModel.getClassName(), "Unicode characters should be stored unchanged");
    }
}