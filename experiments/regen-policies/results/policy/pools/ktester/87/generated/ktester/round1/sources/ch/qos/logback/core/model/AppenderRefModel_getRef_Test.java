package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class AppenderRefModel_getRef_Test {

    /**
     * Instance under test.
     */
    private AppenderRefModel appenderRefModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appenderRefModel = new AppenderRefModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and ensure no accidental reuse.
        appenderRefModel = null;
    }

    /**
     * Supplies the data for {@link #getRef_variousValues(String, String, String)}.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>description – shown in the test report</li>
     *   <li>value to pass to {@code setRef}</li>
     *   <li>expected value from {@code getRef}</li>
     * </ul>
     */
    private static Stream<Arguments> provideRefValues() {
        return Stream.of(// default state (already covered by a dedicated test, but kept for completeness)
        Arguments.of("When a newly instantiated AppenderRefModel has not had its ref set, getRef() should return null.", null, null), // simple non‑null values
        Arguments.of("After calling setRef(\"myAppender\"), getRef() should return the exact string that was set.", "myAppender", "myAppender"), Arguments.of("When ref is set to an empty string, getRef() should return an empty string (not null).", "", ""), Arguments.of("When ref is set to a string containing only whitespace, getRef() should return that whitespace string unchanged.", "   ", "   "), Arguments.of("When ref is set to a long and complex string, getRef() should return the full string without truncation or modification.", "aVeryLongAppenderReferenceNameThatExceedsTypicalLengthsAndContainsVariousCharacters_1234567890!@#$%^&*()", "aVeryLongAppenderReferenceNameThatExceedsTypicalLengthsAndContainsVariousCharacters_1234567890!@#$%^&*()"), // explicit null after a prior set
        Arguments.of("After explicitly calling setRef(null), getRef() should return null (same as default state).", null, null), // special characters
        Arguments.of("When ref is set to a string containing a newline character, getRef() should return the exact string including the newline.", "appender\nname", "appender\nname"), Arguments.of("When ref contains a Unicode character (©), getRef() should return the string unchanged.", "appender©", "appender©"), Arguments.of("When ref has leading and trailing spaces, getRef() should preserve those spaces exactly.", " appender ", " appender "), Arguments.of("When ref includes a tab character, getRef() should return the string with the tab preserved.", "appender\tname", "appender\tname"), Arguments.of("When ref contains a zero‑width space (U+200B), getRef() should return the string unchanged, including the invisible character.", "appender\u200b", "appender\u200b"));
    }

    @Test
    @DisplayName("getRef() returns the value set by setRef(String)")
    void getRef_returnsValueSetBySetter() {
        // given
        String expectedRef = "myAppender";
        appenderRefModel.setRef(expectedRef);
        // when
        String actualRef = appenderRefModel.getRef();
        // then
        assertEquals(expectedRef, actualRef, "getRef() should return the exact value that was set via setRef()");
    }

    @Test
    @DisplayName("getRef() returns null when no value has been set")
    void getRef_returnsNullWhenUnset() {
        // given: a freshly created AppenderRefModel (no ref set)
        // when
        String actualRef = appenderRefModel.getRef();
        // then
        assertNull(actualRef, "getRef() should return null if setRef() has never been called");
    }

    /**
     * Parameterised test that covers a wide range of input values, including
     * empty strings, whitespace, Unicode characters, long strings, and explicit {@code null}.
     *
     * @param description human‑readable description of the scenario (used as test name)
     * @param setValue    the value passed to {@code setRef}
     * @param expected    the expected result from {@code getRef}
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideRefValues")
    void getRef_variousValues(String description, String setValue, String expected) {
        // when: set the value (null is allowed)
        appenderRefModel.setRef(setValue);
        // then: getter must return exactly what was set (including null)
        assertEquals(expected, appenderRefModel.getRef(), () -> "Scenario failed: " + description);
    }

    /**
     * Verify that calling {@code setRef} multiple times overwrites the previous value.
     */
    @Test
    @DisplayName("Multiple setRef calls – getter returns the most recent value")
    void getRef_multipleSetCalls() {
        // first set
        appenderRefModel.setRef("myAppender");
        // overwrite with a new value
        appenderRefModel.setRef("anotherAppender");
        assertEquals("anotherAppender", appenderRefModel.getRef(), "getRef() should return the value from the most recent setRef call");
    }

    /**
     * Verify that setting the same value twice does not alter the getter's result.
     */
    @Test
    @DisplayName("Duplicate setRef calls with identical value")
    void getRef_duplicateSetCalls() {
        appenderRefModel.setRef("duplicate");
        // second call with same value
        appenderRefModel.setRef("duplicate");
        assertEquals("duplicate", appenderRefModel.getRef(), "getRef() should still return the duplicated value after setting it twice");
    }
}
