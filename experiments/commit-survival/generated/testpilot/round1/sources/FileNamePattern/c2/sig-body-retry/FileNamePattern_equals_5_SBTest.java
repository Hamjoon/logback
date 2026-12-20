package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_equals_5_SBTest {

    @Test
    public void testEquals() {
        // create a Context required by the FileNamePattern constructor
        Context context = new ContextBase();

        // two instances with the same pattern string must be equal
        FileNamePattern p1 = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        FileNamePattern p2 = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        assertTrue("Objects with identical pattern should be equal", p1.equals(p2));
        assertTrue("Equality must be symmetric", p2.equals(p1));

        // an object must be equal to itself (reflexivity)
        assertTrue("Object should be equal to itself", p1.equals(p1));

        // different pattern strings must not be equal
        FileNamePattern p3 = new FileNamePattern("log-%d{yyyy-MM-dd}.log", context);
        assertFalse("Objects with different patterns should not be equal", p1.equals(p3));

        // comparison with null must return false
        assertFalse("Object must not be equal to null", p1.equals(null));

        // comparison with an object of another type must return false
        assertFalse("Object must not be equal to an instance of a different class",
                p1.equals("some string"));
    }
}
