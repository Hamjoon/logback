package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit 4 test suite for {@link Model}.
 */
public class ModelTest {

    // ------------------------------------------------------------------------
    // 1. List of public methods (extracted from Model)
    // ------------------------------------------------------------------------
    // static Model duplicate(Model that)
    // void markAsSkipped()
    // void deepMarkAsSkipped()
    // boolean isSkipped()
    // boolean isUnhandled()
    // boolean isHandled()
    // void markAsHandled()
    // String getTag()
    // void setTag(String tag)
    // int getLineNumber()
    // void setLineNumber(int lineNumber)
    // List<Model> getSubModels()
    // void addSubModel(Model m)
    // String getBodyText()
    // void addText(String bodytext)
    // String idString()
    // int hashCode()
    // boolean equals(Object obj)
    // String toString()

    // ------------------------------------------------------------------------
    // 2. Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        Model m = new Model();
        assertFalse(m.isSkipped());
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        Model m = new Model();
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());

        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isUnhandled());
    }

    @Test
    public void testTagGetterSetter() {
        Model m = new Model();
        assertNull(m.getTag());
        m.setTag("configuration");
        assertEquals("configuration", m.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        Model m = new Model();
        assertEquals(0, m.getLineNumber());
        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());
    }

    @Test
    public void testAddSubModelAndGetSubModels() {
        Model parent = new Model();
        Model child = new Model();
        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test
    public void testAddTextWhenBodyTextIsNull() {
        Model m = new Model();
        assertNull(m.getBodyText());

        m.addText("first");
        assertEquals("first", m.getBodyText());

        m.addText("second");
        assertEquals("firstsecond", m.getBodyText());
    }

    @Test
    public void testAddTextWithNullArgument() {
        Model m = new Model();
        m.addText(null);
        assertNull(m.getBodyText());

        m.addText("abc");
        assertEquals("abc", m.getBodyText());

        m.addText(null);
        // String concatenation with null yields the literal "null"
        assertEquals("abcnull", m.getBodyText());
    }

    @Test
    public void testIdStringNormal() {
        Model m = new Model();
        m.setTag("logger");
        m.setLineNumber(10);
        assertEquals("<logger> at line 10", m.idString());
    }

    @Test
    public void testIdStringWithNullTag() {
        Model m = new Model();
        m.setTag(null);
        m.setLineNumber(5);
        assertEquals("<null> at line 5", m.idString());
    }

    @Test
    public void testEqualsAndHashCode() {
        Model a = new Model();
        a.setTag("a");
        a.setLineNumber(1);
        a.addText("text");

        Model b = new Model();
        b.setTag("a");
        b.setLineNumber(1);
        b.addText("text");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // hashCode consistency
        assertEquals(a.hashCode(), b.hashCode());

        // inequality with different tag
        b.setTag("different");
        assertFalse(a.equals(b));

        // inequality with null
        assertFalse(a.equals(null));

        // inequality with different class
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testToStringContainsFields() {
        Model m = new Model();
        m.setTag("testTag");
        m.addText("body");
        String s = m.toString();

        assertThat(s, containsString("Model"));
        assertThat(s, containsString("tag=testTag"));
        assertThat(s, containsString("bodyText=body"));
        // hash code part is dynamic; just ensure it appears
        assertThat(s, containsString("id="));
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        Model parent = new Model();
        parent.setTag("parent");
        parent.setLineNumber(100);
        parent.addText("parentBody");

        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(200);
        child.addText("childBody");

        parent.addSubModel(child);

        Model copy = Model.duplicate(parent);

        // Verify top‑level fields are equal but not the same instance
        assertNotSame(parent, copy);
        assertEquals(parent.getTag(), copy.getTag());
        assertEquals(parent.getLineNumber(), copy.getLineNumber());
        assertEquals(parent.getBodyText(), copy.getBodyText());

        // Verify sub‑model list deep copy
        assertEquals(1, copy.getSubModels().size());
        Model copiedChild = copy.getSubModels().get(0);
        assertNotSame(child, copiedChild);
        assertEquals(child.getTag(), copiedChild.getTag());
        assertEquals(child.getLineNumber(), copiedChild.getLineNumber());
        assertEquals(child.getBodyText(), copiedChild.getBodyText());

        // Mutating original must not affect copy
        child.setTag("modified");
        assertNotEquals(child.getTag(), copiedChild.getTag());
    }

    // ------------------------------------------------------------------------
    // 3. Edge‑case / exception tests
    // ------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullArgumentThrowsNPE() {
        Model.duplicate(null);
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToAllDescendants() {
        Model root = new Model();
        Model child1 = new Model();
        Model child2 = new Model();
        Model grandChild = new Model();

        root.addSubModel(child1);
        root.addSubModel(child2);
        child1.addSubModel(grandChild);

        // initially none are skipped
        assertFalse(root.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());
        assertFalse(grandChild.isSkipped());

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    @Test
    public void testResetForReuseClearsHandledAndSkippedFlagsRecursively() {
        Model root = new Model();
        Model child = new Model();
        root.addSubModel(child);

        root.markAsHandled();
        root.markAsSkipped();
        child.markAsHandled();
        child.markAsSkipped();

        // Verify flags are set
        assertTrue(root.isHandled());
        assertTrue(root.isSkipped());
        assertTrue(child.isHandled());
        assertTrue(child.isSkipped());

        // resetForReuse is package‑private; we can call it directly because the test
        // resides in the same package.
        root.resetForReuse();

        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
    }
}
