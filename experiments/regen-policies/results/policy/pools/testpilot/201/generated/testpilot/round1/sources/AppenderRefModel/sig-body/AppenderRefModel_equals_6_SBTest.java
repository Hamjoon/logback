package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // reflexive
        AppenderRefModel a = new AppenderRefModel();
        a.setRef("myAppender");
        assertTrue("Object should be equal to itself", a.equals(a));

        // null comparison
        assertFalse("Object should not be equal to null", a.equals(null));

        // different class comparison
        assertFalse("Object should not be equal to an instance of another class",
                a.equals("someString"));

        // symmetric equality with same ref
        AppenderRefModel b = new AppenderRefModel();
        b.setRef("myAppender");
        assertTrue("Objects with the same ref should be equal", a.equals(b));
        assertTrue("Equality should be symmetric", b.equals(a));

        // inequality with different ref
        AppenderRefModel c = new AppenderRefModel();
        c.setRef("otherAppender");
        assertFalse("Objects with different refs should not be equal", a.equals(c));
        assertFalse("Inequality should be symmetric", c.equals(a));
    }
}
