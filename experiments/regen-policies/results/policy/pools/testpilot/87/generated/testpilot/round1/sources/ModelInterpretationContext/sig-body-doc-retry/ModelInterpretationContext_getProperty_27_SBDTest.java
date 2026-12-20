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
 * The method should first look for the key in the internal properties map.
 * If the key is not present, it must delegate the lookup to the underlying
 * {@link Context}.
 */
public class ModelInterpretationContext_getProperty_27_SBDTest {

    @Test
    public void testGetProperty() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context that returns a known value for a specific key.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Create the ModelInterpretationContext with the mocked Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Add a property that lives only in the ModelInterpretationContext.
        // The API of ModelInterpretationContext uses {@code putProperty} to
        // store a local property (the older {@code addProperty} method no longer
        // exists in recent versions).
        mic.putProperty("localKey", "localValue");

        // ----- act & assert ---------------------------------------------------
        // 1. The key that exists in the local map should be returned directly.
        String localResult = mic.getProperty("localKey");
        assertThat("Local property should be returned", localResult, is("localValue"));

        // 2. A key that is *not* in the local map should be delegated to the Context.
        String delegatedResult = mic.getProperty("ctxKey");
        assertThat("Delegated property should be returned from Context", delegatedResult, is("ctxValue"));

        // 3. A completely unknown key should yield null (neither map nor Context knows it).
        String unknownResult = mic.getProperty("unknownKey");
        assertNull("Unknown property should be null", unknownResult);
    }
}
