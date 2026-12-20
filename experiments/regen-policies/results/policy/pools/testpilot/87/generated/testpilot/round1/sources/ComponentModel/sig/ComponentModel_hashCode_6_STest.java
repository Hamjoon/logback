package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Create a fresh instance of ComponentModel.
        ComponentModel model = new ComponentModel();

        // Invoke hashCode multiple times and verify that the result is consistent.
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();
        int thirdHash = model.hashCode();

        // The hash code should be the same across multiple invocations on the same object.
        assertEquals("hashCode should be consistent across multiple calls", firstHash, secondHash);
        assertEquals("hashCode should be consistent across multiple calls", firstHash, thirdHash);
    }
}
