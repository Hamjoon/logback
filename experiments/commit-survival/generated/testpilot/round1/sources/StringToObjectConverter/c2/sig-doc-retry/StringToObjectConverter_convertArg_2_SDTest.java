package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

public class StringToObjectConverter_convertArg_2_SDTest {

    @Test
    public void testConvertArg() {
        // Arrange
        ContextAware ca = Mockito.mock(ContextAware.class);

        // Act & Assert

        // Integer conversion
        Object intObj = StringToObjectConverter.convertArg(ca, "42", Integer.class);
        assertEquals(Integer.valueOf(42), intObj);

        // Boolean conversion
        Object boolObj = StringToObjectConverter.convertArg(ca, "true", Boolean.class);
        assertEquals(Boolean.TRUE, boolObj);

        // Class conversion – not supported by the current implementation, should return null
        Object classObj = StringToObjectConverter.convertArg(ca, "java.lang.String", Class.class);
        assertNull(classObj);

        // Unsupported type should return null
        Object unknown = StringToObjectConverter.convertArg(ca, "something", Date.class);
        assertNull(unknown);
    }
}
