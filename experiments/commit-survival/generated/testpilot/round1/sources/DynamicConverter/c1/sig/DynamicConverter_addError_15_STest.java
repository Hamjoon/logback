package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_addError_15_STest {

    @Test
    public void testAddError() {
        // Arrange: create a concrete DynamicConverter and a ContextBase
        ContextBase context = new ContextBase();
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };
        converter.setContext(context);

        // Act: invoke addError with a message and a throwable
        String message = "sample error";
        RuntimeException cause = new RuntimeException("root cause");
        converter.addError(message, cause);

        // Assert: the context's StatusManager should contain a single ErrorStatus
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("The status should be an instance of ErrorStatus", status instanceof ErrorStatus);
        ErrorStatus errorStatus = (ErrorStatus) status;

        assertEquals("The error message should match", message, errorStatus.getMessage());
        assertSame("The throwable should be the same instance passed to addError", cause, errorStatus.getThrowable());
        assertSame("The origin of the status should be the converter", converter, errorStatus.getOrigin());
    }
}
