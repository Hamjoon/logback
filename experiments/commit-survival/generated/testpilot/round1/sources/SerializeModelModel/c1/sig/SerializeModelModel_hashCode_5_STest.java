package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SerializeModelModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create an instance of the class under test
        SerializeModelModel model = new SerializeModelModel();

        // Capture the hash code before any other interaction
        int firstHash = model.hashCode();

        // Invoke some other method(s) that should not affect the hash code.
        // toString() is a safe choice because it is commonly overridden and
        // does not modify the object's state.
        model.toString();

        // Capture the hash code again
        int secondHash = model.hashCode();

        // The hash code must be consistent for the same object when its
        // observable state has not changed.
        assertEquals("hashCode should be consistent across calls on the same instance", firstHash, secondHash);
    }
}
