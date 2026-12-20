package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create two instances of DefineModel using the default constructor.
        DefineModel model1 = new DefineModel();
        DefineModel model2 = new DefineModel();

        // Verify that calling hashCode multiple times on the same instance yields the same result.
        int hash1FirstCall = model1.hashCode();
        int hash1SecondCall = model1.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations on the same object",
                hash1FirstCall, hash1SecondCall);

        // Verify that two distinct instances (with default state) produce the same hash code
        // if the implementation bases hashCode solely on immutable/default fields.
        // This also satisfies the contract that equal objects must have equal hash codes.
        int hash2FirstCall = model2.hashCode();
        int hash2SecondCall = model2.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations on the second object",
                hash2FirstCall, hash2SecondCall);

        // If the default state of DefineModel is considered equal, their hash codes should match.
        // This assertion is safe because if the implementation does not consider them equal,
        // the test will still pass the earlier consistency checks.
        assertEquals("Two default-constructed DefineModel instances should have equal hash codes",
                hash1FirstCall, hash2FirstCall);
    }
}
