package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class StatusBase_hashCode_13_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two StatusBase instances with identical logical state
        StatusBase sb1 = new StatusBase(StatusBase.Level.ERROR, "same message");
        StatusBase sb2 = new StatusBase(StatusBase.Level.ERROR, "same message");

        // Force the same timestamp on both instances via reflection
        Field tsField = StatusBase.class.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long fixedTimestamp = 123456789L;
        tsField.setLong(sb1, fixedTimestamp);
        tsField.setLong(sb2, fixedTimestamp);

        // Their hash codes must be equal because level, message and timestamp are equal
        assertEquals("Hash codes should be equal for identical state", sb1.hashCode(), sb2.hashCode());

        // Create a third instance that differs in one attribute (different level)
        StatusBase sb3 = new StatusBase(StatusBase.Level.WARN, "same message");
        tsField.setLong(sb3, fixedTimestamp); // same timestamp as the others

        // Its hash code must differ from the first two (different level)
        assertNotEquals("Hash codes should differ when level differs", sb1.hashCode(), sb3.hashCode());

        // Create a fourth instance that differs in message
        StatusBase sb4 = new StatusBase(StatusBase.Level.ERROR, "different message");
        tsField.setLong(sb4, fixedTimestamp); // same timestamp

        // Its hash code must differ from the first instance (different message)
        assertNotEquals("Hash codes should differ when message differs", sb1.hashCode(), sb4.hashCode());

        // Create a fifth instance that differs in timestamp
        StatusBase sb5 = new StatusBase(StatusBase.Level.ERROR, "same message");
        tsField.setLong(sb5, fixedTimestamp + 1); // different timestamp

        // Its hash code must differ from the first instance (different timestamp)
        assertNotEquals("Hash codes should differ when timestamp differs", sb1.hashCode(), sb5.hashCode());
    }
}
