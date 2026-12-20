package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public (and protected) methods inherited from {@code NamedComponentModel},
 *       {@code ComponentModel} and {@code Model}.</li>
 *   <li>Basic functionality (typical use cases).</li>
 *   <li>Edge‑case handling such as {@code null} values, empty strings and
 *       negative line numbers.</li>
 *   <li>Exception scenarios (e.g. {@code NullPointerException} from {@code Model.duplicate}).</li>
 * </ul>
 */
public class EventEvaluatorModelTest {

    /** Helper to create a fresh instance for each test. */
    private EventEvaluatorModel fresh() {
        return new EventEvaluatorModel();
    }

    // ------------------------------------------------------------------------
    // 1. Tests for the overridden protected makeNewInstance()
    // ------------------------------------------------------------------------
    @Test
    public void testMakeNewInstanceCreatesNewObject() throws Exception {
        EventEvaluatorModel original = fresh();
        // use reflection to invoke the protected method
        java.lang.reflect.Method m = NamedComponentModel.class
                .getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object result = m.invoke(original);
        assertNotNull(result);
        assertTrue(result instanceof EventEvaluatorModel);
        assertNotSame(original, result);
    }

    // ------------------------------------------------------------------------
    // 2. Tests for INamedModel contract (getName / setName)
    // ------------------------------------------------------------------------
    @Test
    public void testNamePropertyTypical() {
        EventEvaluatorModel model = fresh();
        model.setName("myEvaluator");
        assertEquals("myEvaluator", model.getName());
    }

    @Test
    public void testNamePropertyNull() {
        EventEvaluatorModel model = fresh();
        model.setName(null);
        assertNull(model.getName());
    }

    @Test
    public void testNamePropertyEmptyString() {
        EventEvaluatorModel model = fresh();
        model.setName("");
        assertEquals("", model.getName());
    }

    // ------------------------------------------------------------------------
    // 3. Tests for ComponentModel properties (className, tag, lineNumber)
    // ------------------------------------------------------------------------
    @Test
    public void testClassNameProperty() {
        EventEvaluatorModel model = fresh();
        model.setClassName("ch.qos.logback.core.model.EventEvaluatorModel");
        assertEquals("ch.qos.logback.core.model.EventEvaluatorModel", model.getClassName());
    }

    @Test
    public void testTagProperty() {
        EventEvaluatorModel model = fresh();
        model.setTag("evaluatorTag");
        assertEquals("evaluatorTag", model.getTag());
    }

    @Test
    public void testTagPropertyNull() {
        EventEvaluatorModel model = fresh();
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testLineNumberPropertyTypical() {
        EventEvaluatorModel model = fresh();
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void testLineNumberPropertyNegative() {
        EventEvaluatorModel model = fresh();
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    // ------------------------------------------------------------------------
    // 4. Tests for sub‑model handling (addSubModel / getSubModels)
    // ------------------------------------------------------------------------
    @Test
    public void testAddAndRetrieveSubModel() {
        EventEvaluatorModel parent = fresh();
        Model child = new Model(); // concrete Model instance
        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(1));
        assertSame(child, subs.get(0));
    }

    @Test
    public void testAddSubModelNullIsAllowed() {
        EventEvaluatorModel parent = fresh();
        parent.addSubModel(null);
        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(1));
        assertNull(subs.get(0));
    }

    // ------------------------------------------------------------------------
    // 5. Tests for skip / handled flags
    // ------------------------------------------------------------------------
    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        EventEvaluatorModel model = fresh();
        assertFalse(model.isSkipped());
        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagates() {
        EventEvaluatorModel parent = fresh();
        Model child1 = new Model();
        Model child2 = new Model();
        parent.addSubModel(child1);
        parent.addSubModel(child2);
        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        EventEvaluatorModel model = fresh();
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled()); // default is false for both

        model.markAsHandled();
        assertTrue(model.isHandled());
        // isUnhandled is defined as !isHandled()
        assertFalse(model.isUnhandled());
    }

    // ------------------------------------------------------------------------
    // 6. Tests for Model.duplicate static method
    // ------------------------------------------------------------------------
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        EventEvaluatorModel original = fresh();
        original.setName("dup");
        original.setClassName("class");
        original.setTag("tag");
        original.setLineNumber(42);
        Model copy = Model.duplicate(original);

        assertNotSame(original, copy);
        assertEquals(original.getName(), ((EventEvaluatorModel) copy).getName());
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        // the duplicated object should be equal according to equals()
        assertEquals(original, copy);
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsNPE() {
        Model.duplicate(null);
    }

    // ------------------------------------------------------------------------
    // 7. Tests for equals() and hashCode()
    // ------------------------------------------------------------------------
    @Test
    public void testEqualsAndHashCodePositive() {
        EventEvaluatorModel a = fresh();
        a.setName("same");
        a.setClassName("sameClass");
        a.setTag("sameTag");
        a.setLineNumber(7);

        EventEvaluatorModel b = fresh();
        b.setName("same");
        b.setClassName("sameClass");
        b.setTag("sameTag");
        b.setLineNumber(7);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsNegativeDifferentName() {
        EventEvaluatorModel a = fresh();
        a.setName("a");
        EventEvaluatorModel b = fresh();
        b.setName("b");
        assertNotEquals(a, b);
    }

    @Test
    public void testEqualsWithDifferentClass() {
        EventEvaluatorModel a = fresh();
        ComponentModel other = new ComponentModel();
        assertNotEquals(a, other);
    }

    // ------------------------------------------------------------------------
    // 8. Tests for toString() – ensure it does not throw and contains class name
    // ------------------------------------------------------------------------
    @Test
    public void testToStringContainsClassName() {
        EventEvaluatorModel model = fresh();
        String s = model.toString();
        assertNotNull(s);
        assertThat(s, containsString(EventEvaluatorModel.class.getSimpleName()));
    }
}
