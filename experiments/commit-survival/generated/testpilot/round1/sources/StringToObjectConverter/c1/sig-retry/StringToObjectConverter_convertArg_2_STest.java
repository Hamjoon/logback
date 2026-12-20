package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringToObjectConverter_convertArg_2_STest {

    @Test
    public void testConvertArg() {
        // Arrange
        ContextAware ca = Mockito.mock(ContextAware.class);

        // 1. Boolean conversion (wrapper)
        Object boolObj = StringToObjectConverter.convertArg(ca, "true", Boolean.class);
        assertEquals(Boolean.TRUE, boolObj);

        // 2. Primitive int conversion
        Object intObj = StringToObjectConverter.convertArg(ca, "123", int.class);
        assertEquals(123, intObj);

        // 3. Double conversion (wrapper)
        Object doubleObj = StringToObjectConverter.convertArg(ca, "3.14", Double.class);
        assertEquals(3.14, (Double) doubleObj, 0.0001);

        // 4. Class conversion
        Object classObj = StringToObjectConverter.convertArg(ca, "java.lang.String", Class.class);
        assertEquals(String.class, classObj);

        // 5. Explicit "null" string should yield null
        // CoreConstants does not define a NULL constant in the current version,
        // so we use the literal "null" which the converter treats specially.
        Object nullObj = StringToObjectConverter.convertArg(ca, "null", Object.class);
        assertNull(nullObj);

        // 6. Invalid integer should return null and log an error
        Object badIntObj = StringToObjectConverter.convertArg(ca, "notAnInt", int.class);
        assertNull(badIntObj);
        // Verify that an error was reported to the ContextAware mock
        Mockito.verify(ca, Mockito.atLeastOnce()).addError(Mockito.anyString());
    }
}
