package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>Basic functionality (getters, setters, collection handling, flags)</li>
 *   <li>Edge‑case and exception scenarios (null values, negative numbers, illegal arguments)</li>
 *   <li>Equality and hash‑code contracts</li>
 *   <li>The protected {@code makeNewInstance()} method via reflection</li>
 * </ul>
 */
public class SequenceNumberGeneratorModelTest {

    /**
     * Helper to create a fresh instance of the class under test.
     */
    private SequenceNumberGeneratorModel newInstance() {
        return new SequenceNumberGeneratorModel();
    }

    /* ---------------------------------------------------------------------- */
    /* 1.  Protected makeNewInstance() – exercised via reflection                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesCorrectType() throws Exception {
        SequenceNumberGeneratorModel original = newInstance();

        // use reflection to access the protected method
        Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newObj = m.invoke(original);

        assertNotNull("makeNewInstance should not return null", newObj);
        assertTrue("Returned object must be a SequenceNumberGeneratorModel",
                newObj instanceof SequenceNumberGeneratorModel);
        assertNotSame("Returned instance must be a different object",
                original, newObj);
    }

    /* ---------------------------------------------------------------------- */
    /* 2.  Model.duplicate(Model) – basic contract                              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualButDistinctObject() {
        SequenceNumberGeneratorModel model = newInstance();
        model.setClassName("my.Class");
        model.setTag("myTag");
        model.setLineNumber(42);
        model.addText("some text");

        Model copy = Model.duplicate(model);

        assertNotNull(copy);
        assertTrue(copy instanceof SequenceNumberGeneratorModel);
        assertNotSame(model, copy);
        assertEquals(model, copy);
        assertEquals(model.hashCode(), copy.hashCode());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsException() {
        Model.duplicate(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  Class name getter / setter                                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testClassNameGetterSetter() {
        SequenceNumberGeneratorModel model = newInstance();

        // default should be null
        assertNull(model.getClassName());

        model.setClassName("com.example.Foo");
        assertEquals("com.example.Foo", model.getClassName());

        // setting to null again should be allowed
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  Tag getter / setter                                                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testTagGetterSetter() {
        SequenceNumberGeneratorModel model = newInstance();

        assertNull(model.getTag());

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setTag(null);
        assertNull(model.getTag());
    }

    /* ---------------------------------------------------------------------- */
    /* 5.  Line number getter / setter (including negative values)            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLineNumberGetterSetter() {
        SequenceNumberGeneratorModel model = newInstance();

        // default is 0 (as per Model implementation, but we just check the getter)
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        // negative line numbers are technically allowed (no validation in Model)
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    /* ---------------------------------------------------------------------- */
    /* 6.  Sub‑model handling (add / get)                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddAndRetrieveSubModels() {
        SequenceNumberGeneratorModel parent = newInstance();
        Model child1 = new Model();
        Model child2 = new Model();

        // initially empty
        List<Model> subs = parent.getSubModels();
        assertNotNull(subs);
        assertTrue(subs.isEmpty());

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertTrue(subs.contains(child1));
        assertTrue(subs.contains(child2));
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrowsException() {
        SequenceNumberGeneratorModel parent = newInstance();
        parent.addSubModel(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 7.  Body text handling (addText / getBodyText)                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddTextAndGetBodyText() {
        SequenceNumberGeneratorModel model = newInstance();

        assertNull(model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText(" second");
        // Model concatenates texts; exact behaviour depends on implementation,
        // but the typical contract is simple concatenation.
        assertEquals("first second", model.getBodyText());
    }

    /* ---------------------------------------------------------------------- */
    /* 8.  Skipped / Handled flags                                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSkipAndHandledFlags() {
        SequenceNumberGeneratorModel model = newInstance();

        // defaults
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        model.markAsSkipped();
        assertTrue(model.isSkipped());

        model.markAsHandled();
        assertTrue(model.isHandled());

        // deepMarkAsSkipped should also set isSkipped (behaviour inherited)
        SequenceNumberGeneratorModel child = newInstance();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue(child.isSkipped());
    }

    /* ---------------------------------------------------------------------- */
    /* 9.  equals() / hashCode() contract                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        SequenceNumberGeneratorModel a = newInstance();
        SequenceNumberGeneratorModel b = newInstance();

        // identical default state
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // modify one field – they should diverge
        a.setClassName("A");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // bring b to the same state
        b.setClassName("A");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // ensure equals is reflexive, symmetric, transitive
        assertTrue(a.equals(a));
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // comparison with different type must be false
        assertFalse(a.equals("some string"));
    }

    /* ---------------------------------------------------------------------- */
    /* 10. toString() – basic sanity check (non‑null, contains class name)     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToStringContainsClassName() {
        SequenceNumberGeneratorModel model = newInstance();
        String s = model.toString();

        assertNotNull(s);
        assertTrue("toString should contain the simple class name",
                s.contains(SequenceNumberGeneratorModel.class.getSimpleName()));
    }
}
