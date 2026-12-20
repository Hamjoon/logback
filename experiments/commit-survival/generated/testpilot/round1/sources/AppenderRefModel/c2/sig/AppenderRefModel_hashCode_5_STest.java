package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Two default instances (no ref set) should have the same hash code
        AppenderRefModel default1 = new AppenderRefModel();
        AppenderRefModel default2 = new AppenderRefModel();
        assertEquals("Hash codes of two default instances must be equal", default1.hashCode(), default2.hashCode());

        // Two instances with the same ref value must produce identical hash codes
        AppenderRefModel a1 = new AppenderRefModel();
        a1.setRef("FILE");
        AppenderRefModel a2 = new AppenderRefModel();
        a2.setRef("FILE");
        assertEquals("Hash codes must be equal when ref values are identical", a1.hashCode(), a2.hashCode());

        // Changing the ref on one instance should (in a well‑behaved implementation) change its hash code
        a2.setRef("CONSOLE");
        assertNotEquals("Hash codes should differ after changing the ref value", a1.hashCode(), a2.hashCode());
    }
}
