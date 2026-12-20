package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ThenModelTest {

    /*** 1. Extracted public methods from Model (inherited by ThenModel) ***/
    // public static Model duplicate(Model that);
    // protected void mirror(Model that);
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

    /*** 2. Basic test for the protected makeNewInstance() method ***/
    @Test
    public void testMakeNewInstanceCreatesThenModel() throws Exception {
        ThenModel original = new ThenModel();

        // Use reflection to access the protected method
        Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object newInstance = makeNewInstanceMethod.invoke(original);

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("makeNewInstance must return a ThenModel instance",
                newInstance instanceof ThenModel);
        assertNotSame("makeNewInstance must return a new object", original, newInstance);
    }

    /*** 3. Basic functionality tests for getters/setters and simple state flags ***/
    @Test
    public void testTagGetterSetter() {
        ThenModel model = new ThenModel();
        assertNull("Initial tag should be null", model.getTag());

        String tag = "myTag";
        model.setTag(tag);
        assertEquals("Tag getter should return the value set via setter", tag, model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ThenModel model = new ThenModel();
        assertEquals("Default line number should be 0", 0, model.getLineNumber());

        int line = 42;
        model.setLineNumber(line);
        assertEquals("Line number getter should return the value set via setter", line, model.getLineNumber());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ThenModel model = new ThenModel();
        assertFalse("Model should not be skipped initially", model.isSkipped());

        model.markAsSkipped();
        assertTrue("Model should be marked as skipped", model.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ThenModel model = new ThenModel();
        assertFalse("Model should not be handled initially", model.isHandled());

        model.markAsHandled();
        assertTrue("Model should be marked as handled", model.isHandled());
    }

    @Test
    public void testIsUnhandledBeforeAndAfterHandling() {
        ThenModel model = new ThenModel();
        assertTrue("Model should be unhandled before any handling", model.isUnhandled());

        model.markAsHandled();
        assertFalse("Model should not be unhandled after being handled", model.isUnhandled());
    }

    /*** 4. Tests for sub‑model handling ***/
    @Test
    public void testAddAndRetrieveSubModel() {
        ThenModel parent = new ThenModel();
        ThenModel child = new ThenModel();

        assertTrue("Parent should start with an empty sub‑model list", parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertEquals("Parent should contain exactly one sub‑model after addition", 1, subs.size());
        assertSame("The stored sub‑model must be the same instance that was added", child, subs.get(0));
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        ThenModel parent = new ThenModel();
        ThenModel child = new ThenModel();
        ThenModel grandChild = new ThenModel();

        parent.addSubModel(child);
        child.addSubModel(grandChild);

        // Ensure none are skipped initially
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());
        assertFalse(grandChild.isSkipped());

        // Deep skip the parent
        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    /*** 5. Tests for body text handling ***/
    @Test
    public void testAddTextAndGetBodyText() {
        ThenModel model = new ThenModel();
        assertNull("Body text should be null before any text is added", model.getBodyText());

        String txt1 = "Hello";
        String txt2 = "World";
        model.addText(txt1);
        assertEquals("Body text after first addition should match", txt1, model.getBodyText());

        model.addText(txt2);
        assertEquals("Body text after second addition should concatenate",
                txt1 + txt2, model.getBodyText());
    }

    /*** 6. Tests for duplicate and mirror (edge cases) ***/
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ThenModel original = new ThenModel();
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("dup");

        Model copy = Model.duplicate(original);

        assertNotNull("duplicate should return a non‑null object", copy);
        assertTrue("duplicate of a ThenModel must also be a ThenModel", copy instanceof ThenModel);
        assertEquals("Tag should be copied", original.getTag(), copy.getTag());
        assertEquals("Line number should be copied", original.getLineNumber(), copy.getLineNumber());
        assertEquals("Body text should be copied", original.getBodyText(), ((ThenModel) copy).getBodyText());

        // Ensure distinct objects
        assertNotSame("duplicate must return a new instance", original, copy);
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsException() {
        // According to typical contract of Model.duplicate, passing null should NPE.
        Model.duplicate(null);
    }

    @Test
    public void testMirrorCopiesStateFromSource() {
        ThenModel source = new ThenModel();
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("sourceText");

        ThenModel target = new ThenModel();
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("targetText");

        // Mirror source onto target
        target.mirror(source);

        // After mirroring, target should have source's state
        assertEquals("Tag after mirror should match source", source.getTag(), target.getTag());
        assertEquals("Line number after mirror should match source", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text after mirror should match source", source.getBodyText(), target.getBodyText());
    }

    /*** 7. Tests for equals, hashCode and toString ***/
    @Test
    public void testEqualsAndHashCodeConsistency() {
        ThenModel a = new ThenModel();
        ThenModel b = new ThenModel();

        // Initially both are equal (no distinguishing fields)
        assertEquals("Two fresh ThenModel instances should be equal", a, b);
        assertEquals("Hash codes of equal objects must be the same", a.hashCode(), b.hashCode());

        // Change state on one instance
        a.setTag("different");
        assertNotEquals("Objects with different state should not be equal", a, b);
        // hashCode may differ; we only assert that unequal objects are allowed to have different hashCodes
    }

    @Test
    public void testToStringContainsClassName() {
        ThenModel model = new ThenModel();
        String str = model.toString();

        assertNotNull("toString should never return null", str);
        assertTrue("toString should contain the simple class name",
                str.contains(ThenModel.class.getSimpleName()));
    }

    /*** 8. Edge case: adding a null sub‑model should be ignored or cause NPE ***/
    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrowsException() {
        ThenModel parent = new ThenModel();
        parent.addSubModel(null); // Expected to throw NPE according to typical Model contract
    }

    /*** 9. Edge case: idString should be stable and non‑null ***/
    @Test
    public void testIdStringIsNonNullAndConsistent() {
        ThenModel model = new ThenModel();
        String id1 = model.idString();
        String id2 = model.idString();

        assertNotNull("idString must never be null", id1);
        assertEquals("Multiple calls to idString should return the same value", id1, id2);
    }
}
