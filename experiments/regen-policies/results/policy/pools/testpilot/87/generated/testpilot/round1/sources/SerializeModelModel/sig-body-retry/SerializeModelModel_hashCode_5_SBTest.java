package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SerializeModelModel_hashCode_5_SBTest {

    @Test
    public void testHashCodeChangesWhenFileChanges() throws Exception {
        // create instance
        SerializeModelModel model = new SerializeModelModel();

        // access the private 'file' field via reflection
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);

        // set first value and capture hash code
        fileField.set(model, "firstFile");
        int hashFirst = model.hashCode();

        // set the same value again and ensure hash code stays the same
        fileField.set(model, "firstFile");
        int hashFirstAgain = model.hashCode();
        assertEquals("HashCode must be stable when the same 'file' value is set",
                hashFirst, hashFirstAgain);

        // change to a different value and ensure hash code changes
        fileField.set(model, "secondFile");
        int hashSecond = model.hashCode();
        assertNotEquals("HashCode must change when 'file' changes",
                hashFirst, hashSecond);
    }
}
