package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ImplicitModelTest {

    /**
     * Verify that the overridden makeNewInstance() creates a fresh ImplicitModel instance.
     */
    @Test
    public void testMakeNewInstanceCreatesImplicitModel() {
        ImplicitModel original = new ImplicitModel();
        ComponentModel newInstance = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("makeNewInstance should return an ImplicitModel", newInstance instanceof ImplicitModel);
        assertNotSame("makeNewInstance should return a different object", original, newInstance);
    }

    /**
     * Test getter and setter for the class name property inherited from ComponentModel.
     */
    @Test
    public void testClassNameGetterSetter() {
        ImplicitModel model = new ImplicitModel();
        String className = "com.example.Foo";

        model.setClassName(className);
        assertEquals("Class name should be returned correctly", className, model.getClassName());
    }

    /**
     * Verify that two ImplicitModel objects with identical state are equal and have the same hash code.
     */
    @Test
    public void testEqualsAndHashCode() {
        ImplicitModel m1 = new ImplicitModel();
        ImplicitModel m2 = new ImplicitModel();

        // identical simple state
        m1.setClassName("A");
        m2.setClassName("A");
        m1.setTag("tag");
        m2.setTag("tag");
        m1.setLineNumber(10);
        m2.setLineNumber(10);
        m1.addText("hello");
        m2.addText("hello");

        assertEquals("Objects with identical state should be equal", m1, m2);
        assertEquals("Equal objects must have the same hash code", m1.hashCode(), m2.hashCode());

        // change one field and verify inequality
        m2.setLineNumber(20);
        assertNotEquals("Objects with different state should not be equal", m1, m2);
    }

    /**
     * Test the static duplicate method creates a copy that is equal but not the same instance.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        ImplicitModel original = new ImplicitModel();
        original.setClassName("OriginalClass");
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("body");

        Model copy = Model.duplicate(original);

        assertNotNull("duplicate should not return null", copy);
        assertTrue("duplicate should be an instance of ImplicitModel", copy instanceof ImplicitModel);
        assertNotSame("duplicate should be a different instance", original, copy);
        assertEquals("duplicate should be equal to the original", original, copy);
        assertEquals("duplicate should have the same hash code as original", original.hashCode(), copy.hashCode());
    }

    /**
     * Verify that markAsSkipped sets the skipped flag and that the model is not considered handled.
     */
    @Test
    public void testMarkAsSkipped() {
        ImplicitModel model = new ImplicitModel();

        assertFalse("Initially, model should not be skipped", model.isSkipped());
        assertFalse("Initially, model should not be handled", model.isHandled());

        model.markAsSkipped();

        assertTrue("After markAsSkipped, model should be skipped", model.isSkipped());
        assertFalse("Skipping does not automatically mark as handled", model.isHandled());
    }

    /**
     * Verify deepMarkAsSkipped propagates the skipped flag to all sub‑models.
     */
    @Test
    public void testDeepMarkAsSkippedPropagates() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child1 = new ImplicitModel();
        ImplicitModel child2 = new ImplicitModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        // Ensure initial state
        assertFalse(parent.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    /**
     * Test tag and line number getters/setters.
     */
    @Test
    public void testTagAndLineNumber() {
        ImplicitModel model = new ImplicitModel();

        String tag = "myTag";
        int line = 123;

        model.setTag(tag);
        model.setLineNumber(line);

        assertEquals("Tag should be stored correctly", tag, model.getTag());
        assertEquals("Line number should be stored correctly", line, model.getLineNumber());
    }

    /**
     * Verify sub‑model handling: addSubModel and getSubModels.
     */
    @Test
    public void testSubModelManagement() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child = new ImplicitModel();

        List<Model> subModelsBefore = parent.getSubModels();
        assertNotNull("Sub models list should never be null", subModelsBefore);
        assertTrue("Initially, sub models list should be empty", subModelsBefore.isEmpty());

        parent.addSubModel(child);
        List<Model> subModelsAfter = parent.getSubModels();

        assertEquals("After adding, sub models list size should be 1", 1, subModelsAfter.size());
        assertSame("The stored sub model should be the one that was added", child, subModelsAfter.get(0));
    }

    /**
     * Test body text accumulation via addText and retrieval via getBodyText.
     */
    @Test
    public void testBodyTextConcatenation() {
        ImplicitModel model = new ImplicitModel();

        assertNull("Before any text is added, body text may be null", model.getBodyText());

        model.addText("first");
        assertEquals("Body text should contain first piece", "first", model.getBodyText());

        model.addText("second");
        assertEquals("Body text should concatenate pieces", "firstsecond", model.getBodyText());

        model.addText(" third");
        assertEquals("Body text should concatenate with spaces as supplied", "firstsecond third", model.getBodyText());
    }

    /**
     * Ensure that the idString method returns a non‑null, non‑empty string that contains the class name.
     */
    @Test
    public void testIdString() {
        ImplicitModel model = new ImplicitModel();
        model.setClassName("TestClass");
        model.setLineNumber(77);

        String id = model.idString();

        assertNotNull("idString should never be null", id);
        assertFalse("idString should not be empty", id.isEmpty());
        assertTrue("idString should contain the class name", id.contains("TestClass"));
        assertTrue("idString should contain the line number", id.contains("77"));
    }

    /**
     * Verify that markAsHandled toggles the handled flag and that isHandled reflects this state.
     */
    @Test
    public void testMarkAsHandled() {
        ImplicitModel model = new ImplicitModel();

        assertFalse("Initially, model should not be handled", model.isHandled());

        model.markAsHandled();

        assertTrue("After markAsHandled, model should be handled", model.isHandled());
        // handled state should not affect skipped state
        assertFalse("Handled model should not be automatically skipped", model.isSkipped());
    }

    /**
     * Verify isUnhandled reflects the inverse of isHandled.
     */
    @Test
    public void testIsUnhandled() {
        ImplicitModel model = new ImplicitModel();

        assertTrue("Initially, model should be unhandled", model.isUnhandled());

        model.markAsHandled();

        assertFalse("After handling, model should not be unhandled", model.isUnhandled());
    }

    /**
     * Test that toString returns a non‑null representation that includes the class name.
     */
    @Test
    public void testToStringContainsClassName() {
        ImplicitModel model = new ImplicitModel();
        model.setClassName("MyClass");

        String str = model.toString();

        assertNotNull("toString should never return null", str);
        assertTrue("toString should contain the class name", str.contains("MyClass"));
    }
}
