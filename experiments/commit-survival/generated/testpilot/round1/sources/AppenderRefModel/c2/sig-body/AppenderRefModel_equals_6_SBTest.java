package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // create two instances with the same ref value
        AppenderRefModel a1 = new AppenderRefModel();
        a1.setRef("myAppender");
        AppenderRefModel a2 = new AppenderRefModel();
        a2.setRef("myAppender");

        // create a third instance with a different ref value
        AppenderRefModel a3 = new AppenderRefModel();
        a3.setRef("otherAppender");

        // reflexive
        assertTrue("Object should be equal to itself", a1.equals(a1));

        // symmetric & same logical state
        assertTrue("Objects with same ref should be equal (a1 vs a2)", a1.equals(a2));
        assertTrue("Objects with same ref should be equal (a2 vs a1)", a2.equals(a1));

        // different ref -> not equal
        assertFalse("Objects with different ref should not be equal", a1.equals(a3));

        // null -> not equal
        assertFalse("Object should not be equal to null", a1.equals(null));

        // different class -> not equal
        assertFalse("Object should not be equal to an instance of another class", a1.equals("someString"));
    }
}
