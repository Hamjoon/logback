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
 * The public API of {@link SiftModel} is inherited from {@link Model}.
 * The following public methods are available (including inherited ones):
 *
 * <pre>
 * public static Model duplicate(Model that)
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
 * In addition, {@link SiftModel} overrides the protected {@code makeNewInstance()}
 * method from {@link Model}.
 */
public class SiftModelTest {

    /** Helper to invoke the protected {@code makeNewInstance()} via reflection. */
    private SiftModel invokeMakeNewInstance(SiftModel instance) throws Exception {
        Method m = Model.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        return (SiftModel) m.invoke(instance);
    }

    // ------------------------------------------------------------------------
    // Basic functionality tests for each public method
    // ------------------------------------------------------------------------

    @Test
    public void testMakeNewInstanceCreatesNewSiftModel() throws Exception {
        SiftModel original = new SiftModel();
        SiftModel copy = invokeMakeNewInstance(original);
        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof SiftModel);
    }

    @Test
    public void testDuplicateCreatesSeparateInstance() {
        SiftModel original = new SiftModel();
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some text");

        Model duplicated = Model.duplicate(original);
        assertNotNull(duplicated);
        assertNotSame(original, duplicated);
        assertTrue(duplicated instanceof SiftModel);
        assertEquals("originalTag", duplicated.getTag());
        assertEquals(42, duplicated.getLineNumber());
        assertEquals("some text", duplicated.getBodyText());
    }

    @Test
    public void testTagGetterSetter() {
        SiftModel model = new SiftModel();

        // default is null
        assertNull(model.getTag());

        // set a non‑null tag
        model.setTag("testTag");
        assertEquals("testTag", model.getTag());

        // set null explicitly
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        SiftModel model = new SiftModel();

        // default is 0
        assertEquals(0, model.getLineNumber());

        // typical positive line number
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        // edge case: negative line number (Model does not forbid it)
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    @Test
    public void testAddAndRetrieveSubModels() {
        SiftModel parent = new SiftModel();
        SiftModel child = new SiftModel();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelNullThrowsException() {
        SiftModel parent = new SiftModel();
        parent.addSubModel(null); // Expected to throw NPE according to Model contract
    }

    @Test
    public void testAddTextAndGetBodyText() {
        SiftModel model = new SiftModel();

        assertEquals("", model.getBodyText()); // default empty string

        model.addText("Hello");
        assertEquals("Hello", model.getBodyText());

        model.addText(", World!");
        assertEquals("Hello, World!", model.getBodyText());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        SiftModel model = new SiftModel();

        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set the flag on the current model
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        SiftModel model = new SiftModel();

        assertFalse(model.isHandled());

        model.markAsHandled();
        assertTrue(model.isHandled());

        // after being marked handled, isUnhandled should be false
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testIsUnhandledBeforeAnyHandling() {
        SiftModel model = new SiftModel();
        // By default a model is considered unhandled
        assertTrue(model.isUnhandled());
    }

    @Test
    public void testIdStringConsistency() {
        SiftModel model = new SiftModel();
        model.setTag("myTag");
        model.setLineNumber(10);
        String id = model.idString();

        // The exact format is implementation dependent; we only assert that it contains
        // the tag and the line number we set.
        assertThat(id, containsString("myTag"));
        assertThat(id, containsString("10"));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        SiftModel m1 = new SiftModel();
        m1.setTag("same");
        m1.setLineNumber(1);
        m1.addText("text");

        SiftModel m2 = new SiftModel();
        m2.setTag("same");
        m2.setLineNumber(1);
        m2.addText("text");

        // Objects with same state should be equal and have same hash code
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // Changing a field breaks equality
        m2.setLineNumber(2);
        assertNotEquals(m1, m2);
    }

    @Test
    public void testToStringNotNull() {
        SiftModel model = new SiftModel();
        assertNotNull(model.toString());
        // Basic sanity: the string representation should contain the class name
        assertThat(model.toString(), containsString("SiftModel"));
    }

    // ------------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // ------------------------------------------------------------------------

    @Test
    public void testDuplicateWithNullReturnsNullOrThrows() {
        // The contract of Model.duplicate is not explicitly documented.
        // We verify that it does not return a non‑null instance when the input is null.
        Model result = Model.duplicate(null);
        assertNull(result);
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        SiftModel parent = new SiftModel();
        SiftModel child = new SiftModel();
        parent.addSubModel(child);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testMarkAsHandledDoesNotAffectSkippedState() {
        SiftModel model = new SiftModel();
        model.markAsSkipped();
        model.markAsHandled();

        assertTrue(model.isSkipped());
        assertTrue(model.isHandled());
    }

    @Test
    public void testSetTagWithEmptyString() {
        SiftModel model = new SiftModel();
        model.setTag("");
        assertEquals("", model.getTag());
    }

    @Test
    public void testAddTextWithNullThrowsException() {
        SiftModel model = new SiftModel();
        try {
            model.addText(null);
            fail("Expected NullPointerException when adding null text");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
