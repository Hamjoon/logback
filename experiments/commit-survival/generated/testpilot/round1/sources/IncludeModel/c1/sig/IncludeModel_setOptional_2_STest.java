package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setOptional_2_STest {

    @Test
    public void testSetOptional() {
        IncludeModel model = new IncludeModel();

        // regular non‑null values
        model.setOptional("true");
        assertEquals("true", model.getOptional());

        model.setOptional("false");
        assertEquals("false", model.getOptional());

        // null value should be stored as null
        model.setOptional(null);
        assertNull(model.getOptional());
    }
}
