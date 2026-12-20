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
 * Test for {@link PatternLayoutBase#toString()}.
 */
public class PatternLayoutBase_toString_8_STest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutBase} so that we can
     * instantiate it and exercise the {@code toString()} method.
     */
    private static class MinimalPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No default converters – return an empty map.
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // No custom converters – return an empty map.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testToString() {
        // Arrange: create a concrete layout, give it a pattern and a mock context.
        MinimalPatternLayout layout = new MinimalPatternLayout();
        layout.setPattern("TEST-%msg");
        // The layout expects a Context; a mock is sufficient for this test.
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);
        layout.start(); // initialise internal state (parser, etc.)

        // Act: obtain the string representation.
        String description = layout.toString();

        // Assert: the description must contain the class name and the pattern we set.
        assertThat(description, Matchers.allOf(
                Matchers.containsString(MinimalPatternLayout.class.getSimpleName()),
                Matchers.containsString("TEST-%msg")
        ));
    }
}
