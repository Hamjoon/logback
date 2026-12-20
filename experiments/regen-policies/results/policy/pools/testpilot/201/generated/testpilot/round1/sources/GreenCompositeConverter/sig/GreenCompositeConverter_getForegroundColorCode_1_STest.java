package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.GreenCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class GreenCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Create a concrete instance of the converter (generic type can be Object)
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();

        // The method is protected but accessible because this test class is in the same package
        String fgCode = converter.getForegroundColorCode(null);

        // According to Logback's ANSIConstants, the green foreground code is "32"
        assertThat(fgCode, Matchers.equalTo("32"));
    }
}
