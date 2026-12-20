package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class OptionHelper_isNotEmtpy_19_SBTest {

    @Test
    public void testIsNotEmtpy() {
        // null array should be considered empty → isNotEmtpy returns false
        Object[] nullArray = null;
        assertThat(OptionHelper.isNotEmtpy(nullArray), is(false));

        // empty array should be considered empty → isNotEmtpy returns false
        Object[] emptyArray = new Object[0];
        assertThat(OptionHelper.isNotEmtpy(emptyArray), is(false));

        // non‑empty array should return true
        Object[] nonEmptyArray = new Object[] { "foo", 42, null };
        assertThat(OptionHelper.isNotEmtpy(nonEmptyArray), is(true));
    }
}
