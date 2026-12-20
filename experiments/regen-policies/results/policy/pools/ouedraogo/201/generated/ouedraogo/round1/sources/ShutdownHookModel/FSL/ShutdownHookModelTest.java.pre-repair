package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a new, distinct
     * {@link ShutdownHookModel} object.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctInstance() {
        ShutdownHookModel original = new ShutdownHookModel();
        ShutdownHookModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance() must not return null", copy);
        assertNotSame("The new instance must be a different object", original, copy);
        assertTrue("The new instance must be of type ShutdownHookModel",
                copy instanceof ShutdownHookModel);
    }

    /**
     * The {@code mirror} method should copy all mutable properties from the
     * source model to the target model. We set a handful of properties that are
     * defined in the {@link Model} and {@link ComponentModel} APIs and verify
     * that they are reproduced on the mirrored instance.
     */
    @Test
    public void testMirrorCopiesProperties() {
        // source model with custom state
        ShutdownHookModel source = new ShutdownHookModel();
        source.setClassName("my.custom.Class");
        source.setTag("myTag");
        source.setLineNumber(42);
        source.addText("some body text");
        source.markAsSkipped();

        // target model – initially default
        ShutdownHookModel target = new ShutdownHookModel();

        // perform the mirroring
        target.mirror(source);

        // verify that each property was copied
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(source.isSkipped(), target.isSkipped());

        // properties that were not set should retain default values
        assertFalse(target.isHandled());
        assertFalse(target.isUnhandled());
    }

    /**
     * The static {@code duplicate} method should produce a deep copy of a model.
     * We check that the duplicated model is equal (by {@code equals}) to the
     * original but not the same instance, and that mutable collections are
     * duplicated (sub‑models list).
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("duplicate.Test");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("original body");

        // add a sub‑model to ensure the list is copied
        ShutdownHookModel sub = new ShutdownHookModel();
        sub.setClassName("sub.Model");
        original.addSubModel(sub);

        Model duplicated = Model.duplicate(original);

        assertNotNull(duplicated);
        assertNotSame("duplicate must be a different instance", original, duplicated);
        assertTrue("duplicate must be instance of ShutdownHookModel", duplicated instanceof ShutdownHookModel);

        ShutdownHookModel dupHook = (ShutdownHookModel) duplicated;

        // fields should be equal
        assertEquals(original.getClassName(), dupHook.getClassName());
        assertEquals(original.getTag(), dupHook.getTag());
        assertEquals(original.getLineNumber(), dupHook.getLineNumber());
        assertEquals(original.getBodyText(), dupHook.getBodyText());

        // sub‑model list must contain an equal but distinct element
        assertThat(dupHook.getSubModels(), hasSize(1));
        Model dupSub = dupHook.getSubModels().get(0);
        assertNotSame(sub, dupSub);
        assertEquals(sub.getClassName(), ((ShutdownHookModel) dupSub).getClassName());
    }

    /**
     * Verify that sub‑model handling works: a model can accept sub‑models,
     * retrieve them, and the list reflects insertion order.
     */
    @Test
    public void testAddAndRetrieveSubModels() {
        ShutdownHookModel parent = new ShutdownHookModel();
        ShutdownHookModel child1 = new ShutdownHookModel();
        ShutdownHookModel child2 = new ShutdownHookModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertThat(parent.getSubModels(), contains(child1, child2));
    }

    /**
     * Test the state‑transition helpers for skipped / handled flags.
     */
    @Test
    public void testMarkingStates() {
        ShutdownHookModel model = new ShutdownHookModel();

        // initial state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set the flag (same semantics for leaf)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // mark as handled and verify the flag
        model.markAsHandled();
        assertTrue(model.isHandled());

        // isUnhandled should stay false (the model is now handled)
        assertFalse(model.isUnhandled());
    }

    /**
     * Basic contract checks for {@code equals}, {@code hashCode} and {@code toString}.
     * The exact equality semantics are implementation‑dependent, but we can assert
     * the fundamental properties required by {@link Object}.
     */
    @Test
    public void testEqualsHashCodeToStringContract() {
        ShutdownHookModel a = new ShutdownHookModel();
        ShutdownHookModel b = new ShutdownHookModel();

        // Reflexivity
        assertTrue(a.equals(a));

        // Null comparison
        assertFalse(a.equals(null));

        // Consistency with hashCode for the same instance
        int hash1 = a.hashCode();
        int hash2 = a.hashCode();
        assertEquals(hash1, hash2);

        // Two freshly created instances may be equal or not depending on the
        // implementation; we only assert that the contract does not break.
        if (a.equals(b)) {
            assertEquals("If two instances are equal, hashCodes must match", a.hashCode(), b.hashCode());
        }

        // toString should never be null and should contain the class name
        String str = a.toString();
        assertNotNull("toString must not return null", str);
        assertThat(str, containsString(ShutdownHookModel.class.getSimpleName()));
    }
}
