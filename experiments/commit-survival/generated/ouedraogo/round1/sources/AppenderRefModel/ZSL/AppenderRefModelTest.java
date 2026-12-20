package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Objects;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderRefModelTest {

    /**
     * Verify basic getter / setter for the {@code ref} property.
     */
    @Test
    public void testGetSetRef() {
        AppenderRefModel model = new AppenderRefModel();
        assertNull("Initial ref should be null", model.getRef());

        String testRef = "myAppender";
        model.setRef(testRef);
        assertEquals("Getter should return the value set by setter", testRef, model.getRef());
    }

    /**
     * The {@code makeNewInstance} method must create a fresh {@link AppenderRefModel}
     * with default state (i.e. {@code ref == null} and no Model attributes set).
     */
    @Test
    public void testMakeNewInstance() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("originalRef");
        original.setTag("originalTag");
        original.setLineNumber(123);

        AppenderRefModel newInstance = original.makeNewInstance();

        assertNotSame("makeNewInstance should return a new object", original, newInstance);
        assertTrue("New instance must be of type AppenderRefModel", newInstance instanceof AppenderRefModel);
        assertNull("New instance should have default ref == null", newInstance.getRef());
        assertNull("New instance should have default tag == null", newInstance.getTag());
        assertEquals("Default line number should be 0", 0, newInstance.getLineNumber());
    }

    /**
     * The {@code mirror} method must copy both the {@code ref} field
     * and the fields defined in the superclass {@link Model}.
     */
    @Test
    public void testMirrorCopiesAllRelevantState() {
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("sourceRef");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");
        source.addSubModel(new AppenderRefModel()); // just to have a sub‑model

        AppenderRefModel target = new AppenderRefModel();
        target.setRef("targetRef"); // set a different value to ensure it gets overwritten
        target.setTag("targetTag");
        target.setLineNumber(0);
        target.addText("old text");

        // invoke the protected mirror method (same package => direct access)
        target.mirror(source);

        // verify that AppenderRefModel specific field is copied
        assertEquals("ref should be mirrored", source.getRef(), target.getRef());

        // verify that Model fields are also mirrored
        assertEquals("tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("lineNumber should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("body text should be mirrored", source.getBodyText(), target.getBodyText());
        assertEquals("sub‑models list size should be mirrored", source.getSubModels().size(),
                target.getSubModels().size());
    }

    /**
     * Equals contract tests:
     * - reflexive, symmetric, transitive,
     * - comparison with null,
     * - comparison with different class,
     * - equality only when both superclass state and {@code ref} match.
     */
    @Test
    public void testEqualsAndHashCode() {
        AppenderRefModel a = new AppenderRefModel();
        a.setRef("sameRef");
        a.setTag("sameTag");
        a.setLineNumber(7);

        AppenderRefModel b = new AppenderRefModel();
        b.setRef("sameRef");
        b.setTag("sameTag");
        b.setLineNumber(7);

        AppenderRefModel c = new AppenderRefModel();
        c.setRef("sameRef");
        c.setTag("sameTag");
        c.setLineNumber(7);

        // reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // symmetric
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));

        // transitive
        assertTrue("b equals c", b.equals(c));
        assertTrue("a equals c (transitive)", a.equals(c));

        // consistency with hashCode
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // inequality with null
        assertFalse("Object must not be equal to null", a.equals(null));

        // inequality with different class
        assertFalse("Object must not be equal to a plain Model", a.equals(new Model()));

        // inequality when ref differs
        AppenderRefModel diffRef = new AppenderRefModel();
        diffRef.setRef("differentRef");
        diffRef.setTag("sameTag");
        diffRef.setLineNumber(7);
        assertFalse("Objects with different ref must not be equal", a.equals(diffRef));

        // inequality when superclass state differs (different tag)
        AppenderRefModel diffTag = new AppenderRefModel();
        diffTag.setRef("sameRef");
        diffTag.setTag("differentTag");
        diffTag.setLineNumber(7);
        assertFalse("Objects with different tag must not be equal", a.equals(diffTag));

        // inequality when lineNumber differs
        AppenderRefModel diffLine = new AppenderRefModel();
        diffLine.setRef("sameRef");
        diffLine.setTag("sameTag");
        diffLine.setLineNumber(99);
        assertFalse("Objects with different lineNumber must not be equal", a.equals(diffLine));
    }

    /**
     * The static {@code Model.duplicate} method should create a deep copy
     * that is equal (by {@code equals}) but not the same instance.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("dupRef");
        original.setTag("dupTag");
        original.setLineNumber(88);
        original.addText("duplicate body");
        original.addSubModel(new AppenderRefModel());

        Model copy = Model.duplicate(original);

        assertNotSame("duplicate should return a new instance", original, copy);
        assertTrue("duplicate must be instance of AppenderRefModel", copy instanceof AppenderRefModel);
        assertEquals("duplicate should be equal to original", original, copy);
        assertEquals("hashCode of duplicate must match original", original.hashCode(), copy.hashCode());

        // Mutate original and ensure copy does not reflect the change (deep copy)
        original.setRef("changedRef");
        original.setTag("changedTag");
        original.setLineNumber(0);
        assertNotEquals("After mutation, copy must remain unchanged", original, copy);
    }

    /**
     * Verify that the class is annotated with {@link PhaseIndicator}
     * and that the phase value equals {@link ProcessingPhase#SECOND}.
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderRefModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("PhaseIndicator should specify ProcessingPhase.SECOND",
                ProcessingPhase.SECOND, annotation.phase());
    }

    /**
     * Ensure that {@code hashCode} respects the {@code ref} field and the
     * superclass implementation. Changing the {@code ref} must change the hash.
     */
    @Test
    public void testHashCodeChangesWhenRefChanges() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("first");
        int hash1 = model.hashCode();

        model.setRef("second");
        int hash2 = model.hashCode();

        assertNotEquals("hashCode should change when ref changes", hash1, hash2);
    }

    /**
     * Exercise the {@code toString} inherited from {@link Model} just to guarantee
     * that it does not throw and contains the class name. This is a sanity check.
     */
    @Test
    public void testToStringDoesNotThrow() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("any");
        String result = model.toString();
        assertNotNull("toString should return a non‑null string", result);
        assertThat("toString should contain class name", result, containsString(AppenderRefModel.class.getSimpleName()));
    }
}
