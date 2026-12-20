package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FormatInfo_setMin_7_STest {

    @Test
    public void testSetMin() {
        // Create a fresh FormatInfo instance
        FormatInfo formatInfo = new FormatInfo();

        // Set a typical positive minimum width and verify
        formatInfo.setMin(12);
        assertThat(formatInfo.getMin(), Matchers.is(12));

        // Set the minimum width to zero and verify
        formatInfo.setMin(0);
        assertThat(formatInfo.getMin(), Matchers.is(0));

        // Set the minimum width to another positive value and verify
        formatInfo.setMin(5);
        assertThat(formatInfo.getMin(), Matchers.is(5));
    }
}
