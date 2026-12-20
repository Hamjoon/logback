package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ThenModelTest {

    @Test
    public void testMakeNewInstanceCreatesNewThenModel() throws Exception {
        ThenModel original = new ThenModel();

        // The method is protected, use reflection to invoke it
        Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Model newInstance = (Model) makeNewInstanceMethod.invoke(original);

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("makeNewInstance should return a ThenModel", newInstance instanceof ThenModel);
        assertNotSame("makeNewInstance should return a different object", original, newInstance);
    }

    @Test
    public void testDuplicateCopiesStateButCreatesNewInstance() {
        // Prepare a ThenModel with a few properties set
        ThenModel source = new ThenModel();
        source.setTag("testTag");
        source.setLineNumber(42);
        source.addText("some body text");

        // Add a sub‑model (another ThenModel) to verify deep copy of collections
        ThenModel child = new ThenModel();
        child.setTag("childTag");
        source.addSubModel(child);

        // Duplicate using the static Model.duplicate method
        Model duplicate = Model.duplicate(source);

        // Verify that we got a ThenModel back
        assertTrue("duplicate should be an instance of ThenModel", duplicate instanceof ThenModel);
        ThenModel dupThen = (ThenModel) duplicate;

        // The duplicate must be a different object
        assertNotSame("duplicate must be a different instance", source, dupThen);

        // Verify that simple properties were copied
        assertEquals("Tag should be copied", source.getTag(), dupThen.getTag());
        assertEquals("Line number should be copied", source.getLineNumber(), dupThen.getLineNumber());
        assertEquals("Body text should be copied", source.getBodyText(), dupThen.getBodyText());

        // Verify that sub‑models list was copied (different list instance, same content)
        List<Model> originalSubs = source.getSubModels();
        List<Model> duplicateSubs = dupThen.getSubModels();

        assertNotSame("Sub‑model list should be a different instance", originalSubs, duplicateSubs);
        assertEquals("Sub‑model list size should be equal", originalSubs.size(), duplicateSubs.size());
        assertEquals("Sub‑model tag should be copied", child.getTag(),
                duplicateSubs.get(0).getTag());
        assertNotSame("Sub‑model objects should be distinct", child, duplicateSubs.get(0));
    }

    @Test
    public void testMarkAsSkippedAndHandledFlags() {
        ThenModel model = new ThenModel();

        // Initially all flags are false
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        // Mark as skipped and verify flags
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped should be true", model.isSkipped());
        // Skipping does not automatically make it handled
        assertFalse("After markAsSkipped, isHandled should still be false", model.isHandled());
        assertFalse("After markAsSkipped, isUnhandled should be false", model.isUnhandled());

        // Reset by creating a fresh instance
        model = new ThenModel();

        // Mark as handled and verify flags
        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled should be true", model.isHandled());
        assertFalse("After markAsHandled, isSkipped should be false", model.isSkipped());
        assertFalse("After markAsHandled, isUnhandled should be false", model.isUnhandled());

        // deepMarkAsSkipped should also set the flag
        model = new ThenModel();
        model.deepMarkAsSkipped();
        assertTrue("After deepMarkAsSkipped, isSkipped should be true", model.isSkipped());
    }

    @Test
    public void testTagAndLineNumberSettersGetters() {
        ThenModel model = new ThenModel();

        model.setTag("myTag");
        assertEquals("Tag getter should return the value set", "myTag", model.getTag());

        model.setLineNumber(123);
        assertEquals("Line number getter should return the value set", 123, model.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        ThenModel model = new ThenModel();

        model.addText("first part ");
        model.addText("second part");
        assertEquals("Body text should be concatenated correctly",
                "first part second part", model.getBodyText());
    }

    @Test
    public void testIdStringIsConsistent() {
        ThenModel model1 = new ThenModel();
        ThenModel model2 = new ThenModel();

        String id1 = model1.idString();
        String id2 = model2.idString();

        assertNotNull("idString should not be null", id1);
        assertNotNull("idString should not be null", id2);
        // The exact format is not defined, but two distinct instances should have different ids
        assertNotEquals("Two different instances should have different idString values", id1, id2);
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        ThenModel modelA = new ThenModel();
        ThenModel modelB = new ThenModel();

        // By default, two different objects are not equal
        assertNotEquals("Different instances should not be equal", modelA, modelB);
        assertNotEquals("Hash codes of different instances should differ (not required but likely)", modelA.hashCode(), modelB.hashCode());

        // An object should be equal to itself
        assertEquals("Object should be equal to itself", modelA, modelA);
        assertEquals("Hash code should be consistent with equals", modelA.hashCode(), modelA.hashCode());
    }

    @Test
    public void testToStringDoesNotThrow() {
        ThenModel model = new ThenModel();
        // Ensure toString returns a non‑null string and does not throw
        String representation = model.toString();
        assertNotNull("toString should not return null", representation);
        // Basic sanity check: representation should contain the class name
        assertTrue("toString should contain class name", representation.contains("ThenModel"));
    }
}
