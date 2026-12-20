package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SiftModelTest {

    /** 
     * Verify that {@code makeNewInstance()} creates a fresh {@link SiftModel}
     * that is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesNewObject() {
        SiftModel original = new SiftModel();
        Model newInstance = original.makeNewInstance();

        assertNotNull(newInstance);
        assertTrue(newInstance instanceof SiftModel);
        assertNotSame(original, newInstance);
    }

    /**
     * Verify that {@code Model.duplicate(...)} creates a deep copy of a model,
     * copying tag, line number, body text and sub‑models.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        // Build a source model with a variety of fields set
        SiftModel source = new SiftModel();
        source.setTag("myTag");
        source.setLineNumber(42);
        source.addText("some body text");

        // add a sub‑model
        SiftModel child = new SiftModel();
        child.setTag("childTag");
        source.addSubModel(child);

        // Duplicate
        SiftModel copy = (SiftModel) Model.duplicate(source);

        // The copy should be equal (according to equals) and have the same data
        assertEquals(source, copy);
        assertEquals(source.getTag(), copy.getTag());
        assertEquals(source.getLineNumber(), copy.getLineNumber());
        assertEquals(source.getBodyText(), copy.getBodyText());

        // Sub‑model list must be a different list instance but contain an equal model
        assertNotSame(source.getSubModels(), copy.getSubModels());
        assertEquals(1, copy.getSubModels().size());
        Model copiedChild = copy.getSubModels().get(0);
        assertEquals(child, copiedChild);
        assertEquals(child.getTag(), copiedChild.getTag());

        // Changing the original after duplication must NOT affect the copy
        source.setTag("changedTag");
        source.addText("additional text");
        assertNotEquals(source.getTag(), copy.getTag());
        assertNotEquals(source.getBodyText(), copy.getBodyText());
    }

    /**
     * Verify that {@code mirror(...)} copies the state of another model into this one.
     */
    @Test
    public void testMirrorCopiesState() {
        SiftModel source = new SiftModel();
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.addText("source body");
        SiftModel sub = new SiftModel();
        sub.setTag("subTag");
        source.addSubModel(sub);

        SiftModel target = new SiftModel(); // empty target
        target.mirror(source);

        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(1, target.getSubModels().size());
        assertEquals(sub.getTag(), target.getSubModels().get(0).getTag());
    }

    /**
     * Verify the skip/handle flags work as specified.
     */
    @Test
    public void testSkipAndHandleFlags() {
        SiftModel model = new SiftModel();

        // Initially not skipped or handled
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());

        // Mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());

        // deepMarkAsSkipped should propagate to sub‑models
        SiftModel child = new SiftModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue(child.isSkipped());
    }

    /**
     * Verify sub‑model management (add and retrieve).
     */
    @Test
    public void testSubModelManagement() {
        SiftModel parent = new SiftModel();
        SiftModel child1 = new SiftModel();
        SiftModel child2 = new SiftModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertEquals(2, parent.getSubModels().size());
        assertThat(parent.getSubModels(), contains(child1, child2));
    }

    /**
     * Verify tag and line number getters/setters.
     */
    @Test
    public void testTagAndLineNumber() {
        SiftModel model = new SiftModel();

        model.setTag("testTag");
        assertEquals("testTag", model.getTag());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    /**
     * Verify body text handling.
     */
    @Test
    public void testBodyText() {
        SiftModel model = new SiftModel();

        model.addText("first");
        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    /**
     * Verify {@code idString()}, {@code toString()}, {@code hashCode()} and {@code equals(...)} behave consistently.
     */
    @Test
    public void testIdentityAndEquality() {
        SiftModel a = new SiftModel();
        a.setTag("A");
        a.setLineNumber(1);
        a.addText("text");

        SiftModel b = new SiftModel();
        b.setTag("A");
        b.setLineNumber(1);
        b.addText("text");

        // Equality and hash code
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // idString should be non‑null and stable for the same instance
        String idA = a.idString();
        assertNotNull(idA);
        assertEquals(idA, a.idString());

        // toString should contain the class name and perhaps the tag
        String toString = a.toString();
        assertThat(toString, containsString("SiftModel"));
        assertThat(toString, containsString("A"));
    }
}
