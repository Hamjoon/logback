package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Unit tests for {@link EventEvaluatorModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link NamedComponentModel}, {@link ComponentModel} and {@link Model}.</li>
 *   <li>Behaviour of the protected {@code makeNewInstance} method (via reflection).</li>
 *   <li>Edge‑case handling such as {@code null} arguments and equality checks.</li>
 * </ul>
 */
public class EventEvaluatorModelTest {

    /* --------------------------------------------------------------------- *
     * Helper to access the protected makeNewInstance() method via reflection *
     * --------------------------------------------------------------------- */
    private EventEvaluatorModel invokeMakeNewInstance(EventEvaluatorModel instance) throws Exception {
        java.lang.reflect.Method m = NamedComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (EventEvaluatorModel) m.invoke(instance);
    }

    /* --------------------------------------------------------------------- *
     * Basic construction / inheritance tests                                 *
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndClass() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertNotNull(model);
        assertEquals(EventEvaluatorModel.class, model.getClass());
    }

    @Test
    public void testMakeNewInstanceCreatesCorrectType() throws Exception {
        EventEvaluatorModel original = new EventEvaluatorModel();
        EventEvaluatorModel copy = invokeMakeNewInstance(original);
        assertNotNull(copy);
        assertEquals(EventEvaluatorModel.class, copy.getClass());
        // The new instance should be distinct from the original
        assertNotSame(original, copy);
    }

    /* --------------------------------------------------------------------- *
     * INamedModel contract (getName / setName)                               *
     * --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("myEvaluator");
        assertEquals("myEvaluator", model.getName());
    }

    @Test
    public void testSetNameNull() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName(null);
        assertNull(model.getName());
    }

    @Test
    public void testSetNameEmptyString() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setName("");
        assertEquals("", model.getName());
    }

    /* --------------------------------------------------------------------- *
     * ComponentModel contract (className)                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetClassName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClassName("com.example.MyClass");
        assertEquals("com.example.MyClass", model.getClassName());
    }

    @Test
    public void testSetClassNameNull() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    /* --------------------------------------------------------------------- *
     * Model contract (tag, line number, body text, sub‑models)               *
     * --------------------------------------------------------------------- */

    @Test
    public void testTagHandling() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag("evaluatorTag");
        assertEquals("evaluatorTag", model.getTag());
    }

    @Test
    public void testTagNull() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testLineNumberHandling() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void testLineNumberNegative() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        model.addText("first part ");
        model.addText("second part");
        assertEquals("first part second part", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        EventEvaluatorModel child = new EventEvaluatorModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertNotNull(subs);
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test
    public void testAddSubModelNullIsAllowed() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        parent.addSubModel(null);
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertNull(subs.get(0));
    }

    /* --------------------------------------------------------------------- *
     * Skipping / handling flags                                              *
     * --------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertFalse(model.isSkipped());
        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        EventEvaluatorModel child = new EventEvaluatorModel();
        parent.addSubModel(child);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertFalse(model.isHandled());
        model.markAsHandled();
        assertTrue(model.isHandled());
        // According to Model contract, a handled model is no longer "unhandled"
        assertFalse(model.isUnhandled());
    }

    /* --------------------------------------------------------------------- *
     * Equality, hashCode and toString                                       *
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertTrue(model.equals(model));
    }

    @Test
    public void testEqualsDifferentType() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertFalse(model.equals("some string"));
    }

    @Test
    public void testEqualsNull() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        assertFalse(model.equals(null));
    }

    @Test
    public void testHashCodeConsistency() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testToStringContainsClassName() {
        EventEvaluatorModel model = new EventEvaluatorModel();
        String str = model.toString();
        assertNotNull(str);
        assertThat(str, containsString(EventEvaluatorModel.class.getSimpleName()));
    }

    /* --------------------------------------------------------------------- *
     * Static duplicate method edge‑case test                                 *
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsNPE() {
        Model.duplicate(null);
    }

    @Test
    public void testDuplicateCreatesEqualCopy() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("dupTest");
        original.setClassName("com.example.Dup");
        original.setTag("tag");
        original.setLineNumber(42);
        original.addText("body");

        Model copy = Model.duplicate(original);

        // The duplicate should be equal according to Model's equals implementation
        assertEquals(original, copy);
        // But it must be a distinct instance
        assertNotSame(original, copy);
    }

    /* --------------------------------------------------------------------- *
     * Additional edge case: equals after mutating fields                    *
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsAfterStateChange() {
        EventEvaluatorModel a = new EventEvaluatorModel();
        EventEvaluatorModel b = new EventEvaluatorModel();

        a.setName("same");
        b.setName("same");
        assertEquals(a, b);

        a.setLineNumber(1);
        assertNotEquals(a, b); // line number part of Model's equality
    }
}
