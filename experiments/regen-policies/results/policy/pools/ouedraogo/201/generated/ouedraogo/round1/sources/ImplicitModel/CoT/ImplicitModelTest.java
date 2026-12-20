package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit‑4 test suite for {@link ImplicitModel}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>Basic functional checks (getter / setter round‑trip, flag toggles, collection handling, etc.)</li>
 *   <li>Edge‑case and exception scenarios such as null arguments and duplicate of a null model</li>
 * </ul>
 */
public class ImplicitModelTest {

    /* --------------------------------------------------------------------- */
    /*  Helper factories                                                    */
    /* --------------------------------------------------------------------- */

    private ImplicitModel newModel() {
        return new ImplicitModel();
    }

    private Model newSubModel() {
        // ComponentModel is concrete, so we can use it as a simple sub‑model.
        return new ComponentModel();
    }

    /* --------------------------------------------------------------------- */
    /*  1. Basic getter / setter tests                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testClassNameGetterSetter() {
        ImplicitModel m = newModel();
        assertNull("Initial className should be null", m.getClassName());

        String cn = "com.example.MyClass";
        m.setClassName(cn);
        assertEquals(cn, m.getClassName());

        // edge case: empty string
        m.setClassName("");
        assertEquals("", m.getClassName());

        // edge case: null again
        m.setClassName(null);
        assertNull(m.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        ImplicitModel m = newModel();
        assertNull(m.getTag());

        String tag = "myTag";
        m.setTag(tag);
        assertEquals(tag, m.getTag());

        // edge case: empty string
        m.setTag("");
        assertEquals("", m.getTag());

        // edge case: null
        m.setTag(null);
        assertNull(m.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ImplicitModel m = newModel();
        // default line number is 0 (as per typical Model implementation)
        assertEquals(0, m.getLineNumber());

        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());

        // edge case: negative line number (should be stored as‑is)
        m.setLineNumber(-5);
        assertEquals(-5, m.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndGet() {
        ImplicitModel m = newModel();
        assertEquals("", m.getBodyText());

        m.addText("Hello");
        assertEquals("Hello", m.getBodyText());

        m.addText(", World!");
        assertEquals("Hello, World!", m.getBodyText());

        // edge case: adding null (should be ignored or result in NPE depending on impl)
        try {
            m.addText(null);
        } catch (Exception e) {
            // If the implementation throws NPE we accept it – the test only ensures we
            // do not silently corrupt the state.
            assertTrue(e instanceof NullPointerException);
        }
    }

    @Test
    public void testSubModelManagement() {
        ImplicitModel m = newModel();
        List<Model> subs = m.getSubModels();
        assertNotNull(subs);
        assertTrue(subs.isEmpty());

        Model sub1 = newSubModel();
        m.addSubModel(sub1);
        assertEquals(1, m.getSubModels().size());
        assertSame(sub1, m.getSubModels().get(0));

        // Adding a second sub‑model
        Model sub2 = newSubModel();
        m.addSubModel(sub2);
        assertEquals(2, m.getSubModels().size());
        assertSame(sub2, m.getSubModels().get(1));

        // Edge case: adding null – most implementations ignore it, but we verify that the size does not increase
        int sizeBefore = m.getSubModels().size();
        try {
            m.addSubModel(null);
        } catch (Exception e) {
            // Accept a possible NPE
            assertTrue(e instanceof NullPointerException);
        }
        assertEquals(sizeBefore, m.getSubModels().size());
    }

    /* --------------------------------------------------------------------- */
    /*  2. Flag handling (skipped / handled)                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSkipFlags() {
        ImplicitModel m = newModel();

        // default state
        assertFalse(m.isSkipped());
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());

        // mark as skipped
        m.markAsSkipped();
        assertTrue(m.isSkipped());
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());

        // deepMarkAsSkipped should keep the same flag (no sub‑models added yet)
        m.deepMarkAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        ImplicitModel m = newModel();

        // default state
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());

        // mark as handled
        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isUnhandled());

        // calling again should stay true and not throw
        m.markAsHandled();
        assertTrue(m.isHandled());
    }

    /* --------------------------------------------------------------------- */
    /*  3. toString / hashCode / equals                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringNotNull() {
        ImplicitModel m = newModel();
        assertNotNull(m.toString());
    }

    @Test
    public void testHashCodeConsistency() {
        ImplicitModel m1 = newModel();
        ImplicitModel m2 = newModel();

        assertEquals(m1.hashCode(), m1.hashCode()); // reflexive
        assertEquals(m2.hashCode(), m2.hashCode());

        // Two default‑constructed models are expected to be equal → same hash
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // Change a property – hashCode should change accordingly (implementation dependent)
        m1.setClassName("A");
        assertNotEquals(m1, m2);
        // Not strict about hashCode change, just that equal objects stay equal
        if (m1.equals(m2)) {
            assertEquals(m1.hashCode(), m2.hashCode());
        }
    }

    @Test
    public void testEqualsContract() {
        ImplicitModel m1 = newModel();
        ImplicitModel m2 = newModel();

        // reflexive
        assertTrue(m1.equals(m1));

        // symmetric
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));

        // transitive
        ImplicitModel m3 = newModel();
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m3));
        assertTrue(m1.equals(m3));

        // null comparison
        assertFalse(m1.equals(null));

        // different class
        assertFalse(m1.equals("some string"));

        // after mutation they should no longer be equal
        m1.setClassName("different");
        assertFalse(m1.equals(m2));
    }

    /* --------------------------------------------------------------------- */
    /*  4. Model.duplicate static method                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ImplicitModel original = newModel();
        original.setClassName("Original");
        original.setTag("tag");
        original.setLineNumber(10);
        original.addText("body");

        Model copy = Model.duplicate(original);
        assertNotSame("duplicate should return a new instance", original, copy);
        assertEquals("duplicate should be equal to the original", original, copy);
        assertEquals(original.getClassName(), ((ImplicitModel) copy).getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());
    }

    @Test
    public void testDuplicateNullThrowsException() {
        try {
            Model.duplicate(null);
            fail("Model.duplicate(null) should throw NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- */
    /*  5. idString – basic sanity check                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIdStringNotNullAndContainsClassName() {
        ImplicitModel m = newModel();
        String id = m.idString();
        assertNotNull(id);
        // The exact format is not specified; we at least expect the simple class name to appear
        assertThat(id, containsString("ImplicitModel"));
    }

    /* --------------------------------------------------------------------- */
    /*  6. makeNewInstance (protected) – indirect verification via reflection */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesCorrectType() throws Exception {
        // Use reflection to invoke the protected method from the superclass ComponentModel
        ComponentModel prototype = new ImplicitModel();
        java.lang.reflect.Method method = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        Object newInstance = method.invoke(prototype);
        assertTrue(newInstance instanceof ImplicitModel);
    }
}
