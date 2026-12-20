package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModel}.
 *
 * The tests cover:
 *   • All public methods inherited from {@link ComponentModel} and {@link Model}
 *   • The protected {@code makeNewInstance()} overridden in {@code StatusListenerModel}
 *   • Typical usage, edge‑case inputs and expected exception scenarios
 *
 * The test class lives in the same package as the class under test, therefore
 * protected members can be accessed directly without reflection.
 */
public class StatusListenerModelTest {

    /**
     * Helper method to create a fresh {@link StatusListenerModel} instance.
     */
    private StatusListenerModel newModel() {
        return new StatusListenerModel();
    }

    // ----------------------------------------------------------------------
    //  Tests for the protected makeNewInstance() method
    // ----------------------------------------------------------------------
    @Test
    public void testMakeNewInstanceCreatesNewObject() {
        StatusListenerModel original = newModel();
        StatusListenerModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertNotSame("makeNewInstance must return a different instance", original, copy);
        assertTrue("Returned object must be instance of StatusListenerModel",
                copy instanceof StatusListenerModel);
    }

    // ----------------------------------------------------------------------
    //  Tests for ComponentModel / Model public API
    // ----------------------------------------------------------------------
    @Test
    public void testClassNameGetterSetter() {
        StatusListenerModel model = newModel();
        assertNull("Initial className should be null", model.getClassName());

        String className = "ch.qos.logback.core.model.StatusListenerModel";
        model.setClassName(className);
        assertEquals("Getter should return the value set by setter", className, model.getClassName());

        // Edge case: set to null
        model.setClassName(null);
        assertNull("Setter should accept null and getter return null", model.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        StatusListenerModel model = newModel();
        assertNull("Initial tag should be null", model.getTag());

        String tag = "statusListener";
        model.setTag(tag);
        assertEquals("Getter should return the value set by setter", tag, model.getTag());

        // Edge case: null tag
        model.setTag(null);
        assertNull("Setter should accept null tag", model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        StatusListenerModel model = newModel();

        // Default line number (implementation‑specific) – just ensure getter works
        int defaultLine = model.getLineNumber();
        assertTrue("Default line number should be non‑negative", defaultLine >= 0);

        int line = 123;
        model.setLineNumber(line);
        assertEquals("Getter should return the line number set by setter", line, model.getLineNumber());

        // Edge case: negative line number (some implementations allow it)
        int negativeLine = -5;
        model.setLineNumber(negativeLine);
        assertEquals("Getter should return the negative line number set", negativeLine, model.getLineNumber());
    }

    @Test
    public void testAddAndRetrieveSubModels() {
        StatusListenerModel parent = newModel();
        StatusListenerModel child1 = newModel();
        StatusListenerModel child2 = newModel();

        // Initially empty
        List<Model> subModels = parent.getSubModels();
        assertNotNull("Sub‑model list must never be null", subModels);
        assertTrue("Sub‑model list should be empty initially", subModels.isEmpty());

        // Add sub‑models
        parent.addSubModel(child1);
        parent.addSubModel(child2);

        subModels = parent.getSubModels();
        assertEquals("Two sub‑models should have been added", 2, subModels.size());
        assertThat(subModels, containsInAnyOrder(child1, child2));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelWithNullThrowsException() {
        StatusListenerModel model = newModel();
        model.addSubModel(null); // Expected to throw NPE according to typical contract
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        StatusListenerModel model = newModel();
        assertNull("Initial body text should be null", model.getBodyText());

        String part1 = "first part ";
        String part2 = "second part";

        model.addText(part1);
        model.addText(part2);

        String expected = part1 + part2;
        assertEquals("Body text should be concatenation of added texts", expected, model.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testAddTextWithNullThrowsException() {
        StatusListenerModel model = newModel();
        model.addText(null); // Expected NPE
    }

    // ----------------------------------------------------------------------
    //  Tests for skip / handle flags
    // ----------------------------------------------------------------------
    @Test
    public void testSkipMarking() {
        StatusListenerModel model = newModel();

        assertFalse("Initially not skipped", model.isSkipped());
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped should be true", model.isSkipped());

        // deepMarkAsSkipped should also set the flag (and propagate – we only verify flag)
        model.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped must keep isSkipped true", model.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        StatusListenerModel model = newModel();

        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        model.markAsHandled();

        assertTrue("After markAsHandled, isHandled should be true", model.isHandled());
        assertFalse("After markAsHandled, isUnhandled should be false", model.isUnhandled());
    }

    // ----------------------------------------------------------------------
    //  Tests for duplicate (static) and equals / hashCode
    // ----------------------------------------------------------------------
    @Test
    public void testDuplicateCreatesEqualCopy() {
        StatusListenerModel original = newModel();
        original.setClassName("my.Class");
        original.setTag("myTag");
        original.setLineNumber(42);
        original.addText("some text");

        Model copy = Model.duplicate(original);

        assertNotNull("duplicate must not return null", copy);
        assertNotSame("duplicate must return a different instance", original, copy);
        assertTrue("Copy should be instance of StatusListenerModel", copy instanceof StatusListenerModel);

        StatusListenerModel copyCast = (StatusListenerModel) copy;
        assertEquals("Class name should be copied", original.getClassName(), copyCast.getClassName());
        assertEquals("Tag should be copied", original.getTag(), copyCast.getTag());
        assertEquals("Line number should be copied", original.getLineNumber(), copyCast.getLineNumber());
        assertEquals("Body text should be copied", original.getBodyText(), copyCast.getBodyText());

        // Equality contract
        assertTrue("Original should be equal to its duplicate", original.equals(copyCast));
        assertEquals("Hash codes should match for equal objects", original.hashCode(), copyCast.hashCode());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsException() {
        Model.duplicate(null); // Expected NPE according to typical contract
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        StatusListenerModel a = newModel();
        StatusListenerModel b = newModel();

        // Same default state -> should be equal
        assertTrue("Two default instances should be equal", a.equals(b));
        assertEquals("Hash codes of equal objects must match", a.hashCode(), b.hashCode());

        // Change a property
        a.setClassName("different");
        assertFalse("Objects with different state must not be equal", a.equals(b));
        // hashCode may differ – we only assert that unequal objects are allowed to have different hashCodes
    }

    // ----------------------------------------------------------------------
    //  Tests for toString (basic sanity check)
    // ----------------------------------------------------------------------
    @Test
    public void testToStringDoesNotThrow() {
        StatusListenerModel model = newModel();
        // The exact format is implementation dependent; we just ensure it returns a non‑null string
        String representation = model.toString();
        assertNotNull("toString must not return null", representation);
        assertThat("toString should contain class name", representation, containsString(StatusListenerModel.class.getSimpleName()));
    }
}
