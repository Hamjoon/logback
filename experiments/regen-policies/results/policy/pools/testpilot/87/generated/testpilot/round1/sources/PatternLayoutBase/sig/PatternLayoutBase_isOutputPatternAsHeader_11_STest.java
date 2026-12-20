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

/**
 * Tests for {@link PatternLayoutBase#isOutputPatternAsHeader()}.
 */
public class PatternLayoutBase_isOutputPatternAsHeader_11_STest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Create a concrete instance of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            protected String doLayout(Object event) {
                // Minimal implementation – not used in this test
                return "";
            }
        };

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false", layout.isOutputPatternAsHeader());

        // Set the flag to true and verify
        layout.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting to true", layout.isOutputPatternAsHeader());

        // Set the flag back to false and verify again
        layout.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting to false", layout.isOutputPatternAsHeader());
    }
}
