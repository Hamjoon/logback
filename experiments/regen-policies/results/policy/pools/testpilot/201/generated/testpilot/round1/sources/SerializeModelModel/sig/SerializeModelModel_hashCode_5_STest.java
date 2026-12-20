package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SerializeModelModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create an instance of SerializeModelModel
        SerializeModelModel model = new SerializeModelModel();

        // Invoke hashCode twice and verify that the result is consistent
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();

        // The hash code must be the same on repeated invocations for the same object
        assertEquals("hashCode should be consistent across multiple calls on the same instance",
                     firstHash, secondHash);
    }
}
