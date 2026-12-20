package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class UnsynchronizedAppenderBase_toString_Test {

    private TestAppender appender;

    /**
     * Simple concrete subclass used for all tests that do not require a custom subclass.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – the append logic is irrelevant for toString() tests
        }
    }

    /**
     * A second concrete subclass used to verify that {@code toString()} reports the
     *  runtime (sub‑class) type, not the abstract base class name.
     */
    private static class SubclassAppender extends UnsynchronizedAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset reference to help GC; not strictly necessary
        appender = null;
    }

    /**
     * Parameter source for the basic name handling group.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>the name to set on the appender (may be {@code null})</li>
     *   <li>a short description used as the test display name</li>
     * </ul>
     */
    private static Stream<Arguments> basicNameProvider() {
        return Stream.of(Arguments.of("MyAppender", "regular non‑empty string"), Arguments.of("", "empty string"), Arguments.of(null, "null name (no call to setName)"), Arguments.of("特殊字符🚀", "Unicode characters and emoji"), Arguments.of("VeryLongName_" + "a".repeat(200), "very long name (no truncation)"));
    }

    private static Stream<Arguments> whitespaceControlProvider() {
        return Stream.of(Arguments.of("   ", "only spaces"), Arguments.of("Name with spaces ", "leading & trailing spaces"), Arguments.of("Line1\nLine2", "newline character"), Arguments.of("Tab\tSeparated", "tab character"), Arguments.of("Bracket[Inside]", "square brackets inside name"), Arguments.of("Quote\"Single'Backslash\\", "quotes and backslash"));
    }

    @Test
    @DisplayName("toString() includes the concrete class name and the configured appender name")
    void toString_IncludesClassNameAndConfiguredName() {
        // given
        String expectedName = "myAppender";
        appender.setName(expectedName);
        // when
        String result = appender.toString();
        // then
        String expectedPrefix = appender.getClass().getName() + "[";
        assertTrue(result.startsWith(expectedPrefix), "Result should start with the fully‑qualified class name and '['");
        assertTrue(result.endsWith("]"), "Result should end with ']'");
        assertTrue(result.contains(expectedName), "Result should contain the configured appender name");
    }

    @Test
    @DisplayName("toString() works when the appender name is not set (null)")
    void toString_WithNullName() {
        // given: no name set – default is null
        // when
        String result = appender.toString();
        // then
        String expected = appender.getClass().getName() + "[null]";
        assertEquals(expected, result, "When name is null, toString() should render className[null]");
    }

    @ParameterizedTest(name = "toString() – basic handling: {1}")
    @MethodSource("basicNameProvider")
    void toString_BasicNameHandling(String name, String description) {
        // given
        if (name != null) {
            appender.setName(name);
        }
        // when
        String result = appender.toString();
        // then
        String expected = appender.getClass().getName() + "[" + name + "]";
        assertEquals(expected, result, () -> "Unexpected toString() for case: " + description);
    }

    @ParameterizedTest(name = "toString() – whitespace/control: {1}")
    @MethodSource("whitespaceControlProvider")
    void toString_WhitespaceAndControlChars(String name, String description) {
        // given
        appender.setName(name);
        // when
        String result = appender.toString();
        // then
        String expected = appender.getClass().getName() + "[" + name + "]";
        assertEquals(expected, result, () -> "Whitespace/control test failed for: " + description);
    }

    @Test
    @DisplayName("toString() reflects name changes after the first call")
    void toString_NameMutationAfterConstruction() {
        // first name
        appender.setName("FirstName");
        String first = appender.toString();
        String expectedFirst = appender.getClass().getName() + "[FirstName]";
        assertEquals(expectedFirst, first, "First toString() call did not match expected");
        // change name
        appender.setName("SecondName");
        String second = appender.toString();
        String expectedSecond = appender.getClass().getName() + "[SecondName]";
        assertEquals(expectedSecond, second, "Second toString() call did not reflect updated name");
    }

    @Test
    @DisplayName("toString() uses the concrete subclass's fully‑qualified name")
    void toString_SubclassNameReflection() {
        // create a distinct subclass instance
        SubclassAppender sub = new SubclassAppender();
        sub.setName("SubName");
        // when
        String result = sub.toString();
        // then – the prefix must be the subclass' runtime class name
        String expected = sub.getClass().getName() + "[SubName]";
        assertEquals(expected, result, "toString() should embed the concrete subclass name, not the abstract base name");
    }
}
