package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SerializeModelModel_equals_4_SBTest {

    @Test
    public void testEquals() throws Exception {
        // Create three instances
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();
        SerializeModelModel c = new SerializeModelModel();

        // Access the private 'file' field via reflection
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(a, "myFile.xml");
        fileField.set(b, "myFile.xml");
        fileField.set(c, "otherFile.xml");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        SerializeModelModel d = new SerializeModelModel();
        fileField.set(d, "myFile.xml");
        assertTrue(a.equals(b));
        assertTrue(b.equals(d));
        assertTrue(a.equals(d));

        // Inequality when 'file' differs
        assertFalse(a.equals(c));

        // Comparison with null
        assertFalse(a.equals(null));

        // Comparison with an object of a different class
        assertFalse(a.equals("some string"));
    }
}
