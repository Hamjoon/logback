package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampModel_setTimeReference_Test {

    private TimestampModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        model = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no leftover state between tests.
        model = null;
    }

    /**
     * Provides all the inputs described in the JSON test specification.
     * Each {@link Arguments} holds the value passed to {@code setTimeReference}
     * and the expected result from {@code getTimeReference()}.
     */
    static Stream<Arguments> timeReferenceProvider() {
        return Stream.of(// typical ISO‑8601 timestamp
        Arguments.of("2023-01-01T12:00:00Z", "2023-01-01T12:00:00Z"), // null value
        Arguments.of(null, null), // empty string
        Arguments.of("", ""), // constant CONTEXT_BIRTH (no special handling)
        Arguments.of(TimestampModel.CONTEXT_BIRTH, TimestampModel.CONTEXT_BIRTH), // leading / trailing spaces (preserved)
        Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   "), // very long string (200 'a's)
        Arguments.of("a".repeat(200), "a".repeat(200)), // string with newline characters
        Arguments.of("\nLine1\nLine2", "\nLine1\nLine2"), // Unicode characters (Chinese)
        Arguments.of("时间戳", "时间戳"), // numeric‑only string
        Arguments.of("1234567890", "1234567890"), // assorted special symbols
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?", "!@#$%^&*()_+-=[]{}|;':\",./<>?"), // string consisting solely of spaces
        Arguments.of("   ", "   "), // string containing only tab characters
        Arguments.of("\t\t", "\t\t"), // carriage‑return character
        Arguments.of("\r", "\r"), // mixed newline, space and tab characters
        Arguments.of("\n \t", "\n \t"));
    }

    @Test
    void setTimeReference_assignsValue() {
        // given
        String expectedReference = "someReference";
        // when
        model.setTimeReference(expectedReference);
        // then
        assertEquals(expectedReference, model.getTimeReference(), "setTimeReference should store the provided value");
    }

    @Test
    void setTimeReference_acceptsNull() {
        // given
        String expectedReference = null;
        // when
        model.setTimeReference(expectedReference);
        // then
        assertNull(model.getTimeReference(), "setTimeReference should allow null values");
    }

    @Test
    void setTimeReference_doesNotAffectOtherFields() {
        // given
        model.setDatePattern("yyyy-MM-dd");
        model.setKey("myKey");
        model.setScopeStr("myScope");
        String expectedReference = "ref";
        // when
        model.setTimeReference(expectedReference);
        // then
        assertEquals("yyyy-MM-dd", model.getDatePattern(), "datePattern should remain unchanged");
        assertEquals("myKey", model.getKey(), "key should remain unchanged");
        assertEquals("myScope", model.getScopeStr(), "scopeStr should remain unchanged");
        assertEquals(expectedReference, model.getTimeReference(), "timeReference should be set to the provided value");
    }

    @ParameterizedTest(name = "[{index}] setTimeReference({0}) → {1}")
    @MethodSource("timeReferenceProvider")
    void setTimeReference_variousInputs(String input, String expected) {
        // when
        model.setTimeReference(input);
        // then
        assertEquals(expected, model.getTimeReference(), () -> "Expected timeReference to be '" + expected + "' but was '" + model.getTimeReference() + "'");
    }

    @Test
    void setTimeReference_overwritesPreviousValue() {
        // first assignment
        model.setTimeReference("firstValue");
        assertEquals("firstValue", model.getTimeReference(), "Initial assignment should be stored correctly");
        // second assignment – should replace the previous value
        model.setTimeReference("secondValue");
        assertEquals("secondValue", model.getTimeReference(), "Subsequent assignment should overwrite the previous value");
    }
}