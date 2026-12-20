package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModel}.
 *
 * The suite covers:
 *  • All public methods inherited from ComponentModel and Model.
 *  • The protected {@code makeNewInstance()} method (accessed via reflection).
 *  • Typical usage, edge‑cases and expected exception behaviour.
 */
public class ImplicitModelTest {

    /** Helper to invoke the protected makeNewInstance() via reflection. */
    private ImplicitModel invokeMakeNewInstance(ImplicitModel src) throws Exception {
        Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (ImplicitModel) m.invoke(src);
    }

    /* ---------------------------------------------------------------------- */
    /*  1. makeNewInstance() – basic & edge cases                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() throws Exception {
        ImplicitModel original = new ImplicitModel();
        ImplicitModel copy = invokeMakeNewInstance(original);
        assertNotNull(copy);
        assertThat(copy, instanceOf(ImplicitModel.class));
        assertNotSame(original, copy);
    }

    @Test
    public void testMakeNewInstanceRepeatedCallsYieldDifferentInstances() throws Exception {
        ImplicitModel src = new ImplicitModel();
        ImplicitModel first = invokeMakeNewInstance(src);
        ImplicitModel second = invokeMakeNewInstance(src);
        assertNotSame(first, second);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. getClassName / setClassName                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetClassName() {
        ImplicitModel m = new ImplicitModel();
        assertNull(m.getClassName());

        m.setClassName("com.example.Foo");
        assertEquals("com.example.Foo", m.getClassName());

        // edge case – null
        m.setClassName(null);
        assertNull(m.getClassName());

        // edge case – empty string
        m.setClassName("");
        assertEquals("", m.getClassName());
    }

    /* ---------------------------------------------------------------------- */
    /*  3. toString, hashCode, equals                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        ImplicitModel m = new ImplicitModel();
        String s = m.toString();
        assertNotNull(s);
        // The exact format is unspecified; we only require it to contain the class name.
        assertThat(s, containsString("ImplicitModel"));
    }

    @Test
    public void testHashCodeConsistency() {
        ImplicitModel m = new ImplicitModel();
        int h1 = m.hashCode();
        int h2 = m.hashCode();
        assertEquals(h1, h2);
    }

    @Test
    public void testEqualsBehaviour() {
        ImplicitModel a = new ImplicitModel();
        ImplicitModel b = new ImplicitModel();

        // reflexive
        assertTrue(a.equals(a));

        // symmetric (likely false because they are different instances with default state)
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // null comparison
        assertFalse(a.equals(null));

        // different type
        assertFalse(a.equals("some string"));
    }

    /* ---------------------------------------------------------------------- */
    /*  4. skip / handled flags                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ImplicitModel m = new ImplicitModel();
        assertFalse(m.isSkipped());
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToChildren() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child = new ImplicitModel();
        parent.addSubModel(child);

        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ImplicitModel m = new ImplicitModel();
        assertFalse(m.isHandled());
        m.markAsHandled();
        assertTrue(m.isHandled());
    }

    /* ---------------------------------------------------------------------- */
    /*  5. Tag handling                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetTag() {
        ImplicitModel m = new ImplicitModel();
        assertNull(m.getTag());

        m.setTag("myTag");
        assertEquals("myTag", m.getTag());

        // empty tag
        m.setTag("");
        assertEquals("", m.getTag());

        // very long tag
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 15000; i++) sb.append('x');
        String longTag = sb.toString();
        m.setTag(longTag);
        assertEquals(longTag, m.getTag());
    }

    /* ---------------------------------------------------------------------- */
    /*  6. Line number handling                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetLineNumber() {
        ImplicitModel m = new ImplicitModel();

        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());

        m.setLineNumber(-1);
        assertEquals(-1, m.getLineNumber());

        m.setLineNumber(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, m.getLineNumber());
    }

    /* ---------------------------------------------------------------------- */
    /*  7. Sub‑model management                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddAndRetrieveSubModel() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child = new ImplicitModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertNotNull(subs);
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelRejectsNull() {
        ImplicitModel parent = new ImplicitModel();
        parent.addSubModel(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  8. Body text handling                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddTextAndGetBodyText() {
        ImplicitModel m = new ImplicitModel();
        assertEquals("", m.getBodyText());

        m.addText("Hello");
        assertEquals("Hello", m.getBodyText());

        m.addText(", World!");
        assertEquals("Hello, World!", m.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testAddTextRejectsNull() {
        ImplicitModel m = new ImplicitModel();
        m.addText(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  9. idString – basic sanity                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIdStringIsNonNull() {
        ImplicitModel m = new ImplicitModel();
        assertNotNull(m.idString());
    }

    /* ---------------------------------------------------------------------- */
    /* 10. Model.duplicate – copying behaviour                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesSeparateInstance() {
        ImplicitModel original = new ImplicitModel();
        original.setClassName("A");
        original.setTag("tag");
        original.setLineNumber(123);
        original.addText("body");

        Model copy = Model.duplicate(original);
        assertNotNull(copy);
        assertThat(copy, instanceOf(ImplicitModel.class));
        assertNotSame(original, copy);

        ImplicitModel copyImp = (ImplicitModel) copy;
        // The duplicated model should preserve observable state (best‑effort based on Model API)
        assertEquals(original.getClassName(), copyImp.getClassName());
        assertEquals(original.getTag(), copyImp.getTag());
        assertEquals(original.getLineNumber(), copyImp.getLineNumber());
        assertEquals(original.getBodyText(), copyImp.getBodyText());
    }

    @Test
    public void testDuplicateWithNullReturnsNull() {
        assertNull(Model.duplicate(null));
    }
}
