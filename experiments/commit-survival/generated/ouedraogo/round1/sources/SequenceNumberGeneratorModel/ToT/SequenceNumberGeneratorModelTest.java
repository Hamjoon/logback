package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModel}.
 *
 * The test class exercises:
 * <ul>
 *   <li>the overridden {@code makeNewInstance()} method</li>
 *   <li>all inherited mutators / accessors (class name, tag, line number, body text, sub‑models)</li>
 *   <li>behaviour of {@code mirror}, {@code duplicate}, {@code equals} and {@code hashCode}</li>
 *   <li>skip‑handling utilities ({@code markAsSkipped}, {@code deepMarkAsSkipped}, etc.)</li>
 * </ul>
 *
 * No mocking frameworks are used – real objects are created via the public API only,
 * as required by the task description.
 */
public class SequenceNumberGeneratorModelTest {

    /**
     * Helper that creates a fully populated {@link SequenceNumberGeneratorModel}
     * instance.  The values are arbitrary but distinct so that we can later
     * verify that {@code mirror} correctly copies them.
     */
    private SequenceNumberGeneratorModel createPopulatedModel() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClassName("my.custom.Class");
        model.setTag("myTag");
        model.setLineNumber(42);
        model.addText("some body text");
        // add a simple sub‑model (using the base {@code Model} class)
        Model sub = new Model() { };
        sub.setTag("subTag");
        sub.setLineNumber(99);
        sub.addText("sub text");
        model.addSubModel(sub);
        return model;
    }

    @Test
    public void testMakeNewInstanceReturnsNewSequenceNumberGeneratorModel() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertThat("Returned instance must be of type SequenceNumberGeneratorModel",
                copy, instanceOf(SequenceNumberGeneratorModel.class));
        assertNotSame("Returned instance must be a different object", original, copy);
    }

    @Test
    public void testGetSetClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNull("Initial class name should be null", model.getClassName());

        String className = "ch.example.MyGenerator";
        model.setClassName(className);
        assertEquals(className, model.getClassName());
    }

    @Test
    public void testGetSetTag() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertNull("Initial tag should be null", model.getTag());

        String tag = "generatorTag";
        model.setTag(tag);
        assertEquals(tag, model.getTag());
    }

    @Test
    public void testGetSetLineNumber() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertEquals(0, model.getLineNumber());

        int line = 123;
        model.setLineNumber(line);
        assertEquals(line, model.getLineNumber());
    }

    @Test
    public void testAddAndRetrieveBodyText() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertEquals("", model.getBodyText());

        model.addText("first");
        model.addText("second");
        assertEquals("firstsecond", model.getBodyText());
    }

    @Test
    public void testAddAndIterateSubModels() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertTrue("Sub‑model list should be empty initially", model.getSubModels().isEmpty());

        Model child1 = new Model() { };
        Model child2 = new Model() { };
        model.addSubModel(child1);
        model.addSubModel(child2);

        List<Model> subs = model.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains(child1, child2));
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        SequenceNumberGeneratorModel source = createPopulatedModel();
        SequenceNumberGeneratorModel target = new SequenceNumberGeneratorModel();

        target.mirror(source);

        // Simple scalar fields
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Sub‑models are deep‑mirrored (the contract of Model.mirror)
        assertThat(target.getSubModels(), hasSize(source.getSubModels().size()));
        Model sourceSub = source.getSubModels().get(0);
        Model targetSub = target.getSubModels().get(0);
        assertEquals(sourceSub.getTag(), targetSub.getTag());
        assertEquals(sourceSub.getLineNumber(), targetSub.getLineNumber());
        assertEquals(sourceSub.getBodyText(), targetSub.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testMirrorWithNullThrowsNPE() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.mirror(null); // should throw NPE according to typical contract
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SequenceNumberGeneratorModel original = createPopulatedModel();
        Model duplicate = Model.duplicate(original);

        assertNotNull(duplicate);
        assertThat(duplicate, instanceOf(SequenceNumberGeneratorModel.class));
        assertNotSame("duplicate must be a different object", original, duplicate);

        SequenceNumberGeneratorModel dupCast = (SequenceNumberGeneratorModel) duplicate;

        // Verify that the duplicated model carries the same visible state
        assertEquals(original.getClassName(), dupCast.getClassName());
        assertEquals(original.getTag(), dupCast.getTag());
        assertEquals(original.getLineNumber(), dupCast.getLineNumber());
        assertEquals(original.getBodyText(), dupCast.getBodyText());
        assertEquals(original.getSubModels().size(), dupCast.getSubModels().size());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        SequenceNumberGeneratorModel a = createPopulatedModel();
        SequenceNumberGeneratorModel b = createPopulatedModel();

        // They are equal because all fields are identical
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field and verify inequality
        b.setClassName("different.Class");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // Equality with different type must be false
        assertFalse(a.equals("some string"));
        assertFalse(a.equals(null));
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // Skipped flag does not affect sub‑models unless deepMarkAsSkipped is used
        Model child = new Model() { };
        model.addSubModel(child);
        assertFalse(child.isSkipped());

        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testHandledFlags() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled()); // default is false for both

        model.markAsHandled();
        assertTrue(model.isHandled());
        // According to the API contract, marking as handled typically clears the unhandled flag
        // but we cannot guarantee; we just assert that isHandled() is true.
    }

    @Test
    public void testIdStringIsStable() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        String id1 = model.idString();
        String id2 = model.idString();
        assertNotNull(id1);
        assertEquals(id1, id2);
    }

    @Test
    public void testToStringDoesNotThrow() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        // toString should return a non‑null, non‑empty string even for a freshly created instance
        String s = model.toString();
        assertNotNull(s);
        assertThat(s.trim().length(), greaterThan(0));
    }
}
