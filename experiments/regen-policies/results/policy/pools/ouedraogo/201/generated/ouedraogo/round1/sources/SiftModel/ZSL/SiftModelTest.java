package ch.qos.logback.core.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftModel}.
 *
 * The tests exercise the overridden {@code makeNewInstance} method as well as the
 * behaviour inherited from {@link Model}.  All interactions are performed with
 * real {@code SiftModel} instances – no mocking or subclassing of library types
 * is used, in accordance with the requirements.
 */
public class SiftModelTest {

    /** Helper to create a populated SiftModel used by several test cases. */
    private SiftModel createPopulatedModel() {
        SiftModel model = new SiftModel();
        model.setTag("sift-tag");
        model.setLineNumber(42);
        model.addText("body text");
        // add a child model
        SiftModel child = new SiftModel();
        child.setTag("child-tag");
        child.setLineNumber(99);
        child.addText("child body");
        model.addSubModel(child);
        return model;
    }

    @Test
    public void testMakeNewInstanceReturnsSiftModel() {
        SiftModel original = new SiftModel();
        Model newInstance = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", newInstance);
        assertTrue("makeNewInstance must return a SiftModel", newInstance instanceof SiftModel);
        assertNotSame("makeNewInstance must return a new object", original, newInstance);
    }

    @Test
    public void testDuplicateCreatesEqualCopy() {
        SiftModel original = createPopulatedModel();

        Model duplicate = Model.duplicate(original);

        assertNotNull("duplicate must not be null", duplicate);
        assertTrue("duplicate should be an instance of SiftModel", duplicate instanceof SiftModel);
        assertNotSame("duplicate must be a different instance", original, duplicate);
        // equality contract (equals & hashCode)
        assertEquals("duplicate must be equal to original", original, duplicate);
        assertEquals("hashCode must be equal for equal objects", original.hashCode(), duplicate.hashCode());

        // deep state verification
        SiftModel dupSift = (SiftModel) duplicate;
        assertEquals("tag must be copied", original.getTag(), dupSift.getTag());
        assertEquals("line number must be copied", original.getLineNumber(), dupSift.getLineNumber());
        assertEquals("body text must be copied", original.getBodyText(), dupSift.getBodyText());

        assertEquals("sub‑model list size must be copied", original.getSubModels().size(),
                dupSift.getSubModels().size());

        Model originalChild = original.getSubModels().get(0);
        Model duplicateChild = dupSift.getSubModels().get(0);
        assertEquals("child model must be equal", originalChild, duplicateChild);
        assertNotSame("child model must be a different instance", originalChild, duplicateChild);
    }

    @Test
    public void testMirrorCopiesState() {
        SiftModel source = createPopulatedModel();
        SiftModel target = new SiftModel();

        // before mirroring target should be empty / default
        assertNotEquals("pre‑condition: target not equal to source", source, target);

        target.mirror(source);

        // after mirroring target should be equal to source
        assertEquals("target must be equal to source after mirror", source, target);
        assertEquals("tag must be mirrored", source.getTag(), target.getTag());
        assertEquals("line number must be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("body text must be mirrored", source.getBodyText(), target.getBodyText());

        // verify that sub‑models are also mirrored (deep copy)
        assertEquals("sub‑model count must match", source.getSubModels().size(),
                target.getSubModels().size());
        Model sourceChild = source.getSubModels().get(0);
        Model targetChild = target.getSubModels().get(0);
        assertEquals("mirrored child must be equal", sourceChild, targetChild);
        assertNotSame("mirrored child must be a different instance", sourceChild, targetChild);
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        SiftModel model = new SiftModel();
        assertFalse("initially not skipped", model.isSkipped());

        model.markAsSkipped();
        assertTrue("model must be marked as skipped", model.isSkipped());

        // deepMarkAsSkipped should propagate to children
        SiftModel child = new SiftModel();
        model.addSubModel(child);
        assertFalse("child initially not skipped", child.isSkipped());

        model.deepMarkAsSkipped();
        assertTrue("parent remains skipped after deepMarkAsSkipped", model.isSkipped());
        assertTrue("child must be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        SiftModel model = new SiftModel();
        assertFalse("initially not handled", model.isHandled());

        model.markAsHandled();
        assertTrue("model must be marked as handled", model.isHandled());

        // verify that isUnhandled reflects the opposite of handled when not skipped
        assertFalse("model should not be unhandled when handled", model.isUnhandled());

        // deep handling does not exist, but we can ensure child state is independent
        SiftModel child = new SiftModel();
        model.addSubModel(child);
        assertFalse("child initially not handled", child.isHandled());

        // handling parent does not automatically handle child
        assertFalse("child must still be not handled", child.isHandled());
    }

    @Test
    public void testTagAndLineNumberSetGet() {
        SiftModel model = new SiftModel();
        model.setTag("my-tag");
        model.setLineNumber(123);

        assertEquals("tag getter must return the value set", "my-tag", model.getTag());
        assertEquals("line number getter must return the value set", 123, model.getLineNumber());
    }

    @Test
    public void testAddSubModelAndGetSubModels() {
        SiftModel parent = new SiftModel();
        assertTrue("initially no sub‑models", parent.getSubModels().isEmpty());

        SiftModel child1 = new SiftModel();
        SiftModel child2 = new SiftModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertThat("sub‑model list must contain both children in order",
                parent.getSubModels(), Matchers.contains(child1, child2));
    }

    @Test
    public void testAddTextAndGetBodyText() {
        SiftModel model = new SiftModel();
        assertNull("initial body text should be null", model.getBodyText());

        model.addText("first");
        model.addText(" second");
        assertEquals("body text must concatenate additions", "first second", model.getBodyText());
    }

    @Test
    public void testIdStringIsStableAndNonNull() {
        SiftModel model = new SiftModel();
        String id1 = model.idString();
        String id2 = model.idString();

        assertNotNull("idString must never be null", id1);
        assertEquals("idString must be stable across calls", id1, id2);
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        SiftModel m1 = createPopulatedModel();
        SiftModel m2 = createPopulatedModel();

        assertEquals("Two models with identical state must be equal", m1, m2);
        assertEquals("Equal models must have identical hashCode", m1.hashCode(), m2.hashCode());

        // change a property and verify inequality
        m2.setTag("different-tag");
        assertNotEquals("Models differing in tag must not be equal", m1, m2);
        // hashCodes may differ – we only assert they are not required to be equal
    }

    @Test
    public void testToStringProvidesUsefulInformation() {
        SiftModel model = new SiftModel();
        model.setTag("string-test");
        String str = model.toString();

        assertNotNull("toString must not return null", str);
        assertThat("toString should contain the class name or tag",
                str, Matchers.anyOf(
                        Matchers.containsString(SiftModel.class.getSimpleName()),
                        Matchers.containsString("string-test")));
        assertFalse("toString should not be empty", str.trim().isEmpty());
    }
}
