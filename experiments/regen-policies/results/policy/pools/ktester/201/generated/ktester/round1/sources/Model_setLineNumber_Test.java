package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class Model_setLineNumber_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test.
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        model = null;
    }

    /**
     * Supplies the test data for {@link #testSetLineNumber(String, int)}.
     *
     * @return a stream of arguments: description, lineNumber
     */
    private static Stream<Arguments> lineNumberProvider() {
        return Stream.of(Arguments.of("Typical positive line number (1)", 1), Arguments.of("Zero line number (boundary)", 0), Arguments.of("Negative line number (-1)", -1), Arguments.of("Integer.MAX_VALUE", Integer.MAX_VALUE), Arguments.of("Integer.MIN_VALUE", Integer.MIN_VALUE), Arguments.of("Arbitrary positive number (12345)", 12345));
    }

    @Test
    @DisplayName("setLineNumber stores the provided value")
    void testSetLineNumberStoresValue() {
        // given
        int expectedLineNumber = 42;
        // when
        model.setLineNumber(expectedLineNumber);
        // then
        assertEquals(expectedLineNumber, model.getLineNumber(), "The line number should be the value that was set");
    }

    @Test
    @DisplayName("setLineNumber can be called multiple times and updates the value")
    void testSetLineNumberMultipleUpdates() {
        // given
        int firstLineNumber = 10;
        int secondLineNumber = 99;
        // when
        model.setLineNumber(firstLineNumber);
        // then
        assertEquals(firstLineNumber, model.getLineNumber(), "First assignment should be reflected");
        // when
        model.setLineNumber(secondLineNumber);
        // then
        assertEquals(secondLineNumber, model.getLineNumber(), "Second assignment should overwrite the previous value");
    }

    @Test
    @DisplayName("setLineNumber does not affect other Model fields")
    void testSetLineNumberDoesNotAffectOtherState() {
        // given
        model.setTag("testTag");
        model.addText("some body text");
        // change handled flag
        model.markAsHandled();
        int newLineNumber = 7;
        // when
        model.setLineNumber(newLineNumber);
        // then
        assertEquals(newLineNumber, model.getLineNumber(), "Line number should be set correctly");
        assertEquals("testTag", model.getTag(), "Tag should remain unchanged");
        assertEquals("some body text", model.getBodyText(), "Body text should remain unchanged");
        assertTrue(model.isHandled(), "Handled flag should remain unchanged");
    }

    @Test
    @DisplayName("setLineNumber accepts negative and zero values")
    void testSetLineNumberAcceptsZeroAndNegative() {
        // given
        int zero = 0;
        int negative = -15;
        // when / then
        model.setLineNumber(zero);
        assertEquals(zero, model.getLineNumber(), "Zero should be stored correctly");
        model.setLineNumber(negative);
        assertEquals(negative, model.getLineNumber(), "Negative values should be stored correctly");
    }

    /**
     * Executes the series of test cases defined in the external JSON.
     * Each case sets a specific line number and then verifies:
     * <ul>
     *   <li>the getter returns exactly the value that was set</li>
     *   <li>no other property of the Model instance is modified</li>
     * </ul>
     *
     * @param description a short description of the scenario (used only for readability)
     * @param lineNumber  the value to pass to {@link Model#setLineNumber(int)}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("lineNumberProvider")
    void testSetLineNumber(String description, int lineNumber) {
        // given – the model is freshly created in @BeforeEach, therefore all fields are at their defaults
        // when
        model.setLineNumber(lineNumber);
        // then – verify line number and default state of other fields
        assertEquals(lineNumber, model.getLineNumber(), () -> "Line number should be set to " + lineNumber);
        // other fields must stay at their default values
        assertNull(model.getTag(), "Tag must remain null");
        assertNull(model.getBodyText(), "Body text must remain null");
        assertFalse(model.isHandled(), "Handled flag must remain false");
        assertFalse(model.isSkipped(), "Skipped flag must remain false");
        assertTrue(model.getSubModels().isEmpty(), "Sub‑model list must remain empty");
    }
}
