package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests that {@link DynamicConverter#addWarn(String, Throwable)} correctly forwards the
 * warning to the underlying {@link ch.qos.logback.core.spi.ContextAwareBase} which in turn
 * registers a {@link WarnStatus} with the {@link StatusManager}.
 */
public class DynamicConverter_addWarn_13_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        };
        converter.setContext(mockContext);

        // Act: invoke addWarn with a message and an exception
        RuntimeException testException = new RuntimeException("test exception");
        String testMessage = "test warning message";
        converter.addWarn(testMessage, testException);

        // Assert: a WarnStatus containing the same message and throwable was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(WarnStatus.class));
        assertEquals(testMessage, capturedStatus.getMessage());
        assertSame(testException, capturedStatus.getThrowable());
    }
}
