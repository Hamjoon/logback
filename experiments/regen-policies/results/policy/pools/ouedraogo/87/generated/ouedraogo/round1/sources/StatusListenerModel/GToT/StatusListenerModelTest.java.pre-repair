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
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>Typical use‑cases</li>
 *   <li>Edge‑cases (null values, empty strings, negative numbers)</li>
 *   <li>Exception‑handling scenarios (e.g. adding a {@code null} sub‑model)</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()} method via reflection</li>
 * </ul>
 */
public class StatusListenerModelTest {

    /** Helper to create a fresh instance for each test. */
    private StatusListenerModel newModel() {
        return new StatusListenerModel();
    }

    /* --------------------------------------------------------------------- */
    /*  1.  Default state of a newly created StatusListenerModel            */
    /* --------------------------------------------------------------------- */
    @Test
    public void defaultState() {
        StatusListenerModel model = newModel();

        // ComponentModel defaults
        assertNull("className should be null initially", model.getClassName());

        // Model defaults
        assertNull("tag should be null initially", model.getTag());
        assertEquals("lineNumber should default to 0", 0, model.getLineNumber());
        assertTrue("subModels list should be empty", model.getSubModels().isEmpty());
        assertEquals("body text should be empty", "", model.getBodyText());
        assertFalse("model should not be marked as skipped", model.isSkipped());
        assertFalse("model should not be marked as handled", model.isHandled());
        assertTrue("model should be unhandled by default", model.isUnhandled());
    }

    /* --------------------------------------------------------------------- */
    /*  2.  setClassName / getClassName                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void setAndGetClassName() {
        StatusListenerModel model = newModel();

        model.setClassName("com.example.Listener");
        assertEquals("com.example.Listener", model.getClassName());

        // edge case: empty string
        model.setClassName("");
        assertEquals("", model.getClassName());

        // edge case: null
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  setTag / getTag                                                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void setAndGetTag() {
        StatusListenerModel model = newModel();

        model.setTag("statusListener");
        assertEquals("statusListener", model.getTag());

        // edge case: empty string
        model.setTag("");
        assertEquals("", model.getTag());

        // edge case: null
        model.setTag(null);
        assertNull(model.getTag());
    }

    /* --------------------------------------------------------------------- */
    /*  4.  setLineNumber / getLineNumber                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void setAndGetLineNumber() {
        StatusListenerModel model = newModel();

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // edge case: negative line number (allowed by the API, just store it)
        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /*  5.  addSubModel / getSubModels                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void addAndRetrieveSubModels() {
        StatusListenerModel parent = newModel();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, contains(child1, child2));
    }

    @Test(expected = NullPointerException.class)
    public void addNullSubModelThrowsException() {
        StatusListenerModel parent = newModel();
        // According to Model.addSubModel contract, a null argument should NPE
        parent.addSubModel(null);
    }

    /* --------------------------------------------------------------------- */
    /*  6.  addText / getBodyText                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void addTextAndGetBodyText() {
        StatusListenerModel model = newModel();

        model.addText("first");
        model.addText(" second");
        assertEquals("first second", model.getBodyText());

        // edge case: adding empty string should leave body unchanged
        model.addText("");
        assertEquals("first second", model.getBodyText());

        // edge case: adding null should be ignored (Model implementation does nothing)
        model.addText(null);
        assertEquals("first second", model.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /*  7.  markAsSkipped / isSkipped                                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void markAsSkipped() {
        StatusListenerModel model = newModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /*  8.  markAsHandled / isHandled / isUnhandled                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void markAsHandled() {
        StatusListenerModel model = newModel();

        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    /* --------------------------------------------------------------------- */
    /*  9.  deepMarkAsSkipped propagates to children                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void deepMarkAsSkippedPropagates() {
        StatusListenerModel parent = newModel();
        Model child = new Model();
        parent.addSubModel(child);

        // Pre‑condition
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /* 10. duplicate creates a shallow copy with same state                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void duplicateCopiesState() {
        StatusListenerModel original = newModel();
        original.setClassName("orig");
        original.setTag("tag");
        original.setLineNumber(7);
        original.addText("hello");
        original.markAsSkipped();

        Model copy = Model.duplicate(original);

        // The duplicate should be a different object but of the same concrete type
        assertNotSame(original, copy);
        assertTrue(copy instanceof StatusListenerModel);

        StatusListenerModel copyCast = (StatusListenerModel) copy;
        assertEquals("orig", copyCast.getClassName());
        assertEquals("tag", copyCast.getTag());
        assertEquals(7, copyCast.getLineNumber());
        assertEquals("hello", copyCast.getBodyText());
        assertTrue(copyCast.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /* 11. makeNewInstance via reflection returns a fresh instance          */
    /* --------------------------------------------------------------------- */
    @Test
    public void makeNewInstanceCreatesFreshInstance() throws Exception {
        StatusListenerModel model = newModel();

        // The method is protected; use reflection to invoke it
        java.lang.reflect.Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInst = m.invoke(model);

        assertNotNull(newInst);
        assertTrue(newInst instanceof StatusListenerModel);
        assertNotSame(model, newInst);
    }

    /* --------------------------------------------------------------------- */
    /* 12. equals / hashCode contract                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void equalsAndHashCode() {
        StatusListenerModel a = newModel();
        StatusListenerModel b = newModel();

        // initially equal (both default)
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a property – they should no longer be equal
        a.setClassName("X");
        assertNotEquals(a, b);
        // hashCodes may differ; we only assert that equal objects keep equal hashCodes
        b.setClassName("X");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /* 13. toString contains class name for debugging purposes               */
    /* --------------------------------------------------------------------- */
    @Test
    public void toStringContainsClassName() {
        StatusListenerModel model = newModel();
        model.setClassName("my.Listener");
        String s = model.toString();

        // The exact format is implementation‑dependent; we only require that
        // it mentions the class name we set.
        assertThat(s, containsString("my.Listener"));
        // also it should contain the simple class name
        assertThat(s, containsString(StatusListenerModel.class.getSimpleName()));
    }
}
