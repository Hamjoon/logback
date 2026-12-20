package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.*;

public class PatternLayoutBase_setPattern_7_STest {

    /**
     * Verifies that {@link PatternLayoutBase#setPattern(String)} correctly parses a valid pattern
     * without emitting any error status, and that an invalid pattern results in an {@link ErrorStatus}
     * being added to the {@link StatusManager}.
     */
    @Test
    public void testSetPattern() {
        // --------------------------------------------------------------------
        // Arrange – create a concrete PatternLayoutBase instance and mock context
        // --------------------------------------------------------------------
        @SuppressWarnings("serial")
        class TestPatternLayout extends PatternLayoutBase<Object> {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return CoreConstants.EMPTY_STRING;
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // No converters needed for the simple patterns used in the test
                return Collections.emptyMap();
            }
        }

        // Mock the Logback Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Instantiate the layout and inject the mocked context
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);

        // --------------------------------------------------------------------
        // Act – set a *valid* pattern
        // --------------------------------------------------------------------
        String validPattern = "%msg";
        layout.setPattern(validPattern);

        // --------------------------------------------------------------------
        // Assert – no error status should have been added and pattern stored
        // --------------------------------------------------------------------
        assertEquals("Pattern should be stored unchanged", validPattern, layout.getPattern());

        // Verify that addError (which creates an ErrorStatus) was never called
        verify(mockStatusManager, never()).add(isA(ErrorStatus.class));

        // --------------------------------------------------------------------
        // Act – set an *invalid* pattern that forces a ScanException
        // --------------------------------------------------------------------
        // Reset interactions to isolate the second part of the test
        reset(mockStatusManager);
        String invalidPattern = "%unknown{";
        layout.setPattern(invalidPattern);

        // --------------------------------------------------------------------
        // Assert – an ErrorStatus must have been added containing the pattern
        // --------------------------------------------------------------------
        ArgumentCaptor<ErrorStatus> captor = ArgumentCaptor.forClass(ErrorStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        ErrorStatus capturedStatus = captor.getValue();
        assertNotNull("ErrorStatus should not be null", capturedStatus);
        assertThat("ErrorStatus message should mention the invalid pattern",
                capturedStatus.getMessage(), containsString(invalidPattern));
        assertThat("ErrorStatus should have a non‑null throwable (the ScanException)",
                capturedStatus.getThrowable(), instanceOf(ScanException.class));
    }
}
