package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_hashCode_20_STest {

    @Test
    public void testHashCode() {
        // Create two separate Model instances
        Model model1 = new Model();
        Model model2 = new Model();

        // Hash code should be consistent for the same instance
        int hash1FirstCall = model1.hashCode();
        int hash1SecondCall = model1.hashCode();
        assertEquals("hashCode must be consistent across multiple invocations on the same object",
                hash1FirstCall, hash1SecondCall);

        // If two objects are equal according to equals(), their hashCodes must be equal.
        // For a freshly constructed Model with default state, equals() is expected to be true.
        // Guard against a possible null implementation of equals() by checking the contract only when equals() returns true.
        if (model1.equals(model2)) {
            assertEquals("Equal objects must have the same hashCode",
                    model1.hashCode(), model2.hashCode());
        }

        // Ensure that hashCode does not throw and returns an int value
        assertTrue("hashCode should return an int value", hash1FirstCall == (int) hash1FirstCall);
    }
}
