package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Objects;

public class SerializeModelModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // create instance
        SerializeModelModel model = new SerializeModelModel();

        // access the private 'file' field via reflection
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);

        // first value
        fileField.set(model, "firstFile");
        int hashFirst = model.hashCode();
        int expectedFirst = Objects.hash(System.identityHashCode(model), "firstFile");
        assertEquals("HashCode should match expected value for first file", expectedFirst, hashFirst);

        // second value
        fileField.set(model, "secondFile");
        int hashSecond = model.hashCode();
        int expectedSecond = Objects.hash(System.identityHashCode(model), "secondFile");
        assertEquals("HashCode should match expected value for second file", expectedSecond, hashSecond);

        // the two hash codes must differ because the 'file' value changed
        assertNotEquals("HashCode must change when 'file' changes", hashFirst, hashSecond);
    }
}
