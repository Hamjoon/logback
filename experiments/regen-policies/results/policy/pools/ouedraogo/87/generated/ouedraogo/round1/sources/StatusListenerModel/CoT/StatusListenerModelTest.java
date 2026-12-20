package ch.qos.logback.core.model;

import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>Basic functional checks (set / get, state toggling, collection handling)</li>
 *   <li>Edge‑case scenarios such as {@code null} values, negative numbers, and duplicate handling</li>
 *   <li>Exception‑throwing paths (e.g. {@code Model.duplicate(null)})</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()} method via reflection</li>
 * </ul>
 */
public class StatusListenerModelTest {

    /* --------------------------------------------------------------------- */
    /*  Helper – expose the protected makeNewInstance() for testing purpose   */
    /* --------------------------------------------------------------------- */
    private static class TestableStatusListenerModel extends StatusListenerModel {
        @Override
        protected StatusListenerModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  1.  Public method signatures (inherited)                              */
    /* --------------------------------------------------------------------- */
    // From ComponentModel
    // public String getClassName()
    // public void setClassName(String className)
    // public String toString()
    // public int hashCode()
    // public boolean equals(Object obj)

    // From Model
    // public static Model duplicate(Model that)
    // protected Model makeNewInstance()
    // protected void mirror(Model that)
    // public void markAsSkipped()
    // public void deepMarkAsSkipped()
    // public boolean isSkipped()
    // public boolean isUnhandled()
    // public boolean isHandled()
    // public void markAsHandled()
    // public String getTag()
    // public void setTag(String tag)
    // public int getLineNumber()
    // public void setLineNumber(int lineNumber)
    // public List<Model> getSubModels()
    // public void addSubModel(Model m)
    // public String getBodyText()
    // public void addText(String bodytext)
    // public String idString()

    /* --------------------------------------------------------------------- */
    /*  2.  Basic functional tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceViaReflection() throws Exception {
        StatusListenerModel original = new StatusListenerModel();
        Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInstance = m.invoke(original);
        assertNotNull(newInstance);
        assertTrue(newInstance instanceof StatusListenerModel);
        assertNotSame(original, newInstance);
    }

    @Test
    public void testClassNameGetterSetter() {
        StatusListenerModel model = new StatusListenerModel();
        assertNull(model.getClassName());

        String className = "ch.qos.logback.core.model.StatusListenerModel";
        model.setClassName(className);
        assertEquals(className, model.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        StatusListenerModel model = new StatusListenerModel();
        assertNull(model.getTag());

        String tag = "statusListener";
        model.setTag(tag);
        assertEquals(tag, model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        StatusListenerModel model = new StatusListenerModel();

        // default line number (implementation defined, assume 0)
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // edge case: negative line number
        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    @Test
    public void testAddSubModelAndGetSubModels() {
        StatusListenerModel parent = new StatusListenerModel();
        Model child = new Model() {}; // anonymous concrete Model

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subModels = parent.getSubModels();
        assertEquals(1, subModels.size());
        assertSame(child, subModels.get(0));
    }

    @Test
    public void testAddTextAndGetBodyText() {
        StatusListenerModel model = new StatusListenerModel();

        assertNull(model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText("second");
        // According to typical Logback Model implementation, addText appends.
        // We assert that the body now contains both fragments in order.
        assertThat(model.getBodyText(), containsString("first"));
        assertThat(model.getBodyText(), containsString("second"));
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        StatusListenerModel model = new StatusListenerModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        StatusListenerModel parent = new StatusListenerModel();
        Model child = new Model() {};
        parent.addSubModel(child);

        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        StatusListenerModel model = new StatusListenerModel();
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled()); // default should be unhandled

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        StatusListenerModel original = new StatusListenerModel();
        original.setClassName("OriginalClass");
        original.setTag("originalTag");
        original.setLineNumber(123);
        original.addText("body");

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof StatusListenerModel);
        StatusListenerModel copyCast = (StatusListenerModel) copy;

        // All visible fields should be equal
        assertEquals(original.getClassName(), copyCast.getClassName());
        assertEquals(original.getTag(), copyCast.getTag());
        assertEquals(original.getLineNumber(), copyCast.getLineNumber());
        assertEquals(original.getBodyText(), copyCast.getBodyText());

        // Equality contract (equals & hashCode) should hold
        assertEquals(original, copyCast);
        assertEquals(original.hashCode(), copyCast.hashCode());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsException() {
        Model.duplicate(null);
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        StatusListenerModel source = new StatusListenerModel();
        source.setClassName("SourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(77);
        source.addText("sourceBody");
        source.markAsSkipped();
        source.markAsHandled();

        StatusListenerModel target = new StatusListenerModel();
        // before mirroring target should have default values
        assertNull(target.getClassName());
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertFalse(target.isSkipped());
        assertFalse(target.isHandled());

        // mirror (protected) via reflection
        try {
            Method mirrorMethod = ComponentModel.class.getDeclaredMethod("mirror", Model.class);
            mirrorMethod.setAccessible(true);
            mirrorMethod.invoke(target, source);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // after mirroring, all fields should match
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(source.isSkipped(), target.isSkipped());
        assertEquals(source.isHandled(), target.isHandled());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        StatusListenerModel a = new StatusListenerModel();
        a.setClassName("A");
        a.setTag("tagA");
        a.setLineNumber(1);
        a.addText("textA");

        StatusListenerModel b = new StatusListenerModel();
        b.setClassName("A");
        b.setTag("tagA");
        b.setLineNumber(1);
        b.addText("textA");

        StatusListenerModel c = new StatusListenerModel();
        c.setClassName("C");
        c.setTag("tagC");
        c.setLineNumber(2);
        c.addText("textC");

        // a and b are equal
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        // a and c are not equal
        assertNotEquals(a, c);
        assertNotEquals(c, a);
    }

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName("MyStatusListener");
        String str = model.toString();
        assertNotNull(str);
        assertThat(str, containsString("MyStatusListener"));
        // toString should at least contain the simple class name
        assertThat(str, containsString(StatusListenerModel.class.getSimpleName()));
    }

    @Test
    public void testIdStringIsConsistent() {
        StatusListenerModel model = new StatusListenerModel();
        String id1 = model.idString();
        String id2 = model.idString();
        assertEquals(id1, id2);
        assertNotNull(id1);
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Edge‑case / exceptional scenarios                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetClassNameToNull() {
        StatusListenerModel model = new StatusListenerModel();
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    @Test
    public void testSetTagToNull() {
        StatusListenerModel model = new StatusListenerModel();
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testAddNullSubModelThrowsException() {
        StatusListenerModel model = new StatusListenerModel();
        try {
            model.addSubModel(null);
            fail("Expected NullPointerException when adding null sub‑model");
        } catch (NullPointerException e) {
            // Expected behaviour – the underlying implementation throws NPE
        }
    }

    @Test
    public void testAddEmptyTextDoesNotBreakBodyText() {
        StatusListenerModel model = new StatusListenerModel();
        model.addText("");
        assertEquals("", model.getBodyText());
    }

    @Test
    public void testDeepMarkAsSkippedOnModelWithNoSubModels() {
        StatusListenerModel model = new StatusListenerModel();
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
    }
}
