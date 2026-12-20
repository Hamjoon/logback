package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusManager;   // fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link DynamicConverter#addWarn(String)}.
 */
public class DynamicConverter_addWarn_12_STest {

    /**
     * Verifies that {@code addWarn(String)} creates a {@link WarnStatus}
     * with the supplied message and forwards it to the {@link StatusManager}
     * obtained from the {@link Context}.
     */
    @Test
    public void testAddWarn() {
        // Arrange: create a concrete DynamicConverter (the abstract convert method is irrelevant here)
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };

        // Mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Inject the mocked context into the converter
        converter.setContext(mockContext);

        // Act: invoke the method under test
        String warningMessage = "test warning";
        converter.addWarn(warningMessage);

        // Assert: capture the Status passed to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        // The status must be a WarnStatus with the correct message and origin
        assertThat(capturedStatus, instanceOf(WarnStatus.class));
        assertThat(capturedStatus.getMessage(), is(warningMessage));
        // The origin of the status should be the converter itself
        assertThat(capturedStatus.getOrigin(), sameInstance(converter));
    }
}
