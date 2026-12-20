package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModel}.
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}.</li>
 *   <li>Typical usage scenarios.</li>
 *   <li>Edge‑case and exceptional situations (null arguments, empty collections, etc.).</li>
 * </ul>
 */
public class SequenceNumberGeneratorModelTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  Public methods inherited from ComponentModel                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSetClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNull("Initial className should be null", model.getClassName());

        String className = "ch.qos.logback.core.model.SequenceNumberGeneratorModel";
        model.setClassName(className);
        assertEquals("Class name should be stored correctly", className, model.getClassName());

        // Edge case: set to null again
        model.setClassName(null);
        assertNull("Class name can be reset to null", model.getClassName());
    }

    @Test
    public void testToStringAndHashCode() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        String str = model.toString();
        assertNotNull("toString() must never return null", str);

        int hash1 = model.hashCode();
        int hash2 = model.hashCode();
        assertEquals("hashCode must be consistent across calls", hash1, hash2);
    }

    @Test
    public void testEquals() {
        SequenceNumberGeneratorModel a = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel b = new SequenceNumberGeneratorModel();

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric & consistent for two fresh instances
        assertTrue("Two fresh instances should be equal", a.equals(b));
        assertTrue("Symmetry of equals", b.equals(a));

        // Equality with null
        assertFalse("Object must not be equal to null", a.equals(null));

        // Equality with different type
        assertFalse("Object must not be equal to an unrelated type", a.equals("some string"));

        // Change a property and verify inequality
        a.setClassName("different");
        assertFalse("Objects with different state should not be equal", a.equals(b));
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  Public methods inherited from Model                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTagHandling() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNull("Initial tag should be null", model.getTag());

        String tag = "myTag";
        model.setTag(tag);
        assertEquals("Tag should be stored correctly", tag, model.getTag());

        // Edge case: set tag to null
        model.setTag(null);
        assertNull("Tag can be reset to null", model.getTag());
    }

    @Test
    public void testLineNumberHandling() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // Default line number
        assertEquals("Default line number should be 0", 0, model.getLineNumber());

        // Positive line number
        model.setLineNumber(123);
        assertEquals("Line number should be stored", 123, model.getLineNumber());

        // Edge case: negative line number (allowed by setter, just stored)
        model.setLineNumber(-5);
        assertEquals("Negative line number should be stored as‑is", -5, model.getLineNumber());
    }

    @Test
    public void testSubModelManagement() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel child = new SequenceNumberGeneratorModel();

        // Initially empty
        List<Model> subModels = parent.getSubModels();
        assertNotNull("Sub‑model list must never be null", subModels);
        assertTrue("Initially there should be no sub‑models", subModels.isEmpty());

        // Add a sub‑model
        parent.addSubModel(child);
        subModels = parent.getSubModels();
        assertEquals("Sub‑model list size after add", 1, subModels.size());
        assertSame("The stored sub‑model should be the same instance that was added", child, subModels.get(0));

        // Edge case: adding null should throw NullPointerException (as per Model contract)
        try {
            parent.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testBodyTextManagement() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // Initially empty
        assertEquals("Initial body text should be empty string", "", model.getBodyText());

        // Add some text
        model.addText("Hello");
        model.addText(" World");
        assertEquals("Body text should be concatenated correctly", "Hello World", model.getBodyText());

        // Edge case: add null text (should be ignored or cause NPE depending on implementation)
        try {
            model.addText(null);
            // If implementation ignores null, body text stays unchanged
            assertEquals("Body text should remain unchanged after adding null", "Hello World", model.getBodyText());
        } catch (NullPointerException e) {
            // Acceptable behaviour – just document it
        }
    }

    @Test
    public void testSkipFlags() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // Default flags
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());
        assertFalse("Initially not unhandled", model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue("After markAsSkipped() model should be skipped", model.isSkipped());

        // Mark as handled
        model.markAsHandled();
        assertTrue("After markAsHandled() model should be handled", model.isHandled());
        assertFalse("Handled model is not unhandled", model.isUnhandled());
    }

    @Test
    public void testDeepMarkAsSkipped() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel child = new SequenceNumberGeneratorModel();
        parent.addSubModel(child);

        // Ensure both are initially not skipped
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        // Deep skip
        parent.deepMarkAsSkipped();
        assertTrue("Parent should be skipped after deepMarkAsSkipped()", parent.isSkipped());
        assertTrue("Child should be skipped after deepMarkAsSkipped()", child.isSkipped());
    }

    @Test
    public void testIdString() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        String id = model.idString();
        assertNotNull("idString() must not return null", id);
        // The exact format is implementation‑dependent; we only verify it contains the class name
        assertThat(id, containsString(SequenceNumberGeneratorModel.class.getSimpleName()));
    }

    @Test
    public void testDuplicate() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("OriginalClass");
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("sample");

        // Duplicate the model
        Model copy = Model.duplicate(original);
        assertNotNull("duplicate() must return a non‑null object for non‑null input", copy);
        assertNotSame("duplicate() should return a different instance", original, copy);
        assertTrue("Duplicate should be instance of the same runtime class",
                copy.getClass() == original.getClass());

        // Verify that the duplicated object's state matches the original's state
        SequenceNumberGeneratorModel copyCasted = (SequenceNumberGeneratorModel) copy;
        assertEquals("Class name should be duplicated", original.getClassName(), copyCasted.getClassName());
        assertEquals("Tag should be duplicated", original.getTag(), copyCasted.getTag());
        assertEquals("Line number should be duplicated", original.getLineNumber(), copyCasted.getLineNumber());
        assertEquals("Body text should be duplicated", original.getBodyText(), copyCasted.getBodyText());

        // Edge case: duplicate(null) should return null (as per typical contract)
        assertNull("duplicate(null) should return null", Model.duplicate(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Protected method makeNewInstance (indirectly via inheritance)      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesCorrectType() throws Exception {
        // The protected method is exercised via reflection because it is not part of the public API.
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        java.lang.reflect.Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInstance = m.invoke(model);
        assertTrue("makeNewInstance() must return a SequenceNumberGeneratorModel",
                newInstance instanceof SequenceNumberGeneratorModel);
        assertNotSame("The new instance must be a different object", model, newInstance);
    }
}
