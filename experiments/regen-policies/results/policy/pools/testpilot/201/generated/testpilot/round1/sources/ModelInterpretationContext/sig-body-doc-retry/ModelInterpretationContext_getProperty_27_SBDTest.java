package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getProperty(String)}.
 *
 * The method should first look for the key in the internal substitution
 * properties map. If the key is not present, it must delegate to the
 * associated {@link Context}.
 */
public class ModelInterpretationContext_getProperty_27_SBDTest {

    @Test
    public void testGetProperty() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context that returns a known value for a given key.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");
        Mockito.when(mockContext.getProperty("sharedKey")).thenReturn("ctxSharedValue");

        // Create the ModelInterpretationContext using the constructor that
        // accepts a Context instance.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Add a substitution property that is *not* present in the Context.
        mic.addSubstitutionProperty("mapKey", "mapValue");

        // Add a substitution property that collides with a Context property.
        mic.addSubstitutionProperty("sharedKey", "mapSharedValue");

        // ----- act & assert ---------------------------------------------------
        // 1. Key present only in the Context → value comes from Context.
        assertEquals("ctxValue", mic.getProperty("ctxKey"));
        // Using Hamcrest for the same check.
        assertThat(mic.getProperty("ctxKey"), is("ctxValue"));

        // 2. Key present only in the internal map → value comes from the map.
        assertEquals("mapValue", mic.getProperty("mapKey"));
        assertThat(mic.getProperty("mapKey"), is("mapValue"));

        // 3. Key present in both places → map value should win (override Context).
        assertEquals("mapSharedValue", mic.getProperty("sharedKey"));
        assertThat(mic.getProperty("sharedKey"), is("mapSharedValue"));

        // 4. Unknown key → should return null (neither map nor Context knows it).
        assertNull(mic.getProperty("unknownKey"));
    }
}
