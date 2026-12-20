package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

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

    /**
     * Retrieves the list of {@link Status} objects that were recorded by the
     * {@link DynamicConverter}.  The {@code DynamicConverter} (via its super‑classes)
     * does not expose a public {@code getStatusManager()} method in the version of
     * Logback used for this kata, therefore we obtain the {@link StatusManager}
     * reflectively.
     *
     * @param converter the converter instance
     * @return an immutable copy of the status list (may be empty)
     */
    private static List<Status> getStatusList(DynamicConverter<?> converter) {
        try {
            // Walk up the class hierarchy until we reach ContextAwareBase,
            // which declares the protected field "statusManager".
            Class<?> clazz = converter.getClass();
            while (clazz != null && !"ch.qos.logback.core.spi.ContextAwareBase".equals(clazz.getName())) {
                clazz = clazz.getSuperclass();
            }
            if (clazz == null) {
                return Collections.emptyList();
            }
            Field smField = clazz.getDeclaredField("statusManager");
            smField.setAccessible(true);
            Object smObj = smField.get(converter);
            if (smObj instanceof StatusManager) {
                return ((StatusManager) smObj).getCopyOfStatusList();
            }
        } catch (Exception e) {
            // In a test environment we prefer a runtime exception to a silent failure.
            throw new RuntimeException("Unable to retrieve status list via reflection", e);
        }
        return Collections.emptyList();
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
        assertFalse("Converter should not be started when no Context is set",
                noContextConverter.isStarted());

        // an error status should have been recorded
        boolean hasErrorStatus = getStatusList(noContextConverter)
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertTrue("An error status must be added when Context is missing", hasErrorStatus);

        // ------------------------------------------------------------
        // 2. start() with a proper Context should start the converter
        //    and must NOT add any error status.
        // ------------------------------------------------------------
        TestDynamicConverter withContextConverter = new TestDynamicConverter();
        Context mockContext = Mockito.mock(Context.class);
        // Provide a mock StatusManager so that we can later inspect it if needed.
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        withContextConverter.setContext(mockContext);
        withContextConverter.start();

        // the converter must be started
        assertTrue("Converter should be started when a Context is set",
                withContextConverter.isStarted());

        // there must be no error status recorded
        boolean hasErrorAfterContext = getStatusList(withContextConverter)
                .stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("No error status should be present when Context is provided", hasErrorAfterContext);
    }
}
