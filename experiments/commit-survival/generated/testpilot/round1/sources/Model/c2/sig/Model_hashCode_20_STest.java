package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_hashCode_20_STest {

    @Test
    public void testHashCode() {
        // Create a Model instance using its public no‑arg constructor.
        Model model = new Model();

        // Invoke hashCode twice and verify that the result is consistent.
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();

        // The hash code must be the same on repeated invocations for the same object.
        assertEquals("hashCode should be consistent across multiple calls", firstHash, secondHash);
    }
}
