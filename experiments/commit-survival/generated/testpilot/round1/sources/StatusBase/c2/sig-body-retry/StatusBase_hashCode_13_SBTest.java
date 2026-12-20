package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link StatusBase#hashCode()}.
 *
 * <p>The original test tried to instantiate the abstract {@code StatusBase}
 * directly and accessed a non‑existent {@code Level} enum inside it.
 * Logback defines the {@code Level} enum in the {@link Status} interface and
 * provides concrete subclasses ({@link ErrorStatus}, {@link WarnStatus},
 * {@link InfoStatus}) that set the appropriate level.</p>
 *
 * <p>This version uses those concrete subclasses and accesses the
 * {@code timestamp} field of {@code StatusBase} via reflection so that two
 * instances can be forced to have identical logical state.</p>
 */
public class StatusBase_hashCode_13_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // two identical error statuses
        StatusBase sb1 = new ErrorStatus("same message");
        StatusBase sb2 = new ErrorStatus("same message");

        // force the same timestamp on both instances via reflection
        Field tsField = StatusBase.class.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long fixedTimestamp = 123456789L;
        tsField.setLong(sb1, fixedTimestamp);
        tsField.setLong(sb2, fixedTimestamp);

        // hash codes must be equal because level, message and timestamp are equal
        assertEquals("Hash codes should be equal for identical state",
                sb1.hashCode(), sb2.hashCode());

        // a warning status with the same message and timestamp
        StatusBase sb3 = new WarnStatus("same message");
        tsField.setLong(sb3, fixedTimestamp); // same timestamp as the others

        // hash code must differ because the level differs
        assertNotEquals("Hash codes should differ when level differs",
                sb1.hashCode(), sb3.hashCode());

        // an error status with a different message
        StatusBase sb4 = new ErrorStatus("different message");
        tsField.setLong(sb4, fixedTimestamp); // same timestamp

        // hash code must differ because the message differs
        assertNotEquals("Hash codes should differ when message differs",
                sb1.hashCode(), sb4.hashCode());

        // an error status with a different timestamp
        StatusBase sb5 = new ErrorStatus("same message");
        tsField.setLong(sb5, fixedTimestamp + 1); // different timestamp

        // hash code must differ because the timestamp differs
        assertNotEquals("Hash codes should differ when timestamp differs",
                sb1.hashCode(), sb5.hashCode());
    }
}
