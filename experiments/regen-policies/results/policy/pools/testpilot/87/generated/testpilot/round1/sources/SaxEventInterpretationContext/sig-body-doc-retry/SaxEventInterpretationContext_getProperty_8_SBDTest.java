package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 *
 * The method should first look for the key in the internal properties map.
 * If the key is not present, it must delegate to the underlying {@link Context}.
 */
public class SaxEventInterpretationContext_getProperty_8_SBDTest {

    @Test
    public void testGetProperty() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context that returns a known value for a specific key.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Mock a SaxEventInterpreter – its behaviour is not relevant for this test.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create the interpretation context with the mocked Context and interpreter.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Populate the internal properties map with a different key/value pair.
        ic.putProperty("mapKey", "mapValue");

        // ----- act & assert ---------------------------------------------------
        // 1. The key that exists in the internal map should be returned from there.
        String fromMap = ic.getProperty("mapKey");
        assertEquals("mapValue", fromMap);

        // 2. The key that does NOT exist in the internal map should be delegated
        //    to the underlying Context.
        String fromContext = ic.getProperty("ctxKey");
        assertEquals("ctxValue", fromContext);

        // 3. A completely unknown key should result in null (neither map nor
        //    context knows it).
        assertNull(ic.getProperty("unknownKey"));
    }
}
