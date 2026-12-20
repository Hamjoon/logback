package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 * Verifies that a property present in the internal map is returned directly,
 * and that a missing property is delegated to the underlying {@link Context}.
 */
public class SaxEventInterpretationContext_getProperty_7_SBDTest {

    @Test
    public void testGetProperty() throws Exception {
        // Arrange: mock a Context that returns a known value for a specific key
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Mock a SaxEventInterpreter – its behaviour is irrelevant for this test
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create the interpretation context with the mocked Context and Interpreter
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // --------------------------------------------------------------
        // Insert a property directly into the internal property map.
        // The map is defined in the superclass (InterpretationContext) as
        // a private field named "propertyMap".  We use reflection to
        // populate it without relying on a public API.
        // --------------------------------------------------------------
        Field mapField = ic.getClass().getSuperclass().getDeclaredField("propertyMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> propertyMap = (Map<String, String>) mapField.get(ic);
        propertyMap.put("mapKey", "mapValue");

        // Act & Assert: key present in the internal map should be returned without delegating
        String fromMap = ic.getProperty("mapKey");
        assertThat("Property from internal map should be returned", fromMap, is("mapValue"));
        // Verify that the Context was never consulted for this key
        Mockito.verify(mockContext, Mockito.never()).getProperty("mapKey");

        // Act & Assert: key absent from the internal map should be delegated to the Context
        String fromContext = ic.getProperty("ctxKey");
        assertThat("Property not in map should be fetched from Context", fromContext, is("ctxValue"));
        // Verify that the Context was consulted exactly once for this key
        Mockito.verify(mockContext, Mockito.times(1)).getProperty("ctxKey");
    }
}
