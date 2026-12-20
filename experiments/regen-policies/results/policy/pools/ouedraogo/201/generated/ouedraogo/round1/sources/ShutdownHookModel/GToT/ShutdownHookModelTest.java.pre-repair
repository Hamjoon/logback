package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModel}.
 *
 * The suite covers:
 * 1. All public methods inherited from {@link ComponentModel} and {@link Model}.
 * 2. Basic functional checks (set‑/get, flag toggles, collection handling, etc.).
 * 3. Edge‑case and exception scenarios (null values, duplicate on null, etc.).
 */
public class ShutdownHookModelTest {

    /* -------------------------------------------------
     *  Helper to create a fresh instance for every test
     * ------------------------------------------------- */
    private ShutdownHookModel newModel() {
        return new ShutdownHookModel();
    }

    /* -------------------------------------------------
     *  1. ComponentModel / Model public API
     * ------------------------------------------------- */

    @Test
    public void testClassNameGetterSetter() {
        ShutdownHookModel m = newModel();
        assertNull("Initial class name should be null", m.getClassName());

        String className = "ch.qos.logback.core.model.ShutdownHookModel";
        m.setClassName(className);
        assertEquals(className, m.getClassName());
    }

    @Test
    public void testClassNameSetterWithNull() {
        ShutdownHookModel m = newModel();
        m.setClassName(null);
        assertNull(m.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        ShutdownHookModel m = newModel();
        assertNull(m.getTag());

        String tag = "shutdownHook";
        m.setTag(tag);
        assertEquals(tag, m.getTag());
    }

    @Test
    public void testTagSetterWithNull() {
        ShutdownHookModel m = newModel();
        m.setTag(null);
        assertNull(m.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ShutdownHookModel m = newModel();
        assertEquals(0, m.getLineNumber()); // default int value

        int line = 42;
        m.setLineNumber(line);
        assertEquals(line, m.getLineNumber());
    }

    @Test
    public void testAddSubModelAndGetSubModels() {
        ShutdownHookModel parent = newModel();
        ShutdownHookModel child = newModel();

        // initially empty
        List<Model> subs = parent.getSubModels();
        assertNotNull(subs);
        assertTrue(subs.isEmpty());

        parent.addSubModel(child);
        subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelWithNullThrows() {
        ShutdownHookModel m = newModel();
        m.addSubModel(null); // contract of Model is to reject null
    }

    @Test
    public void testAddTextAndGetBodyText() {
        ShutdownHookModel m = newModel();
        assertEquals("", m.getBodyText());

        String part1 = "first";
        String part2 = "second";
        m.addText(part1);
        assertThat(m.getBodyText(), containsString(part1));

        m.addText(part2);
        assertThat(m.getBodyText(), allOf(containsString(part1), containsString(part2)));
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ShutdownHookModel m = newModel();
        assertFalse(m.isSkipped());

        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToChildren() {
        ShutdownHookModel parent = newModel();
        ShutdownHookModel child = newModel();
        parent.addSubModel(child);

        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        ShutdownHookModel m = newModel();
        assertFalse(m.isHandled());
        assertFalse(m.isUnhandled()); // default is false for both

        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isUnhandled());

        // after marking handled, unhandled should stay false
        assertFalse(m.isUnhandled());
    }

    @Test
    public void testIdStringIsNonNullAndReflectsClassName() {
        ShutdownHookModel m = newModel();
        String id = m.idString();
        assertNotNull(id);
        // The exact format is not defined in the API; we only check that class name appears
        assertThat(id, containsString(ShutdownHookModel.class.getSimpleName()));
    }

    @Test
    public void testToStringContainsClassName() {
        ShutdownHookModel m = newModel();
        String s = m.toString();
        assertNotNull(s);
        assertThat(s, containsString(ShutdownHookModel.class.getSimpleName()));
    }

    @Test
    public void testEqualsAndHashCode() {
        ShutdownHookModel a = newModel();
        ShutdownHookModel b = newModel();

        // By default two fresh instances are not the same object but are equal
        // according to Model's equals implementation (which compares content).
        // We verify both behaviours.
        assertNotSame(a, b);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property – equality should break
        a.setClassName("A");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // Make b equal to a
        b.setClassName("A");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Equality with different type
        assertFalse(a.equals("some string"));
    }

    /* -------------------------------------------------
     *  2. Model static utility – duplicate()
     * ------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ShutdownHookModel original = newModel();
        original.setClassName("original");
        original.setTag("tag");
        original.setLineNumber(7);
        original.addText("body");

        Model copy = Model.duplicate(original);
        assertNotNull(copy);
        assertTrue(copy instanceof ShutdownHookModel);
        assertNotSame(original, copy);
        assertEquals(original, copy); // structural equality
    }

    @Test
    public void testDuplicateWithNullReturnsNull() {
        Model copy = Model.duplicate(null);
        assertNull(copy);
    }

    /* -------------------------------------------------
     *  3. Edge‑case tests for protected makeNewInstance()
     * ------------------------------------------------- */

    @Test
    public void testProtectedMakeNewInstanceCreatesCorrectType() throws Exception {
        // Use reflection to invoke the protected method defined in ComponentModel
        ShutdownHookModel m = newModel();
        java.lang.reflect.Method method = ComponentModel.class
                .getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        Object newInstance = method.invoke(m);
        assertTrue(newInstance instanceof ShutdownHookModel);
        assertNotSame(m, newInstance);
    }
}
