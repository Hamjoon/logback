package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 * Verifies that a key present in the internal properties map is returned,
 * otherwise the request is delegated to the associated {@link Context}.
 */
public class SaxEventInterpretationContext_getProperty_7_SDTest {

    @Test
    public void testGetProperty() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock a Context that returns a value for a specific key
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Mock a SaxEventInterpreter – its behaviour is irrelevant for this test
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create the interpretation context with the mocked Context and Interpreter
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Insert a substitution property directly into the internal map via reflection
        // (the public API does not expose a method for this in the version under test)
        Field mapField = SaxEventInterpretationContext.class.getDeclaredField("propertyMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> propertyMap = (Map<String, String>) mapField.get(ic);
        propertyMap.put("localKey", "localValue");

        // -----------------------------------------------------------------
        // Act & Assert
        // -----------------------------------------------------------------
        // Value from internal map takes precedence
        assertEquals("localValue", ic.getProperty("localKey"));

        // Value not in internal map is delegated to the Context
        assertEquals("ctxValue", ic.getProperty("ctxKey"));

        // Unknown key yields null (neither map nor Context has it)
        assertNull(ic.getProperty("missingKey"));
    }
}
