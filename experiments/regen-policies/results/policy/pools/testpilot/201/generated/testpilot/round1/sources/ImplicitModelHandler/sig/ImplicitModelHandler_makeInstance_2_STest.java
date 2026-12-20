package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ImplicitModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class ImplicitModelHandler_makeInstance_2_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the handler must be non‑null
        assertNotNull("Handler should not be null", handler);

        // The handler implements ContextAware – verify that the context was set correctly
        assertTrue("Handler should implement ContextAware", handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame("Context should be the one supplied to makeInstance", mockContext, ca.getContext());

        // Verify that the ModelInterpretationContext reference is stored (via reflection,
        // because there is no public accessor in the current API)
        try {
            java.lang.reflect.Field micField = ImplicitModelHandler.class.getDeclaredField("mic");
            micField.setAccessible(true);
            Object storedMic = micField.get(handler);
            assertSame("ModelInterpretationContext should be the one supplied to makeInstance",
                    mockMic, storedMic);
        } catch (NoSuchFieldException e) {
            // If the field name changes, fall back to a more generic check:
            // the handler should have a non‑null reference to a ModelInterpretationContext
            // accessible via a getter named getInterpretationContext (if it exists).
            try {
                java.lang.reflect.Method getter = ImplicitModelHandler.class
                        .getMethod("getInterpretationContext");
                Object storedMic = getter.invoke(handler);
                assertSame("ModelInterpretationContext should be the one supplied to makeInstance",
                        mockMic, storedMic);
            } catch (Exception ex) {
                fail("Unable to verify that the ModelInterpretationContext was stored in the handler: "
                        + ex);
            }
        } catch (IllegalAccessException e) {
            fail("Reflection access error while checking stored ModelInterpretationContext: " + e);
        }
    }
}
