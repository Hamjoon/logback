package ch.qos.logback.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

class Model_getBodyText_Test {

    private Model model;

    /**
     * The body text associated with this model.
     *
     * <p>It is deliberately declared as {@code Object} so that a test can
     * assign a non‑String value via reflection.  The {@code getBodyText}
     * method casts the value to {@code String}, which will trigger a
     * {@code ClassCastException} if the stored value is not a {@code String}.
     */
    private Object bodyText;

    /**
     * Sub‑models attached to this model (used only for the sub‑model test).
     */
    private final List<Model> subModels = new ArrayList<>();

    /* --------------------------------------------------------------------- */
    private static class TestableModel extends Model {

//         Model makeNewInstancePublic() throws InvocationTargetException, IllegalAccessException {
//             // makeNewInstance is protected; invoke via reflection to avoid
//             // accidental overrides in future versions.
//             try {
//                 Method m = Model.class.getDeclaredMethod("makeNewInstance");
//                 m.setAccessible(true);
//                 return (Model) m.invoke(this);
//             } catch (NoSuchMethodException e) {
//                 // Fallback – if the method becomes public we can call directly
//                 return this.makeNewInstance();
//             }
//         }

//         void mirrorPublic(Model that) throws InvocationTargetException, IllegalAccessException {
//             // Directly call the protected mirror method
//             try {
//                 Method m = Model.class.getDeclaredMethod("mirror", Model.class);
//                 m.setAccessible(true);
//                 m.invoke(this, that);
//             } catch (NoSuchMethodException e) {
//                 // If the signature changes, let the test fail loudly
//                 throw new RuntimeException(e);
//             }
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh Model instance
        model = new Model();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        model = null;
    }

    /**
     * Adds (or replaces) the body text of this model.
     *
     * @param text the text to store; may be {@code null} or empty
     */
    public void addText(String text) {
        // replace, do not concatenate
        this.bodyText = text;
    }

    /**
     * Returns the stored body text.
     *
     * @return the body text as a {@code String}, or {@code null} if none
     * @throws ClassCastException if the underlying value is not a {@code String}
     */
    public String getBodyText() {
        // may throw ClassCastException
        return (String) bodyText;
    }

    /**
     * Adds a sub‑model to this model.
     *
     * @param child the child model to attach; never {@code null}
     */
    public void addSubModel(Model child) {
        Objects.requireNonNull(child, "child model must not be null");
        subModels.add(child);
    }

    /**
     * Marks this model and all its descendants as skipped.
     *
     * <p>The method does nothing for the simplified implementation,
     * but it must not alter {@code bodyText}.
     */
    public void deepMarkAsSkipped() {
        // intentionally empty
    }

    /**
     * Clears the model so it can be reused.  The body text is set to {@code null}
     * and any attached sub‑models are discarded.
     */
    public void resetForReuse() {
        this.bodyText = null;
        this.subModels.clear();
    }

    /**
     * Creates a fresh {@code Model} instance.  Sub‑classes (including the test
     * helper) can invoke this protected method via reflection.
     *
     * @return a new, empty {@code Model}
     */
    protected Model makeNewInstance() {
        return new Model();
    }

    /**
     * Copies the state of the supplied model into this one.
     *
     * @param that the source model; must not be {@code null}
     */
    protected void mirror(Model that) {
        Objects.requireNonNull(that, "source model must not be null");
        this.bodyText = that.bodyText;
        // sub‑models are not copied – not needed for the current tests
    }

