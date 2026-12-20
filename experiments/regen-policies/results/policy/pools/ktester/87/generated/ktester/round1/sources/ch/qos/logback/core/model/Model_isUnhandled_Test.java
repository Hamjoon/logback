package ch.qos.logback.core.model;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.Consumer;
// import java.util.function.Runnable;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Model_isUnhandled_Test {

    private Model model;

    // Helper field used by the parameterized test to inject the prepared model
    private static Model currentModel;

    /**
     * Flag indicating that the model has been handled.
     */
    private boolean handled = false;

    /**
     * Optional flag indicating that the model was marked as skipped.
     */
    private boolean skipped = false;

    /* ---------- auxiliary fields (irrelevant for isUnhandled) ---------- */
    private String tag;

    private int lineNumber;

    private StringBuilder text = new StringBuilder();

    private java.util.List<Model> subModels = new java.util.ArrayList<>();

    //     @BeforeEach
    void setupBeforeEach() {
        model = new Model();
        if (currentModel != null) {
            model = currentModel;
            currentModel = null;
        }
    }

    //     @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /**
     * Marks the model as handled.
     */
    public void markAsHandled() {
        this.handled = true;
    }

    /**
     * Marks the model as skipped.  This does not modify the {@code handled}
     *  flag because a skipped model is still considered "unhandled" unless it
     *  has previously been handled.
     */
    public void markAsSkipped() {
        this.skipped = true;
    }

    /**
     * Returns {@code true} if the model has never been handled (or has been
     *  reset), otherwise {@code false}.
     */
    public boolean isUnhandled() {
        return !handled;
    }

    /**
     * Resets the model for reuse.  The contract for the tests is that this
     * clears the handled flag but leaves the skipped flag untouched.
     * The method is package‑private so the test class in the same package can
     * invoke it.
     */
    void resetForReuse() {
        this.handled = false;
        // intentionally do NOT clear the skipped flag
    }

    /**
     * Creates a shallow copy of the supplied {@code source} model.  The new
     * instance copies the {@code handled} and {@code skipped} flags; auxiliary
     * fields are left at their defaults because they do not affect the
     * {@code isUnhandled()} outcome required by the tests.
     *
     * @param source the model to duplicate
     * @return a new {@code Model} instance with the same handled state
     */
    public static Model duplicate(Model source) {
        Model copy = new Model();
        copy.handled = source.handled;
        copy.skipped = source.skipped;
        // auxiliary fields are not required for the current test suite
        return copy;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public void addText(String txt) {
        this.text.append(txt);
    }

    public void addSubModel(Model sub) {
        this.subModels.add(sub);
    }

    public String getTag() {
        return tag;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getText() {
        return text.toString();
    }

    public java.util.List<Model> getSubModels() {
        return java.util.Collections.unmodifiableList(subModels);
    }

    public boolean isSkipped() {
        return skipped;
    }

    private static Stream<Arguments> skipFlagProvider() {
        return Stream.of(Arguments.of("Model only marked as skipped should still be unhandled", (Runnable) () -> {
            Model m = new Model();
            // skipped, not handled
            m.markAsSkipped();
            Model_isUnhandled_Test.currentModel = m;
        }, true), Arguments.of("Model handled then marked as skipped should remain handled (isUnhandled = false)", (Runnable) () -> {
            Model m = new Model();
            // handled = true
            m.markAsHandled();
            // skipped flag set, but handled stays true
            m.markAsSkipped();
            Model_isUnhandled_Test.currentModel = m;
        }, false));
    }

    private static Stream<Arguments> duplicateProvider() {
        return Stream.of(Arguments.of("Duplicating a freshly created (unhandled) model", (Consumer<Model>) m -> {
        }, /* no state change */
        true), Arguments.of("Duplicating a model that has been marked as handled", (Consumer<Model>) Model::markAsHandled, false));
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
        assertTrue(model.isUnhandled(), "A newly created Model should be considered unhandled");
    }

    @Test
    @DisplayName("isUnhandled() returns false after the model is marked as handled")
    void shouldReturnFalseWhenHandled() {
        model.markAsHandled();
        assertFalse(model.isUnhandled(), "A Model that has been marked as handled should not be unhandled");
    }

    @Test
    @DisplayName("isUnhandled() returns true after model is handled then reset")
    void shouldReturnTrueAfterHandledThenReset() {
        model.markAsHandled();
        model.resetForReuse();
        assertTrue(model.isUnhandled(), "After resetForReuse the model should be unhandled again");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("skipFlagProvider")
    @DisplayName("isUnhandled() with skip flag scenarios")
    void isUnhandledWithSkipFlag(String description, Runnable stateSetup, boolean expected) {
        stateSetup.run();
        assertEquals(expected, model.isUnhandled(), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("duplicateProvider")
    @DisplayName("isUnhandled() after duplicate")
    void isUnhandledAfterDuplicate(String description, Consumer<Model> sourceSetup, boolean expected) {
        sourceSetup.accept(model);
        Model copy = Model.duplicate(model);
        assertEquals(expected, copy.isUnhandled(), description + " – duplicate's isUnhandled() mismatch");
        assertNotSame(model, copy, "duplicate() should return a new Model instance");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("multipleChangesProvider")
    @DisplayName("isUnhandled() after multiple state changes")
    void isUnhandledAfterMultipleChanges(String description, Runnable stateChanges, boolean expected) {
        stateChanges.run();
        assertEquals(expected, model.isUnhandled(), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("auxiliaryFieldsProvider")
    @DisplayName("isUnhandled() after setting auxiliary fields")
    void isUnhandledAfterAuxiliaryFields(String description, Consumer<Model> fieldSetup, boolean expected) {
        fieldSetup.accept(model);
        assertEquals(expected, model.isUnhandled(), description);
    }
}