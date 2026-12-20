package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Unit tests for {@link EventEvaluatorModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Object creation via the protected {@code makeNewInstance} method.</li>
 *   <li>All public getters / setters inherited from {@link NamedComponentModel},
 *       {@link ComponentModel} and {@link Model}.</li>
 *   <li>State‑changing methods {@code markAsSkipped}, {@code deepMarkAsSkipped},
 *       and {@code markAsHandled}.</li>
 *   <li>Equality, hash‑code and {@code toString} contracts.</li>
 * </ul>
 */
public class EventEvaluatorModelTest {

    /**
     * Helper to invoke the protected {@code makeNewInstance} method via reflection.
     */
    private EventEvaluatorModel invokeMakeNewInstance(EventEvaluatorModel source) throws Exception {
        Method m = EventEvaluatorModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (EventEvaluatorModel) m.invoke(source);
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObjectOfCorrectType() throws Exception {
        EventEvaluatorModel original = new EventEvaluatorModel();
        EventEvaluatorModel copy = invokeMakeNewInstance(original);

        assertNotNull("makeNewInstance should not return null", copy);
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        assertEquals("The new instance must be of type EventEvaluatorModel",
                EventEvaluatorModel.class, copy.getClass());
    }

    @Test
    public void testNameAndClassNameAccessors() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // NamedComponentModel API
        model.setName("myEvaluator");
        assertEquals("myEvaluator", model.getName());

        // ComponentModel API
        model.setClassName("ch.qos.logback.core.model.EventEvaluatorModel");
        assertEquals("ch.qos.logback.core.model.EventEvaluatorModel", model.getClassName());
    }

    @Test
    public void testTagAndLineNumberAccessors() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        model.setTag("evaluatorTag");
        assertEquals("evaluatorTag", model.getTag());

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());
    }

    @Test
    public void testBodyTextAndSubModels() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // Body text handling
        model.addText("first part ");
        model.addText("second part");
        assertEquals("first part second part", model.getBodyText());

        // Sub‑model handling
        Model child = new Model(); // Model is a concrete class
        child.setName("child");
        model.addSubModel(child);

        List<Model> subModels = model.getSubModels();
        assertNotNull(subModels);
        assertEquals(1, subModels.size());
        assertSame(child, subModels.get(0));
    }

    @Test
    public void testMarkingSkippedHandledAndDeepSkip() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        Model child = new Model();
        parent.addSubModel(child);

        // Initially nothing is marked
        assertFalse(parent.isSkipped());
        assertFalse(parent.isHandled());
        assertFalse(child.isSkipped());

        // Mark parent as skipped
        parent.markAsSkipped();
        assertTrue(parent.isSkipped());
        assertFalse(child.isSkipped()); // shallow skip does not affect children

        // Deep skip should cascade
        parent.deepMarkAsSkipped();
        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());

        // Reset flags for handled test
        parent = new EventEvaluatorModel(); // fresh instance
        assertFalse(parent.isHandled());

        parent.markAsHandled();
        assertTrue(parent.isHandled());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        EventEvaluatorModel m1 = new EventEvaluatorModel();
        EventEvaluatorModel m2 = new EventEvaluatorModel();

        // Same default state → equal
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // Change a property on one instance
        m1.setName("evaluator");
        assertNotEquals(m1, m2);
        assertNotEquals(m1.hashCode(), m2.hashCode());

        // Mirror the change on the second instance
        m2.setName("evaluator");
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // Additional property changes
        m1.setClassName("classA");
        m2.setClassName("classA");
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        m1.setTag("tagX");
        assertNotEquals(m1, m2);
    }

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("sample");

        String str = model.toString();
        assertNotNull("toString must not return null", str);
        // The exact format is not part of the contract; we just verify that it mentions the class name
        assertTrue("toString should contain the simple class name",
                str.contains(EventEvaluatorModel.class.getSimpleName()));
        // And that the name we set appears (common implementation detail)
        assertTrue("toString should contain the model name if set",
                str.contains("sample"));
    }
}
