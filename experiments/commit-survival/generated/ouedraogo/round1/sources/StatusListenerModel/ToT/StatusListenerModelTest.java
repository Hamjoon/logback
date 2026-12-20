package ch.qos.logback.core.model;

import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModel}.
 *
 * The class under test does not declare any public behaviour of its own;
 * therefore the tests focus on the inherited contract from {@link ComponentModel}
 * and {@link Model}.  Every public method that can be invoked on a
 * {@code StatusListenerModel} instance is exercised at least once, covering
 * typical usage, edge cases and simple error‑like scenarios (e.g. null values).
 *
 * No mocking frameworks are used – all objects are real instances created via
 * the public constructors or factory methods defined in the supplied API.
 */
public class StatusListenerModelTest {

    /** Helper to create a fresh, minimally‑configured instance. */
    private StatusListenerModel newSut() {
        return new StatusListenerModel();
    }

    /* --------------------------------------------------------------------- */
    /*  makeNewInstance()                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void makeNewInstance_returnsFreshStatusListenerModel() {
        StatusListenerModel original = newSut();
        ComponentModel fresh = original.makeNewInstance();

        assertNotNull(fresh);
        assertThat(fresh, instanceOf(StatusListenerModel.class));
        // must be a different object (no shared mutable state)
        assertNotSame(original, fresh);
    }

    /* --------------------------------------------------------------------- */
    /*  getClassName() / setClassName()                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void setAndGetClassName_roundTrip() {
        StatusListenerModel model = newSut();
        assertNull(model.getClassName());

        String className = "ch.qos.logback.core.Appender";
        model.setClassName(className);
        assertEquals(className, model.getClassName());

        // setting to null should be allowed (no NPE)
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /*  getTag() / setTag()                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void tagCanBeSetAndRetrieved() {
        StatusListenerModel model = newSut();
        assertNull(model.getTag());

        String tag = "status-listener";
        model.setTag(tag);
        assertEquals(tag, model.getTag());

        // null is acceptable
        model.setTag(null);
        assertNull(model.getTag());
    }

    /* --------------------------------------------------------------------- */
    /*  getLineNumber() / setLineNumber()                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void lineNumberSetAndGet() {
        StatusListenerModel model = newSut();
        assertEquals(0, model.getLineNumber()); // default int value

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // negative numbers are allowed (no validation in the API)
        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /*  addText() / getBodyText()                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void bodyTextAccumulatesViaAddText() {
        StatusListenerModel model = newSut();
        assertNull(model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText(" second");
        assertEquals("first second", model.getBodyText());

        // adding null should be a no‑op, not throw
        model.addText(null);
        assertEquals("first second", model.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /*  addSubModel() / getSubModels()                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void subModelManagementWorks() {
        StatusListenerModel parent = newSut();
        assertTrue(parent.getSubModels().isEmpty());

        Model child1 = new Model(); // concrete Model
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains(child1, child2));
    }

    /* --------------------------------------------------------------------- */
    /*  markAsSkipped() / isSkipped()                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void skipMarkingBehaviour() {
        StatusListenerModel model = newSut();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // calling again must stay true and not throw
        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /*  deepMarkAsSkipped() propagates to sub‑models                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void deepMarkAsSkipped_propagatesRecursively() {
        StatusListenerModel root = newSut();
        Model child = new Model();
        Model grandChild = new Model();

        child.addSubModel(grandChild);
        root.addSubModel(child);

        // initially none are skipped
        assertFalse(root.isSkipped());
        assertFalse(child.isSkipped());
        assertFalse(grandChild.isSkipped());

        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
        assertTrue(grandChild.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /*  markAsHandled() / isHandled() / isUnhandled()                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void handlingFlagsInteractCorrectly() {
        StatusListenerModel model = newSut();

        // default state
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled()); // not handled and not skipped

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());

        // after marking as skipped, isUnhandled should stay false
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isUnhandled());
    }

    /* --------------------------------------------------------------------- */
    /*  duplicate() – static factory copies all mutable state                */
    /* --------------------------------------------------------------------- */

    @Test
    public void duplicateCreatesEqualButDistinctInstance() {
        StatusListenerModel original = newSut();
        original.setClassName("my.Class");
        original.setTag("myTag");
        original.setLineNumber(123);
        original.addText("body");

        Model sub = new Model();
        original.addSubModel(sub);

        Model copy = Model.duplicate(original);
        assertNotNull(copy);
        assertThat(copy, instanceOf(StatusListenerModel.class));

        StatusListenerModel dup = (StatusListenerModel) copy;

        // fields must be equal
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());

        // sub‑model list must contain a duplicate of the original sub‑model
        assertThat(dup.getSubModels(), hasSize(1));
        assertNotSame(original.getSubModels().get(0), dup.getSubModels().get(0));
        // because Model.duplicate performs a shallow copy of the sub‑model list,
        // the contained element is also duplicated via its own duplicate call.
        // We only verify that the list is not the same instance.
        assertNotSame(original.getSubModels(), dup.getSubModels());
    }

    @Test
    public void duplicateWithNullReturnsNull() {
        assertNull(Model.duplicate(null));
    }

    /* --------------------------------------------------------------------- */
    /*  mirror() – copies state from another model                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void mirrorCopiesAllRelevantState() {
        StatusListenerModel source = newSut();
        source.setClassName("src.Class");
        source.setTag("srcTag");
        source.setLineNumber(77);
        source.addText("srcBody");
        Model sub = new Model();
        source.addSubModel(sub);
        source.markAsHandled();

        StatusListenerModel target = newSut();
        target.mirror(source);

        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(source.isHandled(), target.isHandled());
        assertThat(target.getSubModels(), hasSize(1));
        assertNotSame(source.getSubModels().get(0), target.getSubModels().get(0));
    }

    /* --------------------------------------------------------------------- */
    /*  equals() / hashCode() – basic contract verification                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void equalsAndHashCode_basicContract() {
        StatusListenerModel a = newSut();
        StatusListenerModel b = newSut();

        // reflexive
        assertTrue(a.equals(a));

        // symmetric & consistent for equal objects
        a.setClassName("C");
        b.setClassName("C");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // inequality with null and different class
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));

        // change a field -> not equal
        b.setTag("different");
        assertFalse(a.equals(b));
    }

    /* --------------------------------------------------------------------- */
    /*  toString() – should contain class name and key properties            */
    /* --------------------------------------------------------------------- */

    @Test
    public void toStringContainsUsefulInformation() {
        StatusListenerModel model = newSut();
        model.setClassName("my.Listener");
        model.setTag("myTag");
        String str = model.toString();

        assertThat(str, containsString(StatusListenerModel.class.getSimpleName()));
        assertThat(str, containsString("my.Listener"));
        assertThat(str, containsString("myTag"));
    }

    /* --------------------------------------------------------------------- */
    /*  idString() – sanity check (non‑null, stable)                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void idStringIsStableAndNonNull() {
        StatusListenerModel model = newSut();
        String id1 = model.idString();
        String id2 = model.idString();

        assertNotNull(id1);
        assertEquals(id1, id2);
    }
}
