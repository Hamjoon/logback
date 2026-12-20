package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ThenModelTest {

    /*** -------------------------------------------------
     *  List of public methods (inherited from Model)
     *  -------------------------------------------------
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
     *
     *  Protected method overridden in ThenModel:
     *  protected ThenModel makeNewInstance()
     */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testMakeNewInstanceReturnsNewThenModel() throws Exception {
        ThenModel original = new ThenModel();

        // Use reflection to invoke the protected makeNewInstance()
        Method m = Model.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        Object newInstance = m.invoke(original);

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("makeNewInstance should return a ThenModel", newInstance instanceof ThenModel);
        assertNotSame("Returned instance must be a different object", original, newInstance);
    }

    @Test
    public void testDuplicateCreatesNewInstance() {
        ThenModel original = new ThenModel();
        original.setTag("original");
        Model copy = Model.duplicate(original);

        assertNotNull(copy);
        assertTrue(copy instanceof ThenModel);
        assertNotSame(original, copy);
        // By default duplicate copies tag/lineNumber etc. (implementation‑dependent),
        // we only assert that the copy is a ThenModel.
    }

    @Test
    public void testSetAndGetTag() {
        ThenModel model = new ThenModel();
        model.setTag("myTag");
        assertEquals("myTag", model.getTag());
    }

    @Test
    public void testSetTagNull() {
        ThenModel model = new ThenModel();
        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testSetAndGetLineNumber() {
        ThenModel model = new ThenModel();
        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        model.setLineNumber(0);
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(-7);
        assertEquals(-7, model.getLineNumber());
    }

    @Test
    public void testAddSubModelAndRetrieve() {
        ThenModel parent = new ThenModel();
        ThenModel child = new ThenModel();

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();

        assertNotNull(subs);
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelNullThrowsException() {
        ThenModel parent = new ThenModel();
        parent.addSubModel(null); // Expected to throw NPE according to Model contract
    }

    @Test
    public void testAddTextAndGetBodyText() {
        ThenModel model = new ThenModel();
        model.addText("Hello");
        model.addText(" World");
        assertEquals("Hello World", model.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testAddTextNullThrowsException() {
        ThenModel model = new ThenModel();
        model.addText(null); // Expected to throw NPE
    }

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        ThenModel model = new ThenModel();
        assertFalse(model.isSkipped());
        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkipped() {
        ThenModel parent = new ThenModel();
        ThenModel child = new ThenModel();
        parent.addSubModel(child);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndIsHandled() {
        ThenModel model = new ThenModel();
        assertFalse(model.isHandled());
        model.markAsHandled();
        assertTrue(model.isHandled());
    }

    @Test
    public void testIsUnhandledInitially() {
        ThenModel model = new ThenModel();
        assertTrue(model.isUnhandled());
    }

    @Test
    public void testIdStringNotNull() {
        ThenModel model = new ThenModel();
        String id = model.idString();
        assertNotNull("idString should never be null", id);
    }

    @Test
    public void testEqualsAndHashCode() {
        ThenModel a = new ThenModel();
        ThenModel b = new ThenModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric – two different instances are not equal unless Model overrides equality
        // (the default implementation is reference equality)
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // Consistent hashCode with equals
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testToStringContainsClassName() {
        ThenModel model = new ThenModel();
        String s = model.toString();
        assertNotNull(s);
        assertTrue(s.contains("ThenModel"));
    }

    /* -------------------------------------------------
     *  Edge‑case / exception handling tests
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsException() {
        Model.duplicate(null);
    }

    @Test
    public void testSetTagEmptyString() {
        ThenModel model = new ThenModel();
        model.setTag("");
        assertEquals("", model.getTag());
    }

    @Test
    public void testMultipleSubModelsOrderPreserved() {
        ThenModel parent = new ThenModel();
        ThenModel first = new ThenModel();
        ThenModel second = new ThenModel();

        parent.addSubModel(first);
        parent.addSubModel(second);

        List<Model> subs = parent.getSubModels();
        assertEquals(2, subs.size());
        assertSame(first, subs.get(0));
        assertSame(second, subs.get(1));
    }

    @Test
    public void testAddTextMultipleCallsConcatenatesCorrectly() {
        ThenModel model = new ThenModel();
        model.addText("A");
        model.addText("B");
        model.addText("C");
        assertEquals("ABC", model.getBodyText());
    }
}
