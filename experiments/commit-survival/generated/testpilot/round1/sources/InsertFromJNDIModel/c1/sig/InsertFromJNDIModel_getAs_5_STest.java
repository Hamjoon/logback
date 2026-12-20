package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_getAs_5_STest {

    @Test
    public void testGetAs() {
        // Create a fresh model instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // By default the "as" attribute should be null
        assertNull("Initial as value should be null", model.getAs());

        // Set a concrete value and verify that getAs returns it
        String expected = "myKey";
        model.setAs(expected);
        assertEquals("After setting, getAs should return the assigned value", expected, model.getAs());
    }
}
