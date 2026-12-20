package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModel}.
 * The tests exercise the full public API inherited from {@link ComponentModel}
 * and {@link Model} as well as the overridden {@code makeNewInstance()} method.
 */
public class ShutdownHookModelTest {

    /**
     * Helper that creates a fully populated model instance.
     */
    private ShutdownHookModel createPopulatedModel() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName("my.shutdown.Hook");
        model.setTag("shutdown-tag");
        model.setLineNumber(123);
        model.addText("some body text");
        // add a sub‑model to test hierarchical behaviour
        ComponentModel sub = new ComponentModel();
        sub.setClassName("sub.component");
        sub.addText("sub text");
        model.addSubModel(sub);
        return model;
    }

    @Test
    public void testMakeNewInstanceCreatesCorrectType() {
        ShutdownHookModel original = new ShutdownHookModel();
        ShutdownHookModel copy = original.makeNewInstance();
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("Returned instance must be a ShutdownHookModel",
                copy instanceof ShutdownHookModel);
    }

    @Test
    public void testClassNameGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertNull("Default className should be null", model.getClassName());
        model.setClassName("com.example.ShutdownHook");
        assertEquals("className getter should return the value set",
                "com.example.ShutdownHook", model.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertNull("Default tag should be null", model.getTag());
        model.setTag("myTag");
        assertEquals("Tag getter should return the value set", "myTag", model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertEquals("Default line number should be 0", 0, model.getLineNumber());
        model.setLineNumber(42);
        assertEquals("Line number getter should return the value set", 42, model.getLineNumber());
    }

    @Test
    public void testBodyTextHandling() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertNull("Default body text should be null", model.getBodyText());
        model.addText("first");
        model.addText(" second");
        assertEquals("Body text should concatenate added fragments",
                "first second", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        ShutdownHookModel parent = new ShutdownHookModel();
        ComponentModel child = new ComponentModel();
        child.setClassName("child");
        parent.addSubModel(child);

        List<Model> subs = parent.getSubModels();
        assertNotNull("Sub‑model list must not be null", subs);
        assertEquals("There should be exactly one sub‑model", 1, subs.size());
        assertSame("The stored sub‑model must be the one added", child, subs.get(0));
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse("Initially not skipped", model.isSkipped());
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped must be true", model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        ShutdownHookModel parent = new ShutdownHookModel();
        ComponentModel child = new ComponentModel();
        parent.addSubModel(child);

        assertFalse("Parent not skipped initially", parent.isSkipped());
        assertFalse("Child not skipped initially", child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue("Parent should be skipped after deepMarkAsSkipped", parent.isSkipped());
        assertTrue("Child should also be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        model.markAsHandled();

        assertTrue("After markAsHandled, isHandled must be true", model.isHandled());
        assertFalse("After markAsHandled, isUnhandled must be false", model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        ShutdownHookModel original = createPopulatedModel();

        Model duplicate = Model.duplicate(original);
        assertNotSame("duplicate must be a different instance", original, duplicate);
        assertEquals("duplicate must be of the same runtime class",
                original.getClass(), duplicate.getClass());

        // Cast back to ShutdownHookModel to inspect copied fields
        ShutdownHookModel copy = (ShutdownHookModel) duplicate;

        // Verify scalar properties are copied
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // Verify sub‑model list is also duplicated (deep copy)
        List<Model> originalSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertEquals("Sub‑model list size must be copied", originalSubs.size(), copySubs.size());
        assertNotSame("Sub‑model list instance must be different", originalSubs, copySubs);
        // The sub‑model itself should be a duplicate, not the same reference
        assertNotSame("Each sub‑model must be a new instance", originalSubs.get(0), copySubs.get(0));
        // Check that sub‑model's properties are also copied
        ComponentModel originalChild = (ComponentModel) originalSubs.get(0);
        ComponentModel copyChild = (ComponentModel) copySubs.get(0);
        assertEquals(originalChild.getClassName(), copyChild.getClassName());
        assertEquals(originalChild.getBodyText(), copyChild.getBodyText());
    }

    @Test
    public void testMirrorCopiesAllProperties() {
        ShutdownHookModel source = createPopulatedModel();
        ShutdownHookModel target = new ShutdownHookModel();

        // Ensure target starts with default values
        assertNull(target.getClassName());
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertNull(target.getBodyText());
        assertTrue(target.getSubModels().isEmpty());

        // Perform mirror
        target.mirror(source);

        // Verify that all scalar fields have been copied
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Verify sub‑models are mirrored (deep copy)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertEquals(sourceSubs.size(), targetSubs.size());
        assertNotSame(sourceSubs.get(0), targetSubs.get(0));
        ComponentModel sourceChild = (ComponentModel) sourceSubs.get(0);
        ComponentModel targetChild = (ComponentModel) targetSubs.get(0);
        assertEquals(sourceChild.getClassName(), targetChild.getClassName());
        assertEquals(sourceChild.getBodyText(), targetChild.getBodyText());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        ShutdownHookModel m1 = createPopulatedModel();
        ShutdownHookModel m2 = createPopulatedModel();

        // Reflexive
        assertTrue("Object must be equal to itself", m1.equals(m1));

        // Symmetric and transitive for equal objects
        assertTrue("Two independently created but identical models must be equal", m1.equals(m2));
        assertTrue("Equality must be symmetric", m2.equals(m1));
        assertEquals("Equal objects must have same hashCode", m1.hashCode(), m2.hashCode());

        // Change a property – they must no longer be equal
        m2.setTag("differentTag");
        assertFalse("Models with different state must not be equal", m1.equals(m2));
        // Hash codes may differ – not required but we check they are not forced equal
        assertThat("Hash codes are allowed to differ after state change", m1.hashCode(), not(equalTo(m2.hashCode())));

        // Comparison with null and different class
        assertFalse("Model must not be equal to null", m1.equals(null));
        assertFalse("Model must not be equal to an object of another class",
                m1.equals("some string"));
    }

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName("example.ShutdownHook");
        String str = model.toString();
        assertNotNull("toString must never return null", str);
        // The exact format is implementation dependent; we only assert it mentions the class name
        assertThat(str, containsString("ShutdownHookModel"));
        assertThat(str, containsString("example.ShutdownHook"));
    }

    @Test
    public void testIdStringIsStable() {
        ShutdownHookModel model = new ShutdownHookModel();
        String id1 = model.idString();
        String id2 = model.idString();
        assertNotNull("idString must not be null", id1);
        assertEquals("Calling idString repeatedly should return the same value", id1, id2);
    }
}
