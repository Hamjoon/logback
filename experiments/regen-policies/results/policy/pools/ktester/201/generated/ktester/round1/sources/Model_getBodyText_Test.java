package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

class Model_getBodyText_Test {

    private Model model;

    /* --------------------------------------------------------------------- */
    private static class TestableModel extends Model {

        Model makeNewInstancePublic() throws InvocationTargetException, IllegalAccessException {
            // makeNewInstance is protected; invoke via reflection to avoid
            // accidental overrides in future versions.
            try {
                Method m = Model.class.getDeclaredMethod("makeNewInstance");
                m.setAccessible(true);
                return (Model) m.invoke(this);
            } catch (NoSuchMethodException e) {
                // Fallback – if the method becomes public we can call directly
                return this.makeNewInstance();
            }
        }

        void mirrorPublic(Model that) throws InvocationTargetException, IllegalAccessException {
            // Directly call the protected mirror method
            try {
                Method m = Model.class.getDeclaredMethod("mirror", Model.class);
                m.setAccessible(true);
                m.invoke(this, that);
            } catch (NoSuchMethodException e) {
                // If the signature changes, let the test fail loudly
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh Model instance
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        model = null;
    }

    @Test
    @DisplayName("getBodyText() returns null when body text has not been set")
    void shouldReturnNullWhenBodyTextNotSet() {
        // Given – a freshly created Model with no body text added
        // When
        String result = model.getBodyText();
        // Then
        assertNull(result, "Expected body text to be null when not set");
    }

    @Test
    @DisplayName("getBodyText() returns the text added via addText")
    void shouldReturnAddedBodyText() {
        // Given
        String expected = "sample body text";
        model.addText(expected);
        // When
        String actual = model.getBodyText();
        // Then
        assertEquals(expected, actual, "getBodyText() should return the text that was added");
    }

    @Test
    @DisplayName("getBodyText() reflects the latest text after multiple addText calls")
    void shouldReturnLatestAddedBodyText() {
        // Given
        model.addText("first");
        String expected = "second";
        model.addText(expected);
        // When
        String actual = model.getBodyText();
        // Then
        assertEquals(expected, actual, "getBodyText() should return the most recently added text");
    }

    @Test
    @DisplayName("getBodyText() returns empty string when addText(\"\") is used")
    void shouldReturnEmptyStringWhenBodyTextIsEmpty() {
        // Given
        model.addText("");
        // When
        String actual = model.getBodyText();
        // Then
        assertEquals("", actual, "Expected empty string, not null");
    }

    @Test
    @DisplayName("getBodyText() returns null after setting bodyText to null via reflection")
    void shouldReturnNullWhenBodyTextSetToNullViaReflection() throws Exception {
        // Given – set a non‑null value first
        model.addText("temp");
        // Use reflection to set the field to null
        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        bodyTextField.set(model, null);
        // When
        String result = model.getBodyText();
        // Then
        assertNull(result, "Expected bodyText to be null after reflective null assignment");
    }

    @Test
    @DisplayName("Duplicated model retains the original bodyText")
    void shouldDuplicateModelWithSameBodyText() {
        // Given
        String originalText = "Original model";
        model.addText(originalText);
        // When
        Model copy = Model.duplicate(model);
        // Then
        assertNotNull(copy, "duplicate should not return null");
        assertEquals(originalText, copy.getBodyText(), "Duplicated model must contain the same bodyText as the source");
    }

    @Test
    @DisplayName("Parent bodyText unchanged after adding a sub‑model")
    void shouldNotChangeParentBodyTextWhenAddingSubModel() {
        // Given
        String parentText = "Parent";
        model.addText(parentText);
        Model child = new Model();
        child.addText("Child");
        // When
        model.addSubModel(child);
        // Then
        assertEquals(parentText, model.getBodyText(), "Adding a sub‑model must not affect the parent's bodyText");
    }

    @Test
    @DisplayName("deepMarkAsSkipped() does not modify bodyText")
    void shouldPreserveBodyTextAfterDeepMarkAsSkipped() {
        // Given
        String text = "Skipped";
        model.addText(text);
        // When
        model.deepMarkAsSkipped();
        // Then
        assertEquals(text, model.getBodyText(), "deepMarkAsSkipped must leave bodyText untouched");
    }

    @Test
    @DisplayName("Duplicating a model with null bodyText yields a model with null bodyText")
    void shouldDuplicateModelWithNullBodyText() {
        // Given – model with default null bodyText
        // When
        Model copy = Model.duplicate(model);
        // Then
        assertNull(copy.getBodyText(), "Duplicated model should also have null bodyText when source is null");
    }

    @Test
    @DisplayName("makeNewInstance() creates a fresh Model with null bodyText")
    void shouldCreateNewInstanceWithNullBodyText() throws Exception {
        // Use a protected‑access subclass to expose makeNewInstance()
        TestableModel testable = new TestableModel();
        Model newInstance = testable.makeNewInstancePublic();
        assertNotNull(newInstance, "makeNewInstance should return a non‑null Model");
        assertNull(newInstance.getBodyText(), "Newly created instance must have null bodyText");
    }

    @Test
    @DisplayName("mirror() copies bodyText from source model")
    void shouldMirrorBodyTextFromAnotherModel() throws Exception {
        // Source model with known text
        Model source = new Model();
        String sourceText = "Source";
        source.addText(sourceText);
        // Target model (empty)
        TestableModel target = new TestableModel();
        // When
        target.mirrorPublic(source);
        // Then
        assertEquals(sourceText, target.getBodyText(), "mirror should copy bodyText from the source model");
    }

    @ParameterizedTest(name = "Unicode bodyText \"{0}\"")
    @ValueSource(strings = { "こんにちは", "😀🚀🌍", "Привет мир" })
    @DisplayName("Unicode characters are stored and retrieved correctly")
    void shouldHandleUnicodeBodyText(String unicodeText) {
        // Given
        model.addText(unicodeText);
        // When
        String actual = model.getBodyText();
        // Then
        assertEquals(unicodeText, actual, "Unicode text must be preserved unchanged by getBodyText()");
    }

    @Test
    @DisplayName("Very long bodyText string is stored without truncation")
    void shouldHandleVeryLongBodyText() {
        // Build a 10,000‑character string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        String longText = sb.toString();
        // Given
        model.addText(longText);
        // When
        String actual = model.getBodyText();
        // Then
        assertEquals(longText.length(), actual.length(), "Length of stored text must match the original");
        assertEquals(longText, actual, "Content of very long bodyText must be unchanged");
    }

    @Test
    @DisplayName("resetForReuse() clears bodyText")
    void shouldClearBodyTextAfterResetForReuse() {
        // Given
        model.addText("Temporary");
        // When
        model.resetForReuse();
        // Then
        assertNull(model.getBodyText(), "resetForReuse must clear the bodyText field");
    }

    @Test
    @DisplayName("Calling getBodyText on a null Model reference throws NullPointerException")
    void shouldThrowNPEWhenModelReferenceIsNull() {
        // Given
        Model nullModel = null;
        // When / Then
        assertThrows(NullPointerException.class, nullModel::getBodyText, "Invoking getBodyText on null should raise NPE");
    }

    @Test
    @DisplayName("Assigning a non‑String value to bodyText via reflection causes ClassCastException")
    void shouldThrowClassCastExceptionWhenBodyTextIsNotString() throws Exception {
        // Given – set a legal value first
        model.addText("valid");
        // Use reflection to inject an Integer into the String field
        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        bodyTextField.set(model, Integer.valueOf(123));
        // When / Then
        assertThrows(ClassCastException.class, model::getBodyText, "Getting bodyText after illegal assignment must throw ClassCastException");
    }
}
