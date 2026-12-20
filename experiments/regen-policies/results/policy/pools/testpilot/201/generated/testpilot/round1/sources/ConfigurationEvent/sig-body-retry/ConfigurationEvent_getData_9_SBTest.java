package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurationEvent#getData()}.
 */
public class ConfigurationEvent_getData_9_SBTest {

    @Test
    public void testGetData() throws Exception {
        // The value we expect to be returned by getData()
        String expected = "testData";

        // -----------------------------------------------------------------
        // 1) Obtain *any* constructor of ConfigurationEvent and instantiate it
        //    with dummy arguments (null / zero). This makes the test independent
        //    of the actual constructor signature used by the library.
        // -----------------------------------------------------------------
        Constructor<?>[] ctors = ConfigurationEvent.class.getDeclaredConstructors();
        assertTrue("ConfigurationEvent must have at least one constructor", ctors.length > 0);

        Constructor<?> ctor = ctors[0];               // pick the first one
        ctor.setAccessible(true);

        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> pt = paramTypes[i];
            if (pt.isPrimitive()) {
                if (pt == boolean.class) {
                    args[i] = false;
                } else if (pt == byte.class) {
                    args[i] = (byte) 0;
                } else if (pt == short.class) {
                    args[i] = (short) 0;
                } else if (pt == int.class) {
                    args[i] = 0;
                } else if (pt == long.class) {
                    args[i] = 0L;
                } else if (pt == float.class) {
                    args[i] = 0f;
                } else if (pt == double.class) {
                    args[i] = 0d;
                } else if (pt == char.class) {
                    args[i] = '\0';
                } else {
                    // should never happen
                    args[i] = 0;
                }
            } else {
                // reference types – use null as a placeholder
                args[i] = null;
            }
        }

        ConfigurationEvent event = (ConfigurationEvent) ctor.newInstance(args);

        // -----------------------------------------------------------------
        // 2) Inject the expected value into the private 'data' field via reflection.
        // -----------------------------------------------------------------
        Field dataField = ConfigurationEvent.class.getDeclaredField("data");
        dataField.setAccessible(true);
        dataField.set(event, expected);

        // -----------------------------------------------------------------
        // 3) Invoke the method under test and verify the result.
        // -----------------------------------------------------------------
        Object actual = event.getData();

        assertEquals(
                "ConfigurationEvent#getData() should return the data supplied via the private field",
                expected,
                actual);
    }
}
