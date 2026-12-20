package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModelTest {

    /* --------------------------------------------------------------------
     *  List of public methods (including inherited ones) that are exercised:
     *
     *  - String getName()
     *  - void setName(String name)
     *  - String getClassName()
     *  - void setClassName(String className)
     *  - String getTag()
     *  - void setTag(String tag)
     *  - int getLineNumber()
     *  - void setLineNumber(int lineNumber)
     *  - String getBodyText()
     *  - void addText(String bodytext)
     *  - java.util.List<Model> getSubModels()
     *  - void addSubModel(Model m)
     *  - void markAsSkipped()
     *  - void deepMarkAsSkipped()
     *  - boolean isSkipped()
     *  - void markAsHandled()
     *  - boolean isHandled()
     *  - static Model duplicate(Model that)
     *  - boolean equals(Object obj)
     *  - int hashCode()
     *  - String toString()
     *
     *  (Protected method makeNewInstance() is also tested via reflection.)
     * -------------------------------------------------------------------- */

    /** Basic getter / setter for the component name. */
    @Test
    public void testNameGetterSetter() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertNull("initial name should be null", model.getName());

        model.setName("myEvaluator");
        assertEquals("name should be stored", "myEvaluator", model.getName());

        // edge case: setting null
        model.setName(null);
        assertNull("name should accept null", model.getName());
    }

    /** Basic getter / setter for the class name attribute. */
    @Test
    public void testClassNameGetterSetter() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertNull("initial class name should be null", model.getClassName());

        model.setClassName("com.example.Evaluator");
        assertEquals("class name should be stored", "com.example.Evaluator", model.getClassName());

        // edge case: empty string
        model.setClassName("");
        assertEquals("empty class name should be stored", "", model.getClassName());
    }

    /** Getter / setter for the XML tag attribute. */
    @Test
    public void testTagGetterSetter() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertNull("initial tag should be null", model.getTag());

        model.setTag("evaluatorTag");
        assertEquals("tag should be stored", "evaluatorTag", model.getTag());

        // edge case: null tag
        model.setTag(null);
        assertNull("tag should accept null", model.getTag());
    }

    /** Getter / setter for the line number (no validation in the model). */
    @Test
    public void testLineNumberGetterSetter() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertEquals("default line number should be 0", 0, model.getLineNumber());

        model.setLineNumber(42);
        assertEquals("line number should be stored", 42, model.getLineNumber());

        // edge case: negative line number
        model.setLineNumber(-5);
        assertEquals("negative line number should be stored as‑is", -5, model.getLineNumber());
    }

    /** Adding text fragments builds the body text. */
    @Test
    public void testBodyTextAddAndRetrieve() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertEquals("initial body text should be empty", "", model.getBodyText());

        model.addText("first");
        model.addText(" second");
        assertEquals("concatenated body text should match", "first second", model.getBodyText());
    }

    /** Sub‑model handling – add and retrieve. */
    @Test
    public void testSubModelHandling() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        EventEvaluatorModel child = new EventEvaluatorModel();

        assertTrue("new model should have no sub‑models", parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        assertEquals("sub‑model list size after add", 1, parent.getSubModels().size());
        assertSame("the stored sub‑model should be the one added", child, parent.getSubModels().get(0));
    }

    /** Adding a null sub‑model is expected to throw NPE (defensive programming). */
    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrows() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.addSubModel(null);
    }

    /** Skipped / handled flags behaviour. */
    @Test
    public void testMarkAsSkippedAndHandledFlags() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertFalse("initially not skipped", model.isSkipped());
        assertFalse("initially not handled", model.isHandled());

        model.markAsSkipped();
        assertTrue("after markAsSkipped() should be skipped", model.isSkipped());

        model.markAsHandled();
        assertTrue("after markAsHandled() should be handled", model.isHandled());
    }

    /** deepMarkAsSkipped() must cascade to all sub‑models. */
    @Test
    public void testDeepMarkAsSkippedPropagates() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        EventEvaluatorModel child = new EventEvaluatorModel();
        parent.addSubModel(child);

        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    /** The static duplicate() method should create a deep copy that is equal but not the same instance. */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("dup");
        original.setClassName("class");
        original.setTag("tag");
        original.setLineNumber(10);
        original.addText("text");

        Model copy = Model.duplicate(original);
        assertNotSame("duplicate must return a new instance", original, copy);
        assertTrue("duplicate should be an EventEvaluatorModel", copy instanceof EventEvaluatorModel);

        EventEvaluatorModel dup = (EventEvaluatorModel) copy;
        assertEquals(original.getName(), dup.getName());
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());
    }

    /** Protected makeNewInstance() should return a fresh EventEvaluatorModel. Accessed via reflection. */
    @Test
    public void testMakeNewInstanceCreatesFreshObject() throws Exception {
        EventEvaluatorModel model = new EventEvaluatorModel();
        java.lang.reflect.Method m = NamedComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInstance = m.invoke(model);

        assertNotNull("makeNewInstance must not return null", newInstance);
        assertTrue("makeNewInstance must return an EventEvaluatorModel", newInstance instanceof EventEvaluatorModel);
        assertNotSame("new instance must be different from the caller", model, newInstance);
    }

    /** equals() / hashCode() contract – two default instances are equal, changes affect equality. */
    @Test
    public void testEqualsAndHashCodeContract() {
        EventEvaluatorModel a = new EventEvaluatorModel();
        EventEvaluatorModel b = new EventEvaluatorModel();

        assertEquals("default instances should be equal", a, b);
        assertEquals("hashCodes of equal objects must match", a.hashCode(), b.hashCode());

        a.setName("name");
        assertNotEquals("changing a property breaks equality", a, b);

        b.setName("name");
        assertEquals("restoring same state re‑establishes equality", a, b);
        assertEquals("hashCodes must match after state sync", a.hashCode(), b.hashCode());
    }

    /** toString() should contain the simple class name for easier debugging. */
    @Test
    public void testToStringContainsClassName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        String str = model.toString();

        assertNotNull("toString should never return null", str);
        assertThat("toString should contain the simple class name", str, containsString(EventEvaluatorModel.class.getSimpleName()));
    }
}
