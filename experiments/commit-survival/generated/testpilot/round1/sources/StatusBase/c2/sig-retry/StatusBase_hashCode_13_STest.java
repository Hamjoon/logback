package ch.qos.logback.core.status;

import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hashCode_13_STest {

    @Test
    public void testHashCode() {
        // two objects with identical state must have identical hash codes
        Status s1 = new Status(StatusBase.INFO, "same message");
        Status s2 = new Status(StatusBase.INFO, "same message");
        assertEquals("Hash codes should be equal for equal state", s1.hashCode(), s2.hashCode());

        // changing the message must affect the hash code
        Status s3 = new Status(StatusBase.INFO, "different message");
        assertNotEquals("Hash codes should differ when message differs", s1.hashCode(), s3.hashCode());

        // objects that also carry a throwable should respect it in the hash code
        Throwable t = new RuntimeException("boom");
        Status s4 = new Status(StatusBase.ERROR, "msg with throwable", t);
        Status s5 = new Status(StatusBase.ERROR, "msg with throwable", t);
        assertEquals("Hash codes should be equal when throwable and other fields are equal",
                s4.hashCode(), s5.hashCode());

        // altering the throwable (different instance) must change the hash code
        Throwable t2 = new RuntimeException("different");
        Status s6 = new Status(StatusBase.ERROR, "msg with throwable", t2);
        assertNotEquals("Hash codes should differ when throwable differs",
                s4.hashCode(), s6.hashCode());
    }
}
