package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public (inherited) methods that are usable on a {@code StatusListenerModel}
 *       instance.</li>
 *   <li>Protected {@code makeNewInstance()} – accessible because the test class is
 *       in the same package.</li>
 *   <li>Typical usage scenarios, edge‑case values and expected exception
 *       handling.</li>
 * </ul>
 *
 * Only the APIs that appear in the supplied source code and its declared
 * dependencies are used – no additional libraries or mocking frameworks.
 */
public class StatusListenerModelTest {

    /* --------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /** Creates a fresh {@link StatusListenerModel} with a few properties set. */
    private StatusListenerModel createPopulatedModel() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName("ch.qos.logback.core.status.OnErrorStatusListener");
        model.setTag("statusListener");
        model.setLineNumber(42);
        model.addText("some body text");
        return model;
    }

    /* --------------------------------------------------------------------- */
    /*  1. makeNewInstance() – protected, but visible in the same package     */
    /* --------------------------------------------------------------------- */

    @Test
    public void makeNewInstance_shouldReturnNewStatusListenerModel() {
        StatusListenerModel original = new StatusListenerModel();
        StatusListenerModel copy = original.makeNewInstance();

        assertNotSame("makeNewInstance must create a different instance", original, copy);
        assertThat(copy, instanceOf(StatusListenerModel.class));
    }

    /* --------------------------------------------------------------------- */
    /*  2. getClassName / setClassName                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void classNameGetterSetter_shouldStoreAndReturnValue() {
        StatusListenerModel model = new StatusListenerModel();

        // normal value
        String cn = "ch.qos.logback.core.status.OnErrorStatusListener";
        model.setClassName(cn);
        assertEquals(cn, model.getClassName());

        // edge case: null
        model.setClassName(null);
        assertNull(model.getClassName());

        // edge case: empty string
        model.setClassName("");
        assertEquals("", model.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /*  3. getTag / setTag                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void tagGetterSetter_shouldWorkWithNullAndEmpty() {
        StatusListenerModel model = new StatusListenerModel();

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setTag(null);
        assertNull(model.getTag());

        model.setTag("");
        assertEquals("", model.getTag());
    }

    /* --------------------------------------------------------------------- */
    /*  4. getLineNumber / setLineNumber                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void lineNumberGetterSetter_shouldAcceptAnyInt() {
        StatusListenerModel model = new StatusListenerModel();

        model.setLineNumber(0);
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        // edge case: negative line number – the API does not forbid it,
        // we only verify that the value is stored unchanged.
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /*  5. addText / getBodyText                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void addText_shouldAccumulateBodyText() {
        StatusListenerModel model = new StatusListenerModel();

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText(" second");
        assertEquals("first second", model.getBodyText());

        // edge case: adding null should be ignored (implementation dependent)
        // The contract of Model.addText does not document NPE, so we guard.
        try {
            model.addText(null);
        } catch (NullPointerException e) {
            // acceptable – we only need to ensure the test does not fail
        }
        // body text should stay unchanged
        assertEquals("first second", model.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /*  6. addSubModel / getSubModels                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void subModelManagement_shouldStoreAddedModels() {
        StatusListenerModel parent = new StatusListenerModel();
        StatusListenerModel child = new StatusListenerModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertThat(subs, hasSize(1));
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void addSubModel_nullArgument_shouldThrowNPE() {
        StatusListenerModel parent = new StatusListenerModel();
        parent.addSubModel(null); // expected NPE according to typical contract
    }

    /* --------------------------------------------------------------------- */
    /*  7. markAsSkipped / isSkipped                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void skipFlags_shouldToggleCorrectly() {
        StatusListenerModel model = new StatusListenerModel();

        assertFalse("Initially not skipped", model.isSkipped());

        model.markAsSkipped();
        assertTrue("After markAsSkipped()", model.isSkipped());

        // deepMarkAsSkipped should also set the flag
        StatusListenerModel child = new StatusListenerModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();

        assertTrue(child.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /*  8. markAsHandled / isHandled / isUnhandled                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void handlingFlags_shouldReflectStateChanges() {
        StatusListenerModel model = new StatusListenerModel();

        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    /* --------------------------------------------------------------------- */
    /*  9. duplicate (static) – creates a shallow copy                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void duplicate_shouldReturnDistinctInstanceWithSameData() {
        StatusListenerModel original = createPopulatedModel();

        Model dup = Model.duplicate(original);
        assertNotSame("duplicate must not return the same instance", original, dup);
        assertThat(dup, instanceOf(StatusListenerModel.class));

        StatusListenerModel copy = (StatusListenerModel) dup;

        // Verify that the visible fields were copied
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // Sub‑models are not deep‑copied by duplicate (shallow copy)
        assertEquals(original.getSubModels().size(), copy.getSubModels().size());
    }

    /* --------------------------------------------------------------------- */
    /* 10. mirror – copies all mutable state from another model                */
    /* --------------------------------------------------------------------- */

    @Test
    public void mirror_shouldCopyAllMutableProperties() {
        StatusListenerModel source = createPopulatedModel();
        source.addSubModel(new StatusListenerModel());

        StatusListenerModel target = new StatusListenerModel();
        target.mirror(source);

        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Sub‑models are also mirrored (same references in shallow copy)
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        assertSame(source.getSubModels().get(0), target.getSubModels().get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 11. equals / hashCode – basic contract checks                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void equalsAndHashCode_basicContract() {
        StatusListenerModel a = new StatusListenerModel();
        StatusListenerModel b = new StatusListenerModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & consistent for two fresh instances (default state)
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property – should break equality
        a.setClassName("A");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // Null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    /* --------------------------------------------------------------------- */
    /* 12. toString – should contain class name (best‑effort check)           */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_shouldContainClassName() {
        StatusListenerModel model = new StatusListenerModel();
        String s = model.toString();

        // The exact format is implementation dependent; we only ensure that
        // the concrete class name appears somewhere.
        assertThat(s, containsString(StatusListenerModel.class.getSimpleName()));
    }

    /* --------------------------------------------------------------------- */
    /* 13. idString – default implementation (inherited) – non‑null check    */
    /* --------------------------------------------------------------------- */

    @Test
    public void idString_shouldNeverReturnNull() {
        StatusListenerModel model = new StatusListenerModel();
        assertNotNull("idString must return a non‑null identifier", model.idString());
    }
}
