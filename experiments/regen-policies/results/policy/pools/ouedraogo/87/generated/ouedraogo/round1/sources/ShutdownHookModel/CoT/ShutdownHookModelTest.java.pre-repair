package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Unit tests for {@link ShutdownHookModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>Edge‑case handling such as {@code null} arguments and empty collections</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()} method via a test‑helper subclass</li>
 * </ul>
 */
public class ShutdownHookModelTest {

    /** Helper subclass that exposes the protected {@code makeNewInstance()} method. */
    private static class TestableShutdownHookModel extends ShutdownHookModel {
        @Override
        public ShutdownHookModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  List of public methods (inherited)                                 */
    /* ---------------------------------------------------------------------- */
    // ComponentModel
    //   public String getClassName()
    //   public void setClassName(String className)
    //   public String toString()
    //   public int hashCode()
    //   public boolean equals(Object obj)
    //
    // Model (static)
    //   public static Model duplicate(Model that)
    //
    // Model (instance)
    //   public void markAsSkipped()
    //   public void deepMarkAsSkipped()
    //   public boolean isSkipped()
    //   public boolean isUnhandled()
    //   public boolean isHandled()
    //   public void markAsHandled()
    //   public String getTag()
    //   public void setTag(String tag)
    //   public int getLineNumber()
    //   public void setLineNumber(int lineNumber)
    //   public java.util.List<Model> getSubModels()
    //   public void addSubModel(Model m)
    //   public String getBodyText()
    //   public void addText(String bodytext)
    //   public String idString()

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testClassNameGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertNull("Initial class name should be null", model.getClassName());

        String name = "my.shutdown.Hook";
        model.setClassName(name);
        assertEquals(name, model.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertNull("Initial tag should be null", model.getTag());

        String tag = "shutdownTag";
        model.setTag(tag);
        assertEquals(tag, model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertEquals(0, model.getLineNumber()); // default int value

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());
    }

    @Test
    public void testAddAndRetrieveSubModels() {
        ShutdownHookModel parent = new ShutdownHookModel();
        assertTrue("Initially sub‑model list should be empty", parent.getSubModels().isEmpty());

        ShutdownHookModel child1 = new ShutdownHookModel();
        ShutdownHookModel child2 = new ShutdownHookModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    @Test
    public void testAddTextAndGetBodyText() {
        ShutdownHookModel model = new ShutdownHookModel();
        assertEquals("", model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText("second");
        // According to Model implementation, text is concatenated.
        assertEquals("firstsecond", model.getBodyText());
    }

    @Test
    public void testSkipFlags() {
        ShutdownHookModel model = new ShutdownHookModel();

        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // markAsHandled should flip handled state
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        ShutdownHookModel parent = new ShutdownHookModel();
        ShutdownHookModel child = new ShutdownHookModel();

        parent.addSubModel(child);
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ShutdownHookModel original = new ShutdownHookModel();
        original.setClassName("original");
        original.setTag("tag");
        original.setLineNumber(5);
        original.addText("text");

        Model copy = Model.duplicate(original);
        assertNotSame("duplicate should return a new instance", original, copy);
        assertTrue("duplicate should be equal according to equals()", original.equals(copy));
        // Changing the copy must not affect the original
        ((ShutdownHookModel) copy).setClassName("changed");
        assertNotEquals(original.getClassName(), ((ShutdownHookModel) copy).getClassName());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        ShutdownHookModel a = new ShutdownHookModel();
        a.setClassName("A");
        ShutdownHookModel b = new ShutdownHookModel();
        b.setClassName("A");
        ShutdownHookModel c = new ShutdownHookModel();
        c.setClassName("C");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertNotEquals(a.hashCode(), c.hashCode());

        assertFalse(a.equals(null));
        assertFalse(a.equals("someString"));
    }

    @Test
    public void testToStringIsNotNullAndContainsClassName() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName("TestHook");
        String str = model.toString();
        assertNotNull(str);
        assertThat(str, containsString("TestHook"));
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Edge‑case and exception handling tests                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetClassNameWithNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    @Test
    public void testSetTagWithNull() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testAddSubModelWithNullShouldThrowNPE() {
        ShutdownHookModel model = new ShutdownHookModel();
        try {
            model.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testAddTextWithNullShouldTreatAsEmptyString() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.addText(null);
        // According to typical Model implementation, null is ignored – body stays empty.
        assertEquals("", model.getBodyText());
    }

    @Test
    public void testDuplicateWithNullArgumentThrowsNPE() {
        try {
            Model.duplicate(null);
            fail("Model.duplicate(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableShutdownHookModel model = new TestableShutdownHookModel();
        ShutdownHookModel newInstance = model.makeNewInstance();

        assertNotNull(newInstance);
        assertNotSame(model, newInstance);
        assertTrue(newInstance instanceof ShutdownHookModel);
    }

    @Test
    public void testIdStringContainsClassNameAndHashCode() {
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName("MyHook");
        String id = model.idString();

        assertNotNull(id);
        assertThat(id, both(containsString("MyHook")).and(containsString(Integer.toHexString(System.identityHashCode(model)))));
    }
}
