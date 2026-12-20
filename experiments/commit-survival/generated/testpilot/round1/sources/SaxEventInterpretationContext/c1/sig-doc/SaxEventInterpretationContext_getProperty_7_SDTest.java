package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getProperty(String)}.
 * Verifies that a property present in the internal map is returned directly,
 * and that missing keys are delegated to the underlying {@link Context}.
 */
public class SaxEventInterpretationContext_getProperty_7_SDTest {

    @Test
    public void testGetProperty() {
        // Mock the Context that the interpretation context will delegate to.
        Context mockContext = Mockito.mock(Context.class);
        // Define behaviour for a key that is *not* present in the local map.
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Mock a Model – the concrete type is irrelevant for this test.
        Model mockModel = Mockito.mock(Model.class);

        // Create the SaxEventInterpretationContext under test.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockModel);

        // Populate the local property map.
        ic.putProperty("localKey", "localValue");

        // 1. The key exists in the local map → should be returned without delegating.
        String localResult = ic.getProperty("localKey");
        assertThat(localResult, is("localValue"));
        // Verify that the underlying Context was never consulted for this key.
        Mockito.verify(mockContext, Mockito.never()).getProperty("localKey");

        // 2. The key does NOT exist locally → should be delegated to the Context.
        String ctxResult = ic.getProperty("ctxKey");
        assertThat(ctxResult, is("ctxValue"));
        // Verify that the Context was consulted exactly once for this key.
        Mockito.verify(mockContext, Mockito.times(1)).getProperty("ctxKey");
    }
}
