package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_equals_6_STest {

    @Test
    public void testEquals() {
        // Reflexive
        AppenderRefModel ref1 = new AppenderRefModel();
        ref1.setRef("FILE");
        assertTrue("Object should be equal to itself", ref1.equals(ref1));

        // Symmetric & consistent – same logical state
        AppenderRefModel ref2 = new AppenderRefModel();
        ref2.setRef("FILE");
        assertTrue("Objects with same ref should be equal", ref1.equals(ref2));
        assertTrue("Equality should be symmetric", ref2.equals(ref1));

        // Different ref – not equal
        AppenderRefModel ref3 = new AppenderRefModel();
        ref3.setRef("CONSOLE");
        assertFalse("Objects with different ref should not be equal", ref1.equals(ref3));

        // Null comparison – not equal
        assertFalse("Object should not be equal to null", ref1.equals(null));

        // Different type – not equal
        assertFalse("Object should not be equal to an instance of another class", ref1.equals("some string"));
    }
}
