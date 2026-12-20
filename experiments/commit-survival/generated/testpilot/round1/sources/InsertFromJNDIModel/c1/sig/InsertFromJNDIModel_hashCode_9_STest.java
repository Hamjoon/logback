package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_hashCode_9_STest {

    @Test
    public void testHashCode() {
        // Create a fresh instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // hashCode must be deterministic – calling it repeatedly yields the same value
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();
        assertEquals("hashCode should be deterministic for the same instance", firstHash, secondHash);

        // The instance must be equal to itself and therefore have the same hashCode
        assertTrue("Object must be equal to itself", model.equals(model));
        assertEquals("hashCode must be consistent with equals for the same instance",
                model.hashCode(), model.hashCode());

        // Create a second instance and, if the two instances are considered equal,
        // their hashCodes must also be equal (contract of hashCode/equals)
        InsertFromJNDIModel another = new InsertFromJNDIModel();
        if (model.equals(another)) {
            assertEquals("Equal objects must have equal hashCodes",
                    model.hashCode(), another.hashCode());
        }
    }
}
