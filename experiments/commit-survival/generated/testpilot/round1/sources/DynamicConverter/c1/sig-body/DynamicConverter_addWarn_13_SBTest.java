package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class DynamicConverter_addWarn_13_SBTest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it. The {@code convert} method is not used in this test.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testAddWarn() {
        // Arrange: create a concrete converter and a real Context
        TestDynamicConverter converter = new TestDynamicConverter();
        Context context = new ContextBase();
        converter.setContext(context); // registers the context with the internal ContextAwareBase

        // Act: invoke the method under test
        RuntimeException cause = new RuntimeException("boom");
        String msg = "warning from test";
        converter.addWarn(msg, cause);

        // Assert: the warning must have been recorded in the context's StatusManager
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertFalse("No status was recorded", statusList.isEmpty());

        // Find a WARN status with the expected message and throwable
        Status found = null;
        for (Status s : statusList) {
            if (s.getLevel() == Status.WARN && s.getMessage() != null && s.getMessage().contains(msg)) {
                found = s;
                break;
            }
        }

        assertNotNull("Expected a WARN status containing the message", found);
        assertSame("The throwable attached to the status should be the one passed to addWarn", cause, found.getThrowable());
    }
}
