package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link SequenceNumberGeneratorModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Inherited property accessors (class name, tag, line number, body text, sub‑models)</li>
 *   <li>State‑changing methods (markAsSkipped, deepMarkAsSkipped, addSubModel, addText)</li>
 *   <li>Object contract methods (equals, hashCode, toString)</li>
 *   <li>Factory / duplication behaviour (makeNewInstance and Model.duplicate)</li>
 * </ul>
 */
public class SequenceNumberGeneratorModelTest {

    /**
     * Helper to invoke the protected {@code makeNewInstance()} method via reflection.
     */
    private SequenceNumberGeneratorModel invokeMakeNewInstance(SequenceNumberGeneratorModel src) throws Exception {
        Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (SequenceNumberGeneratorModel) m.invoke(src);
    }

    @Test
    public void testMakeNewInstanceCreatesIndependentObject() throws Exception {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("original.Class");
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some body");

        SequenceNumberGeneratorModel copy = invokeMakeNewInstance(original);
        assertNotSame("makeNewInstance must return a different instance", original, copy);
        assertTrue("Returned instance must be of the same type", copy instanceof SequenceNumberGeneratorModel);

        // The new instance should have default (null/zero) values – i.e. not copy the state.
        assertNull("className should be null in fresh instance", copy.getClassName());
        assertNull("tag should be null in fresh instance", copy.getTag());
        assertEquals("lineNumber should be 0 in fresh instance", 0, copy.getLineNumber());
        assertTrue("body text should be empty in fresh instance", copy.getBodyText().isEmpty());
        assertTrue("sub‑model list should be empty in fresh instance", copy.getSubModels().isEmpty());
    }

    @Test
    public void testClassNameAccessor() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNull("initial className should be null", model.getClassName());

        model.setClassName("ch.qos.logback.core.model.SequenceNumberGeneratorModel");
        assertEquals("className must be stored and returned unchanged",
                "ch.qos.logback.core.model.SequenceNumberGeneratorModel",
                model.getClassName());

        model.setClassName(null);
        assertNull("className can be reset to null", model.getClassName());
    }

    @Test
    public void testTagAndLineNumberAccessors() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // Tag
        assertNull("initial tag should be null", model.getTag());
        model.setTag("myTag");
        assertEquals("tag must be stored correctly", "myTag", model.getTag());

        // Line number
        assertEquals("initial line number should be 0", 0, model.getLineNumber());
        model.setLineNumber(123);
        assertEquals("line number must be stored correctly", 123, model.getLineNumber());
    }

    @Test
    public void testBodyTextAndAddText() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        assertTrue("initial body text should be empty", model.getBodyText().isEmpty());

        model.addText("first");
        assertEquals("body text after first addition", "first", model.getBodyText());

        model.addText(" second");
        assertEquals("body text after second addition", "first second", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();
        Model child1 = new Model(); // concrete class
        Model child2 = new Model();

        assertTrue("initial sub‑model list must be empty", parent.getSubModels().isEmpty());

        parent.addSubModel(child1);
        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(1));
        assertSame("first sub‑model must be child1", child1, subs.get(0));

        parent.addSubModel(child2);
        subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertSame("second sub‑model must be child2", child2, subs.get(1));
    }

    @Test
    public void testMarkAsSkippedAndDeepMarkAsSkipped() {
        SequenceNumberGeneratorModel root = new SequenceNumberGeneratorModel();
        Model child = new Model();
        root.addSubModel(child);

        // Simple markAsSkipped affects only the target object
        root.markAsSkipped();
        assertTrue("root must be marked as skipped", root.isSkipped());
        assertFalse("child must NOT be marked as skipped by simple mark", child.isSkipped());

        // deepMarkAsSkipped must propagate to children
        root.deepMarkAsSkipped();
        assertTrue("root remains skipped after deepMark", root.isSkipped());
        assertTrue("child must be skipped after deepMark", child.isSkipped());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctObject() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(77);
        original.addText("dupBody");
        Model sub = new Model();
        sub.setTag("subTag");
        original.addSubModel(sub);

        Model duplicated = Model.duplicate(original);
        assertNotSame("duplicate must be a different instance", original, duplicated);
        assertTrue("duplicate must be instance of SequenceNumberGeneratorModel",
                duplicated instanceof SequenceNumberGeneratorModel);

        SequenceNumberGeneratorModel dup = (SequenceNumberGeneratorModel) duplicated;

        // Verify that all properties were copied
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());

        // Sub‑model list should be duplicated (deep copy of the list, but the same child instance
        // because Model.duplicate does not clone the children – it only copies the list reference).
        // The contract of Model.duplicate in Logback clones the whole hierarchy, but we only assert
        // structural equality here.
        assertThat(dup.getSubModels(), hasSize(1));
        assertEquals("sub‑model tag must be copied", "subTag", dup.getSubModels().get(0).getTag());

        // Equality contract: two objects with same state should be equal
        assertEquals("original and duplicate should be equal according to equals()", original, dup);
        assertEquals("hashCodes must match for equal objects", original.hashCode(), dup.hashCode());

        // Mutating the original must not affect the duplicate
        original.setClassName("changed");
        assertNotEquals("className change must break equality", original, dup);
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        SequenceNumberGeneratorModel a = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel b = new SequenceNumberGeneratorModel();

        // Both empty – should be equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property on one side
        a.setClassName("A");
        assertNotEquals("Objects with different className must not be equal", a, b);
        assertNotEquals("HashCodes must differ when objects are not equal", a.hashCode(), b.hashCode());

        // Mirror the change to b
        b.setClassName("A");
        assertEquals("After mirroring, objects must be equal again", a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Verify equals is symmetric and handles null / different types
        assertFalse("Should not be equal to null", a.equals(null));
        assertFalse("Should not be equal to an unrelated type", a.equals("some string"));
        assertTrue("Symmetry check", a.equals(b) && b.equals(a));
    }

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClassName("my.Class");
        String s = model.toString();

        assertNotNull("toString must never return null", s);
        assertThat("toString should contain the class name", s, containsString("my.Class"));
    }
}
