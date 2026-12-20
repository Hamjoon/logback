package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hashCode_13_STest {

    @Test
    public void testHashCode() {
        // two objects with identical state must have identical hash codes
        StatusBase s1 = new StatusBase(StatusBase.INFO, "same message");
        StatusBase s2 = new StatusBase(StatusBase.INFO, "same message");
        assertEquals("Hash codes should be equal for equal state", s1.hashCode(), s2.hashCode());

        // changing the message must affect the hash code
        StatusBase s3 = new StatusBase(StatusBase.INFO, "different message");
        assertNotEquals("Hash codes should differ when message differs", s1.hashCode(), s3.hashCode());

        // objects that also carry a throwable should respect it in the hash code
        Throwable t = new RuntimeException("boom");
        StatusBase s4 = new StatusBase(StatusBase.ERROR, "msg with throwable", t);
        StatusBase s5 = new StatusBase(StatusBase.ERROR, "msg with throwable", t);
        assertEquals("Hash codes should be equal when throwable and other fields are equal",
                s4.hashCode(), s5.hashCode());

        // altering the throwable (different instance) must change the hash code
        Throwable t2 = new RuntimeException("different");
        StatusBase s6 = new StatusBase(StatusBase.ERROR, "msg with throwable", t2);
        assertNotEquals("Hash codes should differ when throwable differs",
                s4.hashCode(), s6.hashCode());
    }
}
