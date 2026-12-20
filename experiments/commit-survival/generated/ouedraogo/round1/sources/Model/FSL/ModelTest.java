package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link Model}.
 */
public class ModelTest {

    @Test
    public void testTagAndLineNumberGettersAndSetters() {
        Model m = new Model();
        m.setTag("configuration");
        m.setLineNumber(42);
        assertEquals("configuration", m.getTag());
        assertEquals(42, m.getLineNumber());
    }

    @Test
    public void testAddTextWhenBodyIsNullAndWhenNotNull() {
        Model m = new Model();
        // first call – bodyText is null
        m.addText("first");
        assertEquals("first", m.getBodyText());

        // subsequent call – bodyText already set
        m.addText("second");
        assertEquals("firstsecond", m.getBodyText());
    }

    @Test
    public void testIdStringFormatting() {
        Model m = new Model();
        m.setTag("testTag");
        m.setLineNumber(7);
        assertEquals("<testTag> at line 7", m.idString());

        // null tag case
        Model n = new Model();
        n.setTag(null);
        n.setLineNumber(0);
        assertEquals("<null> at line 0", n.idString());
    }

    @Test
    public void testMarkAsHandledAndStateQueries() {
        Model m = new Model();
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());

        m.markAsHandled();
        assertFalse(m.isUnhandled());
        assertTrue(m.isHandled());
    }

    @Test
    public void testMarkAsSkippedAndDeepMarkAsSkipped() {
        Model parent = new Model();
        Model child1 = new Model();
        Model child2 = new Model();
        parent.addSubModel(child1);
        parent.addSubModel(child2);

        // shallow mark
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        // deep mark
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    @Test
    public void testResetForReuseRecursivelyResetsFlags() {
        Model root = new Model();
        Model subA = new Model();
        Model subB = new Model();
        root.addSubModel(subA);
        subA.addSubModel(subB);

        // set flags to true
        root.markAsHandled();
        root.markAsSkipped();
        subA.markAsHandled();
        subA.markAsSkipped();
        subB.markAsHandled();
        subB.markAsSkipped();

        // reset
        root.resetForReuse();

        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());
        assertFalse(subA.isHandled());
        assertFalse(subA.isSkipped());
        assertFalse(subB.isHandled());
        assertFalse(subB.isSkipped());
    }

    @Test
    public void testSubModelManagement() {
        Model parent = new Model();
        Model child = new Model();
        parent.addSubModel(child);

        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        Model original = new Model();
        original.setTag("orig");
        original.setLineNumber(10);
        original.addText("body");

        Model sub = new Model();
        sub.setTag("sub");
        sub.setLineNumber(20);
        sub.addText("subBody");
        original.addSubModel(sub);

        Model copy = Model.duplicate(original);

        // Verify top‑level fields are equal but not the same instance
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertNotSame(original, copy);

        // Verify sub‑model list is deep‑copied
        assertEquals(1, copy.getSubModels().size());
        Model copySub = copy.getSubModels().get(0);
        assertEquals(sub.getTag(), copySub.getTag());
        assertEquals(sub.getLineNumber(), copySub.getLineNumber());
        assertEquals(sub.getBodyText(), copySub.getBodyText());
        assertNotSame(sub, copySub);

        // Mutating original after duplication must NOT affect the copy
        original.setTag("changed");
        original.addText("more");
        sub.setTag("changedSub");
        assertNotEquals(original.getTag(), copy.getTag());
        assertNotEquals(original.getBodyText(), copy.getBodyText());
        assertNotEquals(sub.getTag(), copySub.getTag());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        Model a = new Model();
        a.setTag("alpha");
        a.setLineNumber(1);
        a.addText("txt");
        Model b = new Model();
        b.setTag("alpha");
        b.setLineNumber(1);
        b.addText("txt");

        // same content, no sub‑models
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // add a sub‑model to one of them – now they differ
        Model sub = new Model();
        sub.setTag("sub");
        a.addSubModel(sub);
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // make b identical
        Model subCopy = Model.duplicate(sub);
        b.addSubModel(subCopy);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // compare with null and different class
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testToStringContainsAllRelevantInfo() {
        Model m = new Model();
        m.setTag("myTag");
        m.addText("myBody");
        String str = m.toString();

        assertTrue(str.startsWith("Model [tag=myTag, bodyText=myBody, id="));
        assertTrue(str.endsWith("]"));
        // The id part should be the hash code of the object
        int expectedId = m.hashCode();
        assertTrue(str.contains("id=" + expectedId));
    }
}
