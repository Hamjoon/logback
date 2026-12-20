package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link SiftModel}.
 *
 * The tests exercise the behaviour inherited from {@link Model} as well as
 * the overridden {@code makeNewInstance()} method.
 *
 * All tests are written in the same package as the classes under test so that
 * protected members can be accessed directly.
 */
public class SiftModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link SiftModel}
     * instance that is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesNewSiftModel() {
        SiftModel original = new SiftModel();
        Model copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertTrue("Returned instance must be a SiftModel", copy instanceof SiftModel);
        assertNotSame("Returned instance must be a different object", original, copy);
    }

    /**
     * {@link Model#duplicate(Model)} should produce a new model with the same
     * observable state as the source model.
     */
    @Test
    public void testDuplicateCopiesState() {
        SiftModel source = new SiftModel();
        source.setTag("myTag");
        source.setLineNumber(42);
        source.addText("some body text");

        // add a child model
        SiftModel child = new SiftModel();
        child.setTag("childTag");
        source.addSubModel(child);

        // duplicate
        Model dup = Model.duplicate(source);
        assertNotNull(dup);
        assertTrue(dup instanceof SiftModel);
        SiftModel dupSift = (SiftModel) dup;

        // basic fields
        assertEquals(source.getTag(), dupSift.getTag());
        assertEquals(source.getLineNumber(), dupSift.getLineNumber());
        assertEquals(source.getBodyText(), dupSift.getBodyText());

        // sub‑model list (shallow copy – same size and same element types)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> dupSubs = dupSift.getSubModels();
        assertEquals(sourceSubs.size(), dupSubs.size());
        assertThat(dupSubs.get(0), instanceOf(SiftModel.class));
        assertEquals(((SiftModel) sourceSubs.get(0)).getTag(),
                     ((SiftModel) dupSubs.get(0)).getTag());

        // the duplicate must be a different object
        assertNotSame(source, dupSift);
        // but it should be equal according to Model.equals (contract)
        assertEquals(source, dupSift);
    }

    /**
     * {@link Model#mirror(Model)} copies the state of another model into this
     * instance.
     */
    @Test
    public void testMirrorCopiesState() {
        SiftModel source = new SiftModel();
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.addText("source body");
        SiftModel sub = new SiftModel();
        sub.setTag("subTag");
        source.addSubModel(sub);

        SiftModel target = new SiftModel();
        target.mirror(source);

        // verify that all observable fields are now identical
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertEquals(sourceSubs.size(), targetSubs.size());
        assertEquals(((SiftModel) sourceSubs.get(0)).getTag(),
                     ((SiftModel) targetSubs.get(0)).getTag());
    }

    /**
     * Test the state transition methods {@code markAsSkipped},
     * {@code markAsHandled} and their corresponding query methods.
     */
    @Test
    public void testMarkAsSkippedAndHandled() {
        SiftModel model = new SiftModel();

        // default state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // after marking as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());
        // isUnhandled is defined as !isHandled && !isSkipped in Model
        assertFalse(model.isUnhandled());

        // reset and mark as handled
        model = new SiftModel();
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isSkipped());
        assertFalse(model.isUnhandled());
    }

    /**
     * {@code deepMarkAsSkipped()} must propagate the skipped flag to all
     * descendant models.
     */
    @Test
    public void testDeepMarkAsSkippedPropagates() {
        SiftModel parent = new SiftModel();
        SiftModel child1 = new SiftModel();
        SiftModel child2 = new SiftModel();

        parent.addSubModel(child1);
        child1.addSubModel(child2);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    /**
     * Verify getter / setter for tag and line number.
     */
    @Test
    public void testTagAndLineNumber() {
        SiftModel model = new SiftModel();
        model.setTag("testTag");
        model.setLineNumber(123);

        assertEquals("testTag", model.getTag());
        assertEquals(123, model.getLineNumber());
    }

    /**
     * Verify body text handling.
     */
    @Test
    public void testBodyText() {
        SiftModel model = new SiftModel();
        assertEquals("", model.getBodyText()); // default empty

        model.addText("first");
        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    /**
     * Verify sub‑model collection handling.
     */
    @Test
    public void testSubModelsAddAndRetrieve() {
        SiftModel parent = new SiftModel();
        SiftModel childA = new SiftModel();
        SiftModel childB = new SiftModel();

        parent.addSubModel(childA);
        parent.addSubModel(childB);

        List<Model> subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertThat(subs, contains((Model) childA, (Model) childB));
    }

    /**
     * {@code idString()} should never return {@code null} and must contain the
     * class name (as defined in Model).
     */
    @Test
    public void testIdStringNotNull() {
        SiftModel model = new SiftModel();
        String id = model.idString();
        assertNotNull(id);
        assertThat(id, containsString("SiftModel"));
    }

    /**
     * Equality and hash‑code contract: two models with identical observable
     * state must be equal and have the same hash code.
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        SiftModel a = new SiftModel();
        a.setTag("same");
        a.setLineNumber(1);
        a.addText("txt");

        SiftModel b = new SiftModel();
        b.setTag("same");
        b.setLineNumber(1);
        b.addText("txt");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // modify one field – equality must break
        b.setTag("different");
        assertNotEquals(a, b);
    }

    /**
     * {@code toString()} should contain the tag (if any) – this is a simple
     * sanity check that the method does not throw.
     */
    @Test
    public void testToStringDoesNotThrow() {
        SiftModel model = new SiftModel();
        model.setTag("myTag");
        String s = model.toString();
        assertNotNull(s);
        assertThat(s, containsString("myTag"));
    }
}
