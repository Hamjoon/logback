package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // Reflexive
        AppenderRefModel ref1 = new AppenderRefModel();
        ref1.setRef("myAppender");
        assertTrue("Object must be equal to itself", ref1.equals(ref1));

        // Symmetric & same logical state
        AppenderRefModel ref2 = new AppenderRefModel();
        ref2.setRef("myAppender");
        assertTrue("Objects with same ref must be equal", ref1.equals(ref2));
        assertTrue("Equality must be symmetric", ref2.equals(ref1));

        // Null comparison
        assertFalse("Object must not be equal to null", ref1.equals(null));

        // Different class comparison
        assertFalse("Object must not be equal to an instance of another class", ref1.equals("someString"));

        // Different ref value
        AppenderRefModel ref3 = new AppenderRefModel();
        ref3.setRef("differentAppender");
        assertFalse("Objects with different ref values must not be equal", ref1.equals(ref3));

        // Both refs null (default state)
        AppenderRefModel ref4 = new AppenderRefModel(); // ref is null by default
        AppenderRefModel ref5 = new AppenderRefModel(); // ref is null by default
        assertTrue("Objects with both refs null must be equal", ref4.equals(ref5));
    }
}
