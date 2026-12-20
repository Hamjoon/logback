package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SerializeModelModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create an instance of the class under test
        SerializeModelModel model = new SerializeModelModel();

        // Invoke hashCode multiple times and verify that the result is consistent
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();

        // The hash code should be the same on repeated invocations for the same object state
        assertEquals("hashCode should be consistent across multiple calls", firstHash, secondHash);
    }
}
