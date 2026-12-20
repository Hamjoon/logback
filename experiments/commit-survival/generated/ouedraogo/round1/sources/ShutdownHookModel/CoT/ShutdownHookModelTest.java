package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit 4 test suite for {@link ShutdownHookModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>Basic functional checks</li>
 *   <li>Edge‑case and exception handling scenarios</li>
 * </ul>
 */
public class ShutdownHookModelTest {

    /* --------------------------------------------------------------------- */
    /* 1.  Public method signatures (inherited)                              */
    /* --------------------------------------------------------------------- */
    // From ComponentModel
    // protected ComponentModel makeNewInstance()
    // protected void mirror(Model that)
    // public String getClassName()
    // public void setClassName(String className)
    // public String toString()
    // public int hashCode()
    // public boolean equals(Object obj)

    // From Model
    // public static Model duplicate(Model that)
    // protected Model makeNewInstance()
    // protected void mirror(Model that)
    // public void markAsSkipped()
    // public void deepMarkAsSkipped()
    // public boolean isSkipped()
    // public boolean isUnhandled()
    // public boolean isHandled()
    // public void markAsHandled()
    // public String getTag()
    // public void setTag(String tag)
    // public int getLineNumber()
    // public void setLineNumber(int lineNumber)
    // public List<Model> getSubModels()
    // public void addSubModel(Model m)
    // public String getBodyText()
    // public void addText(String bodytext)
    // public String idString()

    /* --------------------------------------------------------------------- */
    /* 2.  Basic functionality tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        ShutdownHookModel original = new ShutdownHookModel();
        ComponentModel newInstance = original.makeNewInstance();
        assertNotNull(newInstance);
        assertNotSame(original, newInstance);
        assertTrue(newInstance instanceof ShutdownHookModel);
    }

    @Test
    public void testSetAndGetClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        String className = "com.example.MyShutdownHook";
        model.setClassName(className);
        assertEquals(className, model.getClassName());
    }

    @Test
    public void testSetClassNameToNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    @Test
    public void testToStringIsNeverNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertNotNull(model.toString());
    }

    @Test
    public void testEqualsReflexiveAndNotEqualToOtherTypes() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertTrue(model.equals(model));               // reflexive
        assertFalse(model.equals(null));               // null comparison
        assertFalse(model.equals("some string"));      // different type
    }

    @Test
    public void testHashCodeConsistency() {
        ShutdownHookModel model = new ShutdownHookModel();
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse(model.isSkipped());
        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSelf() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse(model.isSkipped());
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertFalse(model.isHandled());
        model.markAsHandled();
        assertTrue(model.isHandled());
    }

    @Test
    public void testTagSetAndGet() {
        ShutdownHookModel model = new ShutdownHookModel();
        String tag = "shutdownHookTag";
        model.setTag(tag);
        assertEquals(tag, model.getTag());
    }

    @Test
    public void testTagSetToNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testLineNumberSetAndGet() {
        ShutdownHookModel model = new ShutdownHookModel();
        int line = 123;
        model.setLineNumber(line);
        assertEquals(line, model.getLineNumber());
    }

    @Test
    public void testAddSubModelAndRetrieve() {
        ShutdownHookModel parent = new ShutdownHookModel();
        ShutdownHookModel child = new ShutdownHookModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertNotNull(subs);
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test
    public void testAddTextAndGetBodyText() {
        ShutdownHookModel model = new ShutdownHookModel();
        String text = "some body text";
        model.addText(text);
        assertEquals(text, model.getBodyText());
    }

    @Test
    public void testDuplicateCreatesNewInstance() {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("original");
        Model copy = Model.duplicate(original);
        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof ShutdownHookModel);
        // The duplicate should preserve the class name (implementation dependent)
        assertEquals(original.getClassName(), ((ShutdownHookModel) copy).getClassName());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case & exception handling tests                              */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAddSubModelWithNullThrowsException() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.addSubModel(null); // Expected to throw NPE according to typical contract
    }

    @Test(expected = NullPointerException.class)
    public void testAddTextWithNullThrowsException() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.addText(null); // Expected to throw NPE according to typical contract
    }

    @Test
    public void testEqualsWithDifferentClassName() {
        ShutdownHookModel a = new ShutdownHookModel();
        ShutdownHookModel b = new ShutdownHookModel();
        a.setClassName("A");
        b.setClassName("B");
        // Equality semantics are not defined; we only assert that they are *not* the same object
        assertFalse(a.equals(b));
    }

    @Test
    public void testIsUnhandledAndIsHandledMutualExclusivity() {
        ShutdownHookModel model = new ShutdownHookModel();
        // By default a new model is neither handled nor unhandled (implementation dependent)
        // After marking as handled, isHandled should be true and isUnhandled should be false
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testIdStringIsNotNullAndContainsClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName("MyHook");
        String id = model.idString();
        assertNotNull(id);
        assertThat(id, containsString("MyHook"));
    }
}
