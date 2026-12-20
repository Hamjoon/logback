package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link ImplicitModel}
     * that is not the same object and has the expected runtime type.
     */
    @Test
    public void testMakeNewInstanceCreatesNewImplicitModel() {
        ImplicitModel original = new ImplicitModel();
        ImplicitModel copy = original.makeNewInstance();

        assertNotSame("makeNewInstance should return a different instance", original, copy);
        assertThat(copy, instanceOf(ImplicitModel.class));
    }

    /**
     * Test the basic getters and setters inherited from {@link ComponentModel}/{@link Model}.
     */
    @Test
    public void testClassNameTagAndLineNumber() {
        ImplicitModel model = new ImplicitModel();

        // class name
        String className = "ch.qos.logback.core.encoder.LayoutWrappingEncoder";
        model.setClassName(className);
        assertEquals(className, model.getClassName());

        // tag
        String tag = "implicit";
        model.setTag(tag);
        assertEquals(tag, model.getTag());

        // line number
        int line = 42;
        model.setLineNumber(line);
        assertEquals(line, model.getLineNumber());
    }

    /**
     * Verify that body text handling works (addText / getBodyText).
     */
    @Test
    public void testBodyTextManipulation() {
        ImplicitModel model = new ImplicitModel();

        // initially empty
        assertNull("Body text should be null before any text is added", model.getBodyText());

        String part1 = "Hello ";
        String part2 = "World!";
        model.addText(part1);
        model.addText(part2);

        // The contract of addText is to concatenate; we just verify the concatenated result.
        assertEquals(part1 + part2, model.getBodyText());
    }

    /**
     * Verify sub‑model handling (addSubModel / getSubModels).
     */
    @Test
    public void testSubModelManagement() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child = new ImplicitModel();

        parent.addSubModel(child);
        assertEquals(1, parent.getSubModels().size());
        assertSame(child, parent.getSubModels().get(0));
    }

    /**
     * Test the skip / handled flags.
     */
    @Test
    public void testSkipAndHandledFlags() {
        ImplicitModel model = new ImplicitModel();

        // default state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set the flag (same effect for a leaf model)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());

        // ensure the flags are independent
        assertTrue(model.isSkipped());
        assertTrue(model.isHandled());
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a distinct but equal copy.
     * The copy must not be the same reference, and mutable collections must be
     * duplicated (i.e., changes to the original do not affect the copy).
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        ImplicitModel original = new ImplicitModel();
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.setLineNumber(7);
        original.addText("body");

        ImplicitModel sub = new ImplicitModel();
        sub.setClassName("subClass");
        original.addSubModel(sub);

        Model duplicated = Model.duplicate(original);
        assertNotNull(duplicated);
        assertThat(duplicated, instanceOf(ImplicitModel.class));

        ImplicitModel copy = (ImplicitModel) duplicated;

        // Verify primitive/state fields are equal
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // Verify sub‑model list is duplicated (different list instance)
        assertNotSame(original.getSubModels(), copy.getSubModels());
        assertEquals(1, copy.getSubModels().size());
        assertNotSame(original.getSubModels().get(0), copy.getSubModels().get(0));

        // Changing the original's sub‑model should not affect the copy
        original.getSubModels().get(0).setClassName("changed");
        assertEquals("subClass", ((ImplicitModel) copy.getSubModels().get(0)).getClassName());
    }

    /**
     * Verify that {@code mirror} copies all mutable state from one model to another,
     * without sharing mutable collections.
     */
    @Test
    public void testMirrorCopiesState() {
        ImplicitModel source = new ImplicitModel();
        source.setClassName("srcClass");
        source.setTag("srcTag");
        source.setLineNumber(123);
        source.addText("sourceBody");

        ImplicitModel child = new ImplicitModel();
        child.setClassName("childClass");
        source.addSubModel(child);

        ImplicitModel target = new ImplicitModel();
        // initially different values
        target.setClassName("targetClass");
        target.setTag("targetTag");
        target.setLineNumber(0);
        target.addText("targetBody");

        // Perform mirroring
        target.mirror(source);

        // Primitive/state fields must be equal now
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Sub‑model list must be a new list with a copy of the child
        assertEquals(1, target.getSubModels().size());
        Model mirroredChild = target.getSubModels().get(0);
        assertThat(mirroredChild, instanceOf(ImplicitModel.class));
        assertEquals(child.getClassName(), ((ImplicitModel) mirroredChild).getClassName());

        // Ensure the child instance is not the same object as the source's child
        assertNotSame(child, mirroredChild);
    }

    /**
     * Ensure that {@code toString()}, {@code hashCode()} and {@code equals(Object)}
     * behave consistently for two equal {@link ImplicitModel} instances.
     */
    @Test
    public void testEqualsHashCodeToStringConsistency() {
        ImplicitModel m1 = new ImplicitModel();
        ImplicitModel m2 = new ImplicitModel();

        // Same default state -> should be equal
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());
        assertEquals(m1.toString(), m2.toString());

        // Change a field in one instance; equality should break
        m1.setClassName("different");
        assertNotEquals(m1, m2);
        // hashCode may differ; we just ensure they are not equal when objects are not equal
        assertNotEquals(m1.hashCode(), m2.hashCode());
    }
}
