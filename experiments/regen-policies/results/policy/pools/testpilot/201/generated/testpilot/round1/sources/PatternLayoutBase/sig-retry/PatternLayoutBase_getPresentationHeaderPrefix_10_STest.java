package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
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

import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link PatternLayoutBase#getPresentationHeaderPrefix()}.
 */
public class PatternLayoutBase_getPresentationHeaderPrefix_10_STest {

    /**
     * Verifies that the presentation header prefix returned by the
     * {@code PatternLayoutBase} implementation matches the expected constant.
     * In Logback the prefix is defined as {@code "#"}.
     */
    @Test
    public void testGetPresentationHeaderPrefix() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout needed for this test.
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // For this test we can return an empty map – the method is required
                // only to satisfy the abstract contract of PatternLayoutBase.
                return new HashMap<>();
            }
        };

        // Invoke the protected method (accessible because we are in a subclass context).
        String prefix = layout.getPresentationHeaderPrefix();

        // The expected prefix is the hash character used by Logback for presentation headers.
        assertEquals("#", prefix);
        // Additionally ensure the prefix is not null and has length 1.
        assertNotNull(prefix);
        assertEquals(1, prefix.length());
    }
}
