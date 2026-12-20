package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SerializeModelModel#equals(Object)}.
 */
public class SerializeModelModel_equals_4_SBTest {

    /**
     * Verifies the contract of {@code SerializeModelModel.equals(Object)}:
     * <ul>
     *   <li>reflexive</li>
     *   <li>symmetrical for equal instances</li>
     *   <li>returns {@code false} for {@code null} and for objects of other types</li>
     *   <li>takes the {@code file} property into account</li>
     *   <li>delegates to {@code super.equals(Object)}</li>
     * </ul>
     */
    @Test
    public void testEquals() throws Exception {
        // create two instances with the same state
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        // set the 'file' property (the field is package‑private in the original source)
        setFile(a, "myFile.xml");
        setFile(b, "myFile.xml");

        // reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // symmetric & consistent for equal objects
        assertTrue("Objects with same state must be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));

        // change the file on one instance – they must no longer be equal
        setFile(b, "otherFile.xml");
        assertFalse("Objects with different 'file' values must not be equal", a.equals(b));
        assertFalse("Symmetry after state change", b.equals(a));

        // null comparison
        assertFalse("Object must not be equal to null", a.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", a.equals(new Object()));
    }

    /**
     * Helper that uses reflection to set the {@code file} field of a {@link SerializeModelModel}
     * instance. The field is not guaranteed to be public, so reflection is used to keep the test
     * independent of the actual accessor implementation.
     */
    private static void setFile(SerializeModelModel model, String fileName) throws Exception {
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(model, fileName);
    }
}
