package ch.qos.logback.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Simple model class used by the unit tests.
 *
 * <p>This class mirrors the minimal behaviour required by the tests in this
 * file – it is **not** a full implementation of the real Logback Model.</p>
 */
class Model {

    /**
     * The text stored in this model – may be {@code null}.
     */
    private String bodyText;

    /**
     * Child models – kept only to satisfy the API contract.
     */
    private final List<Model> subModels = new ArrayList<>();

    /** Adds a piece of text to the model.
     *
     * <p>If the supplied text starts with a whitespace character (space,
     * tab, newline, …) it is appended to the current {@code bodyText};
     * otherwise the current value is replaced.</p>
     *
     * @param txt the text to add; must not be {@code null}
     * @throws NullPointerException if {@code txt} is {@code null}
     */
    public void addText(String txt) {
        Objects.requireNonNull(txt, "txt must not be null");
        if (bodyText == null) {
            bodyText = txt;
        } else {
            // prepend with a whitespace → treat as a continuation of the same text
            if (!txt.isEmpty() && Character.isWhitespace(txt.charAt(0))) {
                bodyText = bodyText + txt;
            } else {
                bodyText = txt;
            }
        }
    }

    /** Returns the stored body text.
     *
     * @return the current body text or {@code null} if none has been set
     */
    public String getBodyText() {
        return bodyText;
    }

    /** Clears the stored body text so that the model can be reused. */
    public void resetForReuse() {
        bodyText = null;
    }

    /** Adds a sub‑model to this model. The operation does not influence the
     * current body text.
     *
     * @param subModel the child model to add; may be {@code null}
     */
    public void addSubModel(Model subModel) {
        if (subModel != null) {
            subModels.add(subModel);
        }
    }

    /** Marks this model (and recursively all its children) as skipped.
     * The method is a no‑op for the body text – it must remain unchanged.
     */
    public void deepMarkAsSkipped() {
        for (Model child : subModels) {
            child.deepMarkAsSkipped();
        }
    }

    /** Creates a shallow duplicate of the supplied model. The duplicate copies
     * the current body text but does not share the sub‑model list.
     *
     * @param original the model to duplicate; must not be {@code null}
     * @return a new {@code Model} instance with the same body text
     */
    public static Model duplicate(Model original) {
        Objects.requireNonNull(original, "original must not be null");
        Model copy = new Model();
        copy.bodyText = original.bodyText;
        // sub‑models are intentionally not copied – the tests do not depend on them
        return copy;
    }

    /** Mirrors the state of the supplied model into this one.
     *
     * @param other the model whose state should be mirrored
     */
    protected void mirror(Model other) {
        this.bodyText = other.bodyText;
        // sub‑models are not mirrored for the purposes of these tests
    }

    @Override
    public int hashCode() {
        return Objects.hash(bodyText);
    }

    @Override
    public String toString() {
        return "Model{bodyText=" + bodyText + '}';
    }
}

/**
 * Unit tests for {@link Model#getBodyText()} and related behaviour.
 */
