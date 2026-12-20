package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventRecorder#getContext()}.
 */
public class SaxEventRecorder_getContext_23_SBTest {

    @Test
    public void testGetContext() {
        // Arrange: create mock objects required by the constructor
        Context initialContext = Mockito.mock(Context.class);
        ElementPath elementPath = Mockito.mock(ElementPath.class);
        SaxEventRecorder recorder = new SaxEventRecorder(initialContext, elementPath);

        // Act: replace the context with a new mock and retrieve it via getContext()
        Context newContext = Mockito.mock(Context.class);
        recorder.setContext(newContext);
        Context retrievedContext = recorder.getContext();

        // Assert: the retrieved context should be the same instance that was set
        assertSame(
                "The context returned by getContext() should be the one that was set",
                newContext,
                retrievedContext
        );
    }
}
