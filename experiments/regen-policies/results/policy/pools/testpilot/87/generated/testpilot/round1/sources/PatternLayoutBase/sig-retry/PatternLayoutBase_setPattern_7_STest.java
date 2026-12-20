package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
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
        // Arrange – concrete PatternLayoutBase implementation
        // ------------------------------------------------------------
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // For the purpose of this test we do not need a real layout.
                // Returning an empty string is sufficient.
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // No custom converters are needed for this test.
                return Collections.emptyMap();
            }
        };
        layout.setContext(mockContext);

        // ------------------------------------------------------------
        // Act & Assert – valid pattern (empty string) should parse without error
        // ------------------------------------------------------------
        layout.setPattern(""); // empty pattern is always valid
        // the pattern field should be set correctly
        assertEquals("", layout.getPattern());

        // No error status must have been added to the StatusManager
        Mockito.verify(mockStatusManager, Mockito.never())
               .add(Mockito.any(ErrorStatus.class));

        // Reset interactions on the mock to isolate the next scenario
        Mockito.reset(mockStatusManager);

        // ------------------------------------------------------------
        // Act & Assert – invalid pattern should generate an ErrorStatus
        // ------------------------------------------------------------
        layout.setPattern("%"); // incomplete conversion specifier → ScanException

        // Verify that an ErrorStatus containing the expected message was added
        Mockito.verify(mockStatusManager, Mockito.times(1))
               .add(Mockito.argThat((Status status) ->
                       status instanceof ErrorStatus &&
                       ((ErrorStatus) status).getMessage()
                               .contains("Failed to parse pattern")));
    }
}
