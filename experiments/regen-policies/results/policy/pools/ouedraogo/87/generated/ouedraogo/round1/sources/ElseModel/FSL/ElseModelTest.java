package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ElseModelTest {

    /**
     * Verify that the protected {@code makeNewInstance()} method
     * creates a fresh {@link ElseModel} instance.
     */
    @Test
    public void testMakeNewInstanceCreatesElseModel() {
        ElseModel original = new ElseModel();
        Model newInstance = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("makeNewInstance should return an ElseModel", newInstance instanceof ElseModel);
        // The new instance must be a different object
        assertNotSame("New instance must be a different object", original, newInstance);
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a copy that
     * preserves the state of the source {@link ElseModel} but is a different object.
     */
    @Test
    public void testDuplicateCopiesState() {
        ElseModel source = new ElseModel();
        source.setTag("else-tag");
        source.setLineNumber(42);
        source.addText("sample body");
        Model sub = new Model(); // using base Model as a sub‑model
        sub.setTag("sub");
        source.addSubModel(sub);

        // duplicate the source
        Model copy = Model.duplicate(source);

        assertNotNull("duplicate should not return null", copy);
        assertTrue("duplicate of ElseModel must be an ElseModel", copy instanceof ElseModel);
        ElseModel copyElse = (ElseModel) copy;

        // same logical state
        assertEquals("Tag must be copied", source.getTag(), copyElse.getTag());
        assertEquals("Line number must be copied", source.getLineNumber(), copyElse.getLineNumber());
        assertEquals("Body text must be copied", source.getBodyText(), copyElse.getBodyText());

        // sub‑model list must contain the same elements (shallow copy)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> copySubs = copyElse.getSubModels();
        assertEquals("Sub‑model count must be equal", sourceSubs.size(), copySubs.size());
        assertSame("Sub‑model objects are expected to be the same instances (shallow copy)",
                sourceSubs.get(0), copySubs.get(0));

        // objects must be distinct
        assertNotSame("Duplicate must be a different object", source, copyElse);
    }

    /**
     * Verify that {@link Model#mirror(Model)} copies mutable state
     * from one {@link ElseModel} to another.
     */
    @Test
    public void testMirrorCopiesAllMutableProperties() {
        ElseModel source = new ElseModel();
        source.setTag("source-tag");
        source.setLineNumber(7);
        source.addText("source body");
        Model sub = new Model();
        sub.setTag("sub-mirror");
        source.addSubModel(sub);

        ElseModel target = new ElseModel();
        // ensure target starts with different values
        target.setTag("different");
        target.setLineNumber(99);
        target.addText("different body");

        // perform mirroring
        target.mirror(source);

        // after mirroring, target should reflect source's state
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());

        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertEquals("Number of sub‑models should be mirrored", sourceSubs.size(), targetSubs.size());
        assertSame("Sub‑model objects are expected to be the same (shallow copy)",
                sourceSubs.get(0), targetSubs.get(0));
    }

    /**
     * Test the skip‑related flags: {@code markAsSkipped},
     * {@code deepMarkAsSkipped}, {@code isSkipped}.
     */
    @Test
    public void testSkipFlags() {
        ElseModel model = new ElseModel();

        // initially not skipped
        assertFalse("Initially not skipped", model.isSkipped());

        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped should be true", model.isSkipped());

        // deepMarkAsSkipped should also set the flag (behaviour is same for leaf nodes)
        ElseModel child = new ElseModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue("After deepMarkAsSkipped, parent isSkipped should be true", model.isSkipped());
        assertTrue("After deepMarkAsSkipped, child isSkipped should be true", child.isSkipped());
    }

    /**
     * Test the handling flags: {@code markAsHandled},
     * {@code isHandled}, {@code isUnhandled}.
     */
    @Test
    public void testHandledFlags() {
        ElseModel model = new ElseModel();

        // default state
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled should be true", model.isHandled());
        assertFalse("After markAsHandled, isUnhandled should be false", model.isUnhandled());
    }

    /**
     * Verify tag and line number setters/getters.
     */
    @Test
    public void testTagAndLineNumber() {
        ElseModel model = new ElseModel();

        model.setTag("my-tag");
        assertEquals("Tag getter must return the value set", "my-tag", model.getTag());

        model.setLineNumber(123);
        assertEquals("Line number getter must return the value set", 123, model.getLineNumber());
    }

    /**
     * Verify body text handling and sub‑model management.
     */
    @Test
    public void testBodyTextAndSubModels() {
        ElseModel model = new ElseModel();

        model.addText("first part ");
        model.addText("second part");
        assertEquals("Body text must be concatenated", "first part second part", model.getBodyText());

        Model child1 = new Model();
        Model child2 = new Model();
        model.addSubModel(child1);
        model.addSubModel(child2);

        List<Model> subs = model.getSubModels();
        assertEquals("Two sub‑models should be present", 2, subs.size());
        assertSame("First sub‑model must be the same instance added", child1, subs.get(0));
        assertSame("Second sub‑model must be the same instance added", child2, subs.get(1));
    }

    /**
     * Verify that {@code idString()}, {@code equals(Object)} and {@code hashCode()}
     * behave consistently for ElseModel instances.
     */
    @Test
    public void testIdStringEqualsAndHashCode() {
        ElseModel a = new ElseModel();
        ElseModel b = new ElseModel();

        // idString should be non‑null and stable
        String idA = a.idString();
        String idB = b.idString();
        assertNotNull("idString must not be null", idA);
        assertEquals("idString should be equal for two ElseModel instances", idA, idB);

        // equals: same instance
        assertTrue("An object must be equal to itself", a.equals(a));

        // equals: different instances with same default state
        assertTrue("Two ElseModel objects with default state should be equal", a.equals(b));
        assertEquals("hashCode must be equal for equal objects", a.hashCode(), b.hashCode());

        // modify state of one instance and verify inequality
        a.setTag("different");
        assertFalse("Objects with different state should not be equal", a.equals(b));
    }

    /**
     * Ensure that {@code toString()} returns a non‑null string that contains the class name.
     */
    @Test
    public void testToStringContainsClassName() {
        ElseModel model = new ElseModel();
        String str = model.toString();
        assertNotNull("toString must not return null", str);
        assertTrue("toString should contain the class name", str.contains(ElseModel.class.getSimpleName()));
    }
}
