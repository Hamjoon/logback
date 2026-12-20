package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour of the overridden {@code makeNewInstance()}</li>
 *   <li>All public API inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>Typical usage, edge‑cases (null values, empty collections) and error scenarios</li>
 * </ul>
 */
public class StatusListenerModelTest {

    /** Helper to create a fresh, fully initialised model */
    private StatusListenerModel newModel() {
        StatusListenerModel m = new StatusListenerModel();
        // give it a deterministic class name so that {@code toString},
        // {@code idString} and {@code equals} have predictable content
        m.setClassName(StatusListenerModel.class.getName());
        return m;
    }

    /* --------------------------------------------------------------------- *
     *  makeNewInstance()
     * --------------------------------------------------------------------- */

    @Test
    public void makeNewInstance_returnsNewStatusListenerModel() {
        StatusListenerModel original = newModel();
        StatusListenerModel copy = original.makeNewInstance();

        assertNotSame("makeNewInstance must return a new object", original, copy);
        assertThat(copy, instanceOf(StatusListenerModel.class));
        // The freshly created instance has default (null/0) fields
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getSubModels().isEmpty());
        assertTrue(copy.getBodyText().isEmpty());
        assertFalse(copy.isSkipped());
        assertFalse(copy.isHandled());
    }

    /* --------------------------------------------------------------------- *
     *  Class name handling (ComponentModel)
     * --------------------------------------------------------------------- */

    @Test
    public void setAndGetClassName_roundTrip() {
        StatusListenerModel m = newModel();
        String cn = "com.example.MyStatusListener";
        m.setClassName(cn);
        assertEquals(cn, m.getClassName());
    }

    @Test
    public void setClassName_allowsNull() {
        StatusListenerModel m = newModel();
        m.setClassName(null);
        assertNull(m.getClassName());
    }

    /* --------------------------------------------------------------------- *
     *  Tag handling (Model)
     * --------------------------------------------------------------------- */

    @Test
    public void setAndGetTag_roundTrip() {
        StatusListenerModel m = newModel();
        String tag = "myTag";
        m.setTag(tag);
        assertEquals(tag, m.getTag());
    }

    @Test
    public void setTag_allowsNull() {
        StatusListenerModel m = newModel();
        m.setTag(null);
        assertNull(m.getTag());
    }

    /* --------------------------------------------------------------------- *
     *  Line number handling (Model)
     * --------------------------------------------------------------------- */

    @Test
    public void setAndGetLineNumber_roundTrip() {
        StatusListenerModel m = newModel();
        int line = 123;
        m.setLineNumber(line);
        assertEquals(line, m.getLineNumber());
    }

    @Test
    public void setLineNumber_negative_isAccepted() {
        StatusListenerModel m = newModel();
        m.setLineNumber(-5);
        assertEquals(-5, m.getLineNumber());
    }

    /* --------------------------------------------------------------------- *
     *  Sub‑model management (Model)
     * --------------------------------------------------------------------- */

    @Test
    public void addSubModel_andGetSubModels_behaveCorrectly() {
        StatusListenerModel parent = newModel();
        StatusListenerModel child = newModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void addSubModel_null_throwsNPE() {
        StatusListenerModel parent = newModel();
        parent.addSubModel(null); // contract of Model specifies NPE for null
    }

    /* --------------------------------------------------------------------- *
     *  Body text handling (Model)
     * --------------------------------------------------------------------- */

    @Test
    public void addText_andGetBodyText_accumulateCorrectly() {
        StatusListenerModel m = newModel();
        m.addText("first");
        m.addText("second");
        assertEquals("firstsecond", m.getBodyText());
    }

    @Test
    public void getBodyText_whenNoText_returnsEmptyString() {
        StatusListenerModel m = newModel();
        assertEquals("", m.getBodyText());
    }

    /* --------------------------------------------------------------------- *
     *  Skipping / handling flags (Model)
     * --------------------------------------------------------------------- */

    @Test
    public void markAsSkipped_andIsSkipped_work() {
        StatusListenerModel m = newModel();
        assertFalse(m.isSkipped());
        m.markAsSkipped();
        assertTrue(m.isSkipped());
    }

    @Test
    public void deepMarkAsSkipped_propagatesToChildren() {
        StatusListenerModel root = newModel();
        StatusListenerModel child1 = newModel();
        StatusListenerModel child2 = newModel();
        root.addSubModel(child1);
        root.addSubModel(child2);
        root.deepMarkAsSkipped();

        assertTrue(root.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    @Test
    public void markAsHandled_andIsHandled_work() {
        StatusListenerModel m = newModel();
        assertFalse(m.isHandled());
        m.markAsHandled();
        assertTrue(m.isHandled());
        // after handling, isUnhandled should be false
        assertFalse(m.isUnhandled());
    }

    @Test
    public void isUnhandled_isTrueByDefault_andFlipsAfterHandled() {
        StatusListenerModel m = newModel();
        assertTrue(m.isUnhandled());
        m.markAsHandled();
        assertFalse(m.isUnhandled());
    }

    /* --------------------------------------------------------------------- *
     *  Duplicate (static Model.duplicate)
     * --------------------------------------------------------------------- */

    @Test
    public void duplicate_createsDeepCopy() {
        StatusListenerModel original = newModel();
        original.setTag("origTag");
        original.setLineNumber(42);
        original.addText("body");

        StatusListenerModel child = newModel();
        child.setTag("childTag");
        original.addSubModel(child);

        Model dup = Model.duplicate(original);
        assertNotSame(original, dup);
        assertTrue(dup instanceof StatusListenerModel);
        StatusListenerModel copy = (StatusListenerModel) dup;

        // primitive fields are equal
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // sub‑model list is deep‑copied
        assertEquals(1, copy.getSubModels().size());
        Model childCopy = copy.getSubModels().get(0);
        assertNotSame(child, childCopy);
        assertEquals(child.getTag(), childCopy.getTag());
    }

    /* --------------------------------------------------------------------- *
     *  Mirror (protected, accessed via subclass)
     * --------------------------------------------------------------------- */

    @Test
    public void mirror_copiesAllRelevantState() {
        StatusListenerModel source = newModel();
        source.setTag("srcTag");
        source.setLineNumber(99);
        source.addText("srcBody");
        StatusListenerModel sub = newModel();
        sub.setTag("subTag");
        source.addSubModel(sub);

        StatusListenerModel target = newModel(); // empty target
        // use reflection to invoke protected mirror
        try {
            java.lang.reflect.Method mirrorMethod = ComponentModel.class.getDeclaredMethod("mirror", Model.class);
            mirrorMethod.setAccessible(true);
            mirrorMethod.invoke(target, source);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(1, target.getSubModels().size());
        assertEquals(sub.getTag(), target.getSubModels().get(0).getTag());
    }

    /* --------------------------------------------------------------------- *
     *  toString, hashCode, equals (Model / ComponentModel)
     * --------------------------------------------------------------------- */

    @Test
    public void toString_containsClassNameAndTag() {
        StatusListenerModel m = newModel();
        m.setClassName("MyClass");
        m.setTag("myTag");
        String s = m.toString();

        assertThat(s, allOf(containsString("MyClass"), containsString("myTag")));
    }

    @Test
    public void equals_andHashCode_consistency() {
        StatusListenerModel a = newModel();
        a.setTag("same");
        a.setLineNumber(7);

        StatusListenerModel b = newModel();
        b.setTag("same");
        b.setLineNumber(7);

        // Both objects have identical state → equals true & hashCodes equal
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Changing a field breaks equality
        b.setLineNumber(8);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_isReflexive_andHandlesNull_andDifferentClass() {
        StatusListenerModel m = newModel();
        assertTrue(m.equals(m));                // reflexive
        assertFalse(m.equals(null));            // null
        assertFalse(m.equals("a string"));     // different type
    }

    /* --------------------------------------------------------------------- *
     *  idString (Model) – simple sanity check
     * --------------------------------------------------------------------- */

    @Test
    public void idString_returnsNonEmptyStringContainingClassName() {
        StatusListenerModel m = newModel();
        String id = m.idString();
        assertNotNull(id);
        assertFalse(id.isEmpty());
        assertThat(id, containsString(StatusListenerModel.class.getSimpleName()));
    }
}
