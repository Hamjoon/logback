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
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Test for {@link PatternLayoutBase#setPattern(String)}.
 */
public class PatternLayoutBase_setPattern_7_STest {

    // Minimal concrete subclass of PatternLayoutBase for testing purposes.
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Not needed for this test.
            return "";
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No custom converters needed for the test.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testSetPattern() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create mocks for Context and StatusManager
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);

        // --------------------------------------------------------------------
        // Act – set a valid pattern
        // --------------------------------------------------------------------
        String validPattern = "%msg";
        layout.setPattern(validPattern);

        // --------------------------------------------------------------------
        // Assert – internal fields reflect the valid pattern
        // --------------------------------------------------------------------
        // pattern field
        Field patternField = PatternLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertEquals(validPattern, patternField.get(layout));

        // parser field must be non‑null
        Field parserField = PatternLayoutBase.class.getDeclaredField("parser");
        parserField.setAccessible(true);
        Parser parser = (Parser) parserField.get(layout);
        assertNotNull("Parser should be created for a valid pattern", parser);

        // headList field must be non‑null and contain at least one node
        Field headListField = PatternLayoutBase.class.getDeclaredField("headList");
        headListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Node> headList = (List<Node>) headListField.get(layout);
        assertNotNull("headList should be populated for a valid pattern", headList);
        assertThat(headList, Matchers.not(Matchers.empty()));

        // No error status should have been added for a valid pattern
        Mockito.verify(mockStatusManager, Mockito.never())
                .add(Mockito.isA(ErrorStatus.class));

        // --------------------------------------------------------------------
        // Act – set an invalid pattern (unclosed conversion specifier)
        // --------------------------------------------------------------------
        Mockito.reset(mockStatusManager); // clear previous interactions
        String invalidPattern = "%msg{";
        layout.setPattern(invalidPattern);

        // --------------------------------------------------------------------
        // Assert – an ErrorStatus must have been added to the StatusManager
        // --------------------------------------------------------------------
        Mockito.verify(mockStatusManager, Mockito.times(1))
                .add(Mockito.<ErrorStatus>argThat(argument ->
                        argument instanceof ErrorStatus &&
                        ((ErrorStatus) argument).getMessage()
                                .contains("Failed to parse pattern \"" + invalidPattern + "\"")
                ));

        // For the invalid pattern the parser field should be null (as parsing failed)
        Parser parserAfterFailure = (Parser) parserField.get(layout);
        assertNull("Parser should be null after a failed pattern parse", parserAfterFailure);
    }
}
