package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setOptional_2_STest {

    @Test
    public void testSetOptional() {
        IncludeModel model = new IncludeModel();

        // default should be false
        assertFalse("Optional flag should be false by default", model.isOptional());

        // set to true using a typical true string
        model.setOptional("true");
        assertTrue("Optional flag should be true after setting \"true\"", model.isOptional());

        // set to false using a typical false string
        model.setOptional("false");
        assertFalse("Optional flag should be false after setting \"false\"", model.isOptional());

        // set using a non‑standard true value (yes) – OptionHelper treats it as true
        model.setOptional("yes");
        assertTrue("Optional flag should be true after setting \"yes\"", model.isOptional());

        // null should be interpreted as false
        model.setOptional(null);
        assertFalse("Optional flag should be false after setting null", model.isOptional());

        // empty string should be interpreted as false
        model.setOptional("");
        assertFalse("Optional flag should be false after setting empty string", model.isOptional());
    }
}
