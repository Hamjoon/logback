package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThenModelTest {

    /* ---------------------------------------------------------------------- */
    /*  Extraction of public methods (inherited from Model)                    */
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
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultState() {
        ThenModel model = new ThenModel();

        // defaults
        assertNull("Tag should be null by default", model.getTag());
        assertEquals("Line number should be 0 by default", 0, model.getLineNumber());
        assertTrue("Sub‑model list should be empty", model.getSubModels().isEmpty());
        assertNull("Body text should be null by default", model.getBodyText());
        assertFalse("Model should not be marked as skipped", model.isSkipped());
        assertFalse("Model should not be marked as handled", model.isHandled());
        assertTrue("Model should be unhandled initially", model.isUnhandled());
    }

    @Test
    public void testTagGetterSetter() {
        ThenModel model = new ThenModel();
        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setTag(null);
        assertNull(model.getTag());

        model.setTag("");
        assertEquals("", model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ThenModel model = new ThenModel();
        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber()); // negative numbers are allowed by the API
    }

    @Test
    public void testAddAndRetrieveSubModels() {
        ThenModel parent = new ThenModel();
        ThenModel child1 = new ThenModel();
        ThenModel child2 = new ThenModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    @Test
    public void testAddTextAndGetBodyText() {
        ThenModel model = new ThenModel();
        model.addText("Hello");
        model.addText(" World");

        assertEquals("Hello World", model.getBodyText());
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ThenModel model = new ThenModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set the flag (behaviour defined in Model)
        ThenModel child = new ThenModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue(child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ThenModel model = new ThenModel();
        assertFalse(model.isHandled());

        model.markAsHandled();
        assertTrue(model.isHandled());

        // after handling the model is no longer "unhandled"
        assertFalse(model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesSeparateInstance() {
        ThenModel original = new ThenModel();
        original.setTag("orig");
        original.setLineNumber(7);
        original.addText("text");

        Model copy = Model.duplicate(original);
        assertNotSame("duplicate should return a new instance", original, copy);
        assertTrue("duplicate should be an instance of ThenModel", copy instanceof ThenModel);

        ThenModel copyThen = (ThenModel) copy;
        assertEquals(original.getTag(), copyThen.getTag());
        assertEquals(original.getLineNumber(), copyThen.getLineNumber());
        assertEquals(original.getBodyText(), copyThen.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelNullThrowsNPE() {
        ThenModel model = new ThenModel();
        model.addSubModel(null); // expected to throw NPE according to Model contract
    }

    @Test(expected = NullPointerException.class)
    public void testAddTextNullThrowsNPE() {
        ThenModel model = new ThenModel();
        model.addText(null); // expected to throw NPE
    }

    /* ---------------------------------------------------------------------- */
    /*  Protected makeNewInstance() – accessed via reflection                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceReturnsThenModel() throws Exception {
        ThenModel model = new ThenModel();
        Method m = Model.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInstance = m.invoke(model);
        assertNotNull(newInstance);
        assertTrue(newInstance instanceof ThenModel);
        assertNotSame(model, newInstance);
    }

    /* ---------------------------------------------------------------------- */
    /*  Equality and hashCode basic contract                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeConsistency() {
        ThenModel a = new ThenModel();
        ThenModel b = new ThenModel();

        // same reference
        assertTrue(a.equals(a));

        // different objects, default implementation (Object) => should be false
        assertFalse(a.equals(b));

        // hashCode contract – distinct objects may have different hash codes
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  toString should not be null                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringNotNull() {
        ThenModel model = new ThenModel();
        assertNotNull("toString must not return null", model.toString());
    }
}
