package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.times;

/**
 * Tests for {@link SaxEventRecorder#addInfo(String)}.
 */
public class SaxEventRecorder_addInfo_18_SBTest {

    @Test
    public void testAddInfo() throws Exception {
        // Arrange: create a mock Context required by SaxEventRecorder's constructor
        Context mockContext = Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Replace the internal ContextAwareImpl with a mock so we can verify the delegation
        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);
        Field field = ContextAwareBase.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockImpl);

        String testMessage = "test info message";

        // Act: invoke the method under test
        recorder.addInfo(testMessage);

        // Assert: verify that the mock ContextAwareImpl received the call exactly once
        Mockito.verify(mockImpl, times(1)).addInfo(testMessage);
    }
}
