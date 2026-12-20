package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Create two PropertyModel instances with identical state
        PropertyModel pm1 = new PropertyModel();
        pm1.setName("testName");
        pm1.setValue("testValue");

        PropertyModel pm2 = new PropertyModel();
        pm2.setName("testName");
        pm2.setValue("testValue");

        // Verify that the two objects are equal
        assertEquals("Objects with identical state should be equal", pm1, pm2);

        // Verify that equal objects have the same hash code
        assertEquals("Equal objects must have identical hash codes", pm1.hashCode(), pm2.hashCode());

        // Verify that hashCode is consistent across multiple invocations
        int firstHash = pm1.hashCode();
        assertEquals("hashCode should be consistent across calls", firstHash, pm1.hashCode());
    }
}
