package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_23_STest {

    @Test
    public void testGetContext() {
        // Prepare a mock Context to be used for construction
        Context initialMockContext = Mockito.mock(Context.class);

        // Create the recorder using the constructor that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(initialMockContext);

        // The context supplied at construction time should be returned by getContext()
        assertSame("getContext should return the Context supplied at construction",
                initialMockContext, recorder.getContext());

        // Prepare a second mock Context to test the setter
        Context newMockContext = Mockito.mock(Context.class);

        // Change the context via the ContextAware API
        recorder.setContext(newMockContext);

        // Verify that getContext now returns the newly set Context
        assertSame("After setContext, getContext should return the new Context",
                newMockContext, recorder.getContext());

        // Sanity check: the stored context should be equal to the mock we set
        assertEquals("The stored context should be equal to the mock set via setContext",
                newMockContext, recorder.getContext());
    }
}
