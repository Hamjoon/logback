package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Create a fresh instance of ComponentModel
        ComponentModel model = new ComponentModel();

        // Invoke hashCode multiple times and verify that the result is consistent
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();

        // The hash code must be the same on repeated invocations for the same object state
        assertEquals("hashCode should be consistent across multiple calls", firstHash, secondHash);
    }
}
