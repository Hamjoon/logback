package ch.qos.logback.core.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ModelTest {

    @Test
    public void testTagAndLineNumberAccessors() {
        Model m = new Model();
        assertNull(m.getTag());
        assertEquals(0, m.getLineNumber());

        m.setTag("configuration");
        m.setLineNumber(42);

        assertEquals("configuration", m.getTag());
        assertEquals(42, m.getLineNumber());
    }

    @Test
    public void testAddTextConcatenation() {
        Model m = new Model();
        assertNull(m.getBodyText());

        m.addText("first");
        assertEquals("first", m.getBodyText());

        m.addText(" second");
        assertEquals("first second", m.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        Model parent = new Model();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertEquals(2, parent.getSubModels().size());
        assertSame(child1, parent.getSubModels().get(0));
        assertSame(child2, parent.getSubModels().get(1));
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        Model m = new Model();
        assertFalse(m.isSkipped());

        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkipped() {
        Model parent = new Model();
        Model child = new Model();
        Model grandChild = new Model();

        parent.addSubModel(child);
        child.addSubModel(grandChild);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        Model m = new Model();
        // default state
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());

        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isUnhandled());
    }

    @Test
    public void testResetForReuse() {
        Model parent = new Model();
        Model child = new Model();

        parent.addSubModel(child);
        parent.markAsHandled();
        child.markAsSkipped();

        // sanity check before reset
        assertTrue(parent.isHandled());
        assertTrue(child.isSkipped());

        // invoke reset (package‑private, accessible from same package)
        parent.resetForReuse();

        assertFalse(parent.isHandled());
        assertFalse(parent.isSkipped());
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
    }

    @Test
    public void testIdStringFormatting() {
        Model m = new Model();
        m.setTag("appender");
        m.setLineNumber(7);
        assertEquals("<appender> at line 7", m.idString());
    }

    @Test
    public void testEqualsAndHashCode() {
        Model m1 = new Model();
        Model m2 = new Model();

        // identical simple state
        m1.setTag("root");
        m1.setLineNumber(1);
        m1.addText("text");

        m2.setTag("root");
        m2.setLineNumber(1);
        m2.addText("text");

        // identical sub‑model list
        Model child1 = new Model();
        child1.setTag("child");
        child1.setLineNumber(2);
        m1.addSubModel(child1);
        Model child2 = new Model();
        child2.setTag("child");
        child2.setLineNumber(2);
        m2.addSubModel(child2);

        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // change something – they should no longer be equal
        m2.setTag("different");
        assertNotEquals(m1, m2);
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        Model original = new Model();
        original.setTag("parent");
        original.setLineNumber(10);
        original.addText("parentBody");

        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(20);
        child.addText("childBody");
        original.addSubModel(child);

        Model copy = Model.duplicate(original);

        // Verify deep equality but distinct instances
        assertNotSame(original, copy);
        assertEquals(original, copy);
        assertNotSame(original.getSubModels(), copy.getSubModels());

        // Sub‑model also a different instance
        Model originalChild = original.getSubModels().get(0);
        Model copyChild = copy.getSubModels().get(0);
        assertNotSame(originalChild, copyChild);
        assertEquals(originalChild, copyChild);

        // Mutating the original must not affect the copy
        original.setTag("changed");
        original.addText(" more");
        originalChild.setTag("changedChild");
        assertNotEquals(original, copy);
        assertEquals("parent", copy.getTag()); // unchanged in copy
        assertEquals("child", copyChild.getTag()); // unchanged in copy
    }

    @Test
    public void testToStringContainsRelevantInfo() {
        Model m = new Model();
        m.setTag("logger");
        m.addText("some text");
        String str = m.toString();

        // Basic sanity checks – class name, tag, bodyText and hash code presence
        assertThat(str, Matchers.containsString("Model"));
        assertThat(str, Matchers.containsString("tag=logger"));
        assertThat(str, Matchers.containsString("bodyText=some text"));
        // The id part is the hash code, ensure it appears after "id="
        assertThat(str, Matchers.matchesPattern(".*id=\\d+\\]"));
    }
}
