package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class AppenderRefModel_setRef_Test {

    private AppenderRefModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new AppenderRefModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        model = null;
    }

    private static Stream<Arguments> basicAssignmentProvider() {
        return Stream.of(// normal non‑empty string
        Arguments.of("myAppender", "myAppender"), // empty string
        Arguments.of("", ""), // null reference
        Arguments.of(null, null));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(// three spaces
        Arguments.of("   ", "   "), // tab followed by newline
        Arguments.of("\t\n", "\t\n"));
    }

    @Test
    @DisplayName("setRef should store the given non‑null reference")
    void setRefStoresGivenValue() {
        // given
        String expectedRef = "myAppender";
        // when
        model.setRef(expectedRef);
        // then
        assertEquals(expectedRef, model.getRef(), "The ref stored by setRef should be returned by getRef");
    }

    @Test
    @DisplayName("setRef should allow null reference")
    void setRefAcceptsNull() {
        // given
        String expectedRef = null;
        // when
        model.setRef(expectedRef);
        // then
        assertNull(model.getRef(), "When null is passed to setRef, getRef should return null");
    }

    @Test
    @DisplayName("Multiple calls to setRef should overwrite previous value")
    void setRefOverwritesPreviousValue() {
        // given
        String firstRef = "firstValue";
        String secondRef = "secondValue";
        // when – first assignment
        model.setRef(firstRef);
        assertEquals(firstRef, model.getRef(), "First call to setRef should be reflected by getRef");
        // when – second assignment
        model.setRef(secondRef);
        // then – second value wins
        assertEquals(secondRef, model.getRef(), "Second call to setRef should replace the previous value");
    }

    /**
     * Covers the basic assignment scenarios:
     * <ul>
     *   <li>normal non‑empty string</li>
     *   <li>empty string</li>
     *   <li>null reference</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setRef({0}) → getRef() = {1}")
    @MethodSource("basicAssignmentProvider")
    @DisplayName("setRef - basic assignment")
    void setRefBasicAssignment(String inputRef, String expectedRef) {
        // when
        model.setRef(inputRef);
        // then
        assertEquals(expectedRef, model.getRef(), () -> "Expected getRef() to return " + String.valueOf(expectedRef));
    }

    /**
     * Verifies that whitespace‑only strings and strings containing control
     * characters are stored unchanged.
     */
    @ParameterizedTest(name = "[{index}] setRef({0}) → getRef() = {1}")
    @MethodSource("whitespaceProvider")
    @DisplayName("setRef - whitespace and control characters")
    void setRefWhitespaceAndControlChars(String inputRef, String expectedRef) {
        // when
        model.setRef(inputRef);
        // then
        assertEquals(expectedRef, model.getRef(), () -> "Expected getRef() to preserve whitespace/control characters");
    }
}
