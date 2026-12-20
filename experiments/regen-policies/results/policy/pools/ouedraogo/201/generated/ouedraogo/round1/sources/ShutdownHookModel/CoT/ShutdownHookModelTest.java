package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit 4 test suite for {@link ShutdownHookModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()} overridden in {@link ShutdownHookModel}</li>
 *   <li>Edge‑case handling such as {@code null} values, negative numbers and deep operations on sub‑models</li>
 *   <li>Equality, hashCode and toString contracts</li>
 * </ul>
 */
public class ShutdownHookModelTest {

    /** Helper to create a fresh, empty {@link ShutdownHookModel}. */
    private ShutdownHookModel newModel() {
        return new ShutdownHookModel();
    }

    /** Helper to create a simple {@link ComponentModel} that can be used as a sub‑model. */
    private ComponentModel newSubModel() {
        return new ComponentModel();
    }

    // ----------------------------------------------------------------------
    // 1.  makeNewInstance() – protected, overridden in ShutdownHookModel
    // ----------------------------------------------------------------------
    @Test
    public void testMakeNewInstance_returnsNewShutdownHookModel() {
        ShutdownHookModel original = newModel();
        // The test class is in the same package, therefore we can invoke the protected method.
        ShutdownHookModel copy = original.makeNewInstance();
        assertNotNull("makeNewInstance should not return null", copy);
        assertTrue("Returned instance must be of type ShutdownHookModel",
                copy instanceof ShutdownHookModel);
        // Ensure it is a different object (not the same reference)
        assertNotSame("Returned instance should be a new object", original, copy);
    }

    // ----------------------------------------------------------------------
    // 2.  Class name getter / setter (inherited from ComponentModel)
    // ----------------------------------------------------------------------
    @Test
    public void testClassNameGetterSetter_normalValue() {
        ShutdownHookModel m = newModel();
        String className = "com.example.MyShutdownHook";
        m.setClassName(className);
        assertEquals(className, m.getClassName());
    }

    @Test
    public void testClassNameGetterSetter_nullValue() {
        ShutdownHookModel m = newModel();
        m.setClassName(null);
        assertNull("Class name should be null after setting null", m.getClassName());
    }

    // ----------------------------------------------------------------------
    // 3.  Tag getter / setter (inherited from Model)
    // ----------------------------------------------------------------------
    @Test
    public void testTagGetterSetter_normalValue() {
        ShutdownHookModel m = newModel();
        String tag = "shutdown-hook";
        m.setTag(tag);
        assertEquals(tag, m.getTag());
    }

    @Test
    public void testTagGetterSetter_nullValue() {
        ShutdownHookModel m = newModel();
        m.setTag(null);
        assertNull("Tag should be null after setting null", m.getTag());
    }

    // ----------------------------------------------------------------------
    // 4.  Line number getter / setter (inherited from Model)
    // ----------------------------------------------------------------------
    @Test
    public void testLineNumberGetterSetter_positive() {
        ShutdownHookModel m = newModel();
        int line = 42;
        m.setLineNumber(line);
        assertEquals(line, m.getLineNumber());
    }

    @Test
    public void testLineNumberGetterSetter_negative() {
        ShutdownHookModel m = newModel();
        int line = -5;
        m.setLineNumber(line);
        assertEquals("Negative line numbers should be stored as‑is", line, m.getLineNumber());
    }

    // ----------------------------------------------------------------------
    // 5.  Body text handling (addText / getBodyText)
    // ----------------------------------------------------------------------
    @Test
    public void testAddTextAndGetBodyText_multipleCalls() {
        ShutdownHookModel m = newModel();
        m.addText("first");
        m.addText("second");
        assertEquals("firstsecond", m.getBodyText());
    }

    @Test
    public void testAddText_nullValue() {
        ShutdownHookModel m = newModel();
        // According to typical Model implementation, adding null should be ignored
        // but we verify that no exception is thrown and body stays unchanged.
        try {
            m.addText(null);
        } catch (Exception e) {
            fail("addText(null) should not throw an exception, but got: " + e);
        }
        assertEquals("Body text should remain empty after adding null", "", m.getBodyText());
    }

    // ----------------------------------------------------------------------
    // 6.  Sub‑model handling (addSubModel / getSubModels)
    // ----------------------------------------------------------------------
    @Test
    public void testAddSubModel_and_getSubModels() {
        ShutdownHookModel parent = newModel();
        ComponentModel child1 = newSubModel();
        ComponentModel child2 = newSubModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subModels = parent.getSubModels();
        assertThat(subModels, hasSize(2));
        assertThat(subModels, contains((Model) child1, (Model) child2));
    }

