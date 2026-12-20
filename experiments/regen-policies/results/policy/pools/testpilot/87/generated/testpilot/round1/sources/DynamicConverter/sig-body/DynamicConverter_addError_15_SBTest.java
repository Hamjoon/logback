package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class DynamicConverter_addError_15_SBTest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it. The {@code convert} method is not used in this test.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testAddError() {
        // Arrange: create a converter and a fresh ContextBase (which holds a StatusManager)
        TestConverter converter = new TestConverter();
        ContextBase context = new ContextBase();
        converter.setContext(context);

        String expectedMessage = "test error message";
        RuntimeException expectedException = new RuntimeException("root cause");

        // Act: invoke the method under test
        converter.addError(expectedMessage, expectedException);

        // Assert: the Context's StatusManager should contain exactly one ErrorStatus
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statusList.size());

        Status status = statusList.get(0);
        assertTrue("Recorded status should be an ErrorStatus", status instanceof ErrorStatus);
        assertEquals("Message should match the one supplied to addError", expectedMessage, status.getMessage());
        assertSame("Throwable should be the same instance supplied to addError", expectedException, status.getThrowable());
        assertEquals("Status level should be ERROR", Status.ERROR, status.getLevel());
    }
}
