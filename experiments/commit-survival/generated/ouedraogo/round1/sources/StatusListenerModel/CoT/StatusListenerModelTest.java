package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit 4 test suite for {@link StatusListenerModel}.
 * The tests cover all public methods inherited from {@link ComponentModel} and {@link Model},
 * as well as edge‑case and exception‑handling scenarios.
 */
public class StatusListenerModelTest {

    /* ---------------------------------------------------------------------- */
    /* Helper methods                                                        */
    /* ---------------------------------------------------------------------- */

    /**
     * Creates a fresh {@link StatusListenerModel} instance.
     */
    private StatusListenerModel newInstance() {
        return new StatusListenerModel();
    }

    /* ---------------------------------------------------------------------- */
    /* Basic functionality tests                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testClassNameGetterSetter() {
        StatusListenerModel model = newInstance();
        assertNull("Initial class name should be null", model.getClassName());

        String className = "ch.qos.logback.core.status.OnConsoleStatusListener";
        model.setClassName(className);
        assertEquals(className, model.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        StatusListenerModel model = newInstance();
        assertNull("Initial tag should be null", model.getTag());

        String tag = "statusListener";
        model.setTag(tag);
        assertEquals(tag, model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        StatusListenerModel model = newInstance();
        assertEquals(0, model.getLineNumber());

        int line = 42;
        model.setLineNumber(line);
        assertEquals(line, model.getLineNumber());
    }

    @Test
    public void testAddSubModelAndGetSubModels() {
        StatusListenerModel parent = newInstance();
        ComponentModel child = new ComponentModel();

        assertTrue("Parent should start with empty sub‑model list", parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test
    public void testAddTextAndGetBodyText() {
        StatusListenerModel model = newInstance();
        assertEquals("", model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText("second");
        assertEquals("firstsecond", model.getBodyText());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        StatusListenerModel model = newInstance();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        StatusListenerModel parent = newInstance();
        ComponentModel child = new ComponentModel();

        parent.addSubModel(child);
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        StatusListenerModel model = newInstance();
        assertFalse(model.isHandled());

        model.markAsHandled();
        assertTrue(model.isHandled());
    }

    @Test
    public void testIsUnhandledDefault() {
        StatusListenerModel model = newInstance();
        // By default a newly created model should not be marked as handled or skipped,
        // therefore isUnhandled() is expected to be true.
        assertTrue("New model should be unhandled", model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        StatusListenerModel original = newInstance();
        original.setClassName("org.example.Listener");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("payload");

        Model copy = Model.duplicate(original);
        assertNotSame("duplicate should return a new instance", original, copy);
        assertTrue("duplicate should be equal to the original", original.equals(copy));
        assertTrue("original should be equal to duplicate", copy.equals(original));
        assertEquals(original.hashCode(), copy.hashCode());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        StatusListenerModel a = newInstance();
        StatusListenerModel b = newInstance();

        // Both empty models should be equal
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property on one instance
        a.setClassName("A");
        assertNotEquals(a, b);
        assertNotEquals(b, a);
    }

    @Test
    public void testToStringDoesNotThrow() {
        StatusListenerModel model = newInstance();
        // The exact format is library‑specific; we only assert that it returns a non‑null string.
        String s = model.toString();
        assertNotNull(s);
        assertThat(s, not(isEmptyOrNullString()));
    }

    /* ---------------------------------------------------------------------- */
    /* Edge‑case and exception handling tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetClassNameToNull() {
        StatusListenerModel model = newInstance();
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    @Test
    public void testSetTagToNull() {
        StatusListenerModel model = newInstance();
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testSetNegativeLineNumber() {
        StatusListenerModel model = newInstance();
        int negative = -10;
        model.setLineNumber(negative);
        assertEquals(negative, model.getLineNumber());
    }

    @Test
    public void testAddNullSubModelShouldThrowNPE() {
        StatusListenerModel model = newInstance();
        try {
            model.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }

    @Test
    public void testDuplicateWithNullArgumentThrowsNPE() {
        try {
            Model.duplicate(null);
            fail("Model.duplicate(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }

    @Test
    public void testMakeNewInstanceCreatesCorrectType() throws Exception {
        // The protected makeNewInstance() is overridden to return a StatusListenerModel.
        // Use reflection to invoke it.
        ComponentModel model = newInstance();
        java.lang.reflect.Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newObj = m.invoke(model);
        assertTrue(newObj instanceof StatusListenerModel);
    }
}
