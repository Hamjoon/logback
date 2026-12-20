package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SaxEventRecorder_setContext_25_STest {

    @Test
    public void testSetContext() throws Exception {
        // Arrange: create recorder and a mock Context
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context mockContext = Mockito.mock(Context.class);

        // Act: set the context on the recorder
        recorder.setContext(mockContext);

        // Assert 1: the recorder itself reports the same context via getContext()
        assertSame("Recorder should return the context that was set", mockContext, recorder.getContext());

        // Assert 2: the internal ElementPath also receives the same context.
        // The field is private, so we access it via reflection.
        Field elementPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        Object elementPathObj = elementPathField.get(recorder);
        assertNotNull("ElementPath should have been instantiated", elementPathObj);
        assertTrue("ElementPath field should be of type ElementPath", elementPathObj instanceof ElementPath);
        ElementPath elementPath = (ElementPath) elementPathObj;

        // ElementPath inherits the protected 'context' field from ContextAwareImpl.
        Field contextField = ElementPath.class.getSuperclass().getDeclaredField("context");
        contextField.setAccessible(true);
        Object innerContext = contextField.get(elementPath);
        assertSame("ElementPath should have received the same context", mockContext, innerContext);
    }
}
