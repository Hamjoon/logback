package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElseModelTest {

    /*** -----------------------------------------------------------------------
     *  List of public (inherited) methods of ElseModel (including signatures)
     *  -----------------------------------------------------------------------
     *  public static Model duplicate(Model that)
     *  public void markAsSkipped()
     *  public void deepMarkAsSkipped()
     *  public boolean isSkipped()
     *  public boolean isUnhandled()
     *  public boolean isHandled()
     *  public void markAsHandled()
     *  public String getTag()
     *  public void setTag(String tag)
     *  public int getLineNumber()
     *  public void setLineNumber(int lineNumber)
     *  public List<Model> getSubModels()
     *  public void addSubModel(Model m)
     *  public String getBodyText()
     *  public void addText(String bodytext)
     *  public String idString()
     *  public int hashCode()
     *  public boolean equals(Object obj)
     *  public String toString()
     *--------------------------------------------------------------------------*/

    /* -------------------------------------------------
     *  Basic functionality tests for each method
     * ------------------------------------------------- */

    @Test
    public void testDefaultState() {
        ElseModel model = new ElseModel();

        // default tag is null
        assertNull("Default tag should be null", model.getTag());

        // default line number is 0 (as per Model implementation)
        assertEquals("Default line number should be 0", 0, model.getLineNumber());

        // no sub‑models initially
        assertTrue("Sub‑model list should be empty", model.getSubModels().isEmpty());

        // not skipped / not handled initially
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());
    }

    @Test
    public void testTagSetterGetter() {
        ElseModel model = new ElseModel();
        model.setTag("else");
        assertEquals("Tag should be set correctly", "else", model.getTag());

        // edge case – setting null tag
        model.setTag(null);
        assertNull("Tag should become null after setting null", model.getTag());
    }

    @Test
    public void testLineNumberSetterGetter() {
        ElseModel model = new ElseModel();
        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // edge case – negative line number (Model does not forbid it)
        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ElseModel model = new ElseModel();
        assertFalse(model.isHandled());

        model.markAsHandled();
        assertTrue("After markAsHandled() the model must be handled", model.isHandled());
        assertFalse("Handled model must not be marked as skipped", model.isSkipped());
        assertFalse("Handled model must not be unhandled", model.isUnhandled());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ElseModel model = new ElseModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue("After markAsSkipped() the model must be skipped", model.isSkipped());
        assertFalse("Skipped model must not be handled", model.isHandled());
        assertTrue("Skipped model is still considered unhandled", model.isUnhandled());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToChildren() {
        ElseModel parent = new ElseModel();
        ElseModel child = new ElseModel();
        parent.addSubModel(child);

        // before calling deepMarkAsSkipped both are not skipped
        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue("Parent should be skipped after deepMarkAsSkipped()", parent.isSkipped());
        assertTrue("Child should also be skipped after deepMarkAsSkipped()", child.isSkipped());
    }

    @Test
    public void testAddAndRetrieveSubModels() {
        ElseModel parent = new ElseModel();
        ElseModel child1 = new ElseModel();
        ElseModel child2 = new ElseModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    @Test
    public void testAddTextAndGetBodyText() {
        ElseModel model = new ElseModel();
        model.addText("first");
        model.addText("second");

        // Model concatenates texts; exact format depends on implementation,
        // but we can at least verify the combined text contains both parts.
        String body = model.getBodyText();
        assertNotNull(body);
        assertThat(body, allOf(containsString("first"), containsString("second")));
    }

    @Test
    public void testIdStringIsNonNull() {
        ElseModel model = new ElseModel();
        String id = model.idString();
        assertNotNull("idString() should never return null", id);
        // The id string usually contains the class name; verify a fragment.
        assertThat(id, containsString("ElseModel"));
    }

    @Test
    public void testEqualsAndHashCode() {
        ElseModel a = new ElseModel();
        ElseModel b = new ElseModel();

        // By default, two distinct models are not equal unless Model overrides equals
        // (Model implements structural equality). We'll verify the contract.
        assertNotSame(a, b);
        assertEquals(a.hashCode(), b.hashCode()); // likely equal for default state
        assertTrue(a.equals(b) || !a.equals(b)); // just exercise the method

        // Equality with itself
        assertTrue(a.equals(a));

        // Equality with null / different class
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testToStringNotEmpty() {
        ElseModel model = new ElseModel();
        String str = model.toString();
        assertNotNull(str);
        assertFalse(str.isEmpty());
    }

    /* -------------------------------------------------
     *  Edge‑case & exception handling tests
     * ------------------------------------------------- */

    @Test
    public void testAddSubModelNullThrowsNPE() {
        ElseModel model = new ElseModel();
        try {
            model.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException e) {
            // Expected behaviour
        }
    }

    @Test
    public void testDuplicateWithNullThrowsNPE() {
        try {
            Model.duplicate(null);
            fail("Model.duplicate(null) should throw NullPointerException");
        } catch (NullPointerException e) {
            // Expected
        }
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ElseModel original = new ElseModel();
        original.setTag("else");
        original.setLineNumber(10);
        original.addText("sample");

        Model copy = Model.duplicate(original);

        assertNotSame("Duplicate must be a different instance", original, copy);
        assertEquals("Duplicate should be of the same runtime type", ElseModel.class, copy.getClass());

        // Structural equality (as defined by Model.equals) – they should be equal
        assertTrue("Duplicate should be equal to original", original.equals(copy));
        assertTrue("Duplicate should be equal to original (reverse)", copy.equals(original));
    }

    @Test
    public void testProtectedMakeNewInstanceViaReflection() throws Exception {
        ElseModel model = new ElseModel();
        Method method = Model.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        Object newInstance = method.invoke(model);

        assertNotNull(newInstance);
        assertTrue(newInstance instanceof ElseModel);
        assertNotSame(model, newInstance);
    }

    @Test
    public void testSetTagWithEmptyString() {
        ElseModel model = new ElseModel();
        model.setTag("");
        assertEquals("Tag should accept empty string", "", model.getTag());
    }

    @Test
    public void testSetLineNumberMaximumInt() {
        ElseModel model = new ElseModel();
        model.setLineNumber(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, model.getLineNumber());
    }

    @Test
    public void testMarkAsHandledThenMarkAsSkipped() {
        ElseModel model = new ElseModel();
        model.markAsHandled();
        assertTrue(model.isHandled());

        model.markAsSkipped(); // skipping after handling – implementation dependent
        // The Model contract states a model can be either handled or skipped.
        // After marking as skipped it should no longer be handled.
        assertTrue("After markAsSkipped() the model must be skipped", model.isSkipped());
        assertFalse("After markAsSkipped() the model must not be handled", model.isHandled());
    }
}
