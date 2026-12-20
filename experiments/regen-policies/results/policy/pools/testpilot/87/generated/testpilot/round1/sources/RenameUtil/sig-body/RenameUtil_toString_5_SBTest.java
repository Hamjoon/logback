package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

public class RenameUtil_toString_5_SBTest {

    @Test
    public void testToString() {
        // Obtain an instance of RenameUtil even if its constructor is private
        RenameUtil renameUtil;
        try {
            Constructor<RenameUtil> ctor = RenameUtil.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            renameUtil = ctor.newInstance();
        } catch (Exception e) {
            fail("Failed to instantiate RenameUtil: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        // Verify that the overridden toString returns the expected constant
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", renameUtil.toString());
    }
}
