package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link EventEvaluatorModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@code NamedComponentModel},
 *       {@code ComponentModel} and {@code Model}.</li>
 *   <li>Basic functional verification (set / get, state flags, collections).</li>
 *   <li>Edge‑case handling such as null arguments, negative line numbers,
 *       duplicate handling and equality contracts.</li>
 *   <li>Protected {@code makeNewInstance()} via reflection.</li>
 * </ul>
 */
public class EventEvaluatorModelTest {

    /* ------------------------------------------------------------
     *  Helper to invoke the protected makeNewInstance() method.
     * ------------------------------------------------------------ */
    private EventEvaluatorModel invokeMakeNewInstance(EventEvaluatorModel src) throws Exception {
        Method m = EventEvaluatorModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (EventEvaluatorModel) m.invoke(src);
    }

    /* ------------------------------------------------------------
     *  1. Public API extraction (documented for reference)
     * ------------------------------------------------------------
     *  From NamedComponentModel:
     *      String getName()
     *      void setName(String name)
     *      String toString()
     *      int hashCode()
     *      boolean equals(Object obj)
     *
     *  From ComponentModel:
     *      String getClassName()
     *      void setClassName(String className)
     *
     *  From Model:
     *      static Model duplicate(Model that)
     *      void markAsSkipped()
     *      void deepMarkAsSkipped()
     *      boolean isSkipped()
     *      boolean isUnhandled()
     *      boolean isHandled()
     *      void markAsHandled()
     *      String getTag()
     *      void setTag(String tag)
     *      int getLineNumber()
     *      void setLineNumber(int lineNumber)
     *      List<Model> getSubModels()
     *      void addSubModel(Model m)
     *      String getBodyText()
     *      void addText(String bodytext)
     *      String idString()
     *
     *  Protected (but exercised via reflection):
     *      EventEvaluatorModel makeNewInstance()
     */

    /* ------------------------------------------------------------
     *  2. Basic functional tests for getters / setters
     * ------------------------------------------------------------ */
    @Test
    public void testNameGetterSetter() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        assertNull("Default name should be null", m.getName());

        m.setName("myEvaluator");
        assertEquals("myEvaluator", m.getName());

        // edge case – set null again
        m.setName(null);
        assertNull(m.getName());
    }

    @Test
    public void testClassNameGetterSetter() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        assertNull(m.getClassName());

        m.setClassName("ch.qos.logback.core.model.EventEvaluatorModel");
        assertEquals("ch.qos.logback.core.model.EventEvaluatorModel", m.getClassName());

        // edge case – null value
        m.setClassName(null);
        assertNull(m.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        assertNull(m.getTag());

        m.setTag("evaluatorTag");
        assertEquals("evaluatorTag", m.getTag());

        // edge case – empty string
        m.setTag("");
        assertEquals("", m.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        EventEvaluatorModel m = new EventEvaluatorModel();

        // default is 0 (as per Model implementation – we assume)
        assertEquals(0, m.getLineNumber());

        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());

        // edge case – negative line number (Model does not forbid it)
        m.setLineNumber(-5);
        assertEquals(-5, m.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        assertEquals("", m.getBodyText());

        m.addText("first");
        assertEquals("first", m.getBodyText());

        m.addText(" second");
        assertEquals("first second", m.getBodyText());
    }

    @Test
    public void testSubModelCollection() {
        EventEvaluatorModel parent = new EventEvaluatorModel();
        EventEvaluatorModel child = new EventEvaluatorModel();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));

        // edge case – adding null should throw NullPointerException (as per Model contract)
        try {
            parent.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* ------------------------------------------------------------
     *  3. State‑flag tests (skip / handled)
     * ------------------------------------------------------------ */
    @Test
    public void testSkipAndHandledFlags() {
        EventEvaluatorModel m = new EventEvaluatorModel();

        // initial state
        assertFalse(m.isSkipped());
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());

        // mark as skipped
        m.markAsSkipped();
        assertTrue(m.isSkipped());
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());

        // mark as handled (should not affect skipped flag)
        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isUnhandled());
    }

    @Test
    public void testDeepMarkAsSkippedPropagates() {
        EventEvaluatorModel root = new EventEvaluatorModel();
        EventEvaluatorModel child = new EventEvaluatorModel();
        EventEvaluatorModel grandChild = new EventEvaluatorModel();

        root.addSubModel(child);
        child.addSubModel(grandChild);

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    /* ------------------------------------------------------------
     *  4. Equality, hashCode and toString contracts
     * ------------------------------------------------------------ */
    @Test
    public void testEqualsAndHashCode() {
        EventEvaluatorModel a = new EventEvaluatorModel();
        EventEvaluatorModel b = new EventEvaluatorModel();

        // same default state → equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a property – they become different
        a.setName("A");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // make b identical
        b.setName("A");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // comparison with different class
        assertNotEquals(a, "some string");
    }

    @Test
    public void testToStringContainsClassNameAndName() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        m.setName("myEval");

        String s = m.toString();
        assertThat(s, containsString(EventEvaluatorModel.class.getSimpleName()));
        assertThat(s, containsString("myEval"));
    }

    /* ------------------------------------------------------------
     *  5. Duplicate static method edge cases
     * ------------------------------------------------------------ */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("orig");
        original.setClassName("class");
        original.setTag("tag");
        original.setLineNumber(123);
        original.addText("body");

        Model copy = Model.duplicate(original);

        // The duplicate should be equal in logical state but not the same object
        assertNotSame(original, copy);
        assertTrue(original.equals(copy));
        assertTrue(copy.equals(original));

        // Changing the copy must not affect the original
        if (copy instanceof EventEvaluatorModel) {
            EventEvaluatorModel copyEval = (EventEvaluatorModel) copy;
            copyEval.setName("changed");
            assertNotEquals(original.getName(), copyEval.getName());
        }
    }

    @Test
    public void testDuplicateWithNullReturnsNull() {
        assertNull("Duplicate of null should return null", Model.duplicate(null));
    }

    /* ------------------------------------------------------------
     *  6. Protected makeNewInstance() via reflection
     * ------------------------------------------------------------ */
    @Test
    public void testMakeNewInstanceCreatesFreshObject() throws Exception {
        EventEvaluatorModel src = new EventEvaluatorModel();
        src.setName("src");
        src.setClassName("srcClass");

        EventEvaluatorModel newInst = invokeMakeNewInstance(src);
        assertNotNull(newInst);
        assertNotSame(src, newInst);

        // New instance should have default (null) values, not copy the source state
        assertNull(newInst.getName());
        assertNull(newInst.getClassName());
    }

    /* ------------------------------------------------------------
     *  7. Additional edge‑case: large text handling
     * ------------------------------------------------------------ */
    @Test
    public void testAddLargeBodyText() {
        EventEvaluatorModel m = new EventEvaluatorModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        String largeText = sb.toString();

        m.addText(largeText);
        assertEquals(largeText, m.getBodyText());
    }
}
