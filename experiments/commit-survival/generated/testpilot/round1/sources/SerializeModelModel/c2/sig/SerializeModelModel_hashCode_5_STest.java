package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SerializeModelModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create an instance of the class under test
        SerializeModelModel model = new SerializeModelModel();

        // Invoke hashCode multiple times to verify consistency
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();

        // The hash code should be consistent across multiple invocations on the same object
        assertEquals("hashCode should be consistent across calls", firstHash, secondHash);
    }
}
