package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Unit tests for {@link ImplicitModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>Basic functionality (getters / setters, collection handling, flags)</li>
 *   <li>Edge‑case scenarios such as null values and duplicate handling</li>
 *   <li>Equality, hashCode and toString contracts</li>
 * </ul>
 */
public class ImplicitModelTest {

    /* -------------------------------------------------
     *  Helper to create a fresh ImplicitModel instance
     * ------------------------------------------------- */
    private ImplicitModel newModel() {
        return new ImplicitModel();
    }

    /* -------------------------------------------------
     *  1. makeNewInstance (protected) – basic test
     * ------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesNewImplicitModel() {
        ImplicitModel original = newModel();
        ImplicitModel copy = original.makeNewInstance(); // protected – same package access
        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof ImplicitModel);
    }

    /* -------------------------------------------------
     *  2. getClassName / setClassName
     * ------------------------------------------------- */
    @Test
    public void testClassNameGetterSetter() {
        ImplicitModel m = newModel();
        assertNull(m.getClassName());

        String className = "ch.qos.logback.core.model.ImplicitModel";
        m.setClassName(className);
        assertEquals(className, m.getClassName());

        // edge case – setting null should be allowed (behaviour defined by ComponentModel)
        m.setClassName(null);
        assertNull(m.getClassName());
    }

    /* -------------------------------------------------
     *  3. getTag / setTag
     * ------------------------------------------------- */
    @Test
    public void testTagGetterSetter() {
        ImplicitModel m = newModel();
        assertNull(m.getTag());

        String tag = "implicit";
        m.setTag(tag);
        assertEquals(tag, m.getTag());

        // edge case – null tag
        m.setTag(null);
        assertNull(m.getTag());
    }

    /* -------------------------------------------------
     *  4. getLineNumber / setLineNumber
     * ------------------------------------------------- */
    @Test
    public void testLineNumberGetterSetter() {
        ImplicitModel m = newModel();
        // default line number is 0 (as per Model implementation)
        assertEquals(0, m.getLineNumber());

        int line = 42;
        m.setLineNumber(line);
        assertEquals(line, m.getLineNumber());

        // edge case – negative line number (Model does not forbid it)
        m.setLineNumber(-1);
        assertEquals(-1, m.getLineNumber());
    }

    /* -------------------------------------------------
     *  5. Sub‑model handling (addSubModel / getSubModels)
     * ------------------------------------------------- */
    @Test
    public void testAddAndRetrieveSubModels() {
        ImplicitModel parent = newModel();
        ImplicitModel child1 = newModel();
        ImplicitModel child2 = newModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelNullThrowsException() {
        ImplicitModel parent = newModel();
        // According to Model.addSubModel contract a null argument should NPE
        parent.addSubModel(null);
    }

    /* -------------------------------------------------
     *  6. Text handling (addText / getBodyText)
     * ------------------------------------------------- */
    @Test
    public void testAddTextAndGetBodyText() {
        ImplicitModel m = newModel();
        assertEquals("", m.getBodyText());

        String txt1 = "Hello";
        String txt2 = " World";

        m.addText(txt1);
        m.addText(txt2);

        assertEquals(txt1 + txt2, m.getBodyText());
    }

    /* -------------------------------------------------
     *  7. Skip/Handled flags
     * ------------------------------------------------- */
    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ImplicitModel m = newModel();
        assertFalse(m.isSkipped());

        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ImplicitModel m = newModel();
        assertFalse(m.isHandled());

        m.markAsHandled();
        assertTrue(m.isHandled());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToChildren() {
        ImplicitModel parent = newModel();
        ImplicitModel child = newModel();
        parent.addSubModel(child);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testIsUnhandledInitially() {
        ImplicitModel m = newModel();
        // A newly created model is neither handled nor skipped => unhandled == true
        assertTrue(m.isUnhandled());
    }

    /* -------------------------------------------------
     *  8. duplicate (static) – normal and null cases
     * ------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ImplicitModel original = newModel();
        original.setClassName("A");
        original.setTag("tag");
        original.setLineNumber(7);
        original.addText("text");

        Model copy = Model.duplicate(original);
        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof ImplicitModel);

        ImplicitModel dup = (ImplicitModel) copy;
        // All visible properties should be equal
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());
        // Sub‑models list should be equal (both empty in this case)
        assertEquals(original.getSubModels().size(), dup.getSubModels().size());
    }

    @Test
    public void testDuplicateNullReturnsNull() {
        // The contract of Model.duplicate for a null argument is to return null.
        assertNull(Model.duplicate(null));
    }

    /* -------------------------------------------------
     *  9. equals / hashCode contract
     * ------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        ImplicitModel a = newModel();
        ImplicitModel b = newModel();

        // same default state => equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a property – they should no longer be equal
        a.setClassName("different");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // b gets the same property – equality restored
        b.setClassName("different");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // comparison with different type
        assertNotEquals(a, "some string");
        assertNotEquals(a, null);
    }

    /* -------------------------------------------------
     * 10. toString – should never be null and contain class name
     * ------------------------------------------------- */
    @Test
    public void testToStringNotNullAndContainsClassName() {
        ImplicitModel m = newModel();
        String s = m.toString();
        assertNotNull(s);
        assertThat(s, containsString(ImplicitModel.class.getSimpleName()));
    }
}
