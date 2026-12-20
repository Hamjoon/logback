package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Unit tests for {@link EventEvaluatorModel}.
 *
 * The tests cover:
 *   • basic getters/setters inherited from the super‑classes,
 *   • the protected {@code makeNewInstance()} method (via reflection),
 *   • collection handling (sub‑models),
 *   • skip/handle flags,
 *   • duplication, equality and hash‑code contracts,
 *   • edge‑case inputs such as {@code null}, empty strings, negative numbers,
 *   • exception behaviour for illegal arguments.
 */
public class EventEvaluatorModelTest {

    /* --------------------------------------------------------------------- */
    /* Helper to invoke the protected makeNewInstance() method                */
    private EventEvaluatorModel invokeMakeNewInstance(EventEvaluatorModel src) throws Exception {
        Method m = NamedComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (EventEvaluatorModel) m.invoke(src);
    }

    /* --------------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesDifferentObject() throws Exception {
        EventEvaluatorModel original = new EventEvaluatorModel();
        EventEvaluatorModel copy = invokeMakeNewInstance(original);
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        assertTrue("Returned instance must be of type EventEvaluatorModel",
                copy instanceof EventEvaluatorModel);
    }

    @Test
    public void testSetGetName() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        m.setName("myEvaluator");
        assertEquals("myEvaluator", m.getName());

        // edge case: null name
        m.setName(null);
        assertNull(m.getName());
    }

    @Test
    public void testSetGetClassName() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        m.setClassName("com.example.MyEvaluator");
        assertEquals("com.example.MyEvaluator", m.getClassName());

        // edge case: empty string
        m.setClassName("");
        assertEquals("", m.getClassName());
    }

    @Test
    public void testSetGetTag() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        String longTag = new String(new char[10000]).replace('\0', 'a');
        m.setTag(longTag);
        assertEquals(longTag, m.getTag());
    }

    @Test
    public void testSetGetLineNumber() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());

        // edge case: negative line number
        m.setLineNumber(-5);
        assertEquals(-5, m.getLineNumber());
    }

    @Test
    public void testAddSubModelAndGetSubModels() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        Model child = new Model();   // Model has a public default ctor
        parent.addSubModel(child);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(1));
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelRejectsNull() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        parent.addSubModel(null);   // should throw NPE according to Model contract
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        assertFalse(m.isSkipped());
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        assertFalse(m.isHandled());
        m.markAsHandled();
        assertTrue(m.isHandled());
    }

    @Test
    public void testDeepMarkAsSkippedRecursivelyMarksChildren() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        Model child = new Model();
        parent.addSubModel(child);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testAddTextAndGetBodyText() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        m.addText("Hello ");
        m.addText("World");
        assertEquals("Hello World", m.getBodyText());
    }

    @Test
    public void testDuplicateCreatesSeparateInstance() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("orig");
        original.setClassName("origClass");

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof EventEvaluatorModel);
        EventEvaluatorModel copyEval = (EventEvaluatorModel) copy;

        // The duplicate should have the same logical state
        assertEquals(original.getName(), copyEval.getName());
        assertEquals(original.getClassName(), copyEval.getClassName());
    }

    @Test
    public void testDuplicateWithNullReturnsNull() {
        assertNull(Model.duplicate(null));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        EventEvaluatorModel a = new EventEvaluatorModel();
        a.setName("A");
        a.setClassName("ClassA");

        EventEvaluatorModel b = new EventEvaluatorModel();
        b.setName("A");
        b.setClassName("ClassA");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Consistent hashCode for equal objects
        assertEquals(a.hashCode(), b.hashCode());

        // Different object
        EventEvaluatorModel c = new EventEvaluatorModel();
        c.setName("C");
        assertFalse(a.equals(c));

        // Comparison with unrelated type
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testToStringContainsClassName() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        String s = m.toString();
        assertNotNull(s);
        assertThat(s, containsString(EventEvaluatorModel.class.getSimpleName()));
    }
}
