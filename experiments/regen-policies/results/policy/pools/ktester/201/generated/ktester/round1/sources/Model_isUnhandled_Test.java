package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Model_isUnhandled_Test {

    private Model model;

    /**
     * Simple subclass exposing the protected {@code makeNewInstance()} method.
     */
    static class TestModel extends Model {

        public Model newInstance() {
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance for each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        model = null;
    }

    /**
     * Directly sets the private {@code handled} field via reflection.
     *
     * @param m      the model instance
     * @param value  the value to set
     */
    private static void setHandledViaReflection(Model m, boolean value) {
        try {
            Field f = Model.class.getDeclaredField("handled");
            f.setAccessible(true);
            f.setBoolean(m, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> provideIndependenceFromOtherFields() {
        return Stream.of(// handled = false → true
        Arguments.of(false, true), // handled = true  → false
        Arguments.of(true, false));
    }

    private static Stream<Arguments> provideMarkAsSkippedScenarios() {
        return Stream.of(// not handled before → still true
        Arguments.of(false, true), // already handled → still false
        Arguments.of(true, false));
    }

    private static Stream<Arguments> provideDeepMarkAsSkippedScenarios() {
        return Stream.of(// not handled before → still true
        Arguments.of(false, true), // already handled → still false
        Arguments.of(true, false));
    }

    private static Stream<Arguments> provideDuplicateScenarios() {
        return Stream.of(// original not handled → copy true
        Arguments.of(false, true), // original handled → copy false
        Arguments.of(true, false));
    }

    @Test
    @DisplayName("isUnhandled() returns true when the model has not been handled")
    void shouldReturnTrueWhenNotHandled() {
        // given: a newly created Model (handled defaults to false)
        // when
        boolean result = model.isUnhandled();
        // then
        assertTrue(result, "A newly created model should be considered unhandled");
    }

    @Test
    @DisplayName("isUnhandled() returns false after the model is marked as handled")
    void shouldReturnFalseAfterMarkAsHandled() {
        // given
        // sets handled = true
        model.markAsHandled();
        // when
        boolean result = model.isUnhandled();
        // then
        assertFalse(result, "A model that has been marked as handled should not be unhandled");
    }

    @Test
    @DisplayName("isUnhandled() reflects changes when the handled flag is toggled")
    void shouldReflectToggleOfHandledFlag() {
        // given: start unhandled
        assertTrue(model.isUnhandled(), "Pre‑condition: model should start unhandled");
        // when: mark as handled
        model.markAsHandled();
        // then
        assertFalse(model.isUnhandled(), "After marking as handled, isUnhandled() must be false");
        // when: reset for reuse (which clears the handled flag)
        model.resetForReuse();
        // then
        assertTrue(model.isUnhandled(), "After resetForReuse(), the model should be unhandled again");
    }

    @Test
    @DisplayName("isUnhandled() returns true after manual flag manipulation back to false")
    void shouldReturnTrueAfterManualFlagManipulation() {
        // given: model is handled via public API
        model.markAsHandled();
        assertFalse(model.isUnhandled(), "Pre‑condition: model must be handled");
        // when: directly set handled = false using reflection
        setHandledViaReflection(model, false);
        // then
        assertTrue(model.isUnhandled(), "After manually resetting the handled flag, isUnhandled() must return true");
    }

    @ParameterizedTest(name = "[{index}] handled={0} → expected={1}")
    @MethodSource("provideIndependenceFromOtherFields")
    @DisplayName("isUnhandled() depends only on the handled flag, not on other fields")
    void shouldIgnoreOtherFields(boolean setHandled, boolean expected) {
        // manipulate unrelated fields
        model.setTag("someTag");
        model.addText("some body text");
        model.setLineNumber(42);
        Model child = new Model();
        child.setTag("child");
        model.addSubModel(child);
        // set the handled flag according to the parameter
        if (setHandled) {
            model.markAsHandled();
        } else {
            // ensure it is false (new model already false, but be explicit)
            setHandledViaReflection(model, false);
        }
        assertEquals(expected, model.isUnhandled(), "isUnhandled() should reflect only the handled flag regardless of other fields");
    }

    @ParameterizedTest(name = "[{index}] initiallyHandled={0} → expected={1}")
    @MethodSource("provideMarkAsSkippedScenarios")
    @DisplayName("isUnhandled() after markAsSkipped()")
    void shouldRemainUnchangedAfterMarkAsSkipped(boolean initiallyHandled, boolean expected) {
        if (initiallyHandled) {
            model.markAsHandled();
        }
        // only affects 'skipped' flag
        model.markAsSkipped();
        assertEquals(expected, model.isUnhandled(), "markAsSkipped() must not modify the handled state");
    }

    @ParameterizedTest(name = "[{index}] initiallyHandled={0} → expected={1}")
    @MethodSource("provideDeepMarkAsSkippedScenarios")
    @DisplayName("isUnhandled() after deepMarkAsSkipped()")
    void shouldRemainUnchangedAfterDeepMarkAsSkipped(boolean initiallyHandled, boolean expected) {
        if (initiallyHandled) {
            model.markAsHandled();
        }
        // add a child to verify deep traversal (child state is irrelevant)
        Model child = new Model();
        model.addSubModel(child);
        // should only affect 'skipped' flags recursively
        model.deepMarkAsSkipped();
        assertEquals(expected, model.isUnhandled(), "deepMarkAsSkipped() must not modify the handled state");
    }

    @ParameterizedTest(name = "[{index}] initiallyHandled={0} → expected={1}")
    @MethodSource("provideDuplicateScenarios")
    @DisplayName("isUnhandled() on duplicate Model")
    void shouldPreserveHandledFlagWhenDuplicated(boolean initiallyHandled, boolean expected) {
        if (initiallyHandled) {
            model.markAsHandled();
        }
        Model copy = Model.duplicate(model);
        assertEquals(expected, copy.isUnhandled(), "Duplicate must retain the original handled flag");
    }

    @Test
    @DisplayName("isUnhandled() after resetForReuse() clears handled flag")
    void shouldBeUnhandledAfterResetForReuse() {
        model.markAsHandled();
        assertFalse(model.isUnhandled(), "Pre‑condition: model must be handled");
        model.resetForReuse();
        assertTrue(model.isUnhandled(), "resetForReuse() should clear the handled flag, making the model unhandled");
    }

    @Test
    @DisplayName("Parent remains unhandled when adding a handled child")
    void parentRemainsUnhandledWhenAddingHandledChild() {
        Model child = new Model();
        // child is handled
        child.markAsHandled();
        model.addSubModel(child);
        assertTrue(model.isUnhandled(), "Adding a handled child must not change the parent’s handled flag");
    }

    @Test
    @DisplayName("Parent remains handled when it is already handled and a child is added")
    void parentRemainsHandledWhenAddingAnyChild() {
        // parent handled
        model.markAsHandled();
        // child may be unhandled
        Model child = new Model();
        model.addSubModel(child);
        assertFalse(model.isUnhandled(), "Parent handled state must stay false regardless of child state");
    }

    @Test
    @DisplayName("makeNewInstance() via subclass yields an unhandled Model")
    void makeNewInstanceCreatesUnhandledModel() {
        TestModel subclass = new TestModel();
        // manipulate subclass to be handled first, to prove the new instance is fresh
        subclass.markAsHandled();
        Model fresh = subclass.newInstance();
        assertTrue(fresh.isUnhandled(), "A freshly created instance via makeNewInstance() must be unhandled");
    }
}
