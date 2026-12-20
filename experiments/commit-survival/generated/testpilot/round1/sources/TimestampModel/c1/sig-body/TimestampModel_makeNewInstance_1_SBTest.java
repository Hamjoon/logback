package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Method;

public class TimestampModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a source instance of TimestampModel
        TimestampModel source = new TimestampModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = TimestampModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(source);

        // Assert: the result is a new TimestampModel instance, not the same as source
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of TimestampModel", result instanceof TimestampModel);
        TimestampModel newInstance = (TimestampModel) result;
        assertNotSame("makeNewInstance() should return a different object", source, newInstance);
        assertEquals("Returned instance should be of exact class TimestampModel",
                TimestampModel.class, newInstance.getClass());
    }
}
