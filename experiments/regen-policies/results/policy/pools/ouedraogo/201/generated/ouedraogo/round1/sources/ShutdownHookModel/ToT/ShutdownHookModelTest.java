package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModel}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Object creation via the protected {@code makeNewInstance} method.</li>
 *   <li>Inherited {@code ComponentModel}/{@code Model} behaviours such as
 *       class name handling, tags, line numbers, sub‑model management,
 *       skip/handle flags and duplication.</li>
 *   <li>Basic contract of {@code equals}, {@code hashCode} and {@code toString}.</li>
 *   <li>Edge‑cases (null values, empty collections, self‑comparison).</li>
 * </ul>
 *
 * <p>Only the public API (including protected methods that can be accessed
 * via reflection) and the constructors shown in the supplied source are used;
 * no mocking frameworks or external library versions are employed.
 */
public class ShutdownHookModelTest {

    /**
     * Helper that uses reflection to invoke the protected {@code makeNewInstance}
     * method of {@link ComponentModel}. This mirrors the way the library itself
     * creates new instances.
     */
    private ShutdownHookModel invokeMakeNewInstance(ShutdownHookModel source) throws Exception {
        java.lang.reflect.Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object result = m.invoke(source);
        assertTrue(result instanceof ShutdownHookModel);
        return (ShutdownHookModel) result;
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() throws Exception {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("original");
        ShutdownHookModel copy = invokeMakeNewInstance(original);

        // The copy must be a different instance.
        assertNotSame("makeNewInstance should produce a new instance", original, copy);

        // The freshly created instance should have default state (no class name set).
        assertNull("New instance should not inherit class name", copy.getClassName());

        // Changing the copy must not affect the original.
        copy.setClassName("copy");
        assertEquals("original class name must stay unchanged", "original", original.getClassName());
        assertEquals("copy class name must be set independently", "copy", copy.getClassName());
    }

    @Test
    public void testClassNameGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();

        // default is null
        assertNull(model.getClassName());

        model.setClassName("my.ShutdownHook");
        assertEquals("my.ShutdownHook", model.getClassName());

        // setting to null again should be allowed
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    @Test
    public void testTagAndLineNumber() {
        ShutdownHookModel model = new ShutdownHookModel();

        // defaults
        assertNull(model.getTag());
        assertEquals(0, model.getLineNumber());

        // set values
        model.setTag("shutdown");
        model.setLineNumber(42);

        assertEquals("shutdown", model.getTag());
        assertEquals(42, model.getLineNumber());
    }

    @Test
    public void testSubModelManagement() {
        ShutdownHookModel parent = new ShutdownHookModel();
        Model child1 = new Model();
        Model child2 = new Model();

        // initially empty
        List<Model> subs = parent.getSubModels();
        assertNotNull(subs);
        assertTrue(subs.isEmpty());

        // add sub‑models
        parent.addSubModel(child1);
        parent.addSubModel(child2);

        subs = parent.getSubModels();
        assertThat(subs, contains(child1, child2));

        // ensure the list is mutable (remove via list)
        subs.remove(child1);
        assertThat(parent.getSubModels(), contains(child2));
    }

    @Test
    public void testSkipAndHandledFlags() {
        ShutdownHookModel model = new ShutdownHookModel();

        // default flags
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled()); // default is false because not handled nor skipped

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        // skipped does not imply handled
        assertFalse(model.isHandled());

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        // handled should still keep skipped true
        assertTrue(model.isSkipped());

        // unhandled is true only when neither skipped nor handled
        model = new ShutdownHookModel(); // fresh instance
        assertTrue(model.isUnhandled());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        ShutdownHookModel root = new ShutdownHookModel();
        Model child = new Model();
        Model grandChild = new Model();

        child.addSubModel(grandChild);
        root.addSubModel(child);

        // before marking, none are skipped
        assertFalse(root.isSkipped());
        assertFalse(child.isSkipped());
        assertFalse(grandChild.isSkipped());

        // deep mark on root
        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    @Test
    public void testBodyTextManipulation() {
        ShutdownHookModel model = new ShutdownHookModel();

        assertNull(model.getBodyText());

        model.addText("first line");
        model.addText("\nsecond line");

        assertEquals("first line\nsecond line", model.getBodyText());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("original");
        original.setTag("tag");
        original.setLineNumber(10);
        original.addText("body");
        original.markAsHandled();

        Model duplicated = Model.duplicate(original);

        assertNotSame("duplicate must be a different object", original, duplicated);
        assertTrue("duplicate should be equal according to equals()", original.equals(duplicated));
        assertEquals(original.hashCode(), duplicated.hashCode());

        // Ensure mutable state changes do not affect each other
        ((ShutdownHookModel) duplicated).setClassName("changed");
        assertEquals("original class name must stay unchanged", "original", original.getClassName());
        assertEquals("changed", ((ShutdownHookModel) duplicated).getClassName());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        ShutdownHookModel a = new ShutdownHookModel();
        ShutdownHookModel b = new ShutdownHookModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & consistent with hashCode
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Different class
        assertFalse(a.equals(new Object()));

        // Null comparison
        assertFalse(a.equals(null));

        // Change a field to break equality
        a.setClassName("onlyA");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // Restore equality by mirroring state
        b.setClassName("onlyA");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testToStringIsNonNullAndDescriptive() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName("MyShutdownHook");
        model.setTag("hook");
        model.setLineNumber(77);
        model.addText("some body");

        String s = model.toString();
        assertNotNull("toString must not return null", s);
        // The string should contain the class name and tag at a minimum.
        assertThat(s, allOf(containsString("MyShutdownHook"), containsString("hook"), containsString("77")));
    }
}
