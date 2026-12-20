package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class SequenceNumberGeneratorModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a base instance to invoke the protected method on
        SequenceNumberGeneratorModel baseInstance = new SequenceNumberGeneratorModel();

        // Act: use reflection to call the protected makeNewInstance()
        Method makeNewInstanceMethod = SequenceNumberGeneratorModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object newInstanceObj = makeNewInstanceMethod.invoke(baseInstance);

        // Assert: the result is a non‑null SequenceNumberGeneratorModel and a distinct object
        assertNotNull("makeNewInstance() should not return null", newInstanceObj);
        assertTrue("Returned object should be a SequenceNumberGeneratorModel",
                newInstanceObj instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel newInstance = (SequenceNumberGeneratorModel) newInstanceObj;
        assertNotSame("makeNewInstance() should return a new instance, not the original",
                baseInstance, newInstance);

        // Additional sanity check: a second call yields another distinct instance
        Object secondInstanceObj = makeNewInstanceMethod.invoke(baseInstance);
        assertNotSame("Two successive calls should produce different instances",
                newInstance, secondInstanceObj);
    }
}
