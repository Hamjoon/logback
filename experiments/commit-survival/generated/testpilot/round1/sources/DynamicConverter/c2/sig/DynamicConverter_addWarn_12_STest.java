package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DynamicConverter_addWarn_12_STest {

    @Test
    public void testAddWarn() {
        // Arrange – mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String getName() {
                return "test-converter";
            }

            @Override
            public String convert(Object event) {
                return null; // not needed for this test
            }
        };
        converter.setContext(mockContext);

        // Act – invoke the method under test
        String warningMessage = "sample warning";
        converter.addWarn(warningMessage);

        // Assert – verify that a WarnStatus with the correct message and origin was added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertNotNull("A status should have been added", capturedStatus);
        assertTrue("The status should be a WarnStatus", capturedStatus instanceof WarnStatus);
        assertEquals("The warning message should match", warningMessage, capturedStatus.getMessage());
        assertSame("The origin of the status should be the converter", converter, capturedStatus.getOrigin());
    }
}
