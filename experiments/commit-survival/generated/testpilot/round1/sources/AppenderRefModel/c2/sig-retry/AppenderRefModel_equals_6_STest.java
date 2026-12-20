package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_equals_6_STest {

    @Test
    public void testEquals() {
        // create two instances with identical state
        AppenderRefModel a1 = new AppenderRefModel();
        AppenderRefModel a2 = new AppenderRefModel();

        // the model provides a setter for the 'ref' attribute
        a1.setRef("FILE");
        a2.setRef("FILE");

        // reflexive, symmetric and transitive basics
        assertTrue("Object should be equal to itself", a1.equals(a1));
        assertTrue("Objects with identical state should be equal", a1.equals(a2));
        assertTrue("Equality should be symmetric", a2.equals(a1));

        // change the 'ref' property – objects must no longer be equal
        a2.setRef("CONSOLE");
        assertFalse("Objects with different 'ref' should not be equal", a1.equals(a2));

        // restore 'ref' – objects should be equal again
        a2.setRef("FILE");
        assertTrue("Objects should be equal after restoring identical state", a1.equals(a2));

        // null comparison
        assertFalse("Object should not be equal to null", a1.equals(null));

        // comparison with an unrelated type
        assertFalse("Object should not be equal to an instance of a different class", a1.equals("some string"));
    }
}
