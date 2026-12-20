package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a SiftModel instance to invoke the protected method on
        SiftModel original = new SiftModel();

        try {
            // Act: use reflection to call the protected makeNewInstance() method
            java.lang.reflect.Method method = SiftModel.class.getDeclaredMethod("makeNewInstance");
            method.setAccessible(true);
            Object newInstance = method.invoke(original);

            // Assert: the returned object is a non‑null SiftModel and not the same as the original
            assertNotNull("makeNewInstance() should not return null", newInstance);
            assertTrue("Returned object should be an instance of SiftModel", newInstance instanceof SiftModel);
            assertNotSame("Returned instance should be a new object", original, newInstance);
        } catch (Exception e) {
            fail("Reflection failed while invoking makeNewInstance(): " + e);
        }
    }
}
