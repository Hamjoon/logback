package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * JUnit 4 test suite for {@link ImplicitModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>The protected {@code makeNewInstance()} implementation specific to {@link ImplicitModel}</li>
 *   <li>Edge‑case handling (null values, negative line numbers, duplicate on null, etc.)</li>
 *   <li>Consistency of {@code equals()}, {@code hashCode()} and {@code toString()}</li>
 * </ul>
 */
public class ImplicitModelTest {

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------

    /** Creates a fresh ImplicitModel with a few properties set. */
    private ImplicitModel createPopulatedModel() {
        ImplicitModel m = new ImplicitModel();
        m.setClassName("my.Class");
        m.setTag("myTag");
        m.setLineNumber(42);
        return m;
    }

    // -----------------------------------------------------------------------
    // 1.  Public API extracted from ImplicitModel (inherited)
    // -----------------------------------------------------------------------
    // ComponentModel (public)
    //   String getClassName()
    //   void setClassName(String)
    //   String toString()
    //   int hashCode()
    //   boolean equals(Object)
    // Model (public static & instance)
    //   static Model duplicate(Model)
    //   void markAsSkipped()
    //   void deepMarkAsSkipped()
    //   boolean isSkipped()
    //   boolean isUnhandled()
    //   boolean isHandled()
    //   void markAsHandled()
    //   String getTag()
    //   void setTag(String)
    //   int getLineNumber()
    //   void setLineNumber(int)
    //   List<Model> getSubModels()
    //   void addSubModel(Model)
    //   String getBodyText()
    //   void addText(String)
    //   String idString()
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    // 2.  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testClassNameGetterSetter() {
        ImplicitModel m = new ImplicitModel();
        assertNull(m.getClassName());

        m.setClassName("com.example.Foo");
        assertEquals("com.example.Foo", m.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        ImplicitModel m = new ImplicitModel();
        assertNull(m.getTag());

        m.setTag("myTag");
        assertEquals("myTag", m.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ImplicitModel m = new ImplicitModel();
        assertEquals(0, m.getLineNumber());

        m.setLineNumber(123);
        assertEquals(123, m.getLineNumber());
    }

    @Test
    public void testSkipAndHandledFlags() {
        ImplicitModel m = new ImplicitModel();

        // defaults
        assertFalse(m.isSkipped());
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());

        // mark as skipped
        m.markAsSkipped();
        assertTrue(m.isSkipped());
        assertFalse(m.isHandled());
        assertFalse(m.isUnhandled());

        // deepMarkAsSkipped should also keep the same state (no sub‑models yet)
        m.deepMarkAsSkipped();
        assertTrue(m.isSkipped());

        // mark as handled
        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isSkipped()); // handling clears the skipped flag in typical impls
        assertFalse(m.isUnhandled());
    }

    @Test
    public void testSubModelManagement() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child = new ImplicitModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));

        // Adding a second sub‑model
        ImplicitModel child2 = new ImplicitModel();
        parent.addSubModel(child2);
        assertEquals(2, parent.getSubModels().size());
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        ImplicitModel m = new ImplicitModel();
        assertNull(m.getBodyText());

        m.addText("Hello");
        assertEquals("Hello", m.getBodyText());

        m.addText(" World");
        assertEquals("Hello World", m.getBodyText());
    }

    @Test
    public void testIdString() {
        ImplicitModel m = new ImplicitModel();
        // The exact format of idString() is not documented; we only verify it is non‑null
        assertNotNull(m.idString());
    }

    @Test
    public void testToStringNotNull() {
        ImplicitModel m = new ImplicitModel();
        assertNotNull(m.toString());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        ImplicitModel a = createPopulatedModel();
        ImplicitModel b = createPopulatedModel();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a property – equality should break
        a.setTag("differentTag");
        assertNotEquals(a, b);
    }

    @Test
    public void testDuplicateCreatesSeparateInstance() {
        ImplicitModel original = createPopulatedModel();
        Model copy = Model.duplicate(original);

        assertNotSame(original, copy);
        assertTrue(copy instanceof ImplicitModel);
        ImplicitModel copyImp = (ImplicitModel) copy;

        // Verify copied state
        assertEquals(original.getClassName(), copyImp.getClassName());
        assertEquals(original.getTag(), copyImp.getTag());
        assertEquals(original.getLineNumber(), copyImp.getLineNumber());

        // Changing the copy must not affect the original
        copyImp.setTag("newTag");
        assertNotEquals(original.getTag(), copyImp.getTag());
    }

    // -----------------------------------------------------------------------
    // 3.  Edge‑case / exception tests
    // -----------------------------------------------------------------------

    @Test
    public void testSetClassNameNull() {
        ImplicitModel m = new ImplicitModel();
        m.setClassName(null);
        assertNull(m.getClassName());
    }

    @Test
    public void testSetTagNull() {
        ImplicitModel m = new ImplicitModel();
        m.setTag(null);
        assertNull(m.getTag());
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelNullThrowsNPE() {
        ImplicitModel m = new ImplicitModel();
        m.addSubModel(null);
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsNPE() {
        Model.duplicate(null);
    }

    @Test
    public void testNegativeLineNumberIsAccepted() {
        ImplicitModel m = new ImplicitModel();
        m.setLineNumber(-10);
        assertEquals(-10, m.getLineNumber());
    }

    // -----------------------------------------------------------------------
    // 4.  Protected makeNewInstance() verification via reflection
    // -----------------------------------------------------------------------

    @Test
    public void testMakeNewInstanceCreatesImplicitModel() throws Exception {
        ImplicitModel prototype = new ImplicitModel();
        Method m = ComponentModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInstance = m.invoke(prototype);
        assertTrue(newInstance instanceof ImplicitModel);
        assertNotSame(prototype, newInstance);
    }
}
