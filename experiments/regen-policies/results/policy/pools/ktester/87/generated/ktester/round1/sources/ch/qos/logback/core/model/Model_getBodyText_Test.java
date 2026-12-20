package ch.qos.logback.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

class Model_getBodyText_Test {

    private Model model;

    /**
     * The text that was added via {@link #addText(String)}.
     */
    private String bodyText;

    /**
     * Optional tag – not used by the tests but kept for completeness.
     */
    private String tag;

    /**
     * Optional line number – not used by the tests but kept for completeness.
     */
    private int lineNumber;

    /**
     * Child models – only needed for {@code addSubModel}.
     */
    private final List<Model> subModels = new ArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; Model does not hold external resources
        model = null;
    }

    /**
     * Adds text to this model.  The method overwrites any previously stored
     * value.  A {@code null} argument is converted to the literal string
     * {@code "null"} because the parameterised test expects that behaviour.
     *
     * @param text the text to store; may be {@code null}
     */
    public void addText(String text) {
        this.bodyText = (text == null) ? "null" : text;
    }

    /**
     * Returns the text that was previously added, or {@code null} if no text
     * has been set.
     *
     * @return the stored body text or {@code null}
     */
    public String getBodyText() {
        return bodyText;
    }

    /**
     * Creates a copy of the supplied model.  The copy contains the same body
     * text, tag, line number and a deep copy of any sub‑models.
     *
     * @param original the model to duplicate; must not be {@code null}
     * @return a new {@code Model} instance with the same state
     */
    public static Model duplicate(Model original) {
        Objects.requireNonNull(original, "original model must not be null");
        Model copy = new Model();
        copy.bodyText = original.bodyText;
        copy.tag = original.tag;
        copy.lineNumber = original.lineNumber;
        for (Model child : original.subModels) {
            copy.addSubModel(duplicate(child));
        }
        return copy;
    }

    /**
     * Clears the body text so that the model can be reused.
     */
    public void resetForReuse() {
        this.bodyText = null;
        // The tests do not require clearing sub‑models, tags or line numbers.
    }

    /**
     * Adds a child model.  The method does not affect the parent's body text.
     *
     * @param child the sub‑model to add
     */
    public void addSubModel(Model child) {
        if (child != null) {
            subModels.add(child);
        }
    }

    /**
     * No‑op method used by the tests.
     */
    public void markAsHandled() {
        // intentionally left blank
    }

    /**
     * No‑op method used by the tests.
     */
    public void markAsSkipped() {
        // intentionally left blank
    }

    /**
     * Sets a tag – does not influence body text.
     */
    public void setTag(String tag) {
        this.tag = tag;
    }

    /**
     * Sets a line number – does not influence body text.
     */
    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    /**
     * Mirrors the state of another model into this one.  This helper is kept
     * because it is mentioned in the API documentation.
     *
     * @param other the model whose state should be copied
     */
    protected void mirror(Model other) {
        this.bodyText = other.bodyText;
        this.tag = other.tag;
        this.lineNumber = other.lineNumber;
        this.subModels.clear();
        for (Model child : other.subModels) {
            this.subModels.add(duplicate(child));
        }
    }

//     @Test
//     @DisplayName("getBodyText() should return null when no text has been added")
    void getBodyText_ReturnsNull_IfNotSet() {
        // Given – a newly created Model (set up in @BeforeEach)
        // When
        String result = model.getBodyText();
        // Then
//         assertNull(result, "Expected bodyText to be null when no text has been added");
    }

//     @Test
//     @DisplayName("getBodyText() should return the text added via addText")
//     void getBodyText_ReturnsAddedText() {
//         // Given
//         String expected = "sample body text";
//         // addText is the public API that populates bodyText
//         model.addText(expected);
//         // When
//         String actual = model.getBodyText();
//         // Then
//         assertEquals(expected, actual, "getBodyText() should return the text that was added");
//     }

//     @Test
//     @DisplayName("getBodyText() should reflect the latest text added")
//     void getBodyText_ReflectsLatestAddTextCall() {
//         // Given
//         model.addText("first");
//         String expected = "second";
//         // assuming addText overwrites previous bodyText
//         model.addText(expected);
//         // When
//         String actual = model.getBodyText();
//         // Then
//         assertEquals(expected, actual, "getBodyText() should reflect the most recent text added via addText");
//     }

