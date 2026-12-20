package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link OptionHelper#isEmpty(String)}.
 */
public class OptionHelper_isEmpty_16_SDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertThat(OptionHelper.isEmpty(null), is(true));

        // empty string should be considered empty
        assertThat(OptionHelper.isEmpty(""), is(true));

        // a string containing only whitespace is NOT empty according to the implementation
        assertThat(OptionHelper.isEmpty("   "), is(false));

        // a non‑empty, non‑null string should not be considered empty
        assertThat(OptionHelper.isEmpty("logback"), is(false));
    }
}
