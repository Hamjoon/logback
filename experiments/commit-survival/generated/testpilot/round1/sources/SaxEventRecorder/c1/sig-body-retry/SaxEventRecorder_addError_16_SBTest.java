package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link SaxEventRecorder#addError(String)}.
 */
public class SaxEventRecorder_addError_16_SBTest {

    @Test
    public void testAddError() throws Exception {
        // Arrange: create a recorder with the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, mockPath);

        // Obtain the private field that holds the delegate
        Field delegateField = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        delegateField.setAccessible(true);

        // Create a mock ContextAwareImpl and inject it
        ContextAwareImpl mockDelegate = Mockito.mock(ContextAwareImpl.class);
        delegateField.set(recorder, mockDelegate);

        // Act: invoke the method under test
        String testMessage = "sample error message";
        recorder.addError(testMessage);

        // Assert: verify that the delegate received the same call
        verify(mockDelegate, times(1)).addError(testMessage);
    }
}
