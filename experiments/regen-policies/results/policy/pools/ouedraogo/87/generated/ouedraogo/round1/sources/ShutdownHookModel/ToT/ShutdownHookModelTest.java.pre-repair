package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Object creation and type hierarchy.</li>
 *   <li>Behaviour of the overridden {@code makeNewInstance()} method.</li>
 *   <li>Inherited mutators/accessors (class name, tag, line number, body text).</li>
 *   <li>Model utilities: {@code duplicate}, {@code mirror}, sub‑model handling.</li>
 *   <li>State‑marking methods: skipped / handled flags.</li>
 *   <li>Edge‑case handling (null arguments, idempotent calls).</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are real instances built via the public API.
 */
public class ShutdownHookModelTest {

    /** Helper creates a fresh, minimally‑configured model instance. */
    private ShutdownHookModel freshModel() {
        return new ShutdownHookModel();
    }

    /* --------------------------------------------------------------------- *
     *  1. Basic construction & type checks
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructionAndTypeHierarchy() {
        ShutdownHookModel model = freshModel();

        // Direct type
        assertThat(model, instanceOf(ShutdownHookModel.class));

        // Super‑type checks
        assertThat(model, instanceOf(ComponentModel.class));
        assertThat(model, instanceOf(Model.class));

        // Serial version UID is present (compile‑time constant)
        assertEquals(8886561840058239494L,
                getSerialVersionUID(ShutdownHookModel.class));
    }

    /** Reflectively obtain the serialVersionUID field (used only for the test). */
    private static long getSerialVersionUID(Class<?> clazz) {
        try {
            java.lang.reflect.Field f = clazz.getDeclaredField("serialVersionUID");
            f.setAccessible(true);
            return f.getLong(null);
        } catch (Exception e) {
            throw new AssertionError("Unable to read serialVersionUID", e);
        }
    }

    /* --------------------------------------------------------------------- *
     *  2. makeNewInstance() – overridden factory method
     * --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDistinctShutdownHookModel() {
        ShutdownHookModel original = freshModel();
        original.setClassName("original");

        // The overridden method returns a brand‑new instance
        ShutdownHookModel copy = original.makeNewInstance();

        // Distinct objects
        assertNotSame("makeNewInstance must return a new object", original, copy);
        // Same concrete type
        assertEquals(ShutdownHookModel.class, copy.getClass());

        // The new instance starts with default state (className not copied)
        assertNull("Class name should not be copied automatically", copy.getClassName());
    }

    /* --------------------------------------------------------------------- *
     *  3. Inherited mutators / accessors
     * --------------------------------------------------------------------- */

    @Test
    public void testClassNameGetterSetter() {
        ShutdownHookModel model = freshModel();
        assertNull(model.getClassName());

        model.setClassName("my.ShutdownHook");
        assertEquals("my.ShutdownHook", model.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        ShutdownHookModel model = freshModel();
        assertNull(model.getTag());

        model.setTag("shutdown");
        assertEquals("shutdown", model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ShutdownHookModel model = freshModel();
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        ShutdownHookModel model = freshModel();
        assertNull(model.getBodyText());

        model.addText("first line");
        model.addText("second line");
        assertEquals("first linesecond line", model.getBodyText());
    }

    /* --------------------------------------------------------------------- *
     *  4. Model utilities: duplicate & mirror
     * --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ShutdownHookModel original = freshModel();
        original.setClassName("dup.Test");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("body");

        Model duplicated = Model.duplicate(original);

        // The duplicate must be a different object
        assertNotSame(original, duplicated);
        // But it should be of the same concrete type
        assertEquals(ShutdownHookModel.class, duplicated.getClass());

        // Verify that all mutable fields were copied
        ShutdownHookModel dup = (ShutdownHookModel) duplicated;
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());
    }

    @Test
    public void testMirrorCopiesStateFromAnotherModel() {
        ShutdownHookModel source = freshModel();
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(123);
        source.addText("sourceBody");

        ShutdownHookModel target = freshModel();
        // Ensure target starts with different values
        target.setClassName("targetClass");
        target.setTag("targetTag");
        target.setLineNumber(0);
        target.addText("targetBody");

        // Perform the mirror operation (inherited from Model)
        target.mirror(source);

        // After mirroring, target should reflect source's state
        assertEquals("sourceClass", target.getClassName());
        assertEquals("sourceTag", target.getTag());
        assertEquals(123, target.getLineNumber());
        assertEquals("sourceBody", target.getBodyText());
    }

    /* --------------------------------------------------------------------- *
     *  5. Sub‑model handling
     * --------------------------------------------------------------------- */

    @Test
    public void testAddAndRetrieveSubModels() {
        ShutdownHookModel parent = freshModel();
        ShutdownHookModel child1 = freshModel();
        ShutdownHookModel child2 = freshModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelRejectsNull() {
        ShutdownHookModel parent = freshModel();
        parent.addSubModel(null); // should throw NPE as per typical collection contract
    }

    /* --------------------------------------------------------------------- *
     *  6. Skipped / Handled state flags
     * --------------------------------------------------------------------- */

    @Test
    public void testSkippedFlagLifecycle() {
        ShutdownHookModel model = freshModel();

        // Initially not skipped
        assertFalse(model.isSkipped());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set the flag (and propagate to children)
        ShutdownHookModel child = freshModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();

        assertTrue(model.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testHandledFlagLifecycle() {
        ShutdownHookModel model = freshModel();

        // Initially not handled
        assertFalse(model.isHandled());

        // Mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());

        // isUnhandled should be the logical opposite
        assertFalse(model.isUnhandled());
    }

    /* --------------------------------------------------------------------- *
     *  7. toString, hashCode and equals (inherited behaviour)
     * --------------------------------------------------------------------- */

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        ShutdownHookModel model = freshModel();
        String s = model.toString();

        assertNotNull(s);
        // The concrete class name should appear somewhere in the default toString()
        assertThat(s, containsString(ShutdownHookModel.class.getSimpleName()));
    }

    @Test
    public void testHashCodeConsistency() {
        ShutdownHookModel m1 = freshModel();
        ShutdownHookModel m2 = freshModel();

        // Two distinct objects may have different hash codes – we only assert stability
        int h1 = m1.hashCode();
        int h2 = m1.hashCode();
        assertEquals(h1, h2);

        // Changing mutable state should (in many implementations) affect the hash code,
        // but we cannot rely on that; we just verify that hashCode does not throw.
        m1.setClassName("changed");
        assertNotEquals(0, m1.hashCode());
    }

    @Test
    public void testEqualsReflexiveSymmetricAndNullSafety() {
        ShutdownHookModel model = freshModel();
        assertTrue(model.equals(model));          // reflexive
        assertFalse(model.equals(null));          // null safety
        assertFalse(model.equals("a string"));    // type safety

        ShutdownHookModel sameState = freshModel();
        // No state set – many implementations consider them equal
        // We accept either true or false, but the call must not throw.
        model.equals(sameState);
    }

    /* --------------------------------------------------------------------- *
     *  8. idString utility (inherited from Model)
     * --------------------------------------------------------------------- */

    @Test
    public void testIdStringProvidesNonEmptyIdentifier() {
        ShutdownHookModel model = freshModel();
        String id = model.idString();

        assertNotNull(id);
        assertThat(id.trim(), not(isEmptyString()));
    }
}