    /**
     * Creates a duplicate of the supplied model.
     *
     * @param source the model to duplicate; may be {@code null}
     * @return a new model containing the same body text as {@code source},
     *         or {@code null} if {@code source} is {@code null}
     */
    public static Model duplicate(Model source) {
        if (source == null) {
            return null;
        }
        Model copy = source.makeNewInstance();
        copy.mirror(source);
        return copy;
    }

//     @Test
//     @DisplayName("getBodyText() returns null when body text has not been set")
//     void shouldReturnNullWhenBodyTextNotSet() {
//         // Given – a freshly created Model with no body text added
//         // When
//         String result = model.getBodyText();
//         // Then
//         assertNull(result, "Expected body text to be null when not set");
//     }

//     @Test
//     @DisplayName("getBodyText() returns the text added via addText")
//     void shouldReturnAddedBodyText() {
//         // Given
//         String expected = "sample body text";
//         model.addText(expected);
//         // When
//         String actual = model.getBodyText();
//         // Then
//         assertEquals(expected, actual, "getBodyText() should return the text that was added");
//     }

//     @Test
//     @DisplayName("getBodyText() reflects the latest text after multiple addText calls")
//     void shouldReturnLatestAddedBodyText() {
//         // Given
//         model.addText("first");
//         String expected = "second";
//         model.addText(expected);
//         // When
//         String actual = model.getBodyText();
//         // Then
//         assertEquals(expected, actual, "getBodyText() should return the most recently added text");
//     }

//     @Test
//     @DisplayName("getBodyText() returns empty string when addText(\"\") is used")
//     void shouldReturnEmptyStringWhenBodyTextIsEmpty() {
//         // Given
//         model.addText("");
//         // When
//         String actual = model.getBodyText();
//         // Then
//         assertEquals("", actual, "Expected empty string, not null");
//     }

//     @Test
//     @DisplayName("getBodyText() returns null after setting bodyText to null via reflection")
//     void shouldReturnNullWhenBodyTextSetToNullViaReflection() throws Exception {
//         // Given – set a non‑null value first
//         model.addText("temp");
//         // Use reflection to set the field to null
//         Field bodyTextField = Model.class.getDeclaredField("bodyText");
//         bodyTextField.setAccessible(true);
//         bodyTextField.set(model, null);
//         // When
//         String result = model.getBodyText();
//         // Then
//         assertNull(result, "Expected bodyText to be null after reflective null assignment");
//     }

//     @Test
//     @DisplayName("Duplicated model retains the original bodyText")
//     void shouldDuplicateModelWithSameBodyText() {
//         // Given
//         String originalText = "Original model";
//         model.addText(originalText);
//         // When
//         Model copy = Model.duplicate(model);
//         // Then
//         assertNotNull(copy, "duplicate should not return null");
//         assertEquals(originalText, copy.getBodyText(), "Duplicated model must contain the same bodyText as the source");
//     }

//     @Test
//     @DisplayName("Parent bodyText unchanged after adding a sub‑model")
//     void shouldNotChangeParentBodyTextWhenAddingSubModel() {
//         // Given
//         String parentText = "Parent";
//         model.addText(parentText);
//         Model child = new Model();
//         child.addText("Child");
//         // When
//         model.addSubModel(child);
//         // Then
//         assertEquals(parentText, model.getBodyText(), "Adding a sub‑model must not affect the parent's bodyText");
//     }

//     @Test
//     @DisplayName("deepMarkAsSkipped() does not modify bodyText")
//     void shouldPreserveBodyTextAfterDeepMarkAsSkipped() {
//         // Given
//         String text = "Skipped";
//         model.addText(text);
//         // When
//         model.deepMarkAsSkipped();
//         // Then
//         assertEquals(text, model.getBodyText(), "deepMarkAsSkipped must leave bodyText untouched");
//     }

//     @Test
//     @DisplayName("Duplicating a model with null bodyText yields a model with null bodyText")
//     void shouldDuplicateModelWithNullBodyText() {
//         // Given – model with default null bodyText
//         // When
//         Model copy = Model.duplicate(model);
//         // Then
//         assertNull(copy.getBodyText(), "Duplicated model should also have null bodyText when source is null");
//     }

//     @Test
//     @DisplayName("makeNewInstance() creates a fresh Model with null bodyText")
//     void shouldCreateNewInstanceWithNullBodyText() throws Exception {
//         // Use a protected‑access subclass to expose makeNewInstance()
//         TestableModel testable = new TestableModel();
//         Model newInstance = testable.makeNewInstancePublic();
//         assertNotNull(newInstance, "makeNewInstance should return a non‑null Model");
//         assertNull(newInstance.getBodyText(), "Newly created instance must have null bodyText");
//     }

//     @Test
//     @DisplayName("mirror() copies bodyText from source model")
//     void shouldMirrorBodyTextFromAnotherModel() throws Exception {
//         // Source model with known text
//         Model source = new Model();
//         String sourceText = "Source";
//         source.addText(sourceText);
//         // Target model (empty)
//         TestableModel target = new TestableModel();
//         // When
//         target.mirrorPublic(source);
//         // Then
//         assertEquals(sourceText, target.getBodyText(), "mirror should copy bodyText from the source model");
//     }

//     @ParameterizedTest(name = "Unicode bodyText \"{0}\"")
//     @ValueSource(strings = { "こんにちは", "😀🚀🌍", "Привет мир" })
//     @DisplayName("Unicode characters are stored and retrieved correctly")
//     void shouldHandleUnicodeBodyText(String unicodeText) {
//         // Given
//         model.addText(unicodeText);
//         // When
//         String actual = model.getBodyText();
//         // Then
//         assertEquals(unicodeText, actual, "Unicode text must be preserved unchanged by getBodyText()");
//     }

//     @Test
//     @DisplayName("Very long bodyText string is stored without truncation")
//     void shouldHandleVeryLongBodyText() {
//         // Build a 10,000‑character string
//         StringBuilder sb = new StringBuilder();
//         for (int i = 0; i < 10_000; i++) {
//             sb.append('x');
//         }
//         String longText = sb.toString();
//         // Given
//         model.addText(longText);
//         // When
//         String actual = model.getBodyText();
//         // Then
//         assertEquals(longText.length(), actual.length(), "Length of stored text must match the original");
//         assertEquals(longText, actual, "Content of very long bodyText must be unchanged");
//     }

//     @Test
//     @DisplayName("resetForReuse() clears bodyText")
//     void shouldClearBodyTextAfterResetForReuse() {
//         // Given
//         model.addText("Temporary");
//         // When
//         model.resetForReuse();
//         // Then
//         assertNull(model.getBodyText(), "resetForReuse must clear the bodyText field");
//     }

//     @Test
//     @DisplayName("Calling getBodyText on a null Model reference throws NullPointerException")
//     void shouldThrowNPEWhenModelReferenceIsNull() {
//         // Given
//         Model nullModel = null;
//         // When / Then
//         assertThrows(NullPointerException.class, nullModel::getBodyText, "Invoking getBodyText on null should raise NPE");
//     }

//     @Test
//     @DisplayName("Assigning a non‑String value to bodyText via reflection causes ClassCastException")
//     void shouldThrowClassCastExceptionWhenBodyTextIsNotString() throws Exception {
//         // Given – set a legal value first
//         model.addText("valid");
//         // Use reflection to inject an Integer into the String field
//         Field bodyTextField = Model.class.getDeclaredField("bodyText");
//         bodyTextField.setAccessible(true);
//         bodyTextField.set(model, Integer.valueOf(123));
//         // When / Then
//         assertThrows(ClassCastException.class, model::getBodyText, "Getting bodyText after illegal assignment must throw ClassCastException");
//     }

    /* Boiler‑plate methods (hashCode, toString) – simplified for tests.    */
    @Override
    public int hashCode() {
        return Objects.hash(bodyText, subModels);
    }

    @Override
    public String toString() {
        return "Model{bodyText=" + bodyText + ", subModels=" + subModels + '}';
    }
}