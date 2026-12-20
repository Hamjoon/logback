package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElseModelTest {

    /*** 1. Public methods inherited from Model ***/

    @Test
    public void testDuplicateCreatesNewInstanceAndIsEqualButNotSame() {
        ElseModel original = new ElseModel();
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some text");

        Model copy = Model.duplicate(original);

        assertNotNull(copy);
        assertTrue(copy instanceof ElseModel);
        // The copy should be equal according to Model.equals contract
        assertEquals(original, copy);
        // But it must not be the same reference
        assertNotSame(original, copy);
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsException() {
        // According to typical duplicate implementations, passing null should NPE
        Model.duplicate(null);
    }

    @Test
    public void testTagGetterSetter() {
        ElseModel model = new ElseModel();
        assertNull(model.getTag());

        model.setTag("testTag");
        assertEquals("testTag", model.getTag());

        // Setting null should be allowed and result in null tag
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ElseModel model = new ElseModel();
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(100);
        assertEquals(100, model.getLineNumber());

        // Negative numbers are allowed (no validation in Model)
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    @Test
    public void testSubModelManagement() {
        ElseModel parent = new ElseModel();
        ElseModel child = new ElseModel();

        List<Model> subModels = parent.getSubModels();
        assertNotNull(subModels);
        assertTrue(subModels.isEmpty());

        parent.addSubModel(child);
        subModels = parent.getSubModels();
        assertEquals(1, subModels.size());
        assertSame(child, subModels.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrowsException() {
        ElseModel parent = new ElseModel();
        parent.addSubModel(null);
    }

    @Test
    public void testBodyTextAppending() {
        ElseModel model = new ElseModel();
        assertEquals("", model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ElseModel model = new ElseModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        ElseModel parent = new ElseModel();
        ElseModel child = new ElseModel();
        parent.addSubModel(child);

        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        ElseModel model = new ElseModel();

        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        model.markAsHandled();

        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testIdStringIsNonNullAndContainsClassName() {
        ElseModel model = new ElseModel();
        String id = model.idString();
        assertNotNull(id);
        assertThat(id, containsString("ElseModel"));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        ElseModel a = new ElseModel();
        ElseModel b = new ElseModel();

        // Reflexive
        assertEquals(a, a);
        // Symmetric
        assertEquals(a, b);
        assertEquals(b, a);
        // Consistent hashCode for equal objects
        assertEquals(a.hashCode(), b.hashCode());

        // Inequality with null and different class
        assertNotEquals(a, null);
        assertNotEquals(a, "some string");
    }

    @Test
    public void testToStringContainsClassName() {
        ElseModel model = new ElseModel();
        String str = model.toString();
        assertNotNull(str);
        assertThat(str, containsString("ElseModel"));
    }
}
