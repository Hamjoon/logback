package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FormatInfo_equals_10_SBTest {

    @Test
    public void testEquals() {
        // identical values
        FormatInfo fi1 = new FormatInfo(1, 2, true, false);
        FormatInfo fi2 = new FormatInfo(1, 2, true, false);
        // same instance
        assertThat(fi1.equals(fi1), Matchers.is(true));
        // equal but different instances
        assertThat(fi1.equals(fi2), Matchers.is(true));
        assertThat(fi2.equals(fi1), Matchers.is(true));

        // different min
        FormatInfo diffMin = new FormatInfo(3, 2, true, false);
        assertThat(fi1.equals(diffMin), Matchers.is(false));

        // different max
        FormatInfo diffMax = new FormatInfo(1, 5, true, false);
        assertThat(fi1.equals(diffMax), Matchers.is(false));

        // different leftPad
        FormatInfo diffLeftPad = new FormatInfo(1, 2, false, false);
        assertThat(fi1.equals(diffLeftPad), Matchers.is(false));

        // different leftTruncate
        FormatInfo diffLeftTruncate = new FormatInfo(1, 2, true, true);
        assertThat(fi1.equals(diffLeftTruncate), Matchers.is(false));

        // null comparison
        assertThat(fi1.equals(null), Matchers.is(false));

        // comparison with different type
        assertThat(fi1.equals("not a FormatInfo"), Matchers.is(false));
    }
}
