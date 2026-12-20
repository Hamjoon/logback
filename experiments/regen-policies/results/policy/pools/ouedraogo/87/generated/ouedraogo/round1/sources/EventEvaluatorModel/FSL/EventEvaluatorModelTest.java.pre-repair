package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModelTest {

    @Test
    public void testMakeNewInstanceCreatesCorrectType() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        EventEvaluatorModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertTrue(copy instanceof EventEvaluatorModel);
        // should be a different instance
        assertNotSame(original, copy);
    }

    @Test
    public void testNamePropertyInheritedFromNamedComponentModel() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // default name is null
        assertNull(model.getName());

        model.setName("myEvaluator");
        assertEquals("myEvaluator", model.getName());

        // change to empty string
        model.setName("");
        assertEquals("", model.getName());

        // change to null again
        model.setName(null);
        assertNull(model.getName());
    }

    @Test
    public void testClassNamePropertyInheritedFromComponentModel() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        assertNull(model.getClassName());

        model.setClassName("com.example.Evaluator");
        assertEquals("com.example.Evaluator", model.getClassName());
    }

    @Test
    public void testTagAndLineNumberProperties() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        assertNull(model.getTag());
        assertEquals(0, model.getLineNumber());

        model.setTag("event-evaluator");
        model.setLineNumber(42);

        assertEquals("event-evaluator", model.getTag());
        assertEquals(42, model.getLineNumber());
    }

    @Test
    public void testBodyTextHandling() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        assertNull(model.getBodyText());

        model.addText("first part ");
        model.addText("second part");

        assertEquals("first part second part", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        EventEvaluatorModel child = new EventEvaluatorModel();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        assertEquals(1, parent.getSubModels().size());
        assertSame(child, parent.getSubModels().get(0));
    }

    @Test
    public void testMarkAsSkippedAndDeepMarkAsSkipped() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        EventEvaluatorModel child = new EventEvaluatorModel();

        parent.addSubModel(child);

        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        // shallow skip
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse(child.isSkipped());

        // deep skip should affect both
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        model.markAsHandled();

        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesEqualButSeparateInstance() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("orig");
        original.setClassName("class");
        original.setTag("tag");
        original.setLineNumber(10);
        original.addText("body");

        EventEvaluatorModel child = new EventEvaluatorModel();
        child.setName("child");
        original.addSubModel(child);

        Model duplicatedModel = Model.duplicate(original);
        assertNotNull(duplicatedModel);
        assertTrue(duplicatedModel instanceof EventEvaluatorModel);
        EventEvaluatorModel copy = (EventEvaluatorModel) duplicatedModel;

        // Different object reference
        assertNotSame(original, copy);
        // Equal content
        assertEquals(original, copy);
        assertEquals(original.hashCode(), copy.hashCode());

        // Verify that sub‑models are also duplicated (different instances)
        assertEquals(1, copy.getSubModels().size());
        Model copyChild = copy.getSubModels().get(0);
        assertNotSame(child, copyChild);
        assertEquals(child, copyChild);
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        EventEvaluatorModel a = new EventEvaluatorModel();
        EventEvaluatorModel b = new EventEvaluatorModel();

        // Both empty -> equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        a.setName("same");
        b.setName("same");
        a.setClassName("cls");
        b.setClassName("cls");
        a.setTag("t");
        b.setTag("t");
        a.setLineNumber(5);
        b.setLineNumber(5);
        a.addText("text");
        b.addText("text");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change one property -> not equal
        b.setLineNumber(6);
        assertNotEquals(a, b);
    }

    @Test
    public void testToStringContainsClassNameAndName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myEval");
        String str = model.toString();

        // The exact format is not specified, but we expect class name and the name property to appear
        assertThat(str, allOf(containsString(EventEvaluatorModel.class.getSimpleName()),
                              containsString("myEval")));
    }

    @Test
    public void testIdStringIsNonNullAndConsistent() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        String id1 = model.idString();
        assertNotNull(id1);
        // idString should be stable for the same instance
        assertEquals(id1, model.idString());
    }
}
