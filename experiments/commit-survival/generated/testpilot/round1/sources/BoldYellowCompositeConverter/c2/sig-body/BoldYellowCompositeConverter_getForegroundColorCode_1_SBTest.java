package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BoldYellowCompositeConverter#getForegroundColorCode(Object)}.
 */
public class BoldYellowCompositeConverter_getForegroundColorCode_1_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method as a public one for testing purposes.
     */
    static class TestConverter extends BoldYellowCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        // Arrange
        TestConverter converter = new TestConverter();

        // Act
        String actual = converter.exposeGetForegroundColorCode(null); // event is irrelevant

        // Assert
        String expected = ANSIConstants.BOLD + ANSIConstants.YELLOW_FG;
        assertEquals("The ANSI color code should be BOLD + YELLOW_FG", expected, actual);
        // Also verify using Hamcrest matcher
        assertThat(actual, Matchers.equalTo(expected));
    }
}
