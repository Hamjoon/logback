package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class OptionHelper_isNotEmtpy_19_STest {

    @Test
    public void testIsNotEmtpy() {
        // null array should be considered empty → isNotEmtpy returns false
        Object[] nullArray = null;
        assertThat(OptionHelper.isNotEmtpy(nullArray), is(false));

        // empty array should be considered empty → isNotEmtpy returns false
        Object[] emptyArray = new Object[0];
        assertThat(OptionHelper.isNotEmtpy(emptyArray), is(false));

        // array with a single non‑null element should be considered not empty → true
        Object[] singleElement = new Object[] { "value" };
        assertThat(OptionHelper.isNotEmtpy(singleElement), is(true));

        // array with multiple elements (including nulls) should be considered not empty → true
        Object[] mixedArray = new Object[] { null, "foo", 42 };
        assertThat(OptionHelper.isNotEmtpy(mixedArray), is(true));
    }
}
