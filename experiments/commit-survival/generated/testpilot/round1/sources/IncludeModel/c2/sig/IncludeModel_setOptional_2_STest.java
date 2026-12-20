package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setOptional_2_STest {

    @Test
    public void testSetOptional() {
        IncludeModel model = new IncludeModel();

        // Verify that a non‑null value is stored correctly
        model.setOptional("true");
        assertEquals("true", model.getOptional());

        // Verify that setting null clears the value
        model.setOptional(null);
        assertNull(model.getOptional());
    }
}
