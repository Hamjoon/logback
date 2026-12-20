package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelTest {

    /**
     * Simple getter / setter test for the {@code file} property.
     */
    @Test
    public void testGetSetFile() {
        SerializeModelModel m = new SerializeModelModel();

        // default is null
        assertNull(m.getFile());

        // set a non‑null value
        m.setFile("myFile.xml");
        assertEquals("myFile.xml", m.getFile());

        // set back to null
        m.setFile(null);
        assertNull(m.getFile());
    }

    /**
     * Expose the protected {@code makeNewInstance()} method through a test‑only subclass
     * and verify that it returns a fresh instance of the correct concrete type.
     */
    @Test
    public void testMakeNewInstance() {
        class TestableSerializeModelModel extends SerializeModelModel {
            SerializeModelModel newInstance() {
                return super.makeNewInstance();
            }
        }

        TestableSerializeModelModel original = new TestableSerializeModelModel();
        original.setFile("original.xml");
        original.setTag("originalTag");
        original.setLineNumber(42);

        SerializeModelModel newInst = original.newInstance();

        assertNotNull(newInst);
        assertNotSame(original, newInst);
        assertTrue(newInst instanceof SerializeModelModel);

        // The freshly created instance must have default values (no file, no tag, line number 0)
        assertNull(newInst.getFile());
        assertNull(newInst.getTag());
        assertEquals(0, newInst.getLineNumber());
    }

    /**
     * Verify the contract of {@code equals()} and {@code hashCode()}.
     * The comparison includes both the subclass field {@code file}
     * and the fields defined in the super {@code Model} class.
     */
    @Test
    public void testEqualsAndHashCode() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        // make both objects identical in the super class part
        a.setTag("sameTag");
        a.setLineNumber(100);
        b.setTag("sameTag");
        b.setLineNumber(100);

        // and identical in the subclass part
        a.setFile("fileA.xml");
        b.setFile("fileA.xml");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric & transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // different file -> not equal
        b.setFile("different.xml");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // restore file, change a super‑class field
        b.setFile("fileA.xml");
        b.setTag("differentTag");
        assertFalse(a.equals(b));

        // compare with null
        assertFalse(a.equals(null));

        // compare with different class
        Model plainModel = new Model();
        plainModel.setTag("sameTag");
        plainModel.setLineNumber(100);
        assertFalse(a.equals(plainModel));
    }

    /**
     * {@code Model.duplicate()} creates a new instance by calling the protected
     * {@code makeNewInstance()} and then mirroring the super‑class state.
     * This test checks that the duplicate is of the same concrete type,
     * that the super‑class fields are copied, and that the subclass field
     * {@code file} is **not** copied (the default behaviour of {@code mirror}).
     */
    @Test
    public void testDuplicateCopiesSuperStateOnly() {
        SerializeModelModel original = new SerializeModelModel();
        original.setTag("duplicateTag");
        original.setLineNumber(77);
        original.setFile("originalFile.xml");

        Model duplicate = Model.duplicate(original);

        // The duplicate must be a SerializeModelModel instance
        assertThat(duplicate, instanceOf(SerializeModelModel.class));

        SerializeModelModel dupCasted = (SerializeModelModel) duplicate;

        // Super‑class fields are expected to be copied
        assertEquals(original.getTag(), dupCasted.getTag());
        assertEquals(original.getLineNumber(), dupCasted.getLineNumber());

        // Subclass field is NOT copied by the default mirror implementation
        assertNull("File should not be copied by duplicate()", dupCasted.getFile());

        // The duplicate should be equal to the original **after** clearing the file field in the original
        original.setFile(null);
        assertTrue(original.equals(dupCasted));
    }
}
