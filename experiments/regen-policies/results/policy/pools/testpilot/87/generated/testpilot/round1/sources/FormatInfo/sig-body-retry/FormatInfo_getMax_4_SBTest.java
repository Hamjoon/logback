package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FormatInfo_getMax_4_SBTest {

    @Test
    public void testGetMax() {
        // case 1: explicit max value via constructor (min = 2, max = 10)
        FormatInfo fiExplicit = new FormatInfo(2, 10);
        assertThat(fiExplicit.getMax(), Matchers.is(10));

        // case 2: zero max value (min = 0, max = 0)
        FormatInfo fiZero = new FormatInfo(0, 0);
        assertThat(fiZero.getMax(), Matchers.is(0));

        // case 3: default constructor (max should be Integer.MAX_VALUE)
        FormatInfo fiDefault = new FormatInfo();
        assertThat(fiDefault.getMax(), Matchers.is(Integer.MAX_VALUE));
    }
}
