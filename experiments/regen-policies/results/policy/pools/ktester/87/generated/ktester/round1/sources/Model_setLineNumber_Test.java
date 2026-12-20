package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;

class Model_setLineNumber_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test.
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        model = null;
    }

    @Test
    @DisplayName("setLineNumber should store the supplied line number")
    void setLineNumber_storesValue() {
        // given
        int expectedLineNumber = 42;
        // when
        model.setLineNumber(expectedLineNumber);
        // then
        assertEquals(expectedLineNumber, model.getLineNumber(), "The line number should be set to the value passed to setLineNumber");
    }

    @Test
    @DisplayName("setLineNumber should not affect other fields")
    void setLineNumber_doesNotAlterOtherState() {
        // given
        // Populate other fields with distinct values
        model.setTag("testTag");
        model.addText("some body text");
        // changes handled flag
        model.markAsHandled();
        // should be default 0
        int originalLineNumber = model.getLineNumber();
        String originalTag = model.getTag();
        String originalBody = model.getBodyText();
        boolean originalHandled = model.isHandled();
        // when
        model.setLineNumber(99);
        // then
        assertEquals(99, model.getLineNumber(), "Line number must be updated");
        assertEquals(originalTag, model.getTag(), "Tag must remain unchanged");
        assertEquals(originalBody, model.getBodyText(), "Body text must remain unchanged");
        assertEquals(originalHandled, model.isHandled(), "Handled flag must remain unchanged");
    }

    @Test
    @DisplayName("setLineNumber should accept zero and negative values")
    void setLineNumber_acceptsZeroAndNegative() {
        // zero
        model.setLineNumber(0);
        assertEquals(0, model.getLineNumber(), "Zero should be stored correctly");
        // negative
        int negative = -15;
        model.setLineNumber(negative);
        assertEquals(negative, model.getLineNumber(), "Negative line numbers should be stored without alteration");
    }

    /**
     * Verify that a variety of integer values (including edge cases) are stored
     * correctly and that no other state of the model changes.
     */
    @ParameterizedTest(name = "setLineNumber({0}) stores value and leaves other state untouched")
    @CsvSource({ "1,   Typical positive value", "0,   Zero value", "-5,  Negative value", "2147483647,  Integer.MAX_VALUE", "-2147483648, Integer.MIN_VALUE" })
    void setLineNumber_variousValues_intactOtherState(int lineNumber, String _description) {
        // Populate the model with distinct non‑default values.
        model.setTag("uniqueTag");
        model.addText("unique body");
        model.markAsHandled();
        model.markAsSkipped();
        // Capture the original state before mutation.
        String originalTag = model.getTag();
        String originalBody = model.getBodyText();
        boolean originalHandled = model.isHandled();
        boolean originalSkipped = model.isSkipped();
        List<Model> originalSubModels = model.getSubModels();
        // Act
        model.setLineNumber(lineNumber);
        // Assert line number is stored exactly.
        assertEquals(lineNumber, model.getLineNumber(), "Line number should be set to the supplied value");
        // Assert other fields are unchanged.
        assertEquals(originalTag, model.getTag(), "Tag must remain unchanged");
        assertEquals(originalBody, model.getBodyText(), "Body text must remain unchanged");
        assertEquals(originalHandled, model.isHandled(), "Handled flag must remain unchanged");
        assertEquals(originalSkipped, model.isSkipped(), "Skipped flag must remain unchanged");
        assertSame(originalSubModels, model.getSubModels(), "The subModels list reference must stay the same");
    }

    /**
     * Ensure that setting the line number does not modify the {@code subModels}
     * collection (size and content must stay identical).
     */
    @Test
    @DisplayName("setLineNumber does not affect subModels collection")
    void setLineNumber_doesNotAlterSubModels() {
        // given: a model with two child models
        Model child1 = new Model();
        child1.setTag("child1");
        Model child2 = new Model();
        child2.setTag("child2");
        model.addSubModel(child1);
        model.addSubModel(child2);
        List<Model> originalSubModels = model.getSubModels();
        int originalSize = originalSubModels.size();
        // when
        model.setLineNumber(42);
        // then
        assertEquals(42, model.getLineNumber(), "Line number must be updated");
        assertEquals(originalSize, model.getSubModels().size(), "SubModels size must remain unchanged");
        assertSame(originalSubModels, model.getSubModels(), "SubModels list reference must remain unchanged");
        assertTrue(model.getSubModels().containsAll(List.of(child1, child2)), "SubModels must still contain the original child elements");
    }

    /**
     * Verify that calling {@code setLineNumber} on a duplicated model only
     * mutates the duplicate, leaving the source model untouched.
     */
    @Test
    @DisplayName("setLineNumber mutates only the target instance when using duplicate")
    void setLineNumber_onDuplicateOnlyAffectsTarget() {
        // given: a source model with a known line number
        Model source = new Model();
        source.setLineNumber(7);
        source.setTag("sourceTag");
        source.addText("source body");
        source.addSubModel(new Model());
        // duplicate the source
        Model duplicate = Model.duplicate(source);
        assertNotNull(duplicate, "duplicate() should return a non‑null instance");
        // pre‑condition checks
        assertEquals(7, source.getLineNumber(), "Source line number should be initial value");
        assertEquals(7, duplicate.getLineNumber(), "Duplicate should initially have the same line number as source");
        // when: change line number only on the duplicate
        duplicate.setLineNumber(99);
        // then: duplicate reflects the change, source does not
        assertEquals(99, duplicate.getLineNumber(), "Duplicate must reflect the new line number");
        assertEquals(7, source.getLineNumber(), "Source must retain its original line number");
        // other fields must stay equal (they are shallow‑copied by duplicate)
        assertEquals(source.getTag(), duplicate.getTag(), "Tag should be identical after duplication");
        assertEquals(source.getBodyText(), duplicate.getBodyText(), "Body text should be identical after duplication");
        assertEquals(source.getSubModels().size(), duplicate.getSubModels().size(), "SubModels size should be identical after duplication");
    }
}
