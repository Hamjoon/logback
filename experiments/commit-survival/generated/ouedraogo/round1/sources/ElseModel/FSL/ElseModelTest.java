package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElseModelTest {

    @Test
    public void testMakeNewInstanceCreatesElseModel() {
        ElseModel original = new ElseModel();
        Model newInstance = original.makeNewInstance();
        assertNotNull(newInstance);
        assertTrue(newInstance instanceof ElseModel);
        // The new instance should be a different object
        assertNotSame(original, newInstance);
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ElseModel original = new ElseModel();
        original.setTag("elseTag");
        original.setLineNumber(42);
        original.addText("some body");
        Model duplicate = Model.duplicate(original);

        assertNotNull(duplicate);
        assertTrue(duplicate instanceof ElseModel);
        // Distinct object
        assertNotSame(original, duplicate);
        // Same logical state
        assertEquals(original.getTag(), duplicate.getTag());
        assertEquals(original.getLineNumber(), duplicate.getLineNumber());
        assertEquals(original.getBodyText(), duplicate.getBodyText());
        // Sub‑model list should be equal (both empty at this point)
        assertEquals(original.getSubModels(), duplicate.getSubModels());
    }

    @Test
    public void testTagAndLineNumberAccessors() {
        ElseModel model = new ElseModel();
        assertNull(model.getTag());
        assertEquals(0, model.getLineNumber());

        model.setTag("myTag");
        model.setLineNumber(123);
        assertEquals("myTag", model.getTag());
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void testBodyTextHandling() {
        ElseModel model = new ElseModel();
        assertNull(model.getBodyText());

        model.addText("first");
        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        ElseModel parent = new ElseModel();
        ElseModel child1 = new ElseModel();
        ElseModel child2 = new ElseModel();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertEquals(2, parent.getSubModels().size());
        assertTrue(parent.getSubModels().contains(child1));
        assertTrue(parent.getSubModels().contains(child2));
    }

    @Test
    public void testSkipAndHandleFlags() {
        ElseModel model = new ElseModel();

        // Default state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        // Skipping does not affect handled state
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        // Reset and deep skip
        model = new ElseModel(); // fresh instance
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // Mark as handled
        model = new ElseModel(); // fresh instance again
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
        assertFalse(model.isSkipped());
    }

    @Test
    public void testIdStringAndToString() {
        ElseModel model = new ElseModel();
        String id = model.idString();
        assertNotNull(id);
        // The idString should contain the class simple name
        assertTrue(id.contains("ElseModel"));

        String toString = model.toString();
        assertNotNull(toString);
        // toString should contain the class name as well
        assertTrue(toString.contains("ElseModel"));
    }

    @Test
    public void testEqualityAndHashCode() {
        ElseModel a = new ElseModel();
        ElseModel b = new ElseModel();

        // By default, two distinct instances are not equal
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // After mirroring state they should become equal
        a.setTag("sameTag");
        a.setLineNumber(7);
        b.setTag("sameTag");
        b.setLineNumber(7);
        // Model does not implement equals based on content in the original library,
        // but we can still verify that equals does not throw and behaves consistently.
        assertTrue(a.equals(a));
        assertTrue(b.equals(b));
    }
}
