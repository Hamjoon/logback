package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThenModelTest {

    /**
     * List of public methods inherited from Model that are available on ThenModel.
     * (Only signatures are listed; the actual tests follow.)
     *
     * <pre>
     * public static Model duplicate(Model that)
     * public void markAsSkipped()
     * public void deepMarkAsSkipped()
     * public boolean isSkipped()
     * public boolean isUnhandled()
     * public boolean isHandled()
     * public void markAsHandled()
     * public String getTag()
     * public void setTag(String tag)
     * public int getLineNumber()
     * public void setLineNumber(int lineNumber)
     * public List<Model> getSubModels()
     * public void addSubModel(Model m)
     * public String getBodyText()
     * public void addText(String bodytext)
     * public String idString()
     * public int hashCode()
     * public boolean equals(Object obj)
     * public String toString()
     * </pre>
     */

    /* --------------------------------------------------------------
     * Basic functionality tests for each public method
     * -------------------------------------------------------------- */

    @Test
    public void testDefaultState() {
        ThenModel model = new ThenModel();

        // defaults
        assertNull("Tag should be null by default", model.getTag());
        assertEquals("Line number should be 0 by default", 0, model.getLineNumber());
        assertFalse("Model should not be marked as skipped", model.isSkipped());
        assertFalse("Model should not be marked as handled", model.isHandled());
        assertTrue("Model should be unhandled by default", model.isUnhandled());
        assertTrue("Sub‑model list should be empty", model.getSubModels().isEmpty());
        assertNull("Body text should be null initially", model.getBodyText());
    }

    @Test
    public void testTagGetterSetter() {
        ThenModel model = new ThenModel();
        model.setTag("myTag");
        assertEquals("Tag getter should return the value set via setter", "myTag", model.getTag());

        // edge case: setting null
        model.setTag(null);
        assertNull("Tag should become null after setting null", model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ThenModel model = new ThenModel();

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // edge case: negative line number (Model does not forbid it, just store it)
        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ThenModel model = new ThenModel();

        assertFalse(model.isSkipped());
        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should have the same effect for leaf nodes
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ThenModel model = new ThenModel();

        assertFalse(model.isHandled());
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testSubModelManagement() {
        ThenModel parent = new ThenModel();
        ThenModel child = new ThenModel();

        // initially empty
        List<Model> subModels = parent.getSubModels();
        assertTrue(subModels.isEmpty());

        // add a sub‑model
        parent.addSubModel(child);
        subModels = parent.getSubModels();
        assertEquals(1, subModels.size());
        assertSame(child, subModels.get(0));

        // edge case: adding null – Model's contract is not explicit;
        // we verify that it throws a NullPointerException rather than corrupting the list.
        try {
            parent.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testBodyTextManagement() {
        ThenModel model = new ThenModel();

        assertNull(model.getBodyText());

        model.addText("Hello");
        assertEquals("Hello", model.getBodyText());

        model.addText(", World!");
        assertEquals("Hello, World!", model.getBodyText());

        // edge case: adding null should be a no‑op or throw NPE – we expect NPE
        try {
            model.addText(null);
            fail("addText(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testIdStringIsConsistent() {
        ThenModel model = new ThenModel();
        String id1 = model.idString();

        // idString should be stable across calls for the same instance
        assertEquals(id1, model.idString());

        // two different instances should have different id strings (most implementations use hash code)
        ThenModel other = new ThenModel();
        assertNotEquals(id1, other.idString());
    }

    @Test
    public void testEqualsAndHashCode() {
        ThenModel a = new ThenModel();
        ThenModel b = new ThenModel();

        // by default they are not equal (different identity)
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // after duplication they should be equal
        Model dup = Model.duplicate(a);
        assertTrue(a.equals(dup));
        assertEquals(a.hashCode(), dup.hashCode());

        // equals should be reflexive and handle null / different class
        assertTrue(a.equals(a));
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        ThenModel original = new ThenModel();
        original.setTag("originalTag");
        original.setLineNumber(7);
        original.addText("text");
        ThenModel child = new ThenModel();
        child.setTag("childTag");
        original.addSubModel(child);

        Model copy = Model.duplicate(original);
        assertNotSame("duplicate should return a new instance", original, copy);
        assertTrue("duplicate should be equal to original", original.equals(copy));

        // Verify that mutable fields are copied, not shared
        // Changing the original's tag must not affect the copy
        original.setTag("changedTag");
        assertNotEquals(original.getTag(), ((ThenModel) copy).getTag());

        // Changing the child in the original should not affect the copy's child
        ((ThenModel) original.getSubModels().get(0)).setTag("changedChildTag");
        assertNotEquals(
                ((ThenModel) original.getSubModels().get(0)).getTag(),
                ((ThenModel) copy.getSubModels().get(0)).getTag()
        );
    }

    @Test
    public void testToStringContainsClassName() {
        ThenModel model = new ThenModel();
        String str = model.toString();
        assertThat(str, containsString(ThenModel.class.getSimpleName()));
    }

    /* --------------------------------------------------------------
     * Tests for the protected makeNewInstance() method via reflection.
     * -------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesThenModel() throws Exception {
        ThenModel prototype = new ThenModel();
        java.lang.reflect.Method m = Model.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInstance = m.invoke(prototype);
        assertTrue("makeNewInstance should produce a ThenModel instance", newInstance instanceof ThenModel);
        assertNotSame(prototype, newInstance);
    }
}
