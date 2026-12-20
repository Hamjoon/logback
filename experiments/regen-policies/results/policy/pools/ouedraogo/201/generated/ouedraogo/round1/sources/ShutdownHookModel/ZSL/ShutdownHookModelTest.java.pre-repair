package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ShutdownHookModelTest {

    /**
     * Verify that makeNewInstance creates a fresh ShutdownHookModel
     * that is not the same object as the source and that its runtime type
     * is exactly ShutdownHookModel.
     */
    @Test
    public void testMakeNewInstanceCreatesNewObject() {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("original.class");
        original.setTag("originalTag");
        original.setLineNumber(10);
        original.addText("original body");
        ShutdownHookModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertEquals(ShutdownHookModel.class, copy.getClass());
        // new instance should have default values (null / 0) because makeNewInstance does not copy state
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertEquals("", copy.getBodyText());
    }

    /**
     * Test the duplicate static method – it should return a new instance
     * with the same observable state as the source.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        ShutdownHookModel src = new ShutdownHookModel();
        src.setClassName("my.Class");
        src.setTag("myTag");
        src.setLineNumber(42);
        src.addText("some text");
        src.addSubModel(new ShutdownHookModel()); // add a child

        Model dup = Model.duplicate(src);

        assertNotNull(dup);
        assertTrue(dup instanceof ShutdownHookModel);
        ShutdownHookModel dupHook = (ShutdownHookModel) dup;

        // Verify that primitive/state fields are equal
        assertEquals(src.getClassName(), dupHook.getClassName());
        assertEquals(src.getTag(), dupHook.getTag());
        assertEquals(src.getLineNumber(), dupHook.getLineNumber());
        assertEquals(src.getBodyText(), dupHook.getBodyText());

        // Sub‑models list should be a different list instance but contain equal elements
        assertNotSame(src.getSubModels(), dupHook.getSubModels());
        assertEquals(src.getSubModels().size(), dupHook.getSubModels().size());
        assertEquals(src.getSubModels().get(0).getClass(), dupHook.getSubModels().get(0).getClass());
    }

    /**
     * Verify that mirror copies all mutable properties from one model to another.
     */
    @Test
    public void testMirrorCopiesState() {
        ShutdownHookModel source = new ShutdownHookModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.addText("source body");
        source.addSubModel(new ShutdownHookModel());

        ShutdownHookModel target = new ShutdownHookModel();
        // target starts with default values
        assertNull(target.getClassName());
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertEquals("", target.getBodyText());
        assertTrue(target.getSubModels().isEmpty());

        // protected mirror is accessible because we are in the same package
        target.mirror(source);

        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        assertEquals(source.getSubModels().get(0).getClass(), target.getSubModels().get(0).getClass());
    }

    /**
     * Test the handling/skipping flags.
     */
    @Test
    public void testHandledAndSkippedFlags() {
        ShutdownHookModel model = new ShutdownHookModel();

        // initially neither handled nor skipped
        assertFalse(model.isHandled());
        assertFalse(model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isSkipped());

        // mark as skipped (should not affect handled flag)
        model.markAsSkipped();
        assertTrue(model.isHandled());
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set the flag on sub‑models
        ShutdownHookModel child = new ShutdownHookModel();
        model.addSubModel(child);
        // reset flags for clarity
        model.markAsHandled(); // handled = true
        model.markAsSkipped(); // skipped = true

        // clear flags manually to test deepMarkAsSkipped
        // (Model does not provide an explicit clear, so we create a fresh instance)
        ShutdownHookModel freshParent = new ShutdownHookModel();
        ShutdownHookModel freshChild = new ShutdownHookModel();
        freshParent.addSubModel(freshChild);

        freshParent.deepMarkAsSkipped();
        assertTrue(freshParent.isSkipped());
        assertTrue(freshChild.isSkipped());
    }

    /**
     * Verify getter / setter for class name, tag, line number and body text.
     */
    @Test
    public void testBasicProperties() {
        ShutdownHookModel model = new ShutdownHookModel();

        model.setClassName("com.example.Foo");
        assertEquals("com.example.Foo", model.getClassName());

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        model.addText("Hello");
        model.addText(", World!");
        assertEquals("Hello, World!", model.getBodyText());
    }

    /**
     * Test sub‑model handling – adding and retrieving.
     */
    @Test
    public void testSubModelManagement() {
        ShutdownHookModel parent = new ShutdownHookModel();
        assertTrue(parent.getSubModels().isEmpty());

        ShutdownHookModel child1 = new ShutdownHookModel();
        ShutdownHookModel child2 = new ShutdownHookModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertEquals(2, parent.getSubModels().size());
        assertSame(child1, parent.getSubModels().get(0));
        assertSame(child2, parent.getSubModels().get(1));
    }

    /**
     * Verify that toString, equals and hashCode behave consistently.
     * Since the actual implementation of these methods is defined in the
     * super‑classes, we only assert the general contract.
     */
    @Test
    public void testObjectContracts() {
        ShutdownHookModel a = new ShutdownHookModel();
        a.setClassName("A");
        a.setTag("tagA");
        a.setLineNumber(1);
        a.addText("textA");

        ShutdownHookModel b = new ShutdownHookModel();
        b.setClassName("A");
        b.setTag("tagA");
        b.setLineNumber(1);
        b.addText("textA");

        // Reflexive
        assertEquals(a, a);
        // Symmetric
        assertEquals(a, b);
        assertEquals(b, a);
        // Consistent hashCode
        assertEquals(a.hashCode(), b.hashCode());

        // Not equal to null or different class
        assertNotEquals(a, null);
        assertNotEquals(a, new Object());

        // toString should contain class name and some state info (non‑empty)
        String s = a.toString();
        assertNotNull(s);
        assertThat(s, containsString("ShutdownHookModel"));
    }

    /**
     * Ensure that the idString method (inherited from Model) produces a
     * deterministic identifier that changes when the internal state changes.
     */
    @Test
    public void testIdStringChangesWithState() {
        ShutdownHookModel model = new ShutdownHookModel();
        String id1 = model.idString();

        model.setClassName("changed");
        String id2 = model.idString();

        assertNotEquals(id1, id2);
    }
}
