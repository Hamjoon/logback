package ch.qos.logback.core.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Model_setLineNumber_Test {

    // Instance under test
    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model before each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        model = null;
    }

    private static Stream<Arguments> basicLineNumberProvider() {
        return Stream.of(Arguments.of(1), Arguments.of(0), Arguments.of(-5));
    }

    private static Stream<Arguments> extremeLineNumberProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    /**
     * Verify that {@link Model#setLineNumber(int)} correctly stores the supplied
     * line number and that the getter returns the same value.
     */
//     @Test
//     void setLineNumber_shouldStoreProvidedValue() {
//         // given
//         int expectedLineNumber = 42;
//         // when
//         model.setLineNumber(expectedLineNumber);
//         // then
//         assertEquals(expectedLineNumber, model.getLineNumber(), "The line number retrieved should match the value set");
//     }

    /**
     * Ensure that setting the line number does not affect other properties of the
     * Model (e.g., tag, bodyText, handled, skipped, subModels).
     */
//     @Test
//     void setLineNumber_shouldNotAlterOtherState() {
//         // given
//         model.setTag("testTag");
//         model.addText("some body");
//         model.markAsHandled();
//         model.markAsSkipped();
//         model.addSubModel(new Model());
//         // default 0
//         int originalLineNumber = model.getLineNumber();
//         int newLineNumber = 100;
//         // when
//         model.setLineNumber(newLineNumber);
//         // then
//         assertEquals(newLineNumber, model.getLineNumber(), "Line number should be updated");
//         assertEquals("testTag", model.getTag(), "Tag should remain unchanged");
//         assertEquals("some body", model.getBodyText(), "Body text should remain unchanged");
//         assertTrue(model.isHandled(), "Handled flag should remain unchanged");
//         assertTrue(model.isSkipped(), "Skipped flag should remain unchanged");
//         assertEquals(1, model.getSubModels().size(), "Sub‑model list size should remain unchanged");
//         assertEquals(0, originalLineNumber, "Original line number was the default 0");
//     }

    /**
     * Basic assignments: positive, zero and negative values.
     */
//     @ParameterizedTest(name = "[{index}] lineNumber={0}")
//     @MethodSource("basicLineNumberProvider")
//     void setLineNumber_basicAssignments(int lineNumber) {
//         // when
//         model.setLineNumber(lineNumber);
//         // then
//         assertEquals(lineNumber, model.getLineNumber(), "Model should return the line number that was set");
//     }

    /**
     * Extreme values: {@link Integer#MAX_VALUE} and {@link Integer#MIN_VALUE}.
     */
//     @ParameterizedTest(name = "[{index}] lineNumber={0}")
//     @MethodSource("extremeLineNumberProvider")
//     void setLineNumber_extremeValues(int lineNumber) {
//         // when
//         model.setLineNumber(lineNumber);
//         // then
//         assertEquals(lineNumber, model.getLineNumber(), "Model should correctly store extreme integer values");
//     }

//     @Test
//     void setLineNumber_repeatedAssignments() {
//         // when: three successive calls
//         model.setLineNumber(10);
//         model.setLineNumber(20);
//         model.setLineNumber(-5);
//         // then: the final value should be the last one supplied
//         assertEquals(-5, model.getLineNumber(), "The last setLineNumber call should overwrite previous values");
//     }

//     @Test
//     void setLineNumber_afterStateChanges() {
//         // pre‑actions: modify various fields
//         model.markAsHandled();
//         model.markAsSkipped();
//         model.addSubModel(new Model());
//         model.addText("sample");
//         // when
//         model.setLineNumber(99);
//         // then – line number changed, everything else stays as set above
//         assertAll(() -> assertEquals(99, model.getLineNumber(), "Line number should be 99"), () -> assertTrue(model.isHandled(), "Handled flag must stay true"), () -> assertTrue(model.isSkipped(), "Skipped flag must stay true"), () -> assertEquals(1, model.getSubModels().size(), "One sub‑model should be present"), () -> assertEquals("sample", model.getBodyText(), "Body text should stay unchanged"));
//     }

//     @Test
//     void setLineNumber_afterDuplicate() {
//         // given: original model with a known line number
//         Model original = new Model();
//         original.setLineNumber(33);
//         original.setTag("origTag");
//         original.addText("origBody");
//         original.markAsHandled();
//         // when: duplicate and modify duplicate only
//         Model duplicate = Model.duplicate(original);
//         duplicate.setLineNumber(77);
//         duplicate.setTag("dupTag");
//         // then: original must stay unchanged
//         assertAll(() -> assertEquals(33, original.getLineNumber(), "Original line number must remain 33"), () -> assertEquals(77, duplicate.getLineNumber(), "Duplicate line number must be 77"), () -> assertEquals("origTag", original.getTag(), "Original tag must stay unchanged"), () -> assertEquals("dupTag", duplicate.getTag(), "Duplicate tag must reflect the change"), () -> assertEquals(original.getBodyText(), duplicate.getBodyText(), "Body text should be equal in both instances"), () -> assertEquals(original.isHandled(), duplicate.isHandled(), "Handled flag should be equal in both instances"));
//     }

//     @Test
//     void setLineNumber_afterResetForReuse() {
//         // given: set an initial line number
//         model.setLineNumber(55);
//         assertEquals(55, model.getLineNumber(), "Pre‑condition: line number should be 55");
//         // when: reset the model for reuse (package‑private method)
//         model.resetForReuse();
//         // then: line number should be cleared (expected 0 per current implementation)
//         assertEquals(0, model.getLineNumber(), "resetForReuse() is expected to clear the line number to 0");
//         // when: set a new line number after reset
//         model.setLineNumber(0);
//         // then: getter must return the newly set value
//         assertEquals(0, model.getLineNumber(), "After reset and re‑assignment, line number should be 0");
//     }
}