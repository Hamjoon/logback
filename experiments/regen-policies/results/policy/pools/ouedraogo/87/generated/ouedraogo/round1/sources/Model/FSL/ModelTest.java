package ch.qos.logback.core.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

public class ModelTest {

    // ------------------------------------------------------------------------
    // Helper method to build a simple model tree for reuse in several tests
    // ------------------------------------------------------------------------
    private Model createModelTree() {
        Model root = new Model();
        root.setTag("root");
        root.setLineNumber(10);
        root.addText("rootText");

        Model child1 = new Model();
        child1.setTag("child1");
        child1.setLineNumber(20);
        child1.addText("c1");

        Model child2 = new Model();
        child2.setTag("child2");
        child2.setLineNumber(30);
        child2.addText("c2");

        root.addSubModel(child1);
        root.addSubModel(child2);

        return root;
    }

    // ------------------------------------------------------------------------
    // Test basic getters / setters and idString()
    // ------------------------------------------------------------------------
    @Test
    public void testTagLineNumberAndIdString() {
        Model m = new Model();
        assertNull(m.getTag());
        assertEquals(0, m.getLineNumber());

        m.setTag("myTag");
        m.setLineNumber(42);

        assertEquals("myTag", m.getTag());
        assertEquals(42, m.getLineNumber());

        String expectedIdString = "<myTag> at line 42";
        assertEquals(expectedIdString, m.idString());
    }

    // ------------------------------------------------------------------------
    // Test addText concatenation logic
    // ------------------------------------------------------------------------
    @Test
    public void testAddText() {
        Model m = new Model();
        assertNull(m.getBodyText());

        m.addText("first");
        assertEquals("first", m.getBodyText());

        m.addText("Second");
        assertEquals("firstSecond", m.getBodyText());

        // Adding null should not change the current bodyText (as per current implementation)
        m.addText(null);
        assertEquals("firstSecondnull", m.getBodyText()); // null is concatenated as "null" string
    }

