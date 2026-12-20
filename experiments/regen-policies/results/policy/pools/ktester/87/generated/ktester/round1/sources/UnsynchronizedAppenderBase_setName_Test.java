package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class UnsynchronizedAppenderBase_setName_Test {

    private TestAppender appender;

    /**
     * Simple concrete subclass used only for testing the base class behaviour.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No-op – not needed for the setName tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance; helps the GC and makes the intent clear.
        appender = null;
    }

    /**
     * Provides a stream of arguments: the name to set and the expected value
     * returned by {@link UnsynchronizedAppenderBase#getName()}.
     *
     * <p>The data set mirrors the JSON test cases supplied in the task
     * description, including edge cases such as null, empty strings,
     * whitespace‑only strings, very long strings, Unicode characters,
     * control characters, etc.</p>
     */
    static Stream<Arguments> nameProvider() {
        // typical non‑empty name
        String typical = "MyAppender";
        // empty string
        String empty = "";
        // null value – expected result is null
        String nullValue = null;
        // leading and trailing spaces (preserved as‑is)
        String spaces = "   LeadingAndTrailingSpaces   ";
        // very long string (5 000 'a's)
        StringBuilder sb = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String veryLong = sb.toString();
        // Unicode with emoji
        String unicode = "名前😊";
        // control characters (newline and tab)
        String control = "Line1\nLine2\tEnd";
        // three spaces only
        String threeSpaces = "   ";
        return Stream.of(Arguments.of(typical, typical), Arguments.of(empty, empty), Arguments.of(nullValue, nullValue), Arguments.of(spaces, spaces), Arguments.of(veryLong, veryLong), Arguments.of(unicode, unicode), Arguments.of(control, control), Arguments.of(threeSpaces, threeSpaces));
    }

    @Test
    void setName_assignsGivenName() {
        // given
        String expectedName = "myAppender";
        // when
        appender.setName(expectedName);
        // then
        assertEquals(expectedName, appender.getName(), "The name returned by getName() should match the value supplied to setName()");
    }

    @Test
    void setName_overwritesPreviousName() {
        // given
        appender.setName("firstName");
        String newName = "secondName";
        // when
        appender.setName(newName);
        // then
        assertEquals(newName, appender.getName(), "Subsequent calls to setName should replace the previous name");
    }

    @Test
    void setName_allowsNull() {
        // given
        appender.setName("initial");
        // when
        appender.setName(null);
        // then
        assertNull(appender.getName(), "Setting the name to null should result in a null value from getName()");
    }

    @Test
    void setName_doesNotAffectStartedFlag() {
        // given
        assertFalse(appender.isStarted(), "Appender should not be started initially");
        appender.setName("test");
        // when
        boolean startedAfterSetName = appender.isStarted();
        // then
        assertFalse(startedAfterSetName, "Calling setName must not change the started state of the appender");
    }

    /**
     * Parameterised test that verifies {@code setName} stores the supplied
     * value verbatim and that {@code getName} returns exactly the same
     * reference (or {@code null} when appropriate).
     *
     * @param input    the value passed to {@code setName}
     * @param expected the value expected from {@code getName}
     */
    @ParameterizedTest(name = "setName(''{0}'') → getName() returns ''{1}''")
    @MethodSource("nameProvider")
    void setName_variousInputs(String input, String expected) {
        // when
        appender.setName(input);
        // then
        assertEquals(expected, appender.getName(), () -> "After setName('" + input + "'), getName() should return the same value");
    }
}
