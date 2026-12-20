package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElseModelTest {

    @Test
    public void testMakeNewInstanceCreatesDistinctElseModel() {
        ElseModel original = new ElseModel();
        ElseModel newInstance = original.makeNewInstance();

        assertNotNull(newInstance);
        assertNotSame("makeNewInstance should return a new object", original, newInstance);
        assertTrue("Returned instance must be of type ElseModel", newInstance instanceof ElseModel);
    }

    @Test
    public void testTagAndLineNumberAccessors() {
        ElseModel model = new ElseModel();

        // default values
        assertNull("Tag should be null initially", model.getTag());
        assertEquals("Line number should be 0 initially", 0, model.getLineNumber());

        // set and get
        model.setTag("testTag");
        model.setLineNumber(123);

        assertEquals("Tag accessor failed", "testTag", model.getTag());
        assertEquals("Line number accessor failed", 123, model.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        ElseModel model = new ElseModel();

        assertNull("Body text should be null before any addition", model.getBodyText());

        model.addText("first");
        model.addText(" second");

        String body = model.getBodyText();
        assertNotNull("Body text should not be null after additions", body);
        // The exact concatenation format is not defined, so we just verify both fragments are present
        assertThat(body, allOf(containsString("first"), containsString("second")));
    }

    @Test
    public void testSubModelManagement() {
        ElseModel parent = new ElseModel();
        List<Model> subModels = parent.getSubModels();

        assertTrue("Sub‑model list should be empty initially", subModels.isEmpty());

        ElseModel child1 = new ElseModel();
        parent.addSubModel(child1);

        assertEquals("Sub‑model list size after one addition", 1, parent.getSubModels().size());
        assertSame("First sub‑model should be the one added", child1, parent.getSubModels().get(0));

        ElseModel child2 = new ElseModel();
        parent.addSubModel(child2);

        assertEquals("Sub‑model list size after two additions", 2, parent.getSubModels().size());
        assertSame("Second sub‑model should be the one added", child2, parent.getSubModels().get(1));
    }

    @Test
    public void testSkipAndHandleFlags() {
        ElseModel model = new ElseModel();

        // skipped flag
        assertFalse("Model should not be skipped initially", model.isSkipped());
        model.markAsSkipped();
        assertTrue("Model should be marked as skipped", model.isSkipped());

        // handled flag
        assertFalse("Model should not be handled initially", model.isHandled());
        model.markAsHandled();
        assertTrue("Model should be marked as handled", model.isHandled());

        // unhandled flag (inverse of handled)
        assertFalse("Model should not be unhandled after being handled", model.isUnhandled());

        // deepMarkAsSkipped should propagate to sub‑models
        ElseModel parent = new ElseModel();
        ElseModel child = new ElseModel();
        parent.addSubModel(child);
        parent.deepMarkAsSkipped();

        assertTrue("Parent should be skipped after deepMarkAsSkipped", parent.isSkipped());
        assertTrue("Child should be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    @Test
    public void testDuplicateCreatesDeepCopy() {
        ElseModel original = new ElseModel();
        original.setTag("originalTag");
        original.setLineNumber(99);
        original.addText("original body");
        original.markAsHandled();

        ElseModel sub = new ElseModel();
        sub.setTag("subTag");
        original.addSubModel(sub);

        Model duplicate = Model.duplicate(original);

        assertNotNull("Duplicate should not be null", duplicate);
        assertNotSame("Duplicate must be a different instance", original, duplicate);
        assertTrue("Duplicate should be an instance of ElseModel", duplicate instanceof ElseModel);

        ElseModel copy = (ElseModel) duplicate;

        // Verify primitive and simple properties
        assertEquals("Tag should be copied", original.getTag(), copy.getTag());
        assertEquals("Line number should be copied", original.getLineNumber(), copy.getLineNumber());
        assertEquals("Body text should be copied", original.getBodyText(), copy.getBodyText());
        assertEquals("Handled flag should be copied", original.isHandled(), copy.isHandled());

        // Verify sub‑model list is duplicated (size matches, but list objects are different)
        assertEquals("Sub‑model count should be copied", original.getSubModels().size(), copy.getSubModels().size());
        assertNotSame("Sub‑model list instance should be different", original.getSubModels(), copy.getSubModels());

        // The sub‑model itself should also be a copy, not the original reference
        Model copiedSub = copy.getSubModels().get(0);
        assertNotSame("Sub‑model element must be a copy, not the original", sub, copiedSub);
        assertTrue("Sub‑model copy should be an ElseModel", copiedSub instanceof ElseModel);
        ElseModel copiedElseSub = (ElseModel) copiedSub;
        assertEquals("Sub‑model tag should be copied", sub.getTag(), copiedElseSub.getTag());
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        ElseModel source = new ElseModel();
        source.setTag("sourceTag");
        source.setLineNumber(55);
        source.addText("source body");
        source.markAsSkipped();
        source.markAsHandled(); // both flags true

        ElseModel target = new ElseModel();
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("target body");
        target.markAsHandled(); // only handled

        // Perform mirroring
        target.mirror(source);

        // After mirroring, target should reflect source's state
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
        assertEquals("Skipped flag should be mirrored", source.isSkipped(), target.isSkipped());
        assertEquals("Handled flag should be mirrored", source.isHandled(), target.isHandled());
    }

    @Test
    public void testEqualityAndHashCodeContract() {
        ElseModel a = new ElseModel();
        ElseModel b = new ElseModel();

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric (the default Model implementation may treat two empty models as equal)
        assertEquals("Two freshly created ElseModel instances should be equal", a, b);
        assertEquals("Symmetric equality should hold", b, a);

        // Consistent hashCode for equal objects
        if (a.equals(b)) {
            assertEquals("Hash codes must be equal for equal objects", a.hashCode(), b.hashCode());
        }

        // Inequality with null and different type
        assertFalse("Model should not be equal to null", a.equals(null));
        assertFalse("Model should not be equal to an unrelated type", a.equals("string"));
    }

    @Test
    public void testIdStringAndToStringAreNonNull() {
        ElseModel model = new ElseModel();

        assertNotNull("idString() should never return null", model.idString());
        assertNotNull("toString() should never return null", model.toString());
    }
}
