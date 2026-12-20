package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.*;

public class ConfigurationEvent_getData_7_STest {

    @Test
    public void testGetData() throws Exception {
        // Arrange – a simple payload we expect to retrieve
        String expected = "testData";

        // Find a constructor that takes (Enum, Object) – the exact signature varies across Logback versions
        Constructor<?> targetCtor = null;
        for (Constructor<?> ctor : ConfigurationEvent.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 2 && params[1] == Object.class && params[0].isEnum()) {
                targetCtor = ctor;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable ConfigurationEvent constructor", targetCtor);

        // Obtain the first enum constant to satisfy the first constructor argument
        Class<?> enumClass = targetCtor.getParameterTypes()[0];
        Object[] enumConstants = enumClass.getEnumConstants();
        assertTrue("The enum used by the constructor has no constants", enumConstants.length > 0);
        Object enumConstant = enumConstants[0];

        // Act – create the event instance via reflection and retrieve its data
        targetCtor.setAccessible(true);
        ConfigurationEvent event = (ConfigurationEvent) targetCtor.newInstance(enumConstant, expected);
        Object actual = event.getData();

        // Assert – the returned data must be the same object that was supplied
        assertSame("ConfigurationEvent#getData() should return the exact object passed to the constructor",
                expected, actual);
    }
}
