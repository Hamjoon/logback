package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModelTest {

    /**
     * Verify that the overridden {@code makeNewInstance} creates a fresh
     * {@link EventEvaluatorModel} with default (null/zero) state.
     */
    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        EventEvaluatorModel original = new EventEvaluatorModel();

        // set a few fields to non‑default values
        original.setName("original");
        original.setClassName("org.example.Original");
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some body text");
        original.addSubModel(new Model());

        // invoke the protected method via reflection (allowed in tests)
        EventEvaluatorModel copy = (EventEvaluatorModel) invokeMakeNewInstance(original);

        // the new instance must be of the same concrete class
        assertNotNull(copy);
        assertEquals(EventEvaluatorModel.class, copy.getClass());

        // all inherited fields must be at their default values
        assertNull(copy.getName());
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getBodyText() == null || copy.getBodyText().isEmpty());
        assertTrue(copy.getSubModels().isEmpty());

        // the two objects must be different instances
        assertNotSame(original, copy);
    }

    /**
     * Helper that uses reflection to call the protected {@code makeNewInstance}
     * method of {@link NamedComponentModel}.
     */
    private static Object invokeMakeNewInstance(NamedComponentModel model) {
        try {
            java.lang.reflect.Method m = NamedComponentModel.class
                    .getDeclaredMethod("makeNewInstance");
            m.setAccessible(true);
            return m.invoke(model);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testNameAndClassNameAccessors() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // default values
        assertNull(model.getName());
        assertNull(model.getClassName());

        // set and retrieve
        model.setName("myEvaluator");
        model.setClassName("com.example.MyEvaluator");

        assertEquals("myEvaluator", model.getName());
        assertEquals("com.example.MyEvaluator", model.getClassName());

        // change to empty and null values
        model.setName("");
        model.setClassName(null);

        assertEquals("", model.getName());
        assertNull(model.getClassName());
    }

    @Test
    public void testTagAndLineNumber() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        assertNull(model.getTag());
        assertEquals(0, model.getLineNumber());

        model.setTag("myTag");
        model.setLineNumber(123);

        assertEquals("myTag", model.getTag());
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void testBodyTextAndSubModelsHandling() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // initially empty
        assertTrue(model.getBodyText() == null || model.getBodyText().isEmpty());
        assertTrue(model.getSubModels().isEmpty());

        // add body text
        model.addText("first part ");
        model.addText("second part");
        assertEquals("first part second part", model.getBodyText());

        // add sub‑models
        Model sub1 = new Model();
        Model sub2 = new Model();
        model.addSubModel(sub1);
        model.addSubModel(sub2);

        assertThat(model.getSubModels(), contains(sub1, sub2));
    }

    @Test
    public void testSkipAndHandledFlags() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // default flags
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        // deep mark as skipped should keep the same result for leaf model
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isSkipped()); // handled overrides skipped
        assertFalse(model.isUnhandled());

        // after handling, isUnhandled stays false
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("dupTest");
        original.setClassName("com.example.Dup");
        original.setTag("tag");
        original.setLineNumber(7);
        original.addText("body");
        Model child = new Model();
        child.setTag("childTag");
        original.addSubModel(child);

        Model copy = Model.duplicate(original);

        // copy must be an EventEvaluatorModel (duplicate preserves concrete type)
        assertTrue(copy instanceof EventEvaluatorModel);
        EventEvaluatorModel dup = (EventEvaluatorModel) copy;

        // fields must be equal but not the same object for mutable collections
        assertEquals(original.getName(), dup.getName());
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());

        // sub‑models list should be a new list containing a copy of the child
        assertNotSame(original.getSubModels(), dup.getSubModels());
        assertEquals(1, dup.getSubModels().size());
        Model dupChild = dup.getSubModels().get(0);
        assertNotSame(child, dupChild);
        assertEquals(child.getTag(), dupChild.getTag());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        EventEvaluatorModel a = new EventEvaluatorModel();
        a.setName("same");
        a.setClassName("classA");

        EventEvaluatorModel b = new EventEvaluatorModel();
        b.setName("same");
        b.setClassName("classA");

        EventEvaluatorModel c = new EventEvaluatorModel();
        c.setName("different");
        c.setClassName("classA");

        // equality
        assertEquals(a, b);
        assertEquals(b, a);
        assertNotEquals(a, c);
        assertNotEquals(b, c);

        // hashCode consistency
        assertEquals(a.hashCode(), b.hashCode());
        // Not required but highly likely for different objects
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testToStringContainsKeyProperties() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myEval");
        model.setClassName("com.example.Eval");
        model.setTag("myTag");

        String str = model.toString();

        // The exact format is not specified, but it should contain the values we set
        assertThat(str, allOf(
                containsString("myEval"),
                containsString("com.example.Eval"),
                containsString("myTag")
        ));
    }
}
