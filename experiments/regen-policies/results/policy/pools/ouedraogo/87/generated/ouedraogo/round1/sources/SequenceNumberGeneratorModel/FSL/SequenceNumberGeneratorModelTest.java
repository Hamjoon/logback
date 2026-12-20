package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a brand‑new object of the
     * same concrete type and that the returned instance does not share state
     * with the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("original body");

        SequenceNumberGeneratorModel copy = original.makeNewInstance();

        // the copy must be a different object
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        // but it must be of the same concrete class
        assertEquals("copy must be of the same class", original.getClass(), copy.getClass());

        // newly created instance should have default (null/0) values
        assertNull("className of fresh instance must be null", copy.getClassName());
        assertNull("tag of fresh instance must be null", copy.getTag());
        assertEquals("lineNumber of fresh instance must be 0", 0, copy.getLineNumber());
        assertEquals("body text of fresh instance must be empty", "", copy.getBodyText());
        assertTrue("sub‑model list of fresh instance must be empty", copy.getSubModels().isEmpty());
    }

    /**
     * Test the basic property accessors inherited from {@link ComponentModel}
     * and {@link Model}.  Each setter must be reflected by its corresponding
     * getter.
     */
    @Test
    public void testGettersAndSetters() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        model.setClassName("my.Class");
        assertEquals("my.Class", model.getClassName());

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        model.addText("first part");
        model.addText("second part");
        assertEquals("first partsecond part", model.getBodyText());

        // sub‑model handling
        Model child = new Model(); // Model is a concrete class
        model.addSubModel(child);
        assertThat(model.getSubModels(), hasSize(1));
        assertSame("the stored sub‑model must be the same instance added", child, model.getSubModels().get(0));
    }

    /**
     * Verify the skip/handled flags and the deep variant that propagates to
     * sub‑models.
     */
    @Test
    public void testSkippingAndHandlingFlags() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();
        Model child = new Model();
        parent.addSubModel(child);

        // initially nothing is marked
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());
        assertFalse(parent.isHandled());
        assertFalse(child.isHandled());

        // mark parent as skipped – only the parent changes
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse(child.isSkipped());

        // deepMarkAsSkipped must affect both parent and child
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());

        // handling
        parent.markAsHandled();
        assertTrue(parent.isHandled());
        assertFalse(child.isHandled());

        // unhandled/handled toggles
        assertTrue(parent.isHandled());
        assertFalse(parent.isUnhandled());
    }

    /**
     * The {@link Model#duplicate(Model)} utility should create a new instance
     * that mirrors the source object's state.  The test mutates the original,
     * duplicates it and then checks that the duplicate reflects the same
     * observable state while remaining a distinct object.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctObject() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("duplicate body");

        Model child = new Model();
        child.setClassName("child.Class");
        original.addSubModel(child);

        // duplicate using the static method on Model
        Model duplicate = Model.duplicate(original);

        // the duplicate must be a different object
        assertNotSame("duplicate must be a new instance", original, duplicate);
        // but must be of the same concrete type
        assertEquals(original.getClass(), duplicate.getClass());

        // cast to concrete type for easier access
        SequenceNumberGeneratorModel dupConcrete = (SequenceNumberGeneratorModel) duplicate;

        // verify that all visible state has been copied
        assertEquals("className must be copied", original.getClassName(), dupConcrete.getClassName());
        assertEquals("tag must be copied", original.getTag(), dupConcrete.getTag());
        assertEquals("lineNumber must be copied", original.getLineNumber(), dupConcrete.getLineNumber());
        assertEquals("body text must be copied", original.getBodyText(), dupConcrete.getBodyText());

        // sub‑model list must contain a copy (not the same instance) with the same data
        assertThat(dupConcrete.getSubModels(), hasSize(1));
        Model dupChild = dupConcrete.getSubModels().get(0);
        assertNotSame("sub‑model must be duplicated", child, dupChild);
        assertEquals("sub‑model className must be copied", child.getClassName(), dupChild.getClassName());
    }

    /**
     * Basic contract checks for {@code equals} and {@code hashCode}.
     * An object must be equal to itself, must not be equal to {@code null},
     * and must have a consistent hash code.
     */
    @Test
    public void testEqualsAndHashCodeContract() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClassName("eq.Class");
        model.setTag("eqTag");
        model.setLineNumber(99);
        model.addText("eq body");

        // reflexive
        assertTrue("object must be equal to itself", model.equals(model));

        // null comparison
        assertFalse("object must not be equal to null", model.equals(null));

        // different type
        assertFalse("object must not be equal to an unrelated type", model.equals("some string"));

        // duplicate should be equal (Model.duplicate uses mirror, which copies all fields)
        Model duplicate = Model.duplicate(model);
        assertTrue("duplicate should be equal to original", model.equals(duplicate));
        assertTrue("hash codes must be equal for equal objects", model.hashCode() == duplicate.hashCode());
    }

    /**
     * The {@code toString()} implementation inherited from {@link Model}
     * should never return {@code null} and must contain the class name for
     * easier debugging.
     */
    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClassName("string.Class");
        String repr = model.toString();
        assertNotNull("toString must not return null", repr);
        assertThat("toString should contain the simple class name",
                repr, containsString(SequenceNumberGeneratorModel.class.getSimpleName()));
    }
}
