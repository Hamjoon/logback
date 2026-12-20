package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThenModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link ThenModel}
     * object that is of the correct type and not the same instance as the
     * caller.
     */
    @Test
    public void testMakeNewInstanceCreatesNewThenModel() {
        ThenModel original = new ThenModel();
        Model newInstance = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", newInstance);
        assertTrue("Returned instance must be a ThenModel", newInstance instanceof ThenModel);
        assertNotSame("Returned instance must be a different object", original, newInstance);
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a shallow copy that
     * preserves the observable state (tag, line number, skipped/handled flags,
     * sub‑models) but is a distinct object.
     */
    @Test
    public void testDuplicateCopiesState() {
        ThenModel source = new ThenModel();
        source.setTag("testTag");
        source.setLineNumber(42);
        source.markAsSkipped();
        source.markAsHandled();

        ThenModel child = new ThenModel();
        child.setTag("child");
        source.addSubModel(child);

        Model copy = Model.duplicate(source);

        // same runtime type
        assertTrue(copy instanceof ThenModel);
        // distinct object
        assertNotSame(source, copy);

        // copied primitive / simple properties
        assertEquals(source.getTag(), copy.getTag());
        assertEquals(source.getLineNumber(), copy.getLineNumber());
        assertEquals(source.isSkipped(), copy.isSkipped());
        assertEquals(source.isHandled(), copy.isHandled());

        // sub‑model list should contain a copy of the original child (same reference because duplicate is shallow)
        List<Model> originalSubs = source.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertThat(copySubs, hasSize(originalSubs.size()));
        assertSame("duplicate is shallow – sub‑model reference should be the same", originalSubs.get(0), copySubs.get(0));
    }

    /**
     * Verify that {@link Model#mirror(Model)} copies all mutable fields from the
     * argument into the current instance.
     */
    @Test
    public void testMirrorCopiesAllMutableFields() {
        ThenModel source = new ThenModel();
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.markAsSkipped();
        source.markAsHandled();
        source.addText("body text");

        ThenModel target = new ThenModel(); // empty instance
        target.mirror(source);

        assertEquals("Tag must be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number must be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Skipped flag must be mirrored", source.isSkipped(), target.isSkipped());
        assertEquals("Handled flag must be mirrored", source.isHandled(), target.isHandled());
        assertEquals("Body text must be mirrored", source.getBodyText(), target.getBodyText());
        assertThat("Sub‑model list must be mirrored (same references)", target.getSubModels(),
                containsInAnyOrder(source.getSubModels().toArray()));
    }

    /**
     * Verify the semantics of the skip / handle flags.
     */
    @Test
    public void testSkipAndHandleFlags() {
        ThenModel model = new ThenModel();

        // default state
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped must be true", model.isSkipped());

        // deepMarkAsSkipped also sets the flag (and would propagate to sub‑models)
        model.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped must keep isSkipped true", model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled must be true", model.isHandled());
    }

    /**
     * Test the simple getters / setters for tag and line number, including null
     * and negative values (the Model contract does not forbid them).
     */
    @Test
    public void testTagAndLineNumberSetters() {
        ThenModel model = new ThenModel();

        // tag can be null
        model.setTag(null);
        assertNull("Tag may be set to null", model.getTag());

        // normal tag
        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        // line number can be negative
        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());

        // typical line number
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    /**
     * Verify sub‑model handling: adding, retrieving and the behaviour when a
     * null sub‑model is supplied (should throw {@link NullPointerException} as
     * the underlying list implementation does not accept nulls).
     */
    @Test
    public void testSubModelManagement() {
        ThenModel parent = new ThenModel();
        ThenModel child1 = new ThenModel();
        ThenModel child2 = new ThenModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains(child1, child2));

        // Adding null should raise NPE (the default List implementation from Model does not allow null)
        try {
            parent.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    /**
     * Verify that {@code equals} and {@code hashCode} are consistent for two
     * distinct but equal {@link ThenModel} instances.
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        ThenModel a = new ThenModel();
        a.setTag("same");
        a.setLineNumber(10);
        a.addText("text");

        ThenModel b = new ThenModel();
        b.setTag("same");
        b.setLineNumber(10);
        b.addText("text");

        assertTrue("Objects with identical state must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // change a property -> not equal
        b.setTag("different");
        assertFalse("Objects with different state must not be equal", a.equals(b));
    }

    /**
     * Ensure that {@code toString()} returns a non‑null, non‑empty string that
     * contains the class name (a minimal sanity check).
     */
    @Test
    public void testToStringProvidesUsefulInfo() {
        ThenModel model = new ThenModel();
        String s = model.toString();
        assertNotNull("toString must not return null", s);
        assertThat("toString should contain class name", s, containsString(ThenModel.class.getSimpleName()));
        assertThat("toString should not be empty", s.trim(), not(isEmptyString()));
    }
}
