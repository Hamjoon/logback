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

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#getPattern()}.
 */
public class PatternLayoutBase_getPattern_6_STest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public Map<String, String> getDefaultConverterMap() {
                // No converters needed for this test
                return Collections.emptyMap();
            }

            @Override
            public String doLayout(Object event) {
                // For the purpose of this test the actual layout result is irrelevant.
                return "";
            }
        };

        // 1. When no pattern has been set, getPattern() should return null
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // 2. After setting a pattern, getPattern() must return the exact string that was set
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        layout.setPattern(expectedPattern);
        assertEquals(
                "Pattern returned by getPattern() does not match the one set via setPattern()",
                expectedPattern,
                layout.getPattern()
        );

        // 3. Changing the pattern again should be reflected immediately
        String newPattern = "CUSTOM-PATTERN";
        layout.setPattern(newPattern);
        assertEquals(
                "Pattern should reflect the most recent value set",
                newPattern,
                layout.getPattern()
        );
    }
}
