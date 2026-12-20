package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Matcher_setCanonEq_8_STest {

    @Test
    public void testSetCanonEq() throws Exception {
        // create a Matcher instance
        Matcher matcher = new Matcher();

        // access the private 'canonEq' field via reflection
        Field canonEqField = Matcher.class.getDeclaredField("canonEq");
        canonEqField.setAccessible(true);

        // default value should be false
        assertFalse("canonEq should be false by default", (Boolean) canonEqField.get(matcher));

        // set to true and verify
        matcher.setCanonEq(true);
        assertTrue("canonEq should be true after setCanonEq(true)", (Boolean) canonEqField.get(matcher));

        // set back to false and verify
        matcher.setCanonEq(false);
        assertFalse("canonEq should be false after setCanonEq(false)", (Boolean) canonEqField.get(matcher));
    }
}
