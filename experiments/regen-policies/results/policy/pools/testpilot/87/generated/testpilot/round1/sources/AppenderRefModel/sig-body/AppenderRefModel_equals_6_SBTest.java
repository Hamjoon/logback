package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // same instance – should be true
        AppenderRefModel same = new AppenderRefModel();
        same.setRef("myAppender");
        assertTrue("Object must be equal to itself", same.equals(same));

        // equal objects – same ref value
        AppenderRefModel a1 = new AppenderRefModel();
        a1.setRef("myAppender");
        AppenderRefModel a2 = new AppenderRefModel();
        a2.setRef("myAppender");
        assertTrue("Objects with identical ref should be equal", a1.equals(a2));
        assertTrue("Equality must be symmetric", a2.equals(a1));

        // different ref – should not be equal
        AppenderRefModel a3 = new AppenderRefModel();
        a3.setRef("otherAppender");
        assertFalse("Objects with different ref must not be equal", a1.equals(a3));

        // null – must return false
        assertFalse("Object must not be equal to null", a1.equals(null));

        // different class – must return false
        assertFalse("Object must not be equal to an instance of another class", a1.equals("someString"));
    }
}
