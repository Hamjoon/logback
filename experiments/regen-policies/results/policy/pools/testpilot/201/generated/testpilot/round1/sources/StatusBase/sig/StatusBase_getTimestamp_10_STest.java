package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class StatusBase_getTimestamp_10_STest {

    @Test
    public void testGetTimestamp() throws Exception {
        // Capture the time just before construction
        long before = System.currentTimeMillis();

        // StatusBase is abstract, so we instantiate an anonymous subclass
        StatusBase status = new StatusBase() {};

        // Capture the time just after construction
        long after = System.currentTimeMillis();

        // The timestamp set by the constructor should lie between before and after
        long ts = status.getTimestamp();
        assertTrue("Timestamp should be set during construction", ts >= before && ts <= after);

        // Now forcibly set a known timestamp via reflection and verify the getter returns it
        Field timestampField = StatusBase.class.getDeclaredField("timestamp");
        timestampField.setAccessible(true);
        long expected = 123456789L;
        timestampField.setLong(status, expected);

        assertEquals("Getter should return the value set reflectively", expected, status.getTimestamp());
    }
}
