package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added import
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class Model_isUnhandled_Test {

    private Model model;

    // Helper field used by the parameterized test to inject the prepared model
    private static Model currentModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
        if (currentModel != null) {
            this.model = currentModel;
            currentModel = null;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        model = null;
    }

    private static Stream<Arguments> skipFlagProvider() {
        return Stream.of(Arguments.of("Model only marked as skipped should still be unhandled", (Runnable) () -> {
            Model m = new Model();
            // handled remains false
            m.markAsSkipped();
            Model_isUnhandled_Test.currentModel = m;
        }, true), Arguments.of("Model handled then marked as skipped should remain handled (isUnhandled = false)", (Runnable) () -> {
            Model m = new Model();
            m.markAsHandled();
            // handled stays true
            m.markAsSkipped();
            Model_isUnhandled_Test.currentModel = m;
        }, false));
    }

    private static Stream<Arguments> duplicateProvider() {
        return Stream.of(Arguments.of("Duplicating a freshly created (unhandled) model", (Consumer<Model>) m -> {
        }, true), Arguments.of("Duplicating a model that has been marked as handled", (Consumer<Model>) Model::markAsHandled, false));
    }

    private static Stream<Arguments> multipleChangesProvider() {
        return Stream.of(Arguments.of("Handled → reset → handled again should be handled (isUnhandled = false)", (Runnable) () -> {
            Model m = new Model();
            m.markAsHandled();
            m.resetForReuse();
            m.markAsHandled();
            Model_isUnhandled_Test.currentModel = m;
        }, false), Arguments.of("Handled → reset → reset again should be unhandled (isUnhandled = true)", (Runnable) () -> {
            Model m = new Model();
            m.markAsHandled();
            m.resetForReuse();
            m.resetForReuse();
            Model_isUnhandled_Test.currentModel = m;
        }, true));
    }

    private static Stream<Arguments> auxiliaryFieldsProvider() {
        return Stream.of(Arguments.of("Only auxiliary fields set – should remain unhandled", (Consumer<Model>) m -> {
            m.setTag("exampleTag");
            m.setLineNumber(42);
            m.addText("some body text");
            Model child = new Model();
            child.setTag("child");
            m.addSubModel(child);
        }, true), Arguments.of("Auxiliary fields set then handled – should be handled", (Consumer<Model>) m -> {
            m.setTag("exampleTag");
            m.setLineNumber(42);
            m.addText("some body text");
            Model child = new Model();
            child.setTag("child");
            m.addSubModel(child);
            m.markAsHandled();
        }, false));
    }

    @Test
    @DisplayName("isUnhandled() returns true when the model has never been handled")
    void shouldReturnTrueWhenNotHandled() {
        // Given: a newly created Model (handled == false by default)
        // When:
        boolean result = model.isUnhandled();
        // Then:
        assertTrue(result, "A newly created Model should be considered unhandled");
    }

    @Test
    @DisplayName("isUnhandled() returns false after the model is marked as handled")
    void shouldReturnFalseWhenHandled() {
        // Given: a Model that is explicitly marked as handled
        // this sets handled = true internally
        model.markAsHandled();
        // When:
        boolean result = model.isUnhandled();
        // Then:
        assertFalse(result, "A Model that has been marked as handled should not be unhandled");
    }

    @Test
    @DisplayName("isUnhandled() returns true after model is handled then reset")
    void shouldReturnTrueAfterHandledThenReset() {
        // Given: model handled then reset
        model.markAsHandled();
        // resetForReuse is package‑private, accessible from the same package
        model.resetForReuse();
        // When:
        boolean result = model.isUnhandled();
        // Then:
        assertTrue(result, "After resetForReuse the model should be unhandled again");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("skipFlagProvider")
    @DisplayName("isUnhandled() with skip flag scenarios")
    void isUnhandledWithSkipFlag(String description, Runnable stateSetup, boolean expected) {
        // Given:
        stateSetup.run();
        // When:
        boolean actual = model.isUnhandled();
        // Then:
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("duplicateProvider")
    @DisplayName("isUnhandled() after duplicate")
    void isUnhandledAfterDuplicate(String description, Consumer<Model> sourceSetup, boolean expected) {
        // Given: source model prepared according to the test case
        sourceSetup.accept(model);
        // When: duplicate the source model
        Model copy = Model.duplicate(model);
        // Then: the copy must reflect the same handled state
        assertEquals(expected, copy.isUnhandled(), description + " – duplicate's isUnhandled() mismatch");
        // Also ensure that the copy is a distinct object
        assertNotSame(model, copy, "duplicate() should return a new Model instance");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("multipleChangesProvider")
    @DisplayName("isUnhandled() after multiple state changes")
    void isUnhandledAfterMultipleChanges(String description, Runnable stateChanges, boolean expected) {
        // Given:
        stateChanges.run();
        // When:
        boolean actual = model.isUnhandled();
        // Then:
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("auxiliaryFieldsProvider")
    @DisplayName("isUnhandled() after setting auxiliary fields")
    void isUnhandledAfterAuxiliaryFields(String description, Consumer<Model> fieldSetup, boolean expected) {
        // Given: set auxiliary fields
        fieldSetup.accept(model);
        // When:
        boolean actual = model.isUnhandled();
        // Then:
        assertEquals(expected, actual, description);
    }
}
