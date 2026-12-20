package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ThenModelTest {

    /**
     * Helper to create a fresh ThenModel instance.
     */
    private ThenModel newThenModel() {
        return new ThenModel();
    }

    /* ---------------------------------------------------------------------- */
    /*  List of public methods (inherited from Model) that are exercised below */
    /* ---------------------------------------------------------------------- */
    // static Model duplicate(Model that)
    // void markAsSkipped()
    // void deepMarkAsSkipped()
    // boolean isSkipped()
    // boolean isUnhandled()
    // boolean isHandled()
    // void markAsHandled()
    // String getTag()
    // void setTag(String tag)
    // int getLineNumber()
    // void setLineNumber(int lineNumber)
    // List<Model> getSubModels()
    // void addSubModel(Model m)
    // String getBodyText()
    // void addText(String bodytext)
    // String idString()
    // int hashCode()
    // boolean equals(Object obj)
    // String toString()

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDifferentObject() throws Exception {
        ThenModel original = newThenModel();
        Method makeNewInstance = ThenModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        ThenModel copy = (ThenModel) makeNewInstance.invoke(original);
        assertNotNull(copy);
        assertNotSame(original, copy);
        // The newly created instance should be of the same class
        assertEquals(ThenModel.class, copy.getClass());
    }

    @Test
    public void testTagGetterSetter() {
        ThenModel model = newThenModel();
        assertNull(model.getTag()); // default is null
        String tag = "myTag";
        model.setTag(tag);
        assertEquals(tag, model.getTag());

        // edge case: set null tag
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ThenModel model = newThenModel();
        // default line number is usually 0 (depends on implementation)
        int defaultLine = model.getLineNumber();
        assertEquals(0, defaultLine);

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // edge case: negative line number
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    @Test
    public void testSubModelListOperations() {
        ThenModel parent = newThenModel();
        List<Model> subModels = parent.getSubModels();
        assertNotNull(subModels);
        assertTrue(subModels.isEmpty());

        ThenModel child = newThenModel();
        parent.addSubModel(child);
        assertEquals(1, parent.getSubModels().size());
        assertSame(child, parent.getSubModels().get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelNullThrowsException() {
        ThenModel model = newThenModel();
        model.addSubModel(null); // expecting NPE according to typical contract
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        ThenModel model = newThenModel();
        assertEquals("", model.getBodyText()); // assuming default empty string

        String text = "Hello World";
        model.addText(text);
        assertEquals(text, model.getBodyText());

        // edge case: add null text should throw NPE
        try {
            model.addText(null);
            fail("Expected NullPointerException when adding null text");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testSkipAndHandledFlags() {
        ThenModel model = newThenModel();

        // initial state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        // deepMarkAsSkipped should also keep the flag true
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // reset to clean state for handled test
        // (Model does not provide an explicit reset, so we create a new instance)
        model = newThenModel();

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isSkipped());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesSeparateInstance() {
        ThenModel original = newThenModel();
        original.setTag("dupTag");
        original.setLineNumber(123);
        original.addText("dup text");

        Model duplicate = Model.duplicate(original);
        assertNotNull(duplicate);
        assertNotSame(original, duplicate);
        // The duplicate should be a ThenModel (or at least a Model)
        assertTrue(duplicate instanceof ThenModel);
        ThenModel dupThen = (ThenModel) duplicate;

        // Verify that key properties have been copied
        assertEquals(original.getTag(), dupThen.getTag());
        assertEquals(original.getLineNumber(), dupThen.getLineNumber());
        assertEquals(original.getBodyText(), dupThen.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsException() {
        Model.duplicate(null);
    }

    @Test
    public void testIdStringIsNonNull() {
        ThenModel model = newThenModel();
        String id = model.idString();
        assertNotNull(id);
        // The id string typically contains class name and hash code; we just check format basics
        assertTrue(id.contains(ThenModel.class.getSimpleName()));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        ThenModel a = newThenModel();
        ThenModel b = new ThenModel();

        // By default, different instances are not equal unless overridden
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // An object should be equal to itself
        assertEquals(a, a);
        assertEquals(a.hashCode(), a.hashCode());
    }

    @Test
    public void testToStringContainsClassName() {
        ThenModel model = newThenModel();
        String str = model.toString();
        assertNotNull(str);
        assertTrue(str.contains(ThenModel.class.getSimpleName()));
    }
}
