package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_makeNewInstance_1_STest {

    // Subclass that exposes the protected makeNewInstance() method
    private static class TestableAppenderRefModel extends AppenderRefModel {
        AppenderRefModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        TestableAppenderRefModel original = new TestableAppenderRefModel();
        AppenderRefModel newInstance = original.callMakeNewInstance();

        // The new instance should not be null
        assertNotNull("makeNewInstance() returned null", newInstance);
        // It should be a different object from the original
        assertNotSame("makeNewInstance() returned the same instance", original, newInstance);
        // Its concrete class should be exactly AppenderRefModel
        assertEquals("makeNewInstance() returned an unexpected class",
                AppenderRefModel.class, newInstance.getClass());
    }
}
