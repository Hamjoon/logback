package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModel}.
 * The tests exercise the concrete implementation as well as all inherited
 * behaviour from {@link ComponentModel} and {@link Model}.
 */
public class SequenceNumberGeneratorModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a new, distinct instance
     * of the concrete class.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        ComponentModel copy = original.makeNewInstance(); // protected – accessible because test is in same package

        assertNotSame("makeNewInstance should not return the same reference", original, copy);
        assertTrue("Returned instance must be a SequenceNumberGeneratorModel",
                copy instanceof SequenceNumberGeneratorModel);
    }

    /**
     * Default values of a freshly created model.
     */
    @Test
    public void testDefaultState() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        assertNull("className should be null by default", model.getClassName());
        assertNull("tag should be null by default", model.getTag());
        assertEquals("lineNumber should be 0 by default", 0, model.getLineNumber());
        assertTrue("subModels list should be empty", model.getSubModels().isEmpty());
        assertNull("bodyText should be null by default", model.getBodyText());
        assertFalse("isSkipped should be false by default", model.isSkipped());
        assertFalse("isHandled should be false by default", model.isHandled());
        assertTrue("isUnhandled should be true when not handled", model.isUnhandled());
    }

    /**
     * Test getters and setters for mutable properties.
     */
    @Test
    public void testMutators() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        model.setClassName("my.Class");
        assertEquals("my.Class", model.getClassName());

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        model.addText("some body text");
        assertEquals("some body text", model.getBodyText());

        Model sub = new SequenceNumberGeneratorModel();
        model.addSubModel(sub);
        List<Model> subs = model.getSubModels();
        assertEquals(1, subs.size());
        assertSame(sub, subs.get(0));
    }

    /**
     * Verify the skip/handled lifecycle methods.
     */
    @Test
    public void testSkipAndHandledFlags() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // skip
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        // deep skip should also set the flag (no sub‑models yet)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    /**
     * The {@code mirror} method should copy all relevant state from another model.
     */
    @Test
    public void testMirrorCopiesState() {
        SequenceNumberGeneratorModel source = new SequenceNumberGeneratorModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("source text");
        Model sub = new SequenceNumberGeneratorModel();
        source.addSubModel(sub);
        source.markAsHandled();

        SequenceNumberGeneratorModel target = new SequenceNumberGeneratorModel();
        target.mirror(source); // protected – accessible because same package

        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(source.isHandled(), target.isHandled());
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        // sub‑model references are copied (shallow copy)
        assertSame(source.getSubModels().get(0), target.getSubModels().get(0));
    }

    /**
     * The static {@code duplicate} method should produce a deep‑ish copy.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctObject() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("dup body");
        original.markAsHandled();

        Model dupModel = Model.duplicate(original); // returns a Model
        assertNotSame("duplicate must not be the same reference", original, dupModel);
        assertTrue(dupModel instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel duplicate = (SequenceNumberGeneratorModel) dupModel;

        // Equality contract (as defined by Model/ComponentModel) should hold
        assertEquals(original, duplicate);
        assertEquals(original.hashCode(), duplicate.hashCode());

        // Verify that mutable fields match
        assertEquals(original.getClassName(), duplicate.getClassName());
        assertEquals(original.getTag(), duplicate.getTag());
        assertEquals(original.getLineNumber(), duplicate.getLineNumber());
        assertEquals(original.getBodyText(), duplicate.getBodyText());
        assertEquals(original.isHandled(), duplicate.isHandled());
    }

    /**
     * Equality and hashCode must be consistent: equal objects have same hash,
     * and a change in any significant field breaks equality.
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        SequenceNumberGeneratorModel a = new SequenceNumberGeneratorModel();
        a.setClassName("A");
        a.setTag("tag");
        a.setLineNumber(1);
        a.addText("text");

        SequenceNumberGeneratorModel b = new SequenceNumberGeneratorModel();
        b.setClassName("A");
        b.setTag("tag");
        b.setLineNumber(1);
        b.addText("text");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // modify one field and verify inequality
        b.setLineNumber(2);
        assertNotEquals(a, b);
        // hashCodes may differ; we only assert they are not required to be equal
    }

    /**
     * Basic sanity check for {@code toString()} – it should contain the class name.
     */
    @Test
    public void testToStringContainsClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        String str = model.toString();
        assertThat(str, containsString(SequenceNumberGeneratorModel.class.getSimpleName()));
    }
}
