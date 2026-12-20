package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusListenerModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // The protected method is accessible because this test class is in the same package.
        StatusListenerModel model = new StatusListenerModel();

        // Invoke the method twice to ensure it creates a fresh instance each time.
        Object firstInstance = model.makeNewInstance();
        Object secondInstance = model.makeNewInstance();

        // Basic sanity checks.
        assertNotNull("First instance should not be null", firstInstance);
        assertNotNull("Second instance should not be null", secondInstance);
        assertNotSame("Two invocations should produce distinct objects", firstInstance, secondInstance);
    }
}
