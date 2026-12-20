package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hashCode_13_STest {

    @Test
    public void testHashCode() {
        // Create two StatusBase instances with identical state
        StatusBase sb1 = new StatusBase(Status.ERROR, "identical message", null);
        StatusBase sb2 = new StatusBase(Status.ERROR, "identical message", null);

        // The hashCode must be consistent on repeated invocations
        int firstHash = sb1.hashCode();
        int secondHash = sb1.hashCode();
        assertEquals("hashCode should be consistent across multiple calls", firstHash, secondHash);

        // Two objects that are equal according to their fields should have the same hashCode
        assertEquals("Equal StatusBase objects must have the same hashCode", sb1.hashCode(), sb2.hashCode());

        // Changing a significant field should (very likely) change the hashCode
        StatusBase sb3 = new StatusBase(Status.WARN, "identical message", null);
        assertNotEquals("Different level should result in different hashCode", sb1.hashCode(), sb3.hashCode());

        StatusBase sb4 = new StatusBase(Status.ERROR, "different message", null);
        assertNotEquals("Different message should result in different hashCode", sb1.hashCode(), sb4.hashCode());
    }
}
