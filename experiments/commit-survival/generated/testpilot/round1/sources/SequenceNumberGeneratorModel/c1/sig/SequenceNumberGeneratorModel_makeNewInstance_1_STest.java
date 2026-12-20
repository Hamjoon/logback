package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for the protected {@code makeNewInstance()} method of {@link SequenceNumberGeneratorModel}.
 * The test verifies that a new, distinct instance is created and that the returned object
 * is of the expected type.
 */
public class SequenceNumberGeneratorModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create an original instance (using the public no‑arg constructor if available)
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();

        // Obtain the protected method via reflection
        Method makeNewInstanceMethod = SequenceNumberGeneratorModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method on the original instance
        Object result = makeNewInstanceMethod.invoke(original);

        // Verify that the result is not null
        assertNotNull("makeNewInstance() should not return null", result);

        // Verify that the result is a distinct object (not the same reference)
        assertNotSame("makeNewInstance() should return a new instance", original, result);

        // Verify that the result is of the expected type
        assertTrue("Result should be an instance of SequenceNumberGeneratorModel",
                result instanceof SequenceNumberGeneratorModel);
    }
}
