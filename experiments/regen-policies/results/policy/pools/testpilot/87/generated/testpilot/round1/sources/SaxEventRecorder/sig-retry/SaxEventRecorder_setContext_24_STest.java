package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#setContext(Context)}.
 */
public class SaxEventRecorder_setContext_24_STest {

    @Test
    public void testSetContext() {
        // Arrange: create a recorder with an initial (dummy) context and a new mock Context
        Context initialContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(initialContext);
        Context newMockContext = Mockito.mock(Context.class);

        // Act: set the new context on the recorder
        recorder.setContext(newMockContext);

        // Assert: the recorder should return the new context via getContext()
        assertSame("Recorder should return the context that was set", newMockContext, recorder.getContext());

        // Additionally, verify that the internal ContextAwareImpl (which is private)
        // has received the same context. We do this via reflection.
        try {
            java.lang.reflect.Field caiField = SaxEventRecorder.class.getDeclaredField("cai");
            caiField.setAccessible(true);
            Object cai = caiField.get(recorder);
            // The ContextAwareImpl class has a getContext() method.
            java.lang.reflect.Method getContextMethod = cai.getClass().getMethod("getContext");
            Object internalContext = getContextMethod.invoke(cai);
            assertSame("Internal ContextAwareImpl should hold the same context", newMockContext, internalContext);
        } catch (NoSuchFieldException e) {
            // If the field name changed, fall back to the alternative field name used in some versions.
            try {
                java.lang.reflect.Field contextAwareField = SaxEventRecorder.class.getDeclaredField("contextAware");
                contextAwareField.setAccessible(true);
                Object cai = contextAwareField.get(recorder);
                java.lang.reflect.Method getContextMethod = cai.getClass().getMethod("getContext");
                Object internalContext = getContextMethod.invoke(cai);
                assertSame("Internal ContextAwareImpl should hold the same context", newMockContext, internalContext);
            } catch (Exception ex) {
                fail("Unable to access internal ContextAwareImpl to verify context: " + ex);
            }
        } catch (Exception e) {
            fail("Reflection failed while verifying internal context: " + e);
        }
    }
}
