package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests for {@link DynamicConverter#addInfo(String)}.
 */
public class DynamicConverter_addInfo_10_SBTest {

    /**
     * Verifies that {@code addInfo(String)} delegates to the internal {@code ContextAwareBase}
     * and adds an {@link InfoStatus} with the supplied message to the {@link StatusManager}
     * of the attached {@link Context}.
     */
    @Test
    public void testAddInfo() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not needed for this test
            }
        };
        converter.setContext(mockContext);

        String testMessage = "test info message";

        // ----- act -----------------------------------------------------------
        converter.addInfo(testMessage);

        // ----- assert ---------------------------------------------------------
        // Verify that the StatusManager received an InfoStatus with the correct message
        Mockito.verify(mockStatusManager).add(argThat(status ->
                status instanceof InfoStatus && testMessage.equals(status.getMessage())
        ));
    }
}
