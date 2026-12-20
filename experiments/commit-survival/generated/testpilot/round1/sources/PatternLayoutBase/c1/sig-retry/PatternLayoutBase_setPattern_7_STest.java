package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#setPattern(String)}.
 */
public class PatternLayoutBase_setPattern_7_STest {

    @Test
    public void testSetPattern() {
        // ------------------------------------------------------------
        // Arrange – mock Context and its StatusManager
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ------------------------------------------------------------
        // Arrange – concrete instance of the abstract PatternLayoutBase
        // ------------------------------------------------------------
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Provide an empty map – the test does not depend on converters
                return new HashMap<>();
            }
        };
        layout.setContext(mockContext);

        // ------------------------------------------------------------
        // Act & Assert – valid pattern should be stored and no error added
        // ------------------------------------------------------------
        String validPattern = "%msg";
        layout.setPattern(validPattern);
        assertEquals("Pattern should be stored unchanged", validPattern, layout.getPattern());

        // No ErrorStatus should have been reported for a valid pattern
        Mockito.verify(mockStatusManager, Mockito.never())
               .add(Mockito.argThat(s -> s instanceof ErrorStatus));

        // Reset interactions to isolate the next scenario
        Mockito.reset(mockStatusManager);

        // ------------------------------------------------------------
        // Act & Assert – invalid pattern should trigger an ErrorStatus
        // ------------------------------------------------------------
        String invalidPattern = "%invalid{";
        layout.setPattern(invalidPattern);

        // An ErrorStatus must have been added to the StatusManager
        Mockito.verify(mockStatusManager).add(Mockito.argThat(s -> s instanceof ErrorStatus));
    }
}