    // ------------------------------------------------------------------------
    // Test sub‑model handling (add/get)
    // ------------------------------------------------------------------------
    @Test
    public void testSubModelManagement() {
        Model parent = new Model();
        Model child = new Model();
        child.setTag("child");
        parent.addSubModel(child);

        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    // ------------------------------------------------------------------------
    // Test markAsSkipped / isSkipped / deepMarkAsSkipped recursion
    // ------------------------------------------------------------------------
    @Test
    public void testMarkAsSkippedAndDeepMarkAsSkipped() {
        Model root = createModelTree();

        // initially not skipped
        assertFalse(root.isSkipped());
        for (Model sub : root.getSubModels()) {
            assertFalse(sub.isSkipped());
        }

        // shallow mark
        root.markAsSkipped();
        assertTrue(root.isSkipped());
        // children unchanged
        for (Model sub : root.getSubModels()) {
            assertFalse(sub.isSkipped());
        }

        // deep mark
        root.deepMarkAsSkipped();
        assertTrue(root.isSkipped());
        for (Model sub : root.getSubModels()) {
            assertTrue(sub.isSkipped());
        }
    }

    // ------------------------------------------------------------------------
    // Test handled flag helpers
    // ------------------------------------------------------------------------
    @Test
    public void testHandledFlags() {
        Model m = new Model();

        // default state
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());

        // mark as handled
        m.markAsHandled();
        assertFalse(m.isUnhandled());
        assertTrue(m.isHandled());

        // reset via resetForReuse
        m.resetForReuse();
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());
        assertFalse(m.isSkipped());
    }

    // ------------------------------------------------------------------------
    // Test resetForReuse recursively resets children
    // ------------------------------------------------------------------------
    @Test
    public void testResetForReuseRecursively() {
        Model root = createModelTree();

        // set flags on root and children
        root.markAsHandled();
        root.markAsSkipped();
        for (Model sub : root.getSubModels()) {
            sub.markAsHandled();
            sub.markAsSkipped();
        }

        // verify state before reset
        assertTrue(root.isHandled());
        assertTrue(root.isSkipped());
        for (Model sub : root.getSubModels()) {
            assertTrue(sub.isHandled());
            assertTrue(sub.isSkipped());
        }

        // perform reset
        root.resetForReuse();

        // after reset all flags should be false / unhandled
        assertTrue(root.isUnhandled());
        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());

        for (Model sub : root.getSubModels()) {
            assertTrue(sub.isUnhandled());
            assertFalse(sub.isHandled());
            assertFalse(sub.isSkipped());
        }
    }

    // ------------------------------------------------------------------------
    // Test mirror and makeNewInstance (protected) – they are package‑private for the test
    // ------------------------------------------------------------------------
    @Test
    public void testMirrorAndMakeNewInstance() {
        Model source = new Model();
        source.setTag("srcTag");
        source.setLineNumber(99);
        source.addText("srcBody");

        Model copy = source.makeNewInstance(); // protected but accessible in same package
        copy.mirror(source); // copy fields

        assertEquals(source.getTag(), copy.getTag());
        assertEquals(source.getLineNumber(), copy.getLineNumber());
        assertEquals(source.getBodyText(), copy.getBodyText());

        // Ensure that modifying source after mirroring does NOT affect copy
        source.setTag("changed");
        source.setLineNumber(100);
        source.addText("more");

        assertNotEquals(source.getTag(), copy.getTag());
        assertNotEquals(source.getLineNumber(), copy.getLineNumber());
        assertNotEquals(source.getBodyText(), copy.getBodyText());
    }

    // ------------------------------------------------------------------------
    // Test duplicate creates a deep copy (including sub‑models) and is independent
    // ------------------------------------------------------------------------
    @Test
    public void testDuplicateDeepCopy() {
        Model original = createModelTree();

        Model copy = Model.duplicate(original);

        // Verify top‑level fields are equal but not the same instance
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertNotSame(original, copy);

        // Verify sub‑models are duplicated
        List<Model> origSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertEquals(origSubs.size(), copySubs.size());

        for (int i = 0; i < origSubs.size(); i++) {
            Model o = origSubs.get(i);
            Model c = copySubs.get(i);
            assertEquals(o.getTag(), c.getTag());
            assertEquals(o.getLineNumber(), c.getLineNumber());
            assertEquals(o.getBodyText(), c.getBodyText());
            assertNotSame(o, c);
        }

        // Mutate original tree and ensure copy stays unchanged
        original.setTag("modifiedRoot");
        original.getSubModels().get(0).setTag("modifiedChild1");
        original.addText("extraRoot");

        assertNotEquals(original.getTag(), copy.getTag());
        assertNotEquals(original.getSubModels().get(0).getTag(), copy.getSubModels().get(0).getTag());
        assertNotEquals(original.getBodyText(), copy.getBodyText());
    }

    // ------------------------------------------------------------------------
    // Test equals and hashCode contract
    // ------------------------------------------------------------------------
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

        // reflexive, symmetric, transitive basics
        assertTrue(a.equals(a));
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // change one field at a time and verify inequality
        Model c = new Model();
        c.setTag("different");
        c.setLineNumber(1);
        c.addText("text");
        assertFalse(a.equals(c));

        Model d = new Model();
        d.setTag("a");
        d.setLineNumber(2);
        d.addText("text");
        assertFalse(a.equals(d));

        Model e = new Model();
        e.setTag("a");
        e.setLineNumber(1);
        e.addText("different");
        assertFalse(a.equals(e));

        // sub‑model list influences equality
        Model parent1 = new Model();
        parent1.setTag("p");
        parent1.setLineNumber(5);
        parent1.addSubModel(a);

        Model parent2 = new Model();
        parent2.setTag("p");
        parent2.setLineNumber(5);
        parent2.addSubModel(b);

        assertTrue(parent1.equals(parent2));
        assertEquals(parent1.hashCode(), parent2.hashCode());

        // different sub‑model list
        parent2.addSubModel(c);
        assertFalse(parent1.equals(parent2));
    }

    // ------------------------------------------------------------------------
    // Test toString contains expected fragments
    // ------------------------------------------------------------------------
    @Test
    public void testToStringContent() {
        Model m = new Model();
        m.setTag("myTag");
        m.addText("body");

        String s = m.toString();

        assertThat(s, Matchers.containsString("Model [tag=myTag"));
        assertThat(s, Matchers.containsString("bodyText=body"));
        // hashCode part should be present
        assertThat(s, Matchers.matchesPattern(".*id=\\-?\\d+\\]"));
    }
}
