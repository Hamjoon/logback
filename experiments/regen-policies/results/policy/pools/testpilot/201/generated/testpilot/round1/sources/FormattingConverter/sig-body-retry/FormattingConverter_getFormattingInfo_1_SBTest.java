package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link FormattingConverter#getFormattingInfo()} method.
 */
public class FormattingConverter_getFormattingInfo_1_SBTest {

    @Test
    public void testGetFormattingInfo() {
        // Prepare a FormatInfo instance that we will inject into the converter.
        // Use the constructor that matches the available signatures (int, int, boolean, boolean).
        final FormatInfo expected = new FormatInfo(5, 10, false, false);

        // Create an anonymous concrete subclass of the abstract FormattingConverter.
        // In the instance initializer we assign the protected field `formattingInfo`.
        FormattingConverter converter = new FormattingConverter() {
            {
                this.formattingInfo = expected;
            }

            @Override
            public String convert(Object event) {
                // Not needed for this test.
                return null;
            }
        };

        // Invoke the method under test.
        FormatInfo actual = converter.getFormattingInfo();

        // Verify that the returned object is exactly the one we injected.
        assertThat(actual, Matchers.sameInstance(expected));
    }
}
