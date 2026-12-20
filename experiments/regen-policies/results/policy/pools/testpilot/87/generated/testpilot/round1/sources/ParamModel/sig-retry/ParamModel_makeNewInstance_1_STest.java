package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for the protected {@code makeNewInstance()} method of {@link ParamModel}.
 * The test creates a concrete subclass of {@code ParamModel} (so that we can
 * instantiate it) and then invokes the protected method via reflection.
 * The expectations are:
 * <ul>
 *   <li>The returned object is not {@code null}.</li>
 *   <li>The returned object is a new instance (different reference) from the
 *       original one.</li>
 *   <li>The returned object is a {@link ParamModel} (the base class), not the
 *       concrete subclass used for the test.</li>
 * </ul>
 */
public class ParamModel_makeNewInstance_1_STest {

    /**
     * Simple concrete subclass of {@link ParamModel} used only for testing.
     */
    private static class TestParamModel extends ParamModel {
        // No additional behaviour – we just need a concrete class.
    }

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete instance of ParamModel.
        TestParamModel original = new TestParamModel();

        // Act: invoke the protected makeNewInstance() via reflection.
        Method makeNewInstanceMethod = ParamModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: result must be a non‑null, distinct instance of ParamModel.
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of ParamModel", result instanceof ParamModel);
        // The implementation returns a plain ParamModel, not the concrete subclass.
        assertEquals("Result should be exactly a ParamModel instance",
                ParamModel.class, result.getClass());
        assertNotSame("Result should be a new object, not the original", original, result);
    }
}
