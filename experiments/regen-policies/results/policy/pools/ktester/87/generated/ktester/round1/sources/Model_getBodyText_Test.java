package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class Model_getBodyText_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; Model does not hold external resources
        model = null;
    }

    @Test
    @DisplayName("getBodyText() should return null when no text has been added")
    void getBodyText_ReturnsNull_IfNotSet() {
        // Given – a newly created Model (set up in @BeforeEach)
        // When
        String result = model.getBodyText();
        // Then
        assertNull(result, "Expected bodyText to be null when no text has been added");
    }

    @Test
    @DisplayName("getBodyText() should return the text added via addText")
    void getBodyText_ReturnsAddedText() {
        // Given
        String expected = "sample body text";
        // addText is the public API that populates bodyText
        model.addText(expected);
        // When
        String actual = model.getBodyText();
        // Then
        assertEquals(expected, actual, "getBodyText() should return the text that was added");
    }

    @Test
    @DisplayName("getBodyText() should reflect the latest text added")
    void getBodyText_ReflectsLatestAddTextCall() {
        // Given
        model.addText("first");
        String expected = "second";
        // assuming addText overwrites previous bodyText
        model.addText(expected);
        // When
        String actual = model.getBodyText();
        // Then
        assertEquals(expected, actual, "getBodyText() should reflect the most recent text added via addText");
    }

    @ParameterizedTest(name = "[{index}] addText({0}) → getBodyText() = {1}")
    @CsvSource({ "'Hello, World!','Hello, World!'", // empty string case
    "'',''", // literal null – will be interpreted as the string "null"
    "null,null" })
    @DisplayName("After adding non‑empty, empty or null text")
    void getBodyText_AfterAddingVariousTexts(String input, String expected) {
        // Convert the literal "null" from CsvSource to an actual null reference
        String text = "null".equals(input) ? null : input;
        // When
        model.addText(text);
        String result = model.getBodyText();
        // Then
        assertEquals(expected, result, "addText should store the provided value (including null or empty) and getBodyText must return it");
    }

    @Test
    @DisplayName("Duplicate retains original bodyText")
    void duplicate_RetainsBodyText() {
        // Given
        model.addText("Sample text");
        // When
        Model copy = Model.duplicate(model);
        // Then
        assertNotNull(copy, "duplicate should return a non‑null instance");
        assertEquals("Sample text", copy.getBodyText(), "Duplicated model must contain the same bodyText as the original");
    }

    @Test
    @DisplayName("resetForReuse clears previously set bodyText")
    void resetForReuse_ClearsBodyText() {
        // Given
        model.addText("will be cleared");
        assertNotNull(model.getBodyText(), "pre‑condition: bodyText should be set before reset");
        // When
        model.resetForReuse();
        // Then
        assertNull(model.getBodyText(), "After resetForReuse() bodyText must be null");
    }

    @Test
    @DisplayName("Multiple addText calls – latest value wins")
    void multipleAddText_LastOneWins() {
        // Given
        model.addText("First");
        // overwrite
        model.addText("Second");
        // When
        String result = model.getBodyText();
        // Then
        assertEquals("Second", result, "The last call to addText should overwrite any previous bodyText");
    }

    @Test
    @DisplayName("Duplicate independence – changes to original do not affect copy")
    void duplicate_IndependenceAfterModification() {
        // Given original with initial text
        model.addText("Original");
        Model copy = Model.duplicate(model);
        // Modify original after duplication
        model.addText("Modified");
        // Then copy must still hold the original text
        assertEquals("Original", copy.getBodyText(), "Duplicated instance must remain unchanged after the original is modified");
    }

    @Test
    @DisplayName("Adding a sub‑model does not affect parent bodyText")
    void addSubModel_DoesNotChangeParentBodyText() {
        // Given a parent model with no bodyText
        assertNull(model.getBodyText(), "pre‑condition: parent bodyText should be null");
        // When adding a sub‑model
        Model child = new Model();
        child.setTag("child");
        model.addSubModel(child);
        // Then parent bodyText stays null
        assertNull(model.getBodyText(), "Adding a sub‑model must not modify the parent's bodyText");
    }

    @Test
    @DisplayName("markAsHandled does not modify bodyText")
    void markAsHandled_DoesNotAffectBodyText() {
        // When
        model.markAsHandled();
        // Then
        assertNull(model.getBodyText(), "markAsHandled on a fresh model must not change bodyText");
    }

    @Test
    @DisplayName("markAsSkipped does not modify bodyText")
    void markAsSkipped_DoesNotAffectBodyText() {
        // When
        model.markAsSkipped();
        // Then
        assertNull(model.getBodyText(), "markAsSkipped on a fresh model must not change bodyText");
    }

    @Test
    @DisplayName("setTag and setLineNumber have no effect on bodyText")
    void setTagAndLineNumber_NoEffectOnBodyText() {
        // When
        model.setTag("div");
        model.setLineNumber(42);
        // Then
        assertNull(model.getBodyText(), "Setting tag/lineNumber should not alter bodyText");
    }

    @Test
    @DisplayName("Invoking getBodyText on a null reference throws NullPointerException")
    void nullReference_InvocationThrowsNPE() {
        // Arrange
        Model nullModel = null;
        // Expect NPE
        assertThrows(NullPointerException.class, () -> nullModel.getBodyText(), "Calling getBodyText on a null reference must throw NullPointerException");
    }
}
