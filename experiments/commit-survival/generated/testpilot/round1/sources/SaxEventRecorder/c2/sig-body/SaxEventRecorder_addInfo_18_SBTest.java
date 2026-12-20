package ch.qos.logback.core.joran.event;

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
        // Arrange: create a recorder and replace its ContextAwareImpl with a mock
        SaxEventRecorder recorder = new SaxEventRecorder();

        ContextAwareImpl mockImpl = Mockito.mock(ContextAwareImpl.class);

        // The field is declared in the superclass ContextAwareBase
        Field field = ContextAwareBase.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockImpl);

        String testMessage = "test info message";

        // Act: invoke the method under test
        recorder.addInfo(testMessage);

        // Assert: verify that the mock ContextAwareImpl received the call
        Mockito.verify(mockImpl, times(1)).addInfo(testMessage);
    }
}
