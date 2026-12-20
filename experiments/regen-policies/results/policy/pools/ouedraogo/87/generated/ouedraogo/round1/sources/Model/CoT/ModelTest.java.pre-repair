package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link Model}.
 */
public class ModelTest {

    /* -----------------------------------------------------------------------
     *  List of public methods (extracted from Model)
     * -----------------------------------------------------------------------
     *
     * static Model duplicate(Model that)
     * void markAsSkipped()
     * void deepMarkAsSkipped()
     * boolean isSkipped()
     * boolean isUnhandled()
     * boolean isHandled()
     * void markAsHandled()
     * String getTag()
     * void setTag(String tag)
     * int getLineNumber()
     * void setLineNumber(int lineNumber)
     * List<Model> getSubModels()
     * void addSubModel(Model m)
     * String getBodyText()
     * void addText(String bodytext)
     * String idString()
     * int hashCode()
     * boolean equals(Object obj)
     * String toString()
     *
     */

    /** Helper to create a simple Model with given values. */
    private Model createModel(String tag, String body, int line) {
        Model m = new Model();
        m.setTag(tag);
        m.addText(body);
        m.setLineNumber(line);
        return m;
    }

    /* -----------------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetSetTag() {
        Model m = new Model();
        assertNull(m.getTag());
        m.setTag("configuration");
        assertEquals("configuration", m.getTag());
    }

    @Test
    public void testGetSetLineNumber() {
        Model m = new Model();
        assertEquals(0, m.getLineNumber()); // default int value
        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());
    }

    @Test
    public void testAddAndGetSubModels() {
        Model parent = new Model();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, contains(child1, child2));
        assertEquals(2, subs.size());
    }

    @Test
    public void testAddTextWhenBodyIsNull() {
        Model m = new Model();
        assertNull(m.getBodyText());
        m.addText("first");
        assertEquals("first", m.getBodyText());
    }

    @Test
    public void testAddTextWhenBodyIsAlreadySet() {
        Model m = new Model();
        m.addText("first");
        m.addText("second");
        assertEquals("firstsecond", m.getBodyText());
    }

    @Test
    public void testIdString() {
        Model m = new Model();
        m.setTag("root");
        m.setLineNumber(10);
        assertEquals("<root> at line 10", m.idString());
    }

    @Test
    public void testMarkAndQueryHandledSkipped() {
        Model m = new Model();
        assertFalse(m.isHandled());
        assertFalse(m.isSkipped());

        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isSkipped());

        m.markAsSkipped();
        assertTrue(m.isSkipped());
        assertTrue(m.isHandled()); // handled flag unchanged
    }

    @Test
    public void testDeepMarkAsSkippedRecursively() {
        Model root = new Model();
        Model child = new Model();
        Model grandChild = new Model();

        root.addSubModel(child);
        child.addSubModel(grandChild);

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    @Test
    public void testIsUnhandled() {
        Model m = new Model();
        assertTrue(m.isUnhandled()); // default: handled == false
        m.markAsHandled();
        assertFalse(m.isUnhandled());
    }

    @Test
    public void testToStringContainsFields() {
        Model m = new Model();
        m.setTag("testTag");
        m.addText("someText");
        String s = m.toString();

        assertThat(s, containsString("Model"));
        assertThat(s, containsString("tag=testTag"));
        assertThat(s, containsString("bodyText=someText"));
        // hashCode part is dynamic, just ensure it appears
        assertThat(s, containsString("id="));
    }

    /* -----------------------------------------------------------------------
     *  Equality & hashCode tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        Model m = new Model();
        assertTrue(m.equals(m));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        Model m = new Model();
        assertFalse(m.equals(null));
        assertFalse(m.equals("a string"));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        Model m1 = createModel("tag", "body", 5);
        Model m2 = createModel("tag", "body", 5);
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // change a field -> not equal
        m2.setLineNumber(6);
        assertNotEquals(m1, m2);
        assertNotEquals(m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testEqualsWithSubModels() {
        Model parent1 = new Model();
        Model parent2 = new Model();

        Model childA = createModel("child", "a", 1);
        Model childB = createModel("child", "b", 2);

        parent1.addSubModel(childA);
        parent2.addSubModel(childA);
        assertEquals(parent1, parent2);

        parent2.addSubModel(childB);
        assertNotEquals(parent1, parent2);
    }

    /* -----------------------------------------------------------------------
     *  Duplicate method tests (deep copy)
     * ----------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesDeepCopy() {
        Model original = new Model();
        original.setTag("orig");
        original.addText("text");
        original.setLineNumber(100);

        Model child = new Model();
        child.setTag("child");
        child.addText("ctext");
        child.setLineNumber(101);
        original.addSubModel(child);

        Model copy = Model.duplicate(original);

        // Verify top‑level fields are equal but not the same instance
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertNotSame(original, copy);

        // Verify sub‑model list is deep‑copied
        assertEquals(1, copy.getSubModels().size());
        Model copiedChild = copy.getSubModels().get(0);
        assertEquals(child.getTag(), copiedChild.getTag());
        assertEquals(child.getBodyText(), copiedChild.getBodyText());
        assertEquals(child.getLineNumber(), copiedChild.getLineNumber());
        assertNotSame(child, copiedChild);

        // Mutating the original must not affect the copy
        original.setTag("changed");
        original.addText("more");
        child.setTag("changedChild");
        assertNotEquals(original.getTag(), copy.getTag());
        assertNotEquals(child.getTag(), copiedChild.getTag());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullArgumentThrowsException() {
        Model.duplicate(null);
    }

    /* -----------------------------------------------------------------------
     *  Edge‑case tests for addText and idString
     * ----------------------------------------------------------------------- */

    @Test
    public void testAddTextWithEmptyString() {
        Model m = new Model();
        m.addText("");
        assertEquals("", m.getBodyText());

        m.addText("");
        assertEquals("", m.getBodyText()); // concatenating empty strings stays empty
    }

    @Test
    public void testIdStringWhenTagIsNull() {
        Model m = new Model();
        m.setTag(null);
        m.setLineNumber(7);
        assertEquals("<null> at line 7", m.idString());
    }

    @Test
    public void testIdStringWhenLineNumberIsNegative() {
        Model m = new Model();
        m.setTag("neg");
        m.setLineNumber(-1);
        assertEquals("<neg> at line -1", m.idString());
    }

    /* -----------------------------------------------------------------------
     *  Reset behaviour (package‑private) – accessed via reflection
     * ----------------------------------------------------------------------- */

    @Test
    public void testResetForReuseResetsHandledAndSkippedRecursively() throws Exception {
        Model root = new Model();
        Model child = new Model();
        Model grand = new Model();

        root.addSubModel(child);
        child.addSubModel(grand);

        // set flags
        root.markAsHandled();
        root.markAsSkipped();
        child.markAsHandled();
        child.markAsSkipped();
        grand.markAsHandled();
        grand.markAsSkipped();

        // invoke package‑private resetForReuse via reflection
        java.lang.reflect.Method reset = Model.class.getDeclaredMethod("resetForReuse");
        reset.setAccessible(true);
        reset.invoke(root);

        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
        assertFalse(grand.isHandled());
        assertFalse(grand.isSkipped());
    }
}
