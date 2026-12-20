package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_equals_6_STest {

    @Test
    public void testEquals() {
        // two objects with the same ref value should be equal
        AppenderRefModel a1 = new AppenderRefModel();
        a1.setRef("FILE");
        AppenderRefModel a2 = new AppenderRefModel();
        a2.setRef("FILE");
        assertTrue("Objects with identical ref should be equal", a1.equals(a2));
        assertTrue("Symmetry: a2 should equal a1", a2.equals(a1));
        assertTrue("Reflexivity: object should equal itself", a1.equals(a1));

        // objects with different ref values should not be equal
        AppenderRefModel a3 = new AppenderRefModel();
        a3.setRef("CONSOLE");
        assertFalse("Objects with different ref should not be equal", a1.equals(a3));

        // null reference should return false
        assertFalse("Object should not be equal to null", a1.equals(null));

        // objects of different type should return false
        assertFalse("Object should not be equal to an instance of another class", a1.equals("some string"));

        // both refs null – should be considered equal if the implementation follows field‑by‑field comparison
        AppenderRefModel b1 = new AppenderRefModel(); // ref stays null
        AppenderRefModel b2 = new AppenderRefModel(); // ref stays null
        assertTrue("Both refs null – objects should be equal", b1.equals(b2));
    }
}
