package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#equals(Object)}.
 */
public class FileNamePattern_equals_5_STest {

    @Test
    public void testEquals() {
        // mock context to be used for all FileNamePattern instances
        Context ctx = Mockito.mock(Context.class);

        // same pattern string, same mock context
        FileNamePattern p1 = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);
        FileNamePattern p2 = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);

        // same pattern string, different (mock) contexts
        Context ctx2 = Mockito.mock(Context.class);
        FileNamePattern p3 = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx2);

        // different pattern string, same mock context
        FileNamePattern p4 = new FileNamePattern("log-%d{yyyy-MM-dd}.log", ctx);

        // reflexive
        assertTrue(p1.equals(p1));

        // symmetric & consistent for equal objects
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // context should not affect equality (only the pattern string matters)
        assertTrue(p1.equals(p3));
        assertTrue(p3.equals(p1));

        // inequality for different pattern strings
        assertFalse(p1.equals(p4));
        assertFalse(p4.equals(p1));

        // null and different type handling
        assertFalse(p1.equals(null));
        assertFalse(p1.equals("some string"));
    }
}
