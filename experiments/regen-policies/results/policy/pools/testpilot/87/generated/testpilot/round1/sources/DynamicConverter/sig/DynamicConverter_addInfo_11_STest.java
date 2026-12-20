package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DynamicConverter_addInfo_11_STest {

    @Test
    public void testAddInfo() {
        // Arrange – mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.setContext(mockContext);

        // Act – call the method under test
        String msg = "info message";
        Throwable ex = new IllegalArgumentException("bad argument");
        converter.addInfo(msg, ex);

        // Assert – a Status with the correct data was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertEquals("The status message should match the one supplied", msg, captured.getMessage());
        assertEquals("The status level should be INFO", Status.INFO, captured.getLevel());
        assertSame("The throwable attached to the status should be the one supplied", ex, captured.getThrowable());
    }

    /**
     * Minimal concrete implementation of the abstract {@link DynamicConverter}
     * required for instantiation in the test.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        protected String convert(Object event) {
            // No conversion logic needed for this test
            return null;
        }
    }
}
