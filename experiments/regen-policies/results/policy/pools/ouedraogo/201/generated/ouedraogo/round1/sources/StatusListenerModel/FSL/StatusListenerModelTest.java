package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModel}.
 * The tests exercise the behaviour inherited from {@link ComponentModel}
 * and {@link Model} as well as the overridden {@code makeNewInstance()}
 * method.
 */
public class StatusListenerModelTest {

    /* --------------------------------------------------------------------- *
     *  Helper methods
     * --------------------------------------------------------------------- */

    /** Creates a fully‑populated {@link StatusListenerModel} used by several tests. */
    private StatusListenerModel createPopulatedModel() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName("com.example.MyStatusListener");
        model.setTag("myTag");
        model.setLineNumber(42);
        model.addText("some body text");

        // add a sub‑model to test deep operations
        StatusListenerModel sub = new StatusListenerModel();
        sub.setClassName("com.example.SubListener");
        sub.setTag("subTag");
        sub.setLineNumber(99);
        sub.addText("sub body");
        model.addSubModel(sub);

        return model;
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the overridden makeNewInstance()
     * --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesCorrectType() {
        StatusListenerModel original = new StatusListenerModel();
        // makeNewInstance is protected; we are in the same package, so we can call it directly.
        StatusListenerModel copy = original.makeNewInstance();
        assertNotNull(copy);
        assertTrue(copy instanceof StatusListenerModel);
        // The newly created instance must be distinct.
        assertNotSame(original, copy);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for ComponentModel / Model basic getters & setters
     * --------------------------------------------------------------------- */

    @Test
    public void testClassNameGetterSetter() {
        StatusListenerModel model = new StatusListenerModel();
        assertNull(model.getClassName());

        model.setClassName("org.example.Listener");
        assertEquals("org.example.Listener", model.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        StatusListenerModel model = new StatusListenerModel();
        assertNull(model.getTag());

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        StatusListenerModel model = new StatusListenerModel();
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    @Test
    public void testBodyTextHandling() {
        StatusListenerModel model = new StatusListenerModel();
        assertNull(model.getBodyText());

        model.addText("first");
        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    @Test
    public void testSubModelManagement() {
        StatusListenerModel parent = new StatusListenerModel();
        assertTrue(parent.getSubModels().isEmpty());

        StatusListenerModel child = new StatusListenerModel();
        parent.addSubModel(child);
        assertEquals(1, parent.getSubModels().size());
        assertSame(child, parent.getSubModels().get(0));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for skip / handle flags (including deep variants)
     * --------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        StatusListenerModel model = new StatusListenerModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        StatusListenerModel parent = createPopulatedModel();
        // initially none are skipped
        assertFalse(parent.isSkipped());
        assertFalse(parent.getSubModels().get(0).isSkipped());

        parent.deepMarkAsSkipped();

        // both parent and child must be marked
        assertTrue(parent.isSkipped());
        assertTrue(parent.getSubModels().get(0).isSkipped());
    }

    @Test
    public void testHandledFlags() {
        StatusListenerModel model = new StatusListenerModel();
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled()); // default is unhandled

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for mirror() – copies all mutable state from another model
     * --------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        StatusListenerModel source = createPopulatedModel();
        StatusListenerModel target = new StatusListenerModel();

        // before mirroring target should have default values
        assertNull(target.getClassName());
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertTrue(target.getSubModels().isEmpty());
        assertNull(target.getBodyText());

        // perform mirroring
        target.mirror(source);

        // verify that primitive / simple fields are copied
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // verify that sub‑models are also mirrored (deep copy)
        assertEquals(1, target.getSubModels().size());
        Model mirroredSub = target.getSubModels().get(0);
        Model originalSub = source.getSubModels().get(0);
        assertNotSame(originalSub, mirroredSub);
        assertEquals(originalSub.getClassName(), mirroredSub.getClassName());
        assertEquals(originalSub.getTag(), mirroredSub.getTag());
        assertEquals(originalSub.getLineNumber(), mirroredSub.getLineNumber());
        assertEquals(originalSub.getBodyText(), mirroredSub.getBodyText());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for Model.duplicate – should return a deep copy
     * --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesDeepCopy() {
        StatusListenerModel original = createPopulatedModel();

        Model dup = Model.duplicate(original);
        assertNotNull(dup);
        assertTrue(dup instanceof StatusListenerModel);
        StatusListenerModel copy = (StatusListenerModel) dup;

        // The copy must be equal but not the same instance
        assertEquals(original, copy);
        assertNotSame(original, copy);

        // Mutating the copy must not affect the original (deep copy verification)
        copy.setClassName("changed");
        assertNotEquals(original.getClassName(), copy.getClassName());

        // Sub‑model independence
        StatusListenerModel originalSub = (StatusListenerModel) original.getSubModels().get(0);
        StatusListenerModel copySub = (StatusListenerModel) copy.getSubModels().get(0);
        copySub.setTag("newSubTag");
        assertNotEquals(originalSub.getTag(), copySub.getTag());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for equals() and hashCode()
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeConsistency() {
        StatusListenerModel a = createPopulatedModel();
        StatusListenerModel b = createPopulatedModel();

        // Both have same content, therefore equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Changing a field breaks equality
        b.setLineNumber(999);
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // Equality with self and non‑null checks
        assertEquals(a, a);
        assertNotEquals(a, null);
        assertNotEquals(a, "some string");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for toString() – ensure it returns a non‑null, informative string
     * --------------------------------------------------------------------- */

    @Test
    public void testToStringProvidesUsefulInformation() {
        StatusListenerModel model = createPopulatedModel();
        String s = model.toString();
        assertNotNull(s);
        // The string should contain the class name and at least one of the set fields
        MatcherAssert.assertThat(s, anyOf(
                containsString("StatusListenerModel"),
                containsString("com.example.MyStatusListener"),
                containsString("myTag")
        ));
    }
}
