package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class RenameUtil_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // RenameUtil has a private constructor; use reflection to obtain an instance.
        RenameUtil util = RenameUtil.class.getDeclaredConstructor().newInstance();
        String result = util.toString();
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", result);
    }
}
