package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setOptional_2_SBTest {

    @Test
    public void testSetOptional() {
        // Arrange: create a fresh IncludeModel instance
        IncludeModel model = new IncludeModel();

        // Act & Assert: set a non‑null value and verify it is stored correctly
        model.setOptional("true");
        assertEquals("true", model.getOptional());

        // Act & Assert: set a null value and verify the field is cleared
        model.setOptional(null);
        assertNull(model.getOptional());
    }
}