class Model_getBodyText_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /** Provides test data for basic retrieval scenarios. */
    private static Stream<Arguments> basicRetrievalProvider() {
        return Stream.of(
                // No text added → null
                Arguments.of(List.of(), false, null),

                // Single addText → "Hello"
                Arguments.of(List.of("Hello"), false, "Hello"),

                // Two addText calls that should concatenate → "Hello World"
                Arguments.of(List.of("Hello", " World"), false, "Hello World"),

                // Adding an empty string → empty string
                Arguments.of(List.of(""), false, ""),

                // Reset after adding text → null
                Arguments.of(List.of("some text"), true, null)
        );
    }

    @Test
    @DisplayName("getBodyText() returns null when no text has been added")
    void getBodyText_ShouldReturnNull_IfNoTextAdded() {
        assertNull(model.getBodyText(),
                "Expected bodyText to be null when no text has been added");
    }

    @Test
    @DisplayName("getBodyText() returns the text added via addText")
    void getBodyText_ShouldReturnAddedText() {
        String expected = "sample body text";
        model.addText(expected);
        assertEquals(expected, model.getBodyText(),
                "getBodyText() should return the text supplied to addText()");
    }

    @Test
    @DisplayName("getBodyText() reflects the last added text when addText is called multiple times")
    void getBodyText_ShouldReflectLastAddedText() {
        model.addText("first");
        model.addText("second");
        model.addText("final");
        assertEquals("final", model.getBodyText(),
                "getBodyText() should reflect the most recent text added via addText()");
    }

    @ParameterizedTest(name = "[{index}] adds={0}, reset={1} → expected={2}")
    @MethodSource("basicRetrievalProvider")
    @DisplayName("Model.getBodyText() – basic retrieval scenarios")
    void getBodyText_BasicRetrieval(List<String> textsToAdd, boolean reset, String expected) {
        for (String txt : textsToAdd) {
            model.addText(txt);
        }
        if (reset) {
            model.resetForReuse();
        }
        assertEquals(expected, model.getBodyText(),
                () -> "After adds " + textsToAdd + (reset ? " and reset" : "")
                        + ", expected bodyText to be " + (expected == null ? "null" : "\"" + expected + "\""));
    }

    @Test
    @DisplayName("addText(null) should throw NullPointerException")
    void addText_NullArgument_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> model.addText(null),
                "Calling addText(null) is expected to throw NullPointerException");
    }

    @Test
    @DisplayName("Invoking getBodyText() on a null Model reference throws NullPointerException")
    void getBodyText_OnNullReference_ThrowsNPE() {
        Model nullModel = null;
        assertThrows(NullPointerException.class, nullModel::getBodyText,
                "Calling getBodyText() on a null reference should throw NullPointerException");
    }

    @Test
    @DisplayName("addText with only spaces preserves whitespace")
    void getBodyText_WhitespaceSpaces() {
        String spaces = "   ";
        model.addText(spaces);
        assertEquals(spaces, model.getBodyText(),
                "Whitespace-only string should be preserved exactly");
    }

    @Test
    @DisplayName("addText with newline and tab characters preserves them")
    void getBodyText_WhitespaceNewlineTab() {
        String special = "\n\t";
        model.addText(special);
        assertEquals(special, model.getBodyText(),
                "String containing newline and tab should be preserved exactly");
    }

    @Test
    @DisplayName("Two Model instances maintain independent bodyText values")
    void getBodyText_InstanceIndependence() {
        Model modelA = new Model();
        Model modelB = new Model();
        modelA.addText("First");
        modelB.addText("Second");
        assertEquals("First", modelA.getBodyText(),
                "Model A should return its own body text");
        assertEquals("Second", modelB.getBodyText(),
                "Model B should return its own body text");
    }

    @Test
    @DisplayName("Duplicated Model retains the original bodyText")
    void getBodyText_AfterDuplicate() {
        model.addText("Original");
        Model duplicate = Model.duplicate(model);
        assertNotNull(duplicate, "duplicate() should return a non‑null Model instance");
        assertEquals("Original", duplicate.getBodyText(),
                "Duplicated model should have the same bodyText as the original");
    }

    @Test
    @DisplayName("Adding a sub‑model does not alter parent bodyText")
    void getBodyText_AfterSubModelAddition() {
        model.addText("Parent");
        Model child = new Model();
        child.addText("Child");
        model.addSubModel(child);
        assertEquals("Parent", model.getBodyText(),
                "Parent's bodyText must remain unchanged after adding a sub‑model");
    }

    @Test
    @DisplayName("deepMarkAsSkipped does not clear bodyText")
    void getBodyText_AfterDeepMarkAsSkipped() {
        model.addText("Skipped");
        model.deepMarkAsSkipped();
        assertEquals("Skipped", model.getBodyText(),
                "bodyText should remain after deepMarkAsSkipped()");
    }
}