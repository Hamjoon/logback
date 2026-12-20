package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link DynamicConverter#start()}.
 */
public class DynamicConverter_start_1_SDTest {

    // Minimal concrete implementation of the abstract DynamicConverter
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "";
        }
    }

    @Test
    public void testStart() {
        // ------------------------------------------------------------
        // 1. start() without a Context should NOT start the converter
        //    and must add an ERROR status.
        // ------------------------------------------------------------
        TestDynamicConverter noContextConverter = new TestDynamicConverter();
        noContextConverter.start();

        // the converter must remain stopped
        assertFalse("Converter should not be started when no Context is set", noContextConverter.isStarted());

        // an error status should have been recorded
        boolean hasErrorStatus = noContextConverter.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertTrue("An error status must be added when Context is missing", hasErrorStatus);

        // ------------------------------------------------------------
        // 2. start() with a proper Context should start the converter
        //    and must NOT add any error status.
        // ------------------------------------------------------------
        TestDynamicConverter withContextConverter = new TestDynamicConverter();
        Context mockContext = Mockito.mock(Context.class);
        withContextConverter.setContext(mockContext);
        withContextConverter.start();

        // the converter must be started
        assertTrue("Converter should be started when a Context is set", withContextConverter.isStarted());

        // there must be no error status recorded
        boolean hasErrorAfterContext = withContextConverter.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("No error status should be present when Context is provided", hasErrorAfterContext);
    }
}
