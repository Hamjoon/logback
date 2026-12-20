package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ParamModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create a fresh instance
        ParamModel param = new ParamModel();

        // Access the private 'value' field via reflection
        Field valueField = ParamModel.class.getDeclaredField("value");
        valueField.setAccessible(true);

        // Set the value to "first" and capture the hash code
        valueField.set(param, "first");
        int hashFirst = param.hashCode();

        // Change the value to a different string and capture the new hash code
        valueField.set(param, "second");
        int hashSecond = param.hashCode();

        // The hash codes must differ because the underlying value changed
        assertNotEquals("Hash codes should differ when 'value' changes", hashFirst, hashSecond);

        // Restore the original value and verify that the hash code returns to the original
        valueField.set(param, "first");
        int hashFirstAgain = param.hashCode();

        assertEquals("Hash code should be identical after restoring the same 'value'",
                hashFirst, hashFirstAgain);

        // Verify consistency: repeated calls without mutation yield the same result
        assertEquals("Hash code should be consistent across multiple invocations",
                hashFirstAgain, param.hashCode());
    }
}
