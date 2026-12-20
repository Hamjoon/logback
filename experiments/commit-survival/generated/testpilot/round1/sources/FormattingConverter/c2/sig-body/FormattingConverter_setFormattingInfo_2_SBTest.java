package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FormattingConverter#setFormattingInfo(FormatInfo)}.
 */
public class FormattingConverter_setFormattingInfo_2_SBTest {

    @Test
    public void testSetFormattingInfo() {
        // Create a concrete instance of the abstract FormattingConverter
        FormattingConverter<Object> converter = new FormattingConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "";
            }
        };

        // First call – should succeed
        FormatInfo firstInfo = Mockito.mock(FormatInfo.class);
        converter.setFormattingInfo(firstInfo);

        // Second call – must throw IllegalStateException
        FormatInfo secondInfo = Mockito.mock(FormatInfo.class);
        try {
            converter.setFormattingInfo(secondInfo);
            fail("Expected IllegalStateException because formattingInfo was already set");
        } catch (IllegalStateException e) {
            // Verify that the exception message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("already set"));
        }
    }
}