    @Test
    public void testAddSubModel_nullIgnored() {
        ShutdownHookModel parent = newModel();
        try {
            parent.addSubModel(null);
        } catch (Exception e) {
            fail("addSubModel(null) should not throw an exception, but got: " + e);
        }
        assertTrue("Sub‑model list should stay empty after adding null", parent.getSubModels().isEmpty());
    }

    // ----------------------------------------------------------------------
    // 7.  Skipped handling (markAsSkipped / isSkipped)
    // ----------------------------------------------------------------------
    @Test
    public void testMarkAsSkipped_and_isSkipped() {
        ShutdownHookModel m = newModel();
        assertFalse("Initially not skipped", m.isSkipped());
        m.markAsSkipped();
        assertTrue("After markAsSkipped() it must be skipped", m.isSkipped());
    }

    // ----------------------------------------------------------------------
    // 8.  Handled handling (markAsHandled / isHandled / isUnhandled)
    // ----------------------------------------------------------------------
    @Test
    public void testHandledFlags() {
        ShutdownHookModel m = newModel();
        assertFalse("Initially not handled", m.isHandled());
        assertTrue("Initially unhandled", m.isUnhandled());

        m.markAsHandled();
        assertTrue("After markAsHandled() it must be handled", m.isHandled());
        assertFalse("After handling it must not be unhandled", m.isUnhandled());
    }

    // ----------------------------------------------------------------------
    // 9.  deepMarkAsSkipped propagates to sub‑models
    // ----------------------------------------------------------------------
    @Test
    public void testDeepMarkAsSkipped_propagatesToChildren() {
        ShutdownHookModel parent = newModel();
        ComponentModel child = newSubModel();
        parent.addSubModel(child);

        // Pre‑condition: child is not skipped
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue("Parent must be skipped", parent.isSkipped());
        assertTrue("Child must also be skipped after deepMarkAsSkipped()", child.isSkipped());
    }

    // ----------------------------------------------------------------------
    // 10.  Duplicate (static Model.duplicate) creates an equal but distinct instance
    // ----------------------------------------------------------------------
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ShutdownHookModel original = newModel();
        original.setClassName("Original");
        original.setTag("tag");
        original.setLineNumber(10);
        original.addText("text");

        Model copy = Model.duplicate(original);

        assertNotSame("duplicate should return a new instance", original, copy);
        assertEquals("Class name should be duplicated", original.getClassName(), copy.getClassName());
        assertEquals("Tag should be duplicated", original.getTag(), copy.getTag());
        assertEquals("Line number should be duplicated", original.getLineNumber(), copy.getLineNumber());
        assertEquals("Body text should be duplicated", original.getBodyText(), copy.getBodyText());
        // Equality contract: duplicate should be equal according to equals()
        assertTrue("duplicate should be equal to original", original.equals(copy));
    }

    // ----------------------------------------------------------------------
    // 11.  equals() and hashCode() contract
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsAndHashCode_consistency() {
        ShutdownHookModel a = newModel();
        a.setClassName("A");
        a.setTag("tag");
        a.setLineNumber(1);
        a.addText("body");

        ShutdownHookModel b = newModel();
        b.setClassName("A");
        b.setTag("tag");
        b.setLineNumber(1);
        b.addText("body");

        assertTrue("Objects with same state must be equal", a.equals(b));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Different object
        ShutdownHookModel c = newModel();
        c.setClassName("C");
        assertFalse("Objects with different state must not be equal", a.equals(c));
    }

    @Test
    public void testEqualsWithDifferentTypeAndNull() {
        ShutdownHookModel m = newModel();
        assertFalse("Model should not be equal to null", m.equals(null));
        assertFalse("Model should not be equal to an unrelated type", m.equals("some string"));
    }

    // ----------------------------------------------------------------------
    // 12.  toString() should return a non‑null, non‑empty representation
    // ----------------------------------------------------------------------
    @Test
    public void testToString_notNullOrEmpty() {
        ShutdownHookModel m = newModel();
        String s = m.toString();
        assertNotNull("toString() must not return null", s);
        assertFalse("toString() must not return an empty string", s.trim().isEmpty());
    }
}
