package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Test for {@link DynamicConverter#addWarn(String)}.
 */
public class DynamicConverter_addWarn_12_SBTest {

    @Test
    public void testAddWarn() {
        // -----------------------------------------------------------------
        // 1. Create a concrete instance of the abstract DynamicConverter
        // -----------------------------------------------------------------
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // conversion not needed for this test
            }
        };

        // -----------------------------------------------------------------
        // 2. Mock the Context and its StatusManager
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // -----------------------------------------------------------------
        // 3. Wire the mock Context into the converter (inherited from
        //    ContextAwareBase)
        // -----------------------------------------------------------------
        converter.setContext(mockContext);

        // -----------------------------------------------------------------
        // 4. Call the method under test
        // -----------------------------------------------------------------
        String warningMessage = "test warning";
        converter.addWarn(warningMessage);

        // -----------------------------------------------------------------
        // 5. Verify that a WARN Status containing the message was added to
        //    the StatusManager
        // -----------------------------------------------------------------
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        verifyNoMoreInteractions(mockStatusManager);

        Status capturedStatus = statusCaptor.getValue();
        assertEquals("The status level should be WARN", Status.WARN, capturedStatus.getLevel());
        assertEquals("The status message should match the warning message",
                warningMessage, capturedStatus.getMessage());
    }
}
