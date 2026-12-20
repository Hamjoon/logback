package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link ShutdownHookModel}.
 *
 * The tests focus on the behaviour provided by the super‑classes
 * {@link ComponentModel} and {@link Model} as well as the overridden
 * {@code makeNewInstance()} method.
 *
 * All tests are written in the same package so that protected methods can be
 * accessed directly.
 */
public class ShutdownHookModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a new, distinct instance
     * of {@link ShutdownHookModel}.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        ShutdownHookModel original = new ShutdownHookModel();
        ShutdownHookModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance() must not return null", copy);
        assertNotSame("makeNewInstance() must return a different object", original, copy);
        assertTrue("Returned object must be an instance of ShutdownHookModel",
                copy instanceof ShutdownHookModel);
    }

    /**
     * Test the getter / setter for the {@code className} property inherited from
     * {@link ComponentModel}.
     */
    @Test
    public void testClassNameGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();

        assertNull("Initial className should be null", model.getClassName());

        String className = "ch.qos.logback.core.ConsoleAppender";
        model.setClassName(className);
        assertEquals("className getter should return the value set by setter",
                className, model.getClassName());
    }

    /**
     * Verify that {@code mirror(Model)} copies all mutable fields from the
     * source model to the target model.
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // ---- source model ----------------------------------------------------
        ShutdownHookModel source = new ShutdownHookModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("body text");
        // add a sub‑model to ensure the list is mirrored
        Model sub = new Model() { };
        source.addSubModel(sub);

        // ---- target model ----------------------------------------------------
        ShutdownHookModel target = new ShutdownHookModel();
        // make sure target starts with different values
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(0);
        target.addText("different body");
        target.addSubModel(new Model() { });

        // ---- perform mirroring -----------------------------------------------
        target.mirror(source);

        // ---- assertions -------------------------------------------------------
        assertEquals("className should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("lineNumber should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("body text should be mirrored", source.getBodyText(), target.getBodyText());

        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertEquals("sub‑model list size should be identical after mirroring",
                sourceSubs.size(), targetSubs.size());
        // The actual objects are the same references (mirroring does not clone them)
        assertSame("sub‑model instances should be identical after mirroring",
                sourceSubs.get(0), targetSubs.get(0));
    }

    /**
     * Test the static {@code Model.duplicate(Model)} utility.
     * The duplicate must be a new instance of the same concrete class with
     * equivalent state.
     */
    @Test
    public void testDuplicateCreatesEquivalentObject() {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("duplicate body");

        Model duplicate = Model.duplicate(original);

        assertNotNull("duplicate must not be null", duplicate);
        assertNotSame("duplicate must be a different instance", original, duplicate);
        assertTrue("duplicate must be an instance of ShutdownHookModel",
                duplicate instanceof ShutdownHookModel);

        ShutdownHookModel dupCast = (ShutdownHookModel) duplicate;
        assertEquals("className must be copied", original.getClassName(), dupCast.getClassName());
        assertEquals("tag must be copied", original.getTag(), dupCast.getTag());
        assertEquals("lineNumber must be copied", original.getLineNumber(), dupCast.getLineNumber());
        assertEquals("body text must be copied", original.getBodyText(), dupCast.getBodyText());
    }

    /**
     * Verify the skip / handled flags defined in {@link Model}.
     */
    @Test
    public void testSkipAndHandledFlags() {
        ShutdownHookModel model = new ShutdownHookModel();

        // initially nothing is marked
        assertFalse("should not be skipped initially", model.isSkipped());
        assertFalse("should not be handled initially", model.isHandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue("should be skipped after markAsSkipped()", model.isSkipped());

        // deepMarkAsSkipped should also set the flag (no sub‑models in this test)
        model.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped() must keep the skipped flag true", model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue("should be handled after markAsHandled()", model.isHandled());

        // unhandled flag is the opposite of handled
        assertTrue("isUnhandled() must be false when handled", !model.isUnhandled());
    }

    /**
     * Ensure {@code equals(Object)} and {@code hashCode()} obey the contract:
     * equal objects have equal hash codes and unequal objects have (most likely)
     * different hash codes.
     */
    @Test
    public void testEqualsAndHashCodeContract() {
        ShutdownHookModel a = new ShutdownHookModel();
        a.setClassName("same.Class");
        a.setTag("sameTag");
        a.setLineNumber(1);
        a.addText("same body");

        ShutdownHookModel b = new ShutdownHookModel();
        b.setClassName("same.Class");
        b.setTag("sameTag");
        b.setLineNumber(1);
        b.addText("same body");

        ShutdownHookModel c = new ShutdownHookModel();
        c.setClassName("different.Class");

        // a and b should be equal
        assertTrue("a should be equal to b", a.equals(b));
        assertTrue("b should be equal to a", b.equals(a));
        assertEquals("equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // a must not equal c
        assertFalse("a should not be equal to c", a.equals(c));
        // hash codes may collide but we assert they are not the same in this simple case
        assertNotEquals("different objects are expected to have different hashCodes", a.hashCode(), c.hashCode());
    }

    /**
     * Simple sanity check for {@code toString()} – it should never return null
     * and should contain the class name.
     */
    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        String str = model.toString();

        assertNotNull("toString() must not return null", str);
        assertTrue("toString() should contain the simple class name",
                str.contains(ShutdownHookModel.class.getSimpleName()));
    }

    /**
     * Verify that calling {@code mirror(null)} throws a {@link NullPointerException}.
     * The contract of {@code Model.mirror} does not allow a null argument.
     */
    @Test(expected = NullPointerException.class)
    public void testMirrorWithNullThrowsException() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.mirror(null);
    }
}
