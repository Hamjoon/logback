package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Create a fresh instance of ComponentModel
        ComponentModel model = new ComponentModel();

        // Capture the hash code multiple times to verify consistency
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();

        // The hash code should be consistent across multiple invocations
        assertEquals("hashCode should be consistent across calls", firstHash, secondHash);

        // Create another instance and ensure that its hash code is also consistent
        ComponentModel anotherModel = new ComponentModel();
        int anotherHash = anotherModel.hashCode();
        int anotherHashAgain = anotherModel.hashCode();
        assertEquals("hashCode of a second instance should be consistent", anotherHash, anotherHashAgain);

        // While hash codes of different objects are not required to be distinct,
        // we can at least assert that the two instances are not the same object.
        assertNotSame("The two instances should be different objects", model, anotherModel);
    }
}
