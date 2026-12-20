package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited by {@code ImplicitModel}</li>
 *   <li>Typical usage scenarios</li>
 *   <li>Edge‑case values (null, empty strings, duplicate entries, etc.)</li>
 *   <li>Exception‑handling expectations</li>
 * </ul>
 *
 * The test class follows the “three‑expert” collaborative approach described in the
 * exercise – each method is exercised by an independent test case, then the
 * cases are merged into this single file.
 */
public class ImplicitModelTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* ---------------------------------------------------------------------- */

    /** Creates a fresh {@link ImplicitModel} with no state set. */
    private ImplicitModel newModel() {
        return new ImplicitModel();
    }

    /** Creates a second model with a distinct state – useful for equality tests. */
    private ImplicitModel newDifferentModel() {
        ImplicitModel m = new ImplicitModel();
        m.setClassName("different");
        m.setTag("tag");
        m.setLineNumber(42);
        m.addText("some body");
        return m;
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for ComponentModel public API                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSetClassNameTypical() {
        ImplicitModel model = newModel();
        assertNull("Initial className should be null", model.getClassName());

        model.setClassName("com.example.MyClass");
        assertEquals("Getter should return the value set via setter",
                "com.example.MyClass", model.getClassName());
    }

    @Test
    public void testSetClassNameEdgeCases() {
        ImplicitModel model = newModel();

        // null is allowed – we only verify that the getter returns null again
        model.setClassName(null);
        assertNull(model.getClassName());

        // empty string
        model.setClassName("");
        assertEquals("", model.getClassName());

        // whitespace string
        model.setClassName("   ");
        assertEquals("   ", model.getClassName());
    }

    @Test
    public void testToStringNotNull() {
        ImplicitModel model = newModel();
        // The exact format is not part of the contract; we only require a non‑null result
        assertNotNull("toString() must never return null", model.toString());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        ImplicitModel a = newModel();
        ImplicitModel b = newModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & consistent for two default instances
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Comparison with null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("a string"));

        // Change state – objects should no longer be equal
        a.setClassName("X");
        assertFalse(a.equals(b));
        // hashCode may differ; we just ensure it does not throw
        a.hashCode();
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for Model public API                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTagGetterSetter() {
        ImplicitModel model = newModel();
        assertNull(model.getTag());

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setTag(null);
        assertNull(model.getTag());

        model.setTag("");
        assertEquals("", model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ImplicitModel model = newModel();
        assertEquals(0, model.getLineNumber()); // default int value

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        // Edge: negative line numbers – the API does not forbid them
        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        ImplicitModel model = newModel();
        assertNull(model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText(" second");
        // According to typical Model implementation, addText concatenates
        assertEquals("first second", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        ImplicitModel parent = newModel();
        ImplicitModel child1 = newModel();
        ImplicitModel child2 = newModel();

        List<Model> subs = parent.getSubModels();
        assertNotNull("Sub‑model list must be non‑null", subs);
        assertTrue("Initially the sub‑model list should be empty", subs.isEmpty());

        parent.addSubModel(child1);
        parent.addSubModel(child2);
        parent.addSubModel(null); // Adding null – allowed by API, should be stored

        subs = parent.getSubModels();
        assertEquals(3, subs.size());
        assertSame(child1, subs.get(0));
        assertSame(child2, subs.get(1));
        assertNull(subs.get(2));
    }

    @Test
    public void testSkippedAndHandledFlags() {
        ImplicitModel model = newModel();

        // Default state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        // Skipped does not imply handled
        assertFalse(model.isHandled());

        // Mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        // After handling, isUnhandled should be false
        assertFalse(model.isUnhandled());

        // deepMarkAsSkipped should also set isSkipped (deep behaviour is not observable here)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testIdStringConsistency() {
        ImplicitModel model = newModel();
        // The exact format is unspecified – we only check that it is stable for the same object
        String id1 = model.idString();
        String id2 = model.idString();
        assertEquals(id1, id2);
        assertNotNull(id1);
    }

    @Test
    public void testDuplicateCreatesSeparateInstance() {
        ImplicitModel original = newModel();
        original.setClassName("Original");
        original.setTag("tag");
        original.setLineNumber(10);
        original.addText("body");

        Model copy = Model.duplicate(original);
        assertNotSame("duplicate should return a new instance", original, copy);
        assertTrue("Copy should be an instance of ImplicitModel", copy instanceof ImplicitModel);

        ImplicitModel copyModel = (ImplicitModel) copy;
        // Verify that the visible state was copied
        assertEquals(original.getClassName(), copyModel.getClassName());
        assertEquals(original.getTag(), copyModel.getTag());
        assertEquals(original.getLineNumber(), copyModel.getLineNumber());
        assertEquals(original.getBodyText(), copyModel.getBodyText());

        // Changing the copy must not affect the original (deep copy)
        copyModel.setClassName("Modified");
        assertNotEquals(original.getClassName(), copyModel.getClassName());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsException() {
        // The contract of Model.duplicate is to throw NPE for a null argument
        Model.duplicate(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for the protected makeNewInstance() overridden in ImplicitModel */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesCorrectType() throws Exception {
        // Use reflection to invoke the protected method
        ImplicitModel model = newModel();
        java.lang.reflect.Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInstance = m.invoke(model);
        assertTrue("makeNewInstance should return an ImplicitModel", newInstance instanceof ImplicitModel);
    }
}
