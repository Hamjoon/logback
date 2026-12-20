package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh, non‑null
     * {@link EventEvaluatorModel} that is of the correct type and does not share
     * mutable state with the originating instance.
     */
    @Test
    public void testMakeNewInstanceCreatesIndependentObject() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("originalName");
        original.setClassName("originalClass");

        EventEvaluatorModel copy = original.makeNewInstance();

        // basic sanity checks
        assertNotNull("makeNewInstance should never return null", copy);
        assertThat(copy, instanceOf(EventEvaluatorModel.class));

        // the copy must be a distinct instance
        assertNotSame("copy must be a different object than original", original, copy);

        // mutable properties must not be copied automatically
        assertNull("name of new instance should be null by default", copy.getName());
        assertNull("className of new instance should be null by default", copy.getClassName());
    }

    /**
     * Ensure that the {@code name} property (declared in {@link INamedModel})
     * can be set and retrieved correctly, and that {@code setName(null)} is
     * tolerated (the contract of the underlying model permits null values).
     */
    @Test
    public void testNamePropertyRoundTrip() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // normal value
        model.setName("myEvaluator");
        assertEquals("myEvaluator", model.getName());

        // edge case: null name
        model.setName(null);
        assertNull("getName should return null after setting null", model.getName());
    }

    /**
     * Verify that the {@code className} property (declared in {@link ComponentModel})
     * behaves similarly to {@code name}.
     */
    @Test
    public void testClassNamePropertyRoundTrip() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        model.setClassName("ch.qos.logback.core.model.MyEvaluator");
        assertEquals("ch.qos.logback.core.model.MyEvaluator", model.getClassName());

        model.setClassName(null);
        assertNull("getClassName should return null after setting null", model.getClassName());
    }

    /**
     * Test the {@code mirror} method inherited from {@link Model}. The method should
     * copy all mutable fields from the source model to the target model.
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        EventEvaluatorModel source = new EventEvaluatorModel();
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");

        EventEvaluatorModel target = new EventEvaluatorModel();
        // before mirroring the target should have default values
        assertNull(target.getName());
        assertNull(target.getClassName());
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertTrue(target.getBodyText().isEmpty());

        // perform mirroring
        target.mirror(source);

        // verify that fields have been copied
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
    }

    /**
     * The {@code duplicate} static helper should return a deep copy of a non‑null
     * model and throw a {@link NullPointerException} when passed {@code null}.
     */
    @Test
    public void testDuplicateCreatesDeepCopyOrThrows() {
        EventEvaluatorModel original = new EventEvaluatorModel();
        original.setName("dupName");
        original.setClassName("dupClass");
        original.setTag("dupTag");
        original.setLineNumber(99);
        original.addText("duplicate body");

        Model duplicated = Model.duplicate(original);

        // the duplicate must be a distinct object but of the same concrete type
        assertNotSame("duplicate must not be the same instance", original, duplicated);
        assertThat(duplicated, instanceOf(EventEvaluatorModel.class));

        EventEvaluatorModel dupCasted = (EventEvaluatorModel) duplicated;
        // all fields should be equal
        assertEquals(original.getName(), dupCasted.getName());
        assertEquals(original.getClassName(), dupCasted.getClassName());
        assertEquals(original.getTag(), dupCasted.getTag());
        assertEquals(original.getLineNumber(), dupCasted.getLineNumber());
        assertEquals(original.getBodyText(), dupCasted.getBodyText());

        // null argument must cause NPE
        try {
            Model.duplicate(null);
            fail("Model.duplicate(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    /**
     * Verify that {@code equals} and {@code hashCode} are consistent:
     * two models with identical state must be equal and have the same hash code,
     * while differing state must break equality.
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        EventEvaluatorModel a = new EventEvaluatorModel();
        a.setName("same");
        a.setClassName("classA");

        EventEvaluatorModel b = new EventEvaluatorModel();
        b.setName("same");
        b.setClassName("classA");

        EventEvaluatorModel c = new EventEvaluatorModel();
        c.setName("different");
        c.setClassName("classA");

        // equality reflexive
        assertTrue(a.equals(a));

        // equality symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // hashCode consistent with equality
        assertEquals(a.hashCode(), b.hashCode());

        // inequality
        assertFalse(a.equals(c));
        assertNotEquals(a.hashCode(), c.hashCode());

        // comparison with null and unrelated type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    /**
     * {@code toString} should contain the concrete class name and, when a name
     * is set, also the name value. This makes debugging output more useful.
     */
    @Test
    public void testToStringContainsClassNameAndOptionalName() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        String defaultString = model.toString();
        assertThat(defaultString, containsString(EventEvaluatorModel.class.getSimpleName()));

        model.setName("debugName");
        String withName = model.toString();
        assertThat(withName, containsString(EventEvaluatorModel.class.getSimpleName()));
        assertThat(withName, containsString("debugName"));
    }

    /**
     * Verify the skip/handle flags inherited from {@link Model} work as expected.
     */
    @Test
    public void testSkipAndHandleFlagsBehaviour() {
        EventEvaluatorModel model = new EventEvaluatorModel();

        // initial state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deep mark as skipped should also set the flag (no sub‑models here)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());

        // unhandled flag should be false once handled
        assertFalse(model.isUnhandled());
    }
}
