package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelTest {

    /**
     * Helper subclass to expose the protected {@code makeNewInstance()} method.
     */
    private static class TestableSerializeModelModel extends SerializeModelModel {
        public SerializeModelModel exposeMakeNewInstance() {
            return makeNewInstance();
        }
    }

    // -----------------------------------------------------------------------
    // Public methods of SerializeModelModel (including overridden ones)
    // -----------------------------------------------------------------------
    // public String getFile()
    // public void setFile(String file)
    // public boolean equals(Object o)
    // public int hashCode()
    // protected SerializeModelModel makeNewInstance()   (exposed via subclass)

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetSetFile_NormalValue() {
        SerializeModelModel model = new SerializeModelModel();
        assertNull("Initial file should be null", model.getFile());

        String path = "logs/app.log";
        model.setFile(path);
        assertEquals("Getter should return the value set by setter", path, model.getFile());
    }

    @Test
    public void testSetFile_NullValue() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile(null);
        assertNull("Getter should return null after setting null", model.getFile());
    }

    @Test
    public void testSetFile_EmptyString() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("");
        assertEquals("Getter should return empty string when set", "", model.getFile());
    }

    @Test
    public void testSetFile_SpecialCharacters() {
        SerializeModelModel model = new SerializeModelModel();
        String special = "C:\\temp\\log_µß∂.log";
        model.setFile(special);
        assertEquals("Getter should preserve special characters", special, model.getFile());
    }

    // -----------------------------------------------------------------------
    // Equality tests
    // -----------------------------------------------------------------------

    @Test
    public void testEquals_SameInstance() {
        SerializeModelModel model = new SerializeModelModel();
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEquals_Null() {
        SerializeModelModel model = new SerializeModelModel();
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        SerializeModelModel model = new SerializeModelModel();
        String other = "some string";
        assertFalse("Object must not be equal to an instance of another class", model.equals(other));
    }

    @Test
    public void testEquals_DifferentFile() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();
        a.setFile("fileA");
        b.setFile("fileB");
        // also keep super fields identical (default)
        assertFalse("Objects with different file values should not be equal", a.equals(b));
    }

    @Test
    public void testEquals_SameFile_DifferentSuperFields() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        String commonFile = "common.log";
        a.setFile(commonFile);
        b.setFile(commonFile);

        // Manipulate a super‑class field (tag) differently
        a.setTag("tagA");
        b.setTag("tagB");

        assertFalse("Objects with same file but different super fields must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_SameFile_SameSuperFields() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        String commonFile = "common.log";
        a.setFile(commonFile);
        b.setFile(commonFile);

        // Ensure super fields are identical
        a.setTag("sameTag");
        b.setTag("sameTag");
        a.setLineNumber(10);
        b.setLineNumber(10);

        assertTrue("Objects with identical file and identical super fields must be equal", a.equals(b));
        // also test symmetry
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    @Test
    public void testEquals_ConsistentWithHashCode() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile("hashTest.log");
        b.setFile("hashTest.log");
        a.setTag("tag");
        b.setTag("tag");
        a.setLineNumber(5);
        b.setLineNumber(5);

        assertTrue("Objects should be equal", a.equals(b));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    // -----------------------------------------------------------------------
    // makeNewInstance protected method test (via subclass)
    // -----------------------------------------------------------------------

    @Test
    public void testMakeNewInstance_CreatesFreshInstance() {
        TestableSerializeModelModel wrapper = new TestableSerializeModelModel();
        SerializeModelModel newInstance = wrapper.exposeMakeNewInstance();

        assertNotNull("makeNewInstance must not return null", newInstance);
        assertNotSame("Returned instance must be a different object", wrapper, newInstance);
        assertNull("New instance should have null file by default", newInstance.getFile());

        // Verify that super fields are also default (e.g., tag null)
        assertNull("New instance should have null tag by default", newInstance.getTag());
    }
}
