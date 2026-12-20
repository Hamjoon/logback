package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringToObjectConverter_isBuildableFromSimpleString_4_SBTest {

    @Test
    public void testIsBuildableFromSimpleString() {
        // Arrange: create a mock ContextAware (required by the converter)
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // Act & Assert: a converter for a simple type (String) should be buildable from a simple string
        StringToObjectConverter stringConverter = new StringToObjectConverter();
        stringConverter.setTargetType(String.class);
        stringConverter.setContext(mockContext);
        assertTrue("String should be buildable from a simple string",
                stringConverter.isBuildableFromSimpleString());

        // Act & Assert: a converter for a complex type (java.util.Date) should NOT be buildable from a simple string
        StringToObjectConverter dateConverter = new StringToObjectConverter();
        dateConverter.setTargetType(java.util.Date.class);
        dateConverter.setContext(mockContext);
        assertFalse("Date should NOT be buildable from a simple string",
                dateConverter.isBuildableFromSimpleString());
    }
}
