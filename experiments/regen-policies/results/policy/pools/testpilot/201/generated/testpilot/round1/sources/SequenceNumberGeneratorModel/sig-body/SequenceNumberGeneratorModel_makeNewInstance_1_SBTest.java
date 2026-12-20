package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for {@link SequenceNumberGeneratorModel#makeNewInstance()}.
 * The method is {@code protected}, therefore we invoke it via reflection.
 */
public class SequenceNumberGeneratorModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete instance of the class under test
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();

        // Use reflection to obtain the protected method
        Method makeNewInstanceMethod = SequenceNumberGeneratorModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Act: invoke the method twice
        Object firstResult = makeNewInstanceMethod.invoke(original);
        Object secondResult = makeNewInstanceMethod.invoke(original);

        // Assert: the returned objects are non‑null
        assertNotNull("First result must not be null", firstResult);
        assertNotNull("Second result must not be null", secondResult);

        // Assert: both results are instances of SequenceNumberGeneratorModel
        assertTrue("First result must be a SequenceNumberGeneratorModel",
                firstResult instanceof SequenceNumberGeneratorModel);
        assertTrue("Second result must be a SequenceNumberGeneratorModel",
                secondResult instanceof SequenceNumberGeneratorModel);

        // Assert: the two results are distinct objects (a new instance each call)
        assertNotSame("Each call should return a new instance", firstResult, secondResult);

        // Assert: the new instance is not the same as the original instance
        assertNotSame("Returned instance must not be the original object", original, firstResult);
    }
}
