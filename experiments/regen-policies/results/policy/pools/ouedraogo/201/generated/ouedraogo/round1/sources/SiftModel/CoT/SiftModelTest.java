package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * JUnit 4 test cases for {@link SiftModel}.
 * The tests cover:
 *   - All public methods inherited from {@link Model}
 *   - Basic functionality
 *   - Edge cases and exception handling
 */
public class SiftModelTest {

    /* ---------------------------------------------------------------------- */
    /* 1.  Public methods of SiftModel (inherited from Model)                  */
    /* ---------------------------------------------------------------------- */
    // public static Model duplicate(Model that);
    // public void markAsSkipped();
    // public void deepMarkAsSkipped();
    // public boolean isSkipped();
    // public boolean isUnhandled();
    // public boolean isHandled();
    // public void markAsHandled();
    // public String getTag();
    // public void setTag(String tag);
    // public int getLineNumber();
    // public void setLineNumber(int lineNumber);
    // public List<Model> getSubModels();
    // public void addSubModel(Model m);
    // public String getBodyText();
    // public void addText(String bodytext);
    // public String idString();
    // public int hashCode();
    // public boolean equals(Object obj);
    // public String toString();

    /* ---------------------------------------------------------------------- */
    /* 2.  Basic functionality tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTagGetterSetter() {
        SiftModel model = new SiftModel();
        assertNull("Default tag should be null", model.getTag());

        String tag = "siftTag";
        model.setTag(tag);
        assertEquals("Tag should be set correctly", tag, model.getTag());

        // edge case: set tag to null
        model.setTag(null);
        assertNull("Tag should be null after setting null", model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        SiftModel model = new SiftModel();
        assertEquals("Default line number should be 0", 0, model.getLineNumber());

        int line = 42;
        model.setLineNumber(line);
        assertEquals("Line number should be set correctly", line, model.getLineNumber());

        // edge case: negative line number
        int negative = -5;
        model.setLineNumber(negative);
        assertEquals("Negative line number should be stored as is", negative, model.getLineNumber());
    }

    @Test
    public void testAddSubModelAndRetrieve() {
        SiftModel parent = new SiftModel();
        SiftModel child = new SiftModel();

        assertTrue("Initially sub model list should be empty", parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subModels = parent.getSubModels();
        assertEquals("Sub model list size after addition", 1, subModels.size());
        assertSame("The added sub model should be the same instance", child, subModels.get(0));

        // edge case: adding null should throw NPE (as per typical List behavior)
        try {
            parent.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testAddTextAndBodyText() {
        SiftModel model = new SiftModel();
        assertEquals("Default body text should be empty string", "", model.getBodyText());

        model.addText("Hello");
        assertEquals("Body text after first addition", "Hello", model.getBodyText());

        model.addText(" World");
        assertEquals("Body text after concatenation", "Hello World", model.getBodyText());

        // edge case: adding null text should be ignored or cause NPE – we expect NPE
        try {
            model.addText(null);
            fail("addText(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        SiftModel model = new SiftModel();
        assertFalse("Model should not be skipped initially", model.isSkipped());

        model.markAsSkipped();
        assertTrue("Model should be marked as skipped", model.isSkipped());

        // deepMarkAsSkipped should also set the flag (behaviour depends on implementation)
        SiftModel child = new SiftModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue("Parent should still be skipped after deepMarkAsSkipped", model.isSkipped());
        assertTrue("Child should be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        SiftModel model = new SiftModel();
        assertFalse("Model should not be handled initially", model.isHandled());

        model.markAsHandled();
        assertTrue("Model should be marked as handled", model.isHandled());

        // isUnhandled should be the inverse of isHandled when not skipped
        assertFalse("Model should not be unhandled after being handled", model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SiftModel original = new SiftModel();
        original.setTag("originalTag");
        original.setLineNumber(123);
        original.addText("sample");

        SiftModel child = new SiftModel();
        child.setTag("childTag");
        original.addSubModel(child);

        Model copy = Model.duplicate(original);
        assertNotNull("Duplicate should not return null", copy);
        assertTrue("Duplicate should be instance of SiftModel", copy instanceof SiftModel);
        assertNotSame("Duplicate should be a different object", original, copy);

        SiftModel copySift = (SiftModel) copy;
        assertEquals("Tag should be copied", original.getTag(), copySift.getTag());
        assertEquals("Line number should be copied", original.getLineNumber(), copySift.getLineNumber());
        assertEquals("Body text should be copied", original.getBodyText(), copySift.getBodyText());

        // Sub‑model list should be duplicated (deep copy) – we verify size and type
        assertEquals("Sub model count should be copied", original.getSubModels().size(),
                copySift.getSubModels().size());
        assertTrue("Sub model element should be a SiftModel",
                copySift.getSubModels().get(0) instanceof SiftModel);
        // The child inside the copy should not be the same instance as the original child
        assertNotSame("Child sub‑model should be a different instance",
                child, copySift.getSubModels().get(0));
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  Edge‑case & exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullArgument() {
        // According to typical contract, duplicate(null) should throw NPE
        Model.duplicate(null);
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        SiftModel a = new SiftModel();
        a.setTag("sameTag");
        a.setLineNumber(10);
        a.addText("text");

        SiftModel b = new SiftModel();
        b.setTag("sameTag");
        b.setLineNumber(10);
        b.addText("text");

        assertTrue("Two models with same state should be equal", a.equals(b));
        assertTrue("Equality should be symmetric", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change a property and verify inequality
        b.setLineNumber(11);
        assertFalse("Models differing in state should not be equal", a.equals(b));
    }

    @Test
    public void testIdStringIsStable() {
        SiftModel model = new SiftModel();
        String id1 = model.idString();
        assertNotNull("idString should never be null", id1);
        assertEquals("Repeated calls should return same idString", id1, model.idString());
    }

    @Test
    public void testToStringContainsTagWhenSet() {
        SiftModel model = new SiftModel();
        model.setTag("myTag");
        String str = model.toString();
        assertNotNull("toString should not return null", str);
        assertTrue("toString should contain the tag value", str.contains("myTag"));
    }
}
