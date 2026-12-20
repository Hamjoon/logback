package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Create a TimestampModel instance using the default constructor.
        TimestampModel model = new TimestampModel();

        // The hashCode should be deterministic: multiple invocations must return the same value.
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();
        assertEquals("hashCode should be consistent across multiple calls", firstHash, secondHash);

        // Create a second instance with the same default state.
        TimestampModel anotherModel = new TimestampModel();

        // If TimestampModel overrides equals to consider two default‑state instances equal,
        // then their hashCodes must also be equal according to the hashCode contract.
        if (model.equals(anotherModel)) {
            assertEquals("Equal objects must have identical hashCodes",
                    model.hashCode(), anotherModel.hashCode());
        }
    }
}
