package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_hashCode_20_STest {

    @Test
    public void testHashCode() {
        // Create a Model instance (the class has a public no‑arg constructor)
        Model model = new Model();

        // Compute the hash code twice
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();

        // The hash code must be deterministic: the two values must be equal
        assertEquals("Model.hashCode() should return the same value on repeated calls",
                     firstHash, secondHash);
    }
}
