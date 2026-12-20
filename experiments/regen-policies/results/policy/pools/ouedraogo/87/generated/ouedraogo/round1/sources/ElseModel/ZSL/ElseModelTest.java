package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElseModelTest {

    /**
     * Verify that the protected {@code makeNewInstance()} method creates a fresh
     * {@link ElseModel} instance that is of the correct type and not the same
     * object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesNewElseModel() {
        ElseModel original = new ElseModel();
        Model newInstance = original.makeNewInstance(); // protected, same package access

        assertNotSame("makeNewInstance should return a different object", original, newInstance);
        assertTrue("Returned instance must be an ElseModel", newInstance instanceof ElseModel);
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a copy with the same
     * logical state but independent object references.
     */
    @Test
    public void testDuplicateCreatesLogicalCopy() {
        ElseModel original = new ElseModel();
        original.setTag("myTag");
        original.setLineNumber(42);
        original.addText("some body text");

        // add a sub‑model to check deep copy behaviour
        Model sub = new Model();
        sub.setTag("subTag");
        original.addSubModel(sub);

        Model copy = Model.duplicate(original);

        assertNotSame("Duplicate must be a different instance", original, copy);
        assertTrue("Duplicate must be an ElseModel", copy instanceof ElseModel);

        // logical state must be equal
        assertEquals("Tag should be copied", original.getTag(), copy.getTag());
        assertEquals("Line number should be copied", original.getLineNumber(), copy.getLineNumber());
        assertEquals("Body text should be copied", original.getBodyText(), copy.getBodyText());

        // sub‑model list must contain an equal but distinct element
        List<Model> originalSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();

        assertEquals("Sub‑model list size must be equal", originalSubs.size(), copySubs.size());
        assertNotSame("Sub‑model list objects must be different", originalSubs, copySubs);
        if (!originalSubs.isEmpty()) {
            Model originalSub = originalSubs.get(0);
            Model copySub = copySubs.get(0);
            assertNotSame("Sub‑model element must be a different instance", originalSub, copySub);
            assertEquals("Sub‑model tag must be copied", originalSub.getTag(), copySub.getTag());
        }
    }

    /**
     * Test the skip handling flags on a single model and on a hierarchy
     * using {@code deepMarkAsSkipped()}.
     */
    @Test
    public void testSkipFlags() {
        ElseModel root = new ElseModel();
        Model child = new Model();
        root.addSubModel(child);

        // initially nothing is skipped
        assertFalse(root.isSkipped());
        assertFalse(child.isSkipped());

        // mark only the root as skipped
        root.markAsSkipped();
        assertTrue(root.isSkipped());
        assertFalse(child.isSkipped());

        // deep mark should affect both
        root.deepMarkAsSkipped();
        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
    }

    /**
     * Verify handling flags: {@code markAsHandled()}, {@code isHandled()},
     * {@code isUnhandled()}.
     */
    @Test
    public void testHandledFlags() {
        ElseModel model = new ElseModel();

        // default state
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        model.markAsHandled();

        assertTrue("After markAsHandled should be handled", model.isHandled());
        assertFalse("After markAsHandled should not be unhandled", model.isUnhandled());
    }

    /**
     * Simple getters / setters for tag and line number.
     */
    @Test
    public void testTagAndLineNumber() {
        ElseModel model = new ElseModel();

        model.setTag("testTag");
        assertEquals("Tag getter must return the value set", "testTag", model.getTag());

        model.setLineNumber(123);
        assertEquals("Line number getter must return the value set", 123, model.getLineNumber());
    }

    /**
     * Verify that sub‑model management works (adding and retrieving).
     */
    @Test
    public void testSubModelManagement() {
        ElseModel parent = new ElseModel();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat("Sub‑model list must contain both children", subs, contains(child1, child2));
    }

    /**
     * Verify body text handling.
     */
    @Test
    public void testBodyText() {
        ElseModel model = new ElseModel();
        model.addText("Hello");
        model.addText(" World");

        assertEquals("Body text should be concatenated in order", "Hello World", model.getBodyText());
    }

    /**
     * The {@code idString()} should never be null and should contain the class name.
     */
    @Test
    public void testIdString() {
        ElseModel model = new ElseModel();
        String id = model.idString();

        assertNotNull("idString must not be null", id);
        assertThat("idString should contain the simple class name", id, containsString("ElseModel"));
    }

    /**
     * Verify that {@code equals} and {@code hashCode} are consistent for two
     * models with identical state.
     */
    @Test
    public void testEqualsAndHashCode() {
        ElseModel a = new ElseModel();
        a.setTag("sameTag");
        a.setLineNumber(7);
        a.addText("txt");

        ElseModel b = new ElseModel();
        b.setTag("sameTag");
        b.setLineNumber(7);
        b.addText("txt");

        // The contract of equals / hashCode is implementation‑dependent,
        // but if they are overridden they should be consistent.
        if (a.equals(b)) {
            assertEquals("If equals is true, hashCodes must be equal", a.hashCode(), b.hashCode());
        } else {
            // If equals is not overridden, the default identity comparison will be false.
            assertNotEquals("Different instances should not be equal by default", a, b);
        }
    }

    /**
     * Ensure {@code toString()} returns a non‑null, non‑empty representation
     * that includes the tag when set.
     */
    @Test
    public void testToStringContainsTag() {
        ElseModel model = new ElseModel();
        model.setTag("myTag");
        String str = model.toString();

        assertNotNull("toString must not return null", str);
        assertFalse("toString must not be empty", str.trim().isEmpty());
        assertThat(str, containsString("myTag"));
    }
}
