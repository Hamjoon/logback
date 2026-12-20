package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class PatternLayoutBase_setPattern_7_SBTest {

    // Minimal concrete subclass of the abstract PatternLayoutBase
    private static class DummyPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No real formatting needed for this test
            return "";
        }
    }

    @Test
    public void testSetPattern() {
        // Arrange: create layout and mocks
        DummyPatternLayout layout = new DummyPatternLayout();

        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        layout.setContext(mockContext);

        // Act: set a pattern and start the layout
        String testPattern = "%msg%n";
        layout.setPattern(testPattern);
        layout.start();

        // Assert: the pattern is stored correctly
        assertThat(layout.getPattern(), is(equalTo(testPattern)));

        // Assert: starting the layout with a valid pattern must not register an ErrorStatus
        verify(mockStatusManager, never()).add(argThat(status -> status instanceof ErrorStatus));
    }
}
