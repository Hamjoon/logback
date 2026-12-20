package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelTest {

    /*** PUBLIC METHODS OF SerializeModelModel ***/
    // public String getFile()
    // public void setFile(String file)
    // public boolean equals(Object o)
    // public int hashCode()

    /* -------------------------------------------------
     *  Basic behaviour tests
     * ------------------------------------------------- */

    @Test
    public void testGetSetFile_Basic() {
        SerializeModelModel model = new SerializeModelModel();
        String filename = "logback.xml";
        model.setFile(filename);
        assertEquals("Getter should return the value set by setter", filename, model.getFile());
    }

    @Test
    public void testGetSetFile_NullValue() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile(null);
        assertNull("Getter should return null when null is set", model.getFile());
    }

    @Test
    public void testEquals_SameInstance() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("a.xml");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEquals_NullArgument() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("a.xml");
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("a.xml");
        assertFalse("Object must not be equal to an instance of another class", model.equals("some string"));
    }

    @Test
    public void testEquals_DifferentFile() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();
        a.setFile("a.xml");
        b.setFile("b.xml");
        assertFalse("Objects with different file values should not be equal", a.equals(b));
    }

    @Test
    public void testEquals_SameFile_DifferentSuperState() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile("shared.xml");
        b.setFile("shared.xml");

        // modify super‑class state only on one instance
        a.setTag("TAG_A");
        b.setTag("TAG_B");

        assertFalse("Objects that differ in Model state must not be equal even if file matches",
                a.equals(b));
    }

    @Test
    public void testEquals_AllFieldsEqual() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile("shared.xml");
        b.setFile("shared.xml");

        // make super‑class fields identical
        a.setTag("SAME_TAG");
        b.setTag("SAME_TAG");
        a.setLineNumber(10);
        b.setLineNumber(10);
        a.addText("some body");
        b.addText("some body");

        assertTrue("Objects with identical Model state and file must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    /* -------------------------------------------------
     *  hashCode tests – must be consistent with equals
     * ------------------------------------------------- */

    @Test
    public void testHashCode_Consistency() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("hash.xml");
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals("hashCode must return the same value on repeated calls", first, second);
    }

    @Test
    public void testHashCode_EqualityContract() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile("same.xml");
        b.setFile("same.xml");

        a.setTag("TAG");
        b.setTag("TAG");
        a.setLineNumber(5);
        b.setLineNumber(5);
        a.addText("body");
        b.addText("body");

        assertTrue("Objects should be equal", a.equals(b));
        assertEquals("Equal objects must have identical hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_DifferentObjects() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile("file1.xml");
        b.setFile("file2.xml");

        // even though hash collisions are possible, statistically they differ
        assertNotEquals("Objects with different state are expected to have different hashCodes",
                a.hashCode(), b.hashCode());
    }

    /* -------------------------------------------------
     *  Edge‑case specific tests
     * ------------------------------------------------- */

    @Test
    public void testSetFile_EmptyString() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("");
        assertEquals("Empty string should be stored correctly", "", model.getFile());
    }

    @Test
    public void testSetFile_LongString() {
        SerializeModelModel model = new SerializeModelModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        model.setFile(longString);
        assertEquals("Long string should be stored correctly", longString, model.getFile());
    }

    @Test
    public void testEquals_WithSuperclassDefaultValues() {
        // Model's default fields (e.g., tag == null, lineNumber == 0, empty sub‑models)
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile("default.xml");
        b.setFile("default.xml");

        // No additional super‑class state altered
        assertTrue("Objects with default Model state and same file must be equal", a.equals(b));
    }

    @Test
    public void testEquals_ModifySubModels() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile("sub.xml");
        b.setFile("sub.xml");

        // add a sub‑model to only one instance
        Model sub = new Model(); // Model is concrete per the provided API
        a.addSubModel(sub);

        assertFalse("Objects differing in sub‑model list must not be equal", a.equals(b));
    }
}
