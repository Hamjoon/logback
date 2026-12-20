package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;

class Model_equals_Test {

    private Model baseModel;

    @BeforeEach
    void setupBeforeEach() {
        baseModel = new Model();
        baseModel.setTag("root");
        baseModel.setLineNumber(10);
        baseModel.addText("some body");
        // No sub‑models by default
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test.
        baseModel = null;
    }

    @Test
    void equals_sameReference_returnsTrue() {
        // The argument is the same instance as the caller (this == obj);
        // equals should return true without further checks.
        assertTrue(baseModel.equals(baseModel), "Model should be equal to itself");
    }

    @Test
    void equals_null_returnsFalse() {
        // The argument is null; the method should return false.
        assertFalse(baseModel.equals(null), "Model should not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        // The argument is of a different runtime class (String);
        // equals must return false.
        assertFalse(baseModel.equals("some string"), "Model should not be equal to an object of another class");
    }

    @Test
    void equals_allFieldsEqual_returnsTrue() {
        // Two distinct Model instances have identical tag, bodyText,
        // lineNumber, and subModels; equals should return true.
        Model other = new Model();
        other.setTag("root");
        other.setLineNumber(10);
        other.addText("some body");
        // sub‑models list is empty for both
        assertTrue(baseModel.equals(other), "Models with identical state should be equal");
    }

    @Test
    void equals_differentTag_returnsFalse() {
        // All fields are equal except tag; Objects.equals(tag,…) fails.
        Model other = new Model();
        other.setTag("different");
        other.setLineNumber(10);
        other.addText("some body");
        assertFalse(baseModel.equals(other), "Models with different tags should not be equal");
    }

    @Test
    void equals_differentBodyText_returnsFalse() {
        // All fields are equal except bodyText; Objects.equals(bodyText,…)
        // fails, so equals should return false.
        Model other = new Model();
        other.setTag("root");
        other.setLineNumber(10);
        other.addText("different body");
        assertFalse(baseModel.equals(other), "Models with different body text should not be equal");
    }

    @Test
    void equals_differentLineNumber_returnsFalse() {
        // All fields are equal except lineNumber; primitive comparison fails.
        Model other = new Model();
        other.setTag("root");
        other.setLineNumber(99);
        other.addText("some body");
        assertFalse(baseModel.equals(other), "Models with different line numbers should not be equal");
    }

    @Test
    void equals_differentSubModels_returnsFalse() {
        // Base model has no sub‑models; other has one child.
        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(20);
        child.addText("child body");
        Model other = new Model();
        other.setTag("root");
        other.setLineNumber(10);
        other.addText("some body");
        // only the other instance contains a sub‑model
        other.addSubModel(child);
        assertFalse(baseModel.equals(other), "Models with different sub‑model collections should not be equal");
    }

    @Test
    void equals_subModelsSameContent_returnsTrue() {
        // Both models contain a sub‑model that is equal in all fields.
        Model child1 = new Model();
        child1.setTag("child");
        child1.setLineNumber(20);
        child1.addText("child body");
        Model child2 = new Model();
        child2.setTag("child");
        child2.setLineNumber(20);
        child2.addText("child body");
        baseModel.addSubModel(child1);
        Model other = new Model();
        other.setTag("root");
        other.setLineNumber(10);
        other.addText("some body");
        other.addSubModel(child2);
        assertTrue(baseModel.equals(other), "Models with identical sub‑model lists should be equal");
    }

    // -------------------------------------------------------------------------
    @Test
    void equals_mixedDifferences_returnsFalse() {
        // Several fields differ (tag and bodyText). The method should short‑circuit
        // on the first failing equality check and return false.
        Model other = new Model();
        other.setTag("differentTag");
        other.setLineNumber(10);
        other.addText("different body");
        assertFalse(baseModel.equals(other), "Models with multiple differing fields should not be equal");
    }
}
