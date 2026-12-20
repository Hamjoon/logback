package ch.qos.logback.core.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

public class ModelTest {

    // ----------------------------------------------------------------------
    // Basic getters / setters
    // ----------------------------------------------------------------------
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
        assertEquals(0, m.getLineNumber()); // default int value

        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndGet() {
        Model m = new Model();
        assertNull(m.getBodyText());

        m.addText("first");
        assertEquals("first", m.getBodyText());

        m.addText(" second");
        assertEquals("first second", m.getBodyText());
    }

    // ----------------------------------------------------------------------
    // Sub‑model handling
    // ----------------------------------------------------------------------
    @Test
    public void testAddAndGetSubModels() {
        Model parent = new Model();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertTrue(subs.contains(child1));
        assertTrue(subs.contains(child2));
    }

    // ----------------------------------------------------------------------
    // Skipping logic
    // ----------------------------------------------------------------------
    @Test
    public void testMarkAsSkipped() {
        Model m = new Model();
        assertFalse(m.isSkipped());

        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedRecurses() {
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

    // ----------------------------------------------------------------------
    // Handled logic
    // ----------------------------------------------------------------------
    @Test
    public void testHandledFlags() {
        Model m = new Model();

        // initially unhandled
        assertTrue(m.isUnhandled());
        assertFalse(m.isHandled());

        m.markAsHandled();

        assertFalse(m.isUnhandled());
        assertTrue(m.isHandled());
    }

    // ----------------------------------------------------------------------
    // resetForReuse (package‑private) – ensures recursive reset
    // ----------------------------------------------------------------------
    @Test
    public void testResetForReuseRecursivelyResetsFlags() {
        Model root = new Model();
        Model child = new Model();

        root.addSubModel(child);

        root.markAsHandled();
        root.markAsSkipped();
        child.markAsHandled();
        child.markAsSkipped();

        // invoke the package‑private method (same package)
        root.resetForReuse();

        assertFalse(root.isHandled());
        assertFalse(root.isSkipped());
        assertFalse(child.isHandled());
        assertFalse(child.isSkipped());
    }

    // ----------------------------------------------------------------------
    // idString formatting
    // ----------------------------------------------------------------------
    @Test
    public void testIdString() {
        Model m = new Model();
        m.setTag("appender");
        m.setLineNumber(123);
        assertEquals("<appender> at line 123", m.idString());
    }

    // ----------------------------------------------------------------------
    // duplicate – deep copy semantics
    // ----------------------------------------------------------------------
    @Test
    public void testDuplicateCreatesDeepCopy() {
        Model original = new Model();
        original.setTag("root");
        original.setLineNumber(1);
        original.addText("rootText");

        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(2);
        child.addText("childText");

        original.addSubModel(child);

        Model copy = Model.duplicate(original);

        // Verify copy is equal but not the same instance
        assertNotSame(original, copy);
        assertEquals(original, copy);
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // Verify sub‑model list is deep‑copied
        assertEquals(1, copy.getSubModels().size());
        Model copiedChild = copy.getSubModels().get(0);
        assertNotSame(child, copiedChild);
        assertEquals(child, copiedChild);

        // Mutate original after copy – copy must stay unchanged
        original.setTag("modifiedRoot");
        original.addText(" extra");
        child.setTag("modifiedChild");

        assertEquals("root", copy.getTag());
        assertEquals("rootText", copy.getBodyText());
        assertEquals("child", copiedChild.getTag());
        assertEquals("childText", copiedChild.getBodyText());
    }

    // ----------------------------------------------------------------------
    // equals – various scenarios
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsReflexiveAndNullAndOtherClass() {
        Model m = new Model();
        assertTrue(m.equals(m)); // reflexive
        assertFalse(m.equals(null)); // null
        assertFalse(m.equals("a string")); // different class
    }

    @Test
    public void testEqualsSymmetricAndConsistent() {
        Model a = new Model();
        a.setTag("a");
        a.setLineNumber(10);
        a.addText("text");

        Model b = new Model();
        b.setTag("a");
        b.setLineNumber(10);
        b.addText("text");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // change one field – equality breaks
        b.setLineNumber(11);
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsWithSubModels() {
        Model parent1 = new Model();
        Model child1 = new Model();
        parent1.addSubModel(child1);

        Model parent2 = new Model();
        Model child2 = new Model();
        parent2.addSubModel(child2);

        assertTrue(parent1.equals(parent2));
        assertTrue(parent2.equals(parent1));

        // Different sub‑model list size
        Model extra = new Model();
        parent2.addSubModel(extra);
        assertFalse(parent1.equals(parent2));
    }

    // ----------------------------------------------------------------------
    // hashCode – consistency with equals
    // ----------------------------------------------------------------------
    @Test
    public void testHashCodeConsistency() {
        Model m1 = new Model();
        m1.setTag("t");
        m1.setLineNumber(5);
        m1.addText("b");

        Model m2 = new Model();
        m2.setTag("t");
        m2.setLineNumber(5);
        m2.addText("b");

        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // change a field – hash codes should diverge (not required but likely)
        m2.setTag("different");
        assertNotEquals(m1.hashCode(), m2.hashCode());
    }

    // ----------------------------------------------------------------------
    // toString – format verification
    // ----------------------------------------------------------------------
    @Test
    public void testToStringContainsClassNameAndFields() {
        Model m = new Model();
        m.setTag("myTag");
        m.addText("myBody");

        String s = m.toString();

        assertThat(s, Matchers.containsString("Model [tag=myTag"));
        assertThat(s, Matchers.containsString("bodyText=myBody"));
        // id part is the hash code, ensure it appears
        assertThat(s, Matchers.matchesPattern(".*id=\\-?\\d+\\]"));
    }
}
