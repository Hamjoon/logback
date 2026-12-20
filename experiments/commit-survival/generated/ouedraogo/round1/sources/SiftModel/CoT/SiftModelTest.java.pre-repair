package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * JUnit 4 test suite for {@link SiftModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link Model}</li>
 *   <li>Edge‑case and exception scenarios (null arguments, negative numbers, etc.)</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()} method via reflection</li>
 * </ul>
 */
public class SiftModelTest {

    /* ---------------------------------------------------------------------- */
    /* List of public methods (inherited from Model)                         */
    /* ---------------------------------------------------------------------- */
    // public static Model duplicate(Model that)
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
    // public int hashCode()
    // public boolean equals(Object obj)
    // public String toString()

    /* ---------------------------------------------------------------------- */
    /* Helper to create a fresh SiftModel instance                           */
    /* ---------------------------------------------------------------------- */
    private SiftModel newSiftModel() {
        return new SiftModel();
    }

    /* ---------------------------------------------------------------------- */
    /* Basic functionality tests                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTagGetterSetter() {
        SiftModel model = newSiftModel();
        assertNull("Initial tag should be null", model.getTag());

        String tag = "sift-tag";
        model.setTag(tag);
        assertEquals(tag, model.getTag());

        // Edge case: set null tag
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        SiftModel model = newSiftModel();
        // default value (depends on Model implementation, assume 0)
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // Edge case: negative line number
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    @Test
    public void testAddAndRetrieveSubModels() {
        SiftModel parent = newSiftModel();
        SiftModel child1 = new SiftModel();
        SiftModel child2 = new SiftModel();

        assertTrue("Initially no sub‑models", parent.getSubModels().isEmpty());

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrowsException() {
        SiftModel model = newSiftModel();
        // According to typical Model contract, adding null should NPE
        model.addSubModel(null);
    }

    @Test
    public void testAddTextAndGetBodyText() {
        SiftModel model = newSiftModel();
        assertEquals("", model.getBodyText());

        model.addText("first");
        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullTextThrowsException() {
        SiftModel model = newSiftModel();
        model.addText(null);
    }

    @Test
    public void testSkipAndHandledFlags() {
        SiftModel model = newSiftModel();

        // initially not skipped, not handled
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set the flag (and propagate to sub‑models)
        SiftModel child = new SiftModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue(child.isSkipped());

        // handled flag
        model.markAsHandled();
        assertTrue(model.isHandled());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SiftModel original = newSiftModel();
        original.setTag("original");
        original.setLineNumber(10);
        original.addText("payload");

        Model copy = Model.duplicate(original);

        assertNotSame("Duplicate should be a different instance", original, copy);
        assertEquals("Tag should be copied", original.getTag(), copy.getTag());
        assertEquals("Line number should be copied", original.getLineNumber(), copy.getLineNumber());
        assertEquals("Body text should be copied", original.getBodyText(), copy.getBodyText());

        // Equality contract (depends on Model's equals implementation)
        assertTrue("Copy should be equal to original", original.equals(copy));
        assertTrue("Original should be equal to copy", copy.equals(original));
    }

    @Test
    public void testMirrorCopiesStateFromAnotherModel() throws Exception {
        SiftModel source = new SiftModel();
        source.setTag("sourceTag");
        source.setLineNumber(77);
        source.addText("sourceText");
        SiftModel target = new SiftModel();

        // mirror is protected – use reflection
        Method mirrorMethod = Model.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
    }

    @Test
    public void testMakeNewInstanceCreatesSiftModel() throws Exception {
        // makeNewInstance is protected; invoke via reflection
        SiftModel model = newSiftModel();
        Method makeNewInstanceMethod = Model.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object newInstance = makeNewInstanceMethod.invoke(model);

        assertTrue("makeNewInstance should return a SiftModel", newInstance instanceof SiftModel);
        assertNotSame("Returned instance should be distinct", model, newInstance);
    }

    @Test
    public void testIdStringIsConsistent() {
        SiftModel model = newSiftModel();
        String id1 = model.idString();
        assertNotNull(id1);
        // calling again should give same result (idString is usually deterministic)
        assertEquals(id1, model.idString());
    }

    @Test
    public void testHashCodeAndEqualsContract() {
        SiftModel a = new SiftModel();
        SiftModel b = new SiftModel();

        // initially equal (both empty)
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        a.setTag("x");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        b.setTag("x");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testToStringDoesNotThrow() {
        SiftModel model = newSiftModel();
        String s = model.toString();
        assertNotNull(s);
        // Simple sanity check – contains class name
        assertThat(s, containsString("SiftModel"));
    }
}
