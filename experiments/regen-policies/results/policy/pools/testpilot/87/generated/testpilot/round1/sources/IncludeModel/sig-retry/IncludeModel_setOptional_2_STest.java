package ch.qos.logback.core.model;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setOptional_2_STest {

    @Test
    public void testSetOptional() {
        IncludeModel model = new IncludeModel();

        // default should be false (null is interpreted as false)
        assertFalse("Optional flag should be false by default",
                OptionHelper.toBoolean(model.getOptional()));

        // set to true using a typical true string
        model.setOptional("true");
        assertTrue("Optional flag should be true after setting \"true\"",
                OptionHelper.toBoolean(model.getOptional()));

        // set to false using a typical false string
        model.setOptional("false");
        assertFalse("Optional flag should be false after setting \"false\"",
                OptionHelper.toBoolean(model.getOptional()));

        // set using a non‑standard true value (yes) – OptionHelper treats it as true
        model.setOptional("yes");
        assertTrue("Optional flag should be true after setting \"yes\"",
                OptionHelper.toBoolean(model.getOptional()));

        // null should be interpreted as false
        model.setOptional(null);
        assertFalse("Optional flag should be false after setting null",
                OptionHelper.toBoolean(model.getOptional()));

        // empty string should be interpreted as false
        model.setOptional("");
        assertFalse("Optional flag should be false after setting empty string",
                OptionHelper.toBoolean(model.getOptional()));
    }
}
