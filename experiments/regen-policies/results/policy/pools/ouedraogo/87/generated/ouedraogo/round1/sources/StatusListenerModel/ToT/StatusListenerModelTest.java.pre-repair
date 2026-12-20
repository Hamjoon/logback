package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModel}.
 *
 * <p>The tests exercise:
 * <ul>
 *   <li>the overridden {@code makeNewInstance()}</li>
 *   <li>behaviour inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>state‑changing methods such as {@code setClassName}, {@code addSubModel},
 *       {@code markAsSkipped}, {@code markAsHandled}, etc.</li>
 *   <li>utility methods {@code duplicate}, {@code equals}, {@code hashCode},
 *       {@code toString}</li>
 * </ul>
 *
 * <p>Only the public API shown in the prompt is used – no mocking, no external
 * libraries beyond JUnit, Hamcrest and the classes themselves.
 */
public class StatusListenerModelTest {

    /** Helper to create a fresh, minimally‑initialised instance. */
    private StatusListenerModel newInstance() {
        return new StatusListenerModel();
    }

    // -----------------------------------------------------------------------
    //  makeNewInstance()
    // -----------------------------------------------------------------------
    @Test
    public void makeNewInstance_returnsNewStatusListenerModel() {
        StatusListenerModel original = newInstance();
        StatusListenerModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertThat(copy, instanceOf(StatusListenerModel.class));

        // The copy should have default values (null / 0) just like a brand‑new instance
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getSubModels().isEmpty());
        assertNull(copy.getBodyText());
        assertFalse(copy.isSkipped());
        assertFalse(copy.isHandled());
    }

    // -----------------------------------------------------------------------
    //  getClassName / setClassName
    // -----------------------------------------------------------------------
    @Test
    public void setAndGetClassName_roundTrip() {
        StatusListenerModel model = newInstance();
        String className = "ch.qos.logback.core.status.OnConsoleStatusListener";

        model.setClassName(className);
        assertEquals(className, model.getClassName());

        // Changing the value should be reflected immediately
        String other = "another.ClassName";
        model.setClassName(other);
        assertEquals(other, model.getClassName());
    }

    // -----------------------------------------------------------------------
    //  tag and lineNumber handling
    // -----------------------------------------------------------------------
    @Test
    public void tagAndLineNumber_areStoredCorrectly() {
        StatusListenerModel model = newInstance();

        model.setTag("statusListener");
        model.setLineNumber(42);

        assertEquals("statusListener", model.getTag());
        assertEquals(42, model.getLineNumber());
    }

    // -----------------------------------------------------------------------
    //  sub‑model management
    // -----------------------------------------------------------------------
    @Test
    public void addSubModel_andGetSubModels_behaveAsExpected() {
        StatusListenerModel parent = newInstance();
        StatusListenerModel child1 = newInstance();
        StatusListenerModel child2 = newInstance();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    // -----------------------------------------------------------------------
    //  body text handling
    // -----------------------------------------------------------------------
    @Test
    public void addText_andGetBodyText_workCorrectly() {
        StatusListenerModel model = newInstance();

        model.addText("first");
        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    // -----------------------------------------------------------------------
    //  skip / handled flags
    // -----------------------------------------------------------------------
    @Test
    public void skipAndHandledFlags_transitionCorrectly() {
        StatusListenerModel model = newInstance();

        // default state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        // a skipped model is not automatically handled
        assertFalse(model.isHandled());

        // deepMarkAsSkipped should also set the flag (no sub‑models yet)
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
    }

    // -----------------------------------------------------------------------
    //  duplicate (static) – shallow copy
    // -----------------------------------------------------------------------
    @Test
    public void duplicate_createsEqualButDistinctInstance() {
        StatusListenerModel original = newInstance();
        original.setClassName("foo.Bar");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("hello");
        original.addSubModel(newInstance());

        Model copy = Model.duplicate(original);

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertThat(copy, instanceOf(StatusListenerModel.class));

        StatusListenerModel dup = (StatusListenerModel) copy;

        // All simple fields must be equal
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());

        // Sub‑model list must be equal in content but not the same list object
        assertEquals(original.getSubModels(), dup.getSubModels());
        assertNotSame(original.getSubModels(), dup.getSubModels());
    }

    // -----------------------------------------------------------------------
    //  equals / hashCode contract
    // -----------------------------------------------------------------------
    @Test
    public void equalsAndHashCode_respectObjectState() {
        StatusListenerModel a = newInstance();
        StatusListenerModel b = newInstance();

        // Initially both are equal (all default fields)
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field on one instance – they should diverge
        a.setClassName("different");
        assertNotEquals(a, b);
        // hashCodes may differ; we only require that equal objects have same hash
        // (the converse is not required)

        // Bring b to the same state
        b.setClassName("different");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    // -----------------------------------------------------------------------
    //  toString contains class name and tag (implementation detail)
    // -----------------------------------------------------------------------
    @Test
    public void toString_containsRelevantInformation() {
        StatusListenerModel model = newInstance();
        model.setClassName("my.Class");
        model.setTag("myTag");

        String str = model.toString();

        // The exact format is not specified, but we expect the class name and tag to appear.
        assertThat(str, allOf(containsString("my.Class"), containsString("myTag")));
    }

    // -----------------------------------------------------------------------
    //  idString – a simple sanity check (should not be null)
    // -----------------------------------------------------------------------
    @Test
    public void idString_isNeverNull() {
        StatusListenerModel model = newInstance();
        assertNotNull(model.idString());
    }
}