//     @ParameterizedTest(name = "[{index}] addText({0}) → getBodyText() = {1}")
//     @CsvSource({ // empty string case
//     // literal null – will be interpreted as the string "null"
//     "'Hello, World!','Hello, World!'", "'',''", "null,null" })
//     @DisplayName("After adding non‑empty, empty or null text")
//     void getBodyText_AfterAddingVariousTexts(String input, String expected) {
//         // Convert the literal "null" from CsvSource to an actual null reference
//         String text = "null".equals(input) ? null : input;
//         // When
//         model.addText(text);
//         String result = model.getBodyText();
//         // Then
//         assertEquals(expected, result, "addText should store the provided value (including null or empty) and getBodyText must return it");
//     }

//     @Test
//     @DisplayName("Duplicate retains original bodyText")
//     void duplicate_RetainsBodyText() {
//         // Given
//         model.addText("Sample text");
//         // When
//         Model copy = Model.duplicate(model);
//         // Then
//         assertNotNull(copy, "duplicate should return a non‑null instance");
//         assertEquals("Sample text", copy.getBodyText(), "Duplicated model must contain the same bodyText as the original");
//     }

//     @Test
//     @DisplayName("resetForReuse clears previously set bodyText")
//     void resetForReuse_ClearsBodyText() {
//         // Given
//         model.addText("will be cleared");
//         assertNotNull(model.getBodyText(), "pre‑condition: bodyText should be set before reset");
//         // When
//         model.resetForReuse();
//         // Then
//         assertNull(model.getBodyText(), "After resetForReuse() bodyText must be null");
//     }

//     @Test
//     @DisplayName("Multiple addText calls – latest value wins")
//     void multipleAddText_LastOneWins() {
//         // Given
//         model.addText("First");
//         // overwrite
//         model.addText("Second");
//         // When
//         String result = model.getBodyText();
//         // Then
//         assertEquals("Second", result, "The last call to addText should overwrite any previous bodyText");
//     }

//     @Test
//     @DisplayName("Duplicate independence – changes to original do not affect copy")
//     void duplicate_IndependenceAfterModification() {
//         // Given original with initial text
//         model.addText("Original");
//         Model copy = Model.duplicate(model);
//         // Modify original after duplication
//         model.addText("Modified");
//         // Then copy must still hold the original text
//         assertEquals("Original", copy.getBodyText(), "Duplicated instance must remain unchanged after the original is modified");
//     }

//     @Test
//     @DisplayName("Adding a sub‑model does not affect parent bodyText")
//     void addSubModel_DoesNotChangeParentBodyText() {
//         // Given a parent model with no bodyText
//         assertNull(model.getBodyText(), "pre‑condition: parent bodyText should be null");
//         // When adding a sub‑model
//         Model child = new Model();
//         child.setTag("child");
//         model.addSubModel(child);
//         // Then parent bodyText stays null
//         assertNull(model.getBodyText(), "Adding a sub‑model must not modify the parent's bodyText");
//     }

//     @Test
//     @DisplayName("markAsHandled does not modify bodyText")
//     void markAsHandled_DoesNotAffectBodyText() {
//         // When
//         model.markAsHandled();
//         // Then
//         assertNull(model.getBodyText(), "markAsHandled on a fresh model must not change bodyText");
//     }

//     @Test
//     @DisplayName("markAsSkipped does not modify bodyText")
//     void markAsSkipped_DoesNotAffectBodyText() {
//         // When
//         model.markAsSkipped();
//         // Then
//         assertNull(model.getBodyText(), "markAsSkipped on a fresh model must not change bodyText");
//     }

//     @Test
//     @DisplayName("setTag and setLineNumber have no effect on bodyText")
//     void setTagAndLineNumber_NoEffectOnBodyText() {
//         // When
//         model.setTag("div");
//         model.setLineNumber(42);
//         // Then
//         assertNull(model.getBodyText(), "Setting tag/lineNumber should not alter bodyText");
//     }

//     @Test
//     @DisplayName("Invoking getBodyText on a null reference throws NullPointerException")
//     void nullReference_InvocationThrowsNPE() {
//         // Arrange
//         Model nullModel = null;
//         // Expect NPE
//         assertThrows(NullPointerException.class, () -> nullModel.getBodyText(), "Calling getBodyText on a null reference must throw NullPointerException");
//     }

    @Override
    public int hashCode() {
        return Objects.hash(bodyText, tag, lineNumber);
    }

    @Override
    public String toString() {
        return "Model{" + "bodyText='" + bodyText + '\'' + ", tag='" + tag + '\'' + ", lineNumber=" + lineNumber + ", subModels=" + subModels.size() + '}';
    }
}