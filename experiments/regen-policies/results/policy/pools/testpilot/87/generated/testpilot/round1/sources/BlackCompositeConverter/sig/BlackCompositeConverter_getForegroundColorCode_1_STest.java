package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link BlackCompositeConverter#getForegroundColorCode(Object)}.
 */
public class BlackCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * A concrete subclass that exposes the protected {@code getForegroundColorCode}
     * method as a public one so that it can be invoked from the test.
     */
    private static class TestConverter extends BlackCompositeConverter<Object> {
        public String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode() {
        TestConverter converter = new TestConverter();

        // The BlackCompositeConverter should always return the ANSI code for black foreground,
        // which is "30". The event argument is irrelevant for this converter, so we pass null.
        String colorCode = converter.exposeGetForegroundColorCode(null);

        assertThat("BlackCompositeConverter must return the ANSI code for black (30)",
                colorCode, Matchers.equalTo("30"));
    }
}
