package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

/**
 * Test for {@link SerializeModelModel#makeNewInstance()}.
 * The method is protected, so we access it via reflection.
 */
public class SerializeModelModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create an instance of the class under test.
        SerializeModelModel original = new SerializeModelModel();

        // Obtain the protected method via reflection.
        Method makeNewInstanceMethod = SerializeModelModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method.
        Object result = makeNewInstanceMethod.invoke(original);

        // Basic contract checks.
        assertNotNull("makeNewInstance() should not return null", result);
        assertThat("Result should be an instance of SerializeModelModel", result, Matchers.instanceOf(SerializeModelModel.class));
        assertNotSame("Result should be a new instance, not the same as the original", original, result);
    }
}
