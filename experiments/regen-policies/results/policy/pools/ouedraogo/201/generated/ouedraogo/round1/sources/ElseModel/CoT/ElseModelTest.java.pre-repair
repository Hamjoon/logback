/**
 * Public methods of {@link ElseModel} (including inherited ones):
 *
 * <pre>
 * public static Model duplicate(Model that)
 * protected Model makeNewInstance()
 * protected void mirror(Model that)
 * public void markAsSkipped()
 * public void deepMarkAsSkipped()
 * public boolean isSkipped()
 * public boolean isUnhandled()
 * public boolean isHandled()
 * public void markAsHandled()
 * public String getTag()
 * public void setTag(String tag)
 * public int getLineNumber()
 * public void setLineNumber(int lineNumber)
 * public List<Model> getSubModels()
 * public void addSubModel(Model m)
 * public String getBodyText()
 * public void addText(String bodytext)
 * public String idString()
 * public int hashCode()
 * public boolean equals(Object obj)
 * public String toString()
 * </pre>
 *
 * The following test class provides:
 * 1. Basic functionality tests for each public method.
 * 2. Edge‑case / exception tests (null arguments, negative numbers, etc.).
 *
 * The tests use only the API shown above and do not rely on any external
 * mocking frameworks.
 */
package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

public class ElseModelTest {

    /** Helper to create a fresh ElseModel instance for each test. */
    private ElseModel newInstance() {
        return new ElseModel();
    }

    /* ---------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTagSetterGetter() {
        ElseModel em = newInstance();
        assertNull("Default tag should be null", em.getTag());

        em.setTag("myTag");
        assertEquals("myTag", em.getTag());

        // Edge case: setting null should be allowed and return null later
        em.setTag(null);
        assertNull(em.getTag());
    }

    @Test
    public void testLineNumberSetterGetter() {
        ElseModel em = newInstance();
        // default line number is usually 0 (implementation dependent)
        assertEquals(0, em.getLineNumber());

        em.setLineNumber(123);
        assertEquals(123, em.getLineNumber());

        // Edge case: negative line numbers – library does not forbid it
        em.setLineNumber(-5);
        assertEquals(-5, em.getLineNumber());
    }

    @Test
    public void testSkipAndHandledFlags() {
        ElseModel em = newInstance();

        // default states
        assertFalse(em.isSkipped());
        assertFalse(em.isHandled());
        assertTrue(em.isUnhandled()); // by contract an unhandled model is not handled nor skipped

        // mark as skipped
        em.markAsSkipped();
        assertTrue(em.isSkipped());
        assertFalse(em.isHandled());
        assertFalse(em.isUnhandled());

        // reset and mark as handled
        em = newInstance(); // fresh instance
        em.markAsHandled();
        assertTrue(em.isHandled());
        assertFalse(em.isSkipped());
        assertFalse(em.isUnhandled());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToChildren() {
        ElseModel parent = newInstance();
        ElseModel child1 = newInstance();
        ElseModel child2 = newInstance();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        // before marking, none are skipped
        assertFalse(parent.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        parent.deepMarkAsSkipped();

        // after deep mark, parent and all children should be skipped
        assertTrue(parent.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }

    @Test
    public void testAddAndRetrieveSubModels() {
        ElseModel parent = newInstance();
        ElseModel child = newInstance();

        assertThat(parent.getSubModels(), is(empty()));

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertThat(subs, hasSize(1));
        assertSame("The stored sub‑model must be the same instance added", child, subs.get(0));
    }

    @Test
    public void testAddTextAndGetBodyText() {
        ElseModel em = newInstance();

        assertEquals("", em.getBodyText());

        em.addText("Hello");
        assertEquals("Hello", em.getBodyText());

        em.addText(", World!");
        assertEquals("Hello, World!", em.getBodyText());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctObject() {
        ElseModel original = newInstance();
        original.setTag("dupTag");
        original.setLineNumber(42);
        original.addText("dupText");

        Model copy = Model.duplicate(original);

        assertNotSame("duplicate should return a new instance", original, copy);
        assertEquals("duplicate should be equal according to equals()", original, copy);
        // Verify that mutable state is indeed copied
        assertEquals("dupTag", copy.getTag());
        assertEquals(42, copy.getLineNumber());
        assertEquals("dupText", copy.getBodyText());
    }

    @Test
    public void testIdStringIsConsistent() {
        ElseModel em = newInstance();
        String id1 = em.idString();
        assertNotNull(id1);
        // calling again should give the same result (idString is deterministic)
        assertEquals(id1, em.idString());
    }

    @Test
    public void testEqualsAndHashCode() {
        ElseModel a = newInstance();
        ElseModel b = newInstance();

        // initially equal (all default fields identical)
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a property – they should no longer be equal
        a.setTag("different");
        assertNotEquals(a, b);
        // hashCodes may differ, but contract only requires equal objects to have same hash
        // So we just check that they are not equal when objects differ
    }

    @Test
    public void testToStringIsNonNull() {
        ElseModel em = newInstance();
        assertNotNull("toString must never return null", em.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* Edge‑case / exception tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAddSubModelWithNullThrowsNPE() {
        ElseModel em = newInstance();
        em.addSubModel(null); // Expected to throw NPE according to typical Model implementation
    }

    @Test(expected = NullPointerException.class)
    public void testAddTextWithNullThrowsNPE() {
        ElseModel em = newInstance();
        em.addText(null);
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsNPE() {
        Model.duplicate(null);
    }

    @Test
    public void testMirrorCopiesState() {
        ElseModel source = newInstance();
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.addText("sourceText");

        ElseModel target = newInstance();
        // Use reflection to call the protected mirror method
        try {
            java.lang.reflect.Method mirrorMethod = Model.class.getDeclaredMethod("mirror", Model.class);
            mirrorMethod.setAccessible(true);
            mirrorMethod.invoke(target, source);
        } catch (Exception e) {
            fail("Reflection call to mirror failed: " + e);
        }

        // After mirroring, target should have the same observable state as source
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
    }

    @Test
    public void testMakeNewInstanceCreatesElseModel() {
        // Use reflection to call the protected makeNewInstance method
        ElseModel em = newInstance();
        try {
            java.lang.reflect.Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
            makeNewInstanceMethod.setAccessible(true);
            Object newObj = makeNewInstanceMethod.invoke(em);
            assertTrue(newObj instanceof ElseModel);
        } catch (Exception e) {
            fail("Reflection call to makeNewInstance failed: " + e);
        }
    }
}
