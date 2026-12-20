package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 *
 * The method should first look up the key in the internal properties map.
 * If the key is not present, it must delegate to the associated {@link Context}.
 */
public class SaxEventInterpretationContext_getProperty_8_SDTest {

    @Test
    public void testGetProperty() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context that will return a known value for a specific key.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Mock a SaxEventInterpreter – its behaviour is not needed for this test.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create the interpretation context with the mocked Context and interpreter.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Populate the internal properties map with a different key/value pair.
        // InterpretationContext (the superclass) provides addSubstitutionProperty.
        ic.addSubstitutionProperty("mapKey", "mapValue");

        // ----- act & assert ---------------------------------------------------
        // 1. Key present in the internal map: should return the map value
        //    and must NOT delegate to the Context.
        String fromMap = ic.getProperty("mapKey");
        assertEquals("mapValue", fromMap);
        // Verify that the Context was never consulted for this key.
        Mockito.verify(mockContext, Mockito.never()).getProperty("mapKey");

        // 2. Key absent from the internal map: should delegate to the Context.
        String fromContext = ic.getProperty("ctxKey");
        assertEquals("ctxValue", fromContext);
        // Verify that the Context was consulted exactly once for this key.
        Mockito.verify(mockContext, Mockito.times(1)).getProperty("ctxKey");
    }
}
