package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldWhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BoldWhiteCompositeConverter#getForegroundColorCode(Object)}.
 */
public class BoldWhiteCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method for testing purposes.
     */
    private static class TestConverter extends BoldWhiteCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestConverter converter = new TestConverter();
        // The event is irrelevant for this converter; pass null.
        Object dummyEvent = null;

        // Act
        String result = converter.exposeGetForegroundColorCode(dummyEvent);

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertThat("The foreground color code should be BOLD + WHITE_FG",
                result, Matchers.is(expected));
    }
}
