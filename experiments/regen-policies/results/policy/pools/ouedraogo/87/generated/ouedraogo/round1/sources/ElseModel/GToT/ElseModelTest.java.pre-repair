package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElseModel}.
 *
 * <p>The test class covers:
 * <ul>
 *   <li>All public methods inherited from {@link Model}</li>
 *   <li>Behaviour of the protected {@code makeNewInstance}</code> method via reflection</li>
 *   <li>Typical usage, edge‑case values and expected exception scenarios</li>
 * </ul>
 */
public class ElseModelTest {

    /**
     * Helper to create a fresh ElseModel instance.
     */
    private ElseModel newElseModel() {
        return new ElseModel();
    }

    /* -------------------------------------------------------------
     *  Public methods inherited from Model – basic “happy path” tests
     * ------------------------------------------------------------- */

    @Test
    public void testTagGetterSetter() {
        ElseModel model = newElseModel();
        assertNull("Tag should be null initially", model.getTag());

        String tag = "else-tag";
        model.setTag(tag);
        assertEquals(tag, model.getTag());

        // Edge case – setting null should clear the tag
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ElseModel model = newElseModel();
        assertEquals(0, model.getLineNumber()); // default int value

        int line = 123;
        model.setLineNumber(line);
        assertEquals(line, model.getLineNumber());

        // Edge case – negative line numbers (Model does not forbid them)
        int negative = -5;
        model.setLineNumber(negative);
        assertEquals(negative, model.getLineNumber());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ElseModel model = newElseModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedRecursively() {
        ElseModel parent = newElseModel();
        ElseModel child = newElseModel();
        parent.addSubModel(child);

        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        ElseModel model = newElseModel();

        // By default a model is neither handled nor unhandled (implementation dependent)
        // We'll just verify the state changes after invoking the methods.
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled()); // assuming default is unhandled

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testAddSubModelAndGetSubModels() {
        ElseModel parent = newElseModel();
        ElseModel child = newElseModel();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(1));
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelWithNullThrowsException() {
        ElseModel model = newElseModel();
        // According to Model contract a null argument should cause NPE
        model.addSubModel(null);
    }

    @Test
    public void testAddTextAndGetBodyText() {
        ElseModel model = newElseModel();
        assertEquals("", model.getBodyText());

        String text1 = "first";
        String text2 = "second";
        model.addText(text1);
        model.addText(text2);

        assertEquals(text1 + text2, model.getBodyText());
    }

    @Test
    public void testIdStringIsStable() {
        ElseModel model = newElseModel();
        String id1 = model.idString();
        assertNotNull(id1);
        assertThat(id1, not(isEmptyOrNullString()));

        // Changing a property should change the idString (implementation dependent)
        model.setTag("myTag");
        String id2 = model.idString();
        assertNotEquals(id1, id2);
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        ElseModel a = newElseModel();
        ElseModel b = newElseModel();

        // Initially they are equal because they have the same default state
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        a.setTag("different");
        assertNotEquals(a, b);
    }

    @Test
    public void testToStringNotNull() {
        ElseModel model = newElseModel();
        assertNotNull(model.toString());
    }

    /* -------------------------------------------------------------
     *  Static utility method – duplicate()
     * ------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ElseModel original = newElseModel();
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("body");
        ElseModel sub = newElseModel();
        original.addSubModel(sub);

        Model copy = Model.duplicate(original);

        // The copy should be an ElseModel
        assertTrue(copy instanceof ElseModel);
        ElseModel copyElse = (ElseModel) copy;

        // Equality based on Model's equals implementation (should be true)
        assertEquals(original, copyElse);

        // But they must be distinct objects
        assertNotSame(original, copyElse);
        assertNotSame(original.getSubModels().get(0), copyElse.getSubModels().get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullArgumentThrowsException() {
        Model.duplicate(null);
    }

    /* -------------------------------------------------------------
     *  Protected makeNewInstance() – exercised via reflection
     * ------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesElseModel() throws Exception {
        ElseModel model = newElseModel();

        // Access the protected method via reflection
        java.lang.reflect.Method m = Model.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInstance = m.invoke(model);

        assertTrue(newInstance instanceof ElseModel);
        assertNotSame(model, newInstance);
    }

    /* -------------------------------------------------------------
     *  Additional edge‑case checks for getters/setters
     * ------------------------------------------------------------- */

    @Test
    public void testSetTagWithEmptyString() {
        ElseModel model = newElseModel();
        model.setTag("");
        assertEquals("", model.getTag());
    }

    @Test
    public void testSetLineNumberWithZero() {
        ElseModel model = newElseModel();
        model.setLineNumber(0);
        assertEquals(0, model.getLineNumber());
    }

    @Test
    public void testAddMultipleSubModelsOrderPreserved() {
        ElseModel parent = newElseModel();
        ElseModel child1 = new ElseModel();
        ElseModel child2 = new ElseModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, contains((Model) child1, (Model) child2));
    }
}
