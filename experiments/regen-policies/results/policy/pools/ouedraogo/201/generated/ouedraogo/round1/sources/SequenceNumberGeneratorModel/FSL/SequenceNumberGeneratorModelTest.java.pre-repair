package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Unit tests for {@link SequenceNumberGeneratorModel}.
 * The tests exercise the overridden {@code makeNewInstance()} method as well as
 * the functionality inherited from {@link ComponentModel} and {@link Model}.
 */
public class SequenceNumberGeneratorModelTest {

    /** Helper to create a fresh instance for each test. */
    private SequenceNumberGeneratorModel newModel() {
        return new SequenceNumberGeneratorModel();
    }

    /* --------------------------------------------------------------------- */
    /* Tests for the protected makeNewInstance() method                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesNewObject() {
        SequenceNumberGeneratorModel original = newModel();
        SequenceNumberGeneratorModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertEquals("Returned instance must be of type SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class, copy.getClass());
    }

    @Test
    public void testMakeNewInstanceIsIndependent() {
        SequenceNumberGeneratorModel original = newModel();
        original.setClassName("original");
        original.setTag("originalTag");
        original.setLineNumber(10);

        SequenceNumberGeneratorModel copy = original.makeNewInstance();

        // The copy should have default values (null / 0) – i.e. it is not a shallow copy.
        assertNull("Class name of new instance should be null", copy.getClassName());
        assertNull("Tag of new instance should be null", copy.getTag());
        assertEquals("Line number of new instance should be 0", 0, copy.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ComponentModel API (inherited)                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testClassNameGetterSetter() {
        SequenceNumberGeneratorModel model = newModel();
        assertNull("Initially class name should be null", model.getClassName());

        model.setClassName("ch.qos.logback.core.model.SequenceNumberGeneratorModel");
        assertEquals("Class name must be stored correctly",
                "ch.qos.logback.core.model.SequenceNumberGeneratorModel",
                model.getClassName());
    }

    @Test
    public void testTagAndLineNumber() {
        SequenceNumberGeneratorModel model = newModel();

        model.setTag("myTag");
        model.setLineNumber(42);

        assertEquals("Tag must be stored", "myTag", model.getTag());
        assertEquals("Line number must be stored", 42, model.getLineNumber());
    }

    @Test
    public void testToStringIsNonEmpty() {
        SequenceNumberGeneratorModel model = newModel();
        model.setClassName("SampleClass");
        model.setTag("sampleTag");
        model.setLineNumber(5);

        String s = model.toString();
        assertNotNull("toString must not return null", s);
        assertThat("toString should contain class name", s, containsString("SampleClass"));
        assertThat("toString should contain tag", s, containsString("sampleTag"));
        assertThat("toString should contain line number", s, containsString("5"));
    }

    @Test
    public void testEqualsAndHashCode() {
        SequenceNumberGeneratorModel a = newModel();
        SequenceNumberGeneratorModel b = newModel();

        // Both are empty and should be equal
        assertEquals("Two fresh instances must be equal", a, b);
        assertEquals("Hash codes must be equal for equal objects", a.hashCode(), b.hashCode());

        // Change state on one instance
        a.setClassName("A");
        assertNotEquals("Instances with different state must not be equal", a, b);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for Model API (inherited)                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndRetrieveSubModels() {
        SequenceNumberGeneratorModel parent = newModel();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals("Two sub‑models must be present", 2, subs.size());
        assertTrue("First sub‑model must be child1", subs.contains(child1));
        assertTrue("Second sub‑model must be child2", subs.contains(child2));
    }

    @Test
    public void testAddTextAndBodyText() {
        SequenceNumberGeneratorModel model = newModel();

        model.addText("Hello");
        model.addText(", ");
        model.addText("world!");

        assertEquals("Body text must be concatenated in order",
                "Hello, world!", model.getBodyText());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        SequenceNumberGeneratorModel model = newModel();

        assertFalse("Initially not skipped", model.isSkipped());
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped must be true", model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        SequenceNumberGeneratorModel parent = newModel();
        Model child = new Model();
        Model grandChild = new Model();

        child.addSubModel(grandChild);
        parent.addSubModel(child);

        // Before marking, none are skipped
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());
        assertFalse(grandChild.isSkipped());

        // deepMarkAsSkipped should affect the whole tree
        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    @Test
    public void testDuplicateCreatesSeparateCopy() {
        SequenceNumberGeneratorModel original = newModel();
        original.setClassName("OriginalClass");
        original.setTag("origTag");
        original.setLineNumber(123);
        original.addText("data");

        Model duplicate = Model.duplicate(original);

        // The duplicate must be a different instance but of the same concrete type
        assertNotSame("duplicate must be a new instance", original, duplicate);
        assertEquals("duplicate must have same class name", original.getClassName(), duplicate.getClassName());
        assertEquals("duplicate must have same tag", original.getTag(), duplicate.getTag());
        assertEquals("duplicate must have same line number", original.getLineNumber(), duplicate.getLineNumber());
        assertEquals("duplicate must have same body text", original.getBodyText(), duplicate.getBodyText());

        // Changing the original must not affect the duplicate
        original.setClassName("ModifiedClass");
        assertNotEquals("After modification, class names must differ", original.getClassName(), duplicate.getClassName());
    }

    @Test
    public void testIdStringIsStable() {
        SequenceNumberGeneratorModel model = newModel();
        model.setClassName("DemoClass");
        model.setTag("demoTag");
        model.setLineNumber(7);
        String id = model.idString();

        assertNotNull("idString must not be null", id);
        assertThat("idString should contain class name", id, containsString("DemoClass"));
        assertThat("idString should contain tag", id, containsString("demoTag"));
        assertThat("idString should contain line number", id, containsString("7"));
    }
}
