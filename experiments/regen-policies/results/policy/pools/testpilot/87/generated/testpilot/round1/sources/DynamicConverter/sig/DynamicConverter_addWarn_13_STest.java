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
 * Tests for {@link DynamicConverter#addWarn(String, Throwable)}.
 */
public class DynamicConverter_addWarn_13_STest {

    @Test
    public void testAddWarn() {
        // ----- arrange -------------------------------------------------------
        // Create a concrete instance of the abstract DynamicConverter.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        };

        // Mock the Logback Context and its StatusManager.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Wire the mock context into the converter.
        converter.setContext(mockContext);

        String warningMessage = "test warning";
        Throwable warningCause = new RuntimeException("boom");

        // ----- act -----------------------------------------------------------
        converter.addWarn(warningMessage, warningCause);

        // ----- assert --------------------------------------------------------
        // Capture the Status that was added to the StatusManager.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // Verify that the captured status is a WarnStatus with the expected data.
        assertThat(capturedStatus, instanceOf(WarnStatus.class));
        assertEquals(warningMessage, capturedStatus.getMessage());
        assertEquals(warningCause, capturedStatus.getThrowable());
        assertSame(converter, capturedStatus.getOrigin());
    }
}
