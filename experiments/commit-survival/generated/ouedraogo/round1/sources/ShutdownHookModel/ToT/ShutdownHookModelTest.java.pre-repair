package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Object creation and the {@code makeNewInstance} factory method.</li>
 *   <li>Inherited {@link ComponentModel}/{@link Model} behaviours:
 *       <ul>
 *         <li>class name handling</li>
 *         <li>tag handling</li>
 *         <li>line number handling</li>
 *         <li>sub‑model management</li>
 *         <li>body text handling</li>
 *         <li>skip/handle flags (including deep operations)</li>
 *         <li>duplicate utility</li>
 *         <li>equality & hash‑code contracts</li>
 *         <li>toString / idString non‑null guarantees</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * No external mocking frameworks are used; only the public API declared in
 * {@code ShutdownHookModel}, {@code ComponentModel} and {@code Model}.
 */
public class ShutdownHookModelTest {

    /** Helper to create a fresh, minimally configured model. */
    private ShutdownHookModel freshModel() {
        return new ShutdownHookModel();
    }

    /* --------------------------------------------------------------------- */
    /*  makeNewInstance()                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void makeNewInstance_returnsDistinctShutdownHookModel() {
        ShutdownHookModel original = freshModel();
        ShutdownHookModel copy = original.makeNewInstance();

        // New instance must be of the same concrete type
        assertNotNull(copy);
        assertTrue(copy instanceof ShutdownHookModel);
        // Must not be the same reference
        assertNotSame(original, copy);
        // By default, no state is shared
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getSubModels().isEmpty());
        assertTrue(copy.getBodyText().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Class name handling (inherited from ComponentModel)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void className_setAndGetWorkCorrectly() {
        ShutdownHookModel model = freshModel();
        assertNull(model.getClassName());

        String className = "com.example.MyShutdownHook";
        model.setClassName(className);
        assertEquals(className, model.getClassName());

        // Changing the value again should reflect the new value
        String newName = "org.sample.AnotherHook";
        model.setClassName(newName);
        assertEquals(newName, model.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /*  Tag handling (inherited from Model)                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void tag_setAndGetWorkCorrectly() {
        ShutdownHookModel model = freshModel();
        assertNull(model.getTag());

        String tag = "shutdown-hook";
        model.setTag(tag);
        assertEquals(tag, model.getTag());

        // Reset to null
        model.setTag(null);
        assertNull(model.getTag());
    }

    /* --------------------------------------------------------------------- */
    /*  Line number handling (inherited from Model)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void lineNumber_setAndGetWorkCorrectly() {
        ShutdownHookModel model = freshModel();
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /*  Sub‑model management (addSubModel / getSubModels)                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void subModel_additionAndRetrievalWork() {
        ShutdownHookModel parent = freshModel();
        ShutdownHookModel child1 = new ShutdownHookModel();
        ShutdownHookModel child2 = new ShutdownHookModel();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertSame(child1, subs.get(0));
        assertSame(child2, subs.get(1));
    }

    @Test
    public void subModel_deepMarkAsSkippedPropagatesToChildren() {
        ShutdownHookModel root = freshModel();
        ShutdownHookModel child = new ShutdownHookModel();
        root.addSubModel(child);

        // Initially none are skipped
        assertFalse(root.isSkipped());
        assertFalse(child.isSkipped());

        // deepMarkAsSkipped should affect both root and child
        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /*  Body text handling (addText / getBodyText)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void bodyText_additionAndRetrievalWork() {
        ShutdownHookModel model = freshModel();

        assertTrue(model.getBodyText().isEmpty());

        model.addText("first line");
        assertEquals("first line", model.getBodyText());

        model.addText("\nsecond line");
        assertEquals("first line\nsecond line", model.getBodyText());
    }

    /* --------------------------------------------------------------------- */
    /*  Skip / handle flags (markAsSkipped, markAsHandled, etc.)            */
    /* --------------------------------------------------------------------- */

    @Test
    public void skipAndHandleFlagsBehaveAccordingToContract() {
        ShutdownHookModel model = freshModel();

        // Default state: not skipped, not handled, unhandled
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        // Skipped does not imply handled
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // Mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        // Once handled, it is no longer unhandled
        assertFalse(model.isUnhandled());
    }

    /* --------------------------------------------------------------------- */
    /*  Duplicate utility (static Model.duplicate)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void duplicate_createsEqualButDistinctInstance() {
        ShutdownHookModel original = freshModel();
        original.setClassName("OriginalClass");
        original.setTag("orig-tag");
        original.setLineNumber(123);
        original.addText("some body");
        ShutdownHookModel child = new ShutdownHookModel();
        child.setClassName("ChildClass");
        original.addSubModel(child);

        Model copy = Model.duplicate(original);

        // The copy must be a distinct object
        assertNotSame(original, copy);
        // Types must match
        assertTrue(copy instanceof ShutdownHookModel);
        ShutdownHookModel copyHook = (ShutdownHookModel) copy;

        // All visible fields should be equal
        assertEquals(original.getClassName(), copyHook.getClassName());
        assertEquals(original.getTag(), copyHook.getTag());
        assertEquals(original.getLineNumber(), copyHook.getLineNumber());
        assertEquals(original.getBodyText(), copyHook.getBodyText());

        // Sub‑models are duplicated as well (deep copy)
        assertEquals(1, copyHook.getSubModels().size());
        Model copyChild = copyHook.getSubModels().get(0);
        assertTrue(copyChild instanceof ShutdownHookModel);
        assertNotSame(child, copyChild);
        assertEquals(child.getClassName(), ((ShutdownHookModel) copyChild).getClassName());
    }

    @Test(expected = NullPointerException.class)
    public void duplicate_nullArgumentThrowsNPE() {
        Model.duplicate(null);
    }

    /* --------------------------------------------------------------------- */
    /*  Equality & hashCode contracts (inherited)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void equalsAndHashCode_areConsistent() {
        ShutdownHookModel a = freshModel();
        ShutdownHookModel b = freshModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & transitive (both empty and equal)
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Change a property – objects should no longer be equal
        a.setClassName("different");
        assertFalse(a.equals(b));
        // Not required to have different hash codes, but likely
        // (we just ensure that equal objects still have same hash)
        // b remains unchanged
        assertEquals(b.getClassName(), null);
    }

    @Test
    public void equals_returnsFalseForDifferentTypesOrNull() {
        ShutdownHookModel model = freshModel();
        assertFalse(model.equals(null));
        assertFalse(model.equals("a string"));
        assertFalse(model.equals(new Object()));
    }

    /* --------------------------------------------------------------------- */
    /*  toString / idString non‑null guarantees                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_and_idStringNeverReturnNull() {
        ShutdownHookModel model = freshModel();
        assertNotNull(model.toString());
        assertNotNull(model.idString());

        // After populating some fields they should still be non‑null
        model.setClassName("MyClass");
        model.setTag("my-tag");
        model.addText("body");
        assertNotNull(model.toString());
        assertNotNull(model.idString());
    }
}
