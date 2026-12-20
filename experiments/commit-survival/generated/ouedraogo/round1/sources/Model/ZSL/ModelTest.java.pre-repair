package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelTest {

    private Model createSimpleModel(String tag, String body, int line) {
        Model m = new Model();
        m.setTag(tag);
        m.addText(body);
        m.setLineNumber(line);
        return m;
    }

    @Test
    public void testTagAndLineNumberAccessors() {
        Model m = new Model();
        assertNull(m.getTag());
        assertEquals(0, m.getLineNumber());

        m.setTag("sampleTag");
        m.setLineNumber(42);
        assertEquals("sampleTag", m.getTag());
        assertEquals(42, m.getLineNumber());
    }

    @Test
    public void testAddTextConcatenation() {
        Model m = new Model();
        // first call should set bodyText
        m.addText("first");
        assertEquals("first", m.getBodyText());

        // subsequent calls should concatenate
        m.addText("-second");
        m.addText("-third");
        assertEquals("first-second-third", m.getBodyText());
    }

    @Test
    public void testIdStringFormatting() {
        Model m = new Model();
        m.setTag("myTag");
        m.setLineNumber(100);
        assertEquals("<myTag> at line 100", m.idString());
    }

    @Test
    public void testSubModelManagement() {
        Model parent = new Model();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertThat(parent.getSubModels(), contains(child1, child2));
        assertEquals(2, parent.getSubModels().size());
    }

    @Test
    public void testHandledAndSkippedFlags() {
        Model m = new Model();

        // default state
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());
        assertFalse(m.isSkipped());

        // mark handled
        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isUnhandled());

        // mark skipped
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedRecursively() {
        Model root = createSimpleModel("root", "rootBody", 1);
        Model child = createSimpleModel("child", "childBody", 2);
        Model grandChild = createSimpleModel("grand", "grandBody", 3);

        child.addSubModel(grandChild);
        root.addSubModel(child);

        // only root is skipped initially
        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    @Test
    public void testResetForReuseClearsFlagsRecursively() {
        Model root = createSimpleModel("root", "rootBody", 1);
        Model child = createSimpleModel("child", "childBody", 2);
        root.addSubModel(child);

        root.markAsHandled();
        root.deepMarkAsSkipped();

        // verify flags are set before reset
        assertTrue(root.isHandled());
        assertTrue(root.isSkipped());
        assertTrue(child.isHandled() == false); // child not handled
        assertTrue(child.isSkipped());

        // perform reset
        root.resetForReuse();

        // all flags should be cleared
        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        Model original = new Model();
        original.setTag("orig");
        original.addText("body");
        original.setLineNumber(10);

        Model sub1 = new Model();
        sub1.setTag("sub1");
        sub1.addText("subBody1");
        sub1.setLineNumber(11);

        Model sub2 = new Model();
        sub2.setTag("sub2");
        sub2.addText("subBody2");
        sub2.setLineNumber(12);

        original.addSubModel(sub1);
        original.addSubModel(sub2);

        Model copy = Model.duplicate(original);

        // Verify top‑level fields are equal but not the same object
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertEquals(original.getLineNumber(), copy.getLineNumber());

        // Verify sub‑models are duplicated
        assertEquals(2, copy.getSubModels().size());
        Model copySub1 = copy.getSubModels().get(0);
        Model copySub2 = copy.getSubModels().get(1);

        assertEquals(sub1.getTag(), copySub1.getTag());
        assertEquals(sub1.getBodyText(), copySub1.getBodyText());
        assertEquals(sub1.getLineNumber(), copySub1.getLineNumber());

        assertEquals(sub2.getTag(), copySub2.getTag());
        assertEquals(sub2.getBodyText(), copySub2.getBodyText());
        assertEquals(sub2.getLineNumber(), copySub2.getLineNumber());

        // Mutate original and ensure copy does not change (deep copy)
        original.setTag("changed");
        sub1.setTag("changedSub1");
        assertNotEquals(original.getTag(), copy.getTag());
        assertNotEquals(sub1.getTag(), copySub1.getTag());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        Model a = createSimpleModel("tagA", "bodyA", 5);
        Model b = createSimpleModel("tagA", "bodyA", 5);

        // Both have empty subModels list, should be equal
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field -> not equal
        b.setTag("differentTag");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // Reset tag but change subModels
        b.setTag("tagA");
        Model sub = new Model();
        sub.setTag("sub");
        b.addSubModel(sub);
        assertNotEquals(a, b);
    }

    @Test
    public void testToStringContainsRelevantInfo() {
        Model m = new Model();
        m.setTag("testTag");
        m.addText("testBody");
        String str = m.toString();

        assertThat(str, startsWith("Model [tag=testTag"));
        assertThat(str, containsString("bodyText=testBody"));
        // hashCode part should be present
        assertThat(str, containsString("id="));
    }
}
