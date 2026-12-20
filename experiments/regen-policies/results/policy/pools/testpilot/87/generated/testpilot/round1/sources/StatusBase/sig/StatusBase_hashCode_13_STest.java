package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hashCode_13_STest {

    @Test
    public void testHashCode() {
        // use the same throwable instance so that its hashCode contribution is identical
        RuntimeException sharedThrowable = new RuntimeException("shared");

        // two objects with identical state must have identical hash codes
        StatusBase sb1 = new StatusBase(Status.ERROR, "same message", sharedThrowable);
        sb1.setOrigin("origin");
        StatusBase sb2 = new StatusBase(Status.ERROR, "same message", sharedThrowable);
        sb2.setOrigin("origin");
        assertEquals("Hash codes must be equal for equal objects", sb1.hashCode(), sb2.hashCode());

        // changing the message should affect the hash code
        StatusBase sb3 = new StatusBase(Status.ERROR, "different message", sharedThrowable);
        sb3.setOrigin("origin");
        assertNotEquals("Hash codes should differ when message differs", sb1.hashCode(), sb3.hashCode());

        // changing the level should affect the hash code
        StatusBase sb4 = new StatusBase(Status.WARN, "same message", sharedThrowable);
        sb4.setOrigin("origin");
        assertNotEquals("Hash codes should differ when level differs", sb1.hashCode(), sb4.hashCode());

        // changing the origin should affect the hash code
        StatusBase sb5 = new StatusBase(Status.ERROR, "same message", sharedThrowable);
        sb5.setOrigin("different origin");
        assertNotEquals("Hash codes should differ when origin differs", sb1.hashCode(), sb5.hashCode());
    }
}
