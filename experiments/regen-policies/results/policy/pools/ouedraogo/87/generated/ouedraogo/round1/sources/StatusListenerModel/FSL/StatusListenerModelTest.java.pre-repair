package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModel}.
 * The tests exercise all public and protected behaviour inherited from
 * {@link ComponentModel} and {@link Model} as well as the overridden
 * {@code makeNewInstance()} method.
 */
public class StatusListenerModelTest {

    // -----------------------------------------------------------------------
    // Helper to expose the protected makeNewInstance() method
    // -----------------------------------------------------------------------
    private static class ExposedStatusListenerModel extends StatusListenerModel {
        public StatusListenerModel exposeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    // -----------------------------------------------------------------------
    // Basic object contract tests
    // -----------------------------------------------------------------------
    @Test
    public void testConstructorAndClassName() {
        StatusListenerModel model = new StatusListenerModel();
        assertNotNull("Model instance must not be null", model);

        // default class name should be null
        assertNull("Class name should be null initially", model.getClassName());

        // set and retrieve class name
        String className = "ch.qos.logback.core.StatusListener";
        model.setClassName(className);
        assertEquals("Class name getter must return the value set via setter",
                className, model.getClassName());
    }

    @Test
    public void testMakeNewInstanceCreatesCorrectType() {
        ExposedStatusListenerModel model = new ExposedStatusListenerModel();
        StatusListenerModel newInstance = model.exposeMakeNewInstance();
        assertNotNull("makeNewInstance must return a non‑null object", newInstance);
        assertTrue("makeNewInstance must return a StatusListenerModel",
                newInstance instanceof StatusListenerModel);
        // The new instance should be distinct from the original
        assertNotSame("New instance must be a different object", model, newInstance);
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        StatusListenerModel a = new StatusListenerModel();
        StatusListenerModel b = new StatusListenerModel();

        // Both are newly created and have identical default state → should be equal
        assertEquals("Two default instances should be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Modify a property and verify inequality
        a.setClassName("foo");
        assertNotEquals("Instances with different state must not be equal", a, b);
        assertNotEquals("Hash codes should differ after state change", a.hashCode(), b.hashCode());

        // Reflexivity, non‑null, and type safety
        assertEquals("Object must be equal to itself", a, a);
        assertNotEquals("Object must not be equal to null", a, null);
        assertNotEquals("Object must not be equal to an unrelated type", a, "some string");
    }

    @Test
    public void testToStringContainsClassNameWhenSet() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName("my.Listener");
        String s = model.toString();
        assertNotNull("toString must never return null", s);
        assertThat("toString should contain the class name when set", s, containsString("my.Listener"));
    }

    // -----------------------------------------------------------------------
    // Model flag handling (skip / handle)
    // -----------------------------------------------------------------------
    @Test
    public void testSkipFlags() {
        StatusListenerModel model = new StatusListenerModel();
        assertFalse("Initially not skipped", model.isSkipped());

        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped must be true", model.isSkipped());
    }

    @Test
    public void testDeepSkipAffectsChildren() {
        StatusListenerModel parent = new StatusListenerModel();
        StatusListenerModel child = new StatusListenerModel();

        parent.addSubModel(child);
        assertFalse("Child should not be skipped initially", child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue("Parent must be skipped after deepMarkAsSkipped", parent.isSkipped());
        assertTrue("Child must also be skipped after deepMarkAsSkipped on parent", child.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        StatusListenerModel model = new StatusListenerModel();

        // By default a model is unhandled
        assertTrue("Initially unhandled", model.isUnhandled());
        assertFalse("Initially not handled", model.isHandled());

        model.markAsHandled();

        assertFalse("After handling, should not be unhandled", model.isUnhandled());
        assertTrue("After handling, isHandled must be true", model.isHandled());
    }

    // -----------------------------------------------------------------------
    // Tag, line number, body text and sub‑model handling
    // -----------------------------------------------------------------------
    @Test
    public void testTagAndLineNumber() {
        StatusListenerModel model = new StatusListenerModel();

        model.setTag("myTag");
        assertEquals("Tag getter must return value set via setter", "myTag", model.getTag());

        model.setLineNumber(42);
        assertEquals("Line number getter must return value set via setter", 42, model.getLineNumber());
    }

    @Test
    public void testBodyTextAccumulation() {
        StatusListenerModel model = new StatusListenerModel();

        model.addText("first");
        model.addText(" second");
        assertEquals("Body text must be concatenated in order of addition",
                "first second", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        StatusListenerModel parent = new StatusListenerModel();
        StatusListenerModel child1 = new StatusListenerModel();
        StatusListenerModel child2 = new StatusListenerModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subModels = parent.getSubModels();
        assertNotNull("Sub‑model list must not be null", subModels);
        assertEquals("Parent must contain exactly two sub‑models", 2, subModels.size());
        assertSame("First sub‑model must be child1", child1, subModels.get(0));
        assertSame("Second sub‑model must be child2", child2, subModels.get(1));
    }

    // -----------------------------------------------------------------------
    // Duplicate (deep copy) behaviour
    // -----------------------------------------------------------------------
    @Test
    public void testDuplicateCreatesDeepCopy() {
        StatusListenerModel original = new StatusListenerModel();
        original.setClassName("OriginalClass");
        original.setTag("originalTag");
        original.setLineNumber(7);
        original.addText("body");

        // add a child to verify deep copy of sub‑models
        StatusListenerModel child = new StatusListenerModel();
        child.setClassName("ChildClass");
        original.addSubModel(child);

        Model copy = Model.duplicate(original);

        // The copy must be a distinct object but equal in state
        assertNotSame("Duplicate must be a different instance", original, copy);
        assertTrue("Duplicate should be equal to original according to equals()", original.equals(copy));

        // Verify that mutable fields are copied correctly
        assertEquals("Class name must be copied", "OriginalClass", ((StatusListenerModel) copy).getClassName());
        assertEquals("Tag must be copied", "originalTag", ((StatusListenerModel) copy).getTag());
        assertEquals("Line number must be copied", 7, ((StatusListenerModel) copy).getLineNumber());
        assertEquals("Body text must be copied", "body", ((StatusListenerModel) copy).getBodyText());

        // Sub‑model list must be deep‑copied (different list, different child instance)
        List<Model> originalSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertEquals("Number of sub‑models must be identical", originalSubs.size(), copySubs.size());
        assertNotSame("Sub‑model list objects must be distinct", originalSubs, copySubs);
        assertNotSame("Child objects must be distinct copies", originalSubs.get(0), copySubs.get(0));
        assertEquals("Child class name must be copied",
                ((StatusListenerModel) originalSubs.get(0)).getClassName(),
                ((StatusListenerModel) copySubs.get(0)).getClassName());
    }

    // -----------------------------------------------------------------------
    // idString sanity check (implementation‑specific but should be non‑null)
    // -----------------------------------------------------------------------
    @Test
    public void testIdStringIsNonNullAndContainsClassName() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName("MyListener");
        String id = model.idString();
        assertNotNull("idString must never return null", id);
        assertThat("idString should contain the class name when set", id, containsString("MyListener"));
    }
}
