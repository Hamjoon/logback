package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_24_SBTest {

    @Test
    public void testGetContext() {
        // Arrange: create a recorder with an initial mock Context
        Context initialMockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(initialMockContext);

        // Assert: the recorder should return the Context supplied via the constructor
        assertSame("getContext() must return the Context passed to the constructor",
                initialMockContext, recorder.getContext());

        // Act: set a different Context on the recorder
        Context newMockContext = Mockito.mock(Context.class);
        recorder.setContext(newMockContext);

        // Assert: getContext should now return the newly set Context
        assertSame("getContext() must return the Context that was set via setContext()",
                newMockContext, recorder.getContext());
    }
}
