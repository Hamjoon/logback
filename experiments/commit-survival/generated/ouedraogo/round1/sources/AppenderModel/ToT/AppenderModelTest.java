package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderModel}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Factory method {@code makeNewInstance}</li>
 *   <li>All inherited mutable properties (name, class name, tag, line number, sub‑models)</li>
 *   <li>Behaviour of {@link Model#duplicate(Model)}</li>
 *   <li>Skip/handle flags inherited from {@link Model}</li>
 *   <li>Presence and correctness of the {@link PhaseIndicator} annotation</li>
 *   <li>Edge‑cases such as {@code null} handling and NPE expectations</li>
 * </ul>
 *
 * <p>No mocking frameworks are used – real objects are instantiated directly,
 * as required by the task description.
 */
public class AppenderModelTest {

    /** Helper to create a fully‑initialised AppenderModel instance. */
    private AppenderModel createPopulatedModel() {
        AppenderModel m = new AppenderModel();
        m.setName("myAppender");
        m.setClassName("ch.qos.logback.core.ConsoleAppender");
        m.setTag("appenderTag");
        m.setLineNumber(42);

        // add a simple sub‑model (the base {@link Model} can be instantiated directly)
        Model sub = new Model() {
            // anonymous concrete subclass to satisfy the abstract nature of Model
        };
        sub.setName("subModel");
        m.addSubModel(sub);
        return m;
    }

    /* ---------------------------------------------------------------
     *  1. Test the factory method makeNewInstance()
     * --------------------------------------------------------------- */
    @Test
    public void makeNewInstance_returnsDistinctAppenderModel() {
        AppenderModel original = new AppenderModel();
        AppenderModel copy = original.makeNewInstance();

        assertNotNull("Factory must not return null", copy);
        assertNotSame("Factory must return a new instance", original, copy);
        assertTrue("Returned instance must be of type AppenderModel",
                copy instanceof AppenderModel);
    }

    /* ---------------------------------------------------------------
     *  2. Test inherited name handling (INamedModel contract)
     * --------------------------------------------------------------- */
    @Test
    public void setName_and_getName_workCorrectly() {
        AppenderModel m = new AppenderModel();

        // default is null
        assertNull(m.getName());

        // set a normal name
        m.setName("fileAppender");
        assertEquals("fileAppender", m.getName());

        // set to empty string
        m.setName("");
        assertEquals("", m.getName());

        // set to null again – API does not forbid it
        m.setName(null);
        assertNull(m.getName());
    }

    /* ---------------------------------------------------------------
     *  3. Test class name handling (ComponentModel contract)
     * --------------------------------------------------------------- */
    @Test
    public void setClassName_and_getClassName_workCorrectly() {
        AppenderModel m = new AppenderModel();

        assertNull(m.getClassName());

        m.setClassName("ch.qos.logback.core.FileAppender");
        assertEquals("ch.qos.logback.core.FileAppender", m.getClassName());

        m.setClassName("");
        assertEquals("", m.getClassName());

        m.setClassName(null);
        assertNull(m.getClassName());
    }

    /* ---------------------------------------------------------------
     *  4. Test tag and line number handling (Model contract)
     * --------------------------------------------------------------- */
    @Test
    public void tagAndLineNumber_behaveAsExpected() {
        AppenderModel m = new AppenderModel();

        // defaults
        assertNull(m.getTag());
        assertEquals(0, m.getLineNumber());

        // set values
        m.setTag("myTag");
        m.setLineNumber(123);
        assertEquals("myTag", m.getTag());
        assertEquals(123, m.getLineNumber());

        // edge cases
        m.setTag("");
        m.setLineNumber(-1);
        assertEquals("", m.getTag());
        assertEquals(-1, m.getLineNumber());
    }

    /* ---------------------------------------------------------------
     *  5. Test sub‑model collection handling
     * --------------------------------------------------------------- */
    @Test
    public void subModel_addition_and_retrieval() {
        AppenderModel m = new AppenderModel();
        assertTrue("Initially sub‑model list must be empty", m.getSubModels().isEmpty());

        Model sub1 = new Model() { };
        sub1.setName("sub1");
        m.addSubModel(sub1);

        Model sub2 = new Model() { };
        sub2.setName("sub2");
        m.addSubModel(sub2);

        List<Model> subs = m.getSubModels();
        assertThat(subs, containsInAnyOrder(sub1, sub2));
        assertEquals("sub1", subs.get(0).getName()); // order is preserved
    }

    @Test(expected = NullPointerException.class)
    public void addSubModel_null_throwsNPE() {
        AppenderModel m = new AppenderModel();
        // According to Model.addSubModel contract, null is not accepted.
        m.addSubModel(null);
    }

    /* ---------------------------------------------------------------
     *  6. Test Model.duplicate() – deep copy of mutable fields
     * --------------------------------------------------------------- */
    @Test
    public void duplicate_createsEqualButDistinctInstance() {
        AppenderModel original = createPopulatedModel();
        Model duplicate = Model.duplicate(original);

        assertNotNull(duplicate);
        assertNotSame("duplicate must be a different object", original, duplicate);
        assertTrue("duplicate must be an AppenderModel", duplicate instanceof AppenderModel);

        AppenderModel dup = (AppenderModel) duplicate;

        // primitive / immutable fields must be equal
        assertEquals(original.getName(), dup.getName());
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());

        // sub‑models list must be a different list instance but contain equal elements
        assertNotSame(original.getSubModels(), dup.getSubModels());
        assertEquals(original.getSubModels().size(), dup.getSubModels().size());
        // each sub‑model is duplicated as well (they are simple Model instances)
        for (int i = 0; i < original.getSubModels().size(); i++) {
            Model oSub = original.getSubModels().get(i);
            Model dSub = dup.getSubModels().get(i);
            assertNotSame(oSub, dSub);
            assertEquals(oSub.getName(), dSub.getName());
        }
    }

    @Test(expected = NullPointerException.class)
    public void duplicate_nullArgument_throwsNPE() {
        Model.duplicate(null);
    }

    /* ---------------------------------------------------------------
     *  7. Test skip / handle flags (Model contract)
     * --------------------------------------------------------------- */
    @Test
    public void skipAndHandleFlags_behaveCorrectly() {
        AppenderModel m = new AppenderModel();

        // default state
        assertFalse(m.isSkipped());
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled()); // unhandled when neither skipped nor handled

        // mark as skipped
        m.markAsSkipped();
        assertTrue(m.isSkipped());
        assertFalse(m.isHandled());
        assertFalse(m.isUnhandled());

        // reset and mark as handled
        // there is no explicit reset in the API, so we create a fresh instance
        m = new AppenderModel();
        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isSkipped());
        assertFalse(m.isUnhandled());

        // deepMarkAsSkipped should also set the flag on sub‑models
        AppenderModel parent = new AppenderModel();
        Model child = new Model() { };
        parent.addSubModel(child);
        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    /* ---------------------------------------------------------------
     *  8. Verify the PhaseIndicator annotation
     * --------------------------------------------------------------- */
    @Test
    public void classIsAnnotatedWithPhaseIndicator_SECOND() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Phase must be SECOND",
                ProcessingPhase.SECOND, annotation.phase());
    }

    /* ---------------------------------------------------------------
     *  9. Test toString(), hashCode() and equals() contract (inherited)
     * --------------------------------------------------------------- */
    @Test
    public void equalsHashCodeAndToString_consistency() {
        AppenderModel a = createPopulatedModel();
        AppenderModel b = createPopulatedModel();

        // They have identical content, so equals should be true
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // toString should contain class name and at least the name field
        String s = a.toString();
        assertThat(s, containsString("AppenderModel"));
        assertThat(s, containsString("myAppender"));
    }
}
