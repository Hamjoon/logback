package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ThenModelTest {

    @Test
    public void testMakeNewInstanceReturnsThenModel() throws Exception {
        ThenModel original = new ThenModel();

        // makeNewInstance is protected, use reflection to invoke it
        Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object newInstance = makeNewInstanceMethod.invoke(original);

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("makeNewInstance should return a ThenModel", newInstance instanceof ThenModel);
        assertNotSame("makeNewInstance should return a new object", original, newInstance);
    }

    @Test
    public void testDuplicateCreatesEquivalentCopy() {
        ThenModel source = new ThenModel();
        source.setTag("testTag");
        source.setLineNumber(42);
        source.addText("some body text");

        // add a simple sub‑model
        Model sub = new Model();
        sub.setTag("subTag");
        source.addSubModel(sub);

        Model duplicate = Model.duplicate(source);

        assertNotNull("duplicate should not be null", duplicate);
        assertTrue("duplicate should be an instance of ThenModel", duplicate instanceof ThenModel);
        assertNotSame("duplicate must be a different instance", source, duplicate);

        // verify that primitive properties are copied
        assertEquals("Tag should be copied", source.getTag(), duplicate.getTag());
        assertEquals("Line number should be copied", source.getLineNumber(), duplicate.getLineNumber());
        assertEquals("Body text should be copied", source.getBodyText(), duplicate.getBodyText());

        // verify sub‑model list is copied (shallow copy of the list is acceptable)
        List<Model> originalSubs = source.getSubModels();
        List<Model> duplicateSubs = duplicate.getSubModels();
        assertEquals("Sub‑model count should be equal", originalSubs.size(), duplicateSubs.size());
        if (!originalSubs.isEmpty()) {
            assertSame("Sub‑model objects are expected to be the same reference (Model does a shallow copy)",
                    originalSubs.get(0), duplicateSubs.get(0));
        }
    }

    @Test
    public void testMirrorCopiesAllProperties() throws Exception {
        ThenModel source = new ThenModel();
        source.setTag("mirrorTag");
        source.setLineNumber(100);
        source.addText("mirror body");
        source.addSubModel(new Model());

        ThenModel target = new ThenModel();

        // mirror is protected; invoke via reflection
        Method mirrorMethod = Model.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // after mirroring, target should reflect source's state
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
        assertEquals("Sub‑model count should be mirrored", source.getSubModels().size(), target.getSubModels().size());
    }

    @Test
    public void testSkipAndHandledFlags() {
        ThenModel model = new ThenModel();

        // initially not skipped / not handled
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped should be true", model.isSkipped());

        // deepMarkAsSkipped should also keep the flag true
        model.deepMarkAsSkipped();
        assertTrue("After deepMarkAsSkipped, isSkipped should still be true", model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled should be true", model.isHandled());

        // isUnhandled is the opposite of handled
        assertFalse("When handled, isUnhandled should be false", model.isUnhandled());
    }

    @Test
    public void testSubModelManagement() {
        ThenModel parent = new ThenModel();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals("Two sub‑models should be present", 2, subs.size());
        assertTrue("First sub‑model should be child1", subs.contains(child1));
        assertTrue("Second sub‑model should be child2", subs.contains(child2));
    }

    @Test
    public void testBodyTextHandling() {
        ThenModel model = new ThenModel();
        assertNull("Body text is null before any addition", model.getBodyText());

        model.addText("first");
        assertEquals("Body text after first addition", "first", model.getBodyText());

        model.addText(" second");
        assertEquals("Body text after second addition", "first second", model.getBodyText());
    }

    @Test
    public void testIdStringIsNonNullAndConsistent() {
        ThenModel model = new ThenModel();
        String id1 = model.idString();
        assertNotNull("idString should never be null", id1);
        assertEquals("Repeated calls should return the same value", id1, model.idString());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        ThenModel a = new ThenModel();
        a.setTag("same");
        a.setLineNumber(1);

        ThenModel b = new ThenModel();
        b.setTag("same");
        b.setLineNumber(1);

        // According to Model's contract, equal objects must have equal hash codes
        assertTrue("Objects with same state should be equal", a.equals(b));
        assertEquals("Equal objects must have same hash code", a.hashCode(), b.hashCode());

        // Change a property and verify inequality
        b.setTag("different");
        assertFalse("Objects with different state should not be equal", a.equals(b));
    }

    @Test
    public void testToStringContainsTagAndLineNumber() {
        ThenModel model = new ThenModel();
        model.setTag("myTag");
        model.setLineNumber(123);

        String str = model.toString();
        assertNotNull("toString should not return null", str);
        assertTrue("toString should contain the tag", str.contains("myTag"));
        assertTrue("toString should contain the line number", str.contains("123"));
    }
}
