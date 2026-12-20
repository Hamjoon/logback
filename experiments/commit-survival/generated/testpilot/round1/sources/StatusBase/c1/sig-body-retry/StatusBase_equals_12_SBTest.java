package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;

public class StatusBase_equals_12_SBTest {

    @Test
    public void testEquals() throws Exception {
        // helper to set the private timestamp field
        BiConsumer<StatusBase, Long> setTimestamp = (sb, ts) -> {
            try {
                Field f = StatusBase.class.getDeclaredField("timestamp");
                f.setAccessible(true);
                f.setLong(sb, ts);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // two objects with identical state
        StatusBase a = new StatusBase(1, "msg", null) {};
        StatusBase b = new StatusBase(1, "msg", null) {};
        setTimestamp.accept(a, 12345L);
        setTimestamp.accept(b, 12345L);
        assertTrue("Objects with same level, message and timestamp must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
        assertTrue("Object must be equal to itself", a.equals(a));

        // different level
        StatusBase diffLevel = new StatusBase(2, "msg", null) {};
        setTimestamp.accept(diffLevel, 12345L);
        assertFalse("Objects with different level must not be equal", a.equals(diffLevel));

        // different message
        StatusBase diffMessage = new StatusBase(1, "different", null) {};
        setTimestamp.accept(diffMessage, 12345L);
        assertFalse("Objects with different message must not be equal", a.equals(diffMessage));

        // different timestamp
        StatusBase diffTimestamp = new StatusBase(1, "msg", null) {};
        setTimestamp.accept(diffTimestamp, 99999L);
        assertFalse("Objects with different timestamp must not be equal", a.equals(diffTimestamp));

        // null comparison
        assertFalse("Object must not be equal to null", a.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", a.equals("some string"));
    }
}
