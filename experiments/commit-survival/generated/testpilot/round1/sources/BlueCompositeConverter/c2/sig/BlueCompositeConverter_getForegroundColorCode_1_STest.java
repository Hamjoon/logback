// Use this package and copy the imports your test needs.
package ch.qos.logback.core.pattern.color;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.color.BlueCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.pattern.color.BlueCompositeConverter
// protected String getForegroundColorCode(E event)
public class BlueCompositeConverter_getForegroundColorCode_1_STest {

    // Helper subclass to expose the protected method as public for testing
    private static class TestableBlueCompositeConverter extends BlueCompositeConverter<Object> {
        public String getCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestableBlueCompositeConverter converter = new TestableBlueCompositeConverter();
        // The expected ANSI escape code for blue foreground as defined in Logback's AnsiConstants
        String expected = "\u001b[34m";
        String actual = converter.getCode(new Object());
        assertEquals(expected, actual);
    }
}
