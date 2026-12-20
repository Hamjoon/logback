package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link OptionHelper#toBoolean(String, boolean)}.
 */
public class OptionHelper_toBoolean_15_SDTest {

    @Test
    public void testToBoolean() {
        // true values (case‑insensitive) should return true regardless of the default
        assertThat(OptionHelper.toBoolean("true", false), is(true));
        assertThat(OptionHelper.toBoolean("TRUE", false), is(true));
        assertThat(OptionHelper.toBoolean("TrUe", true), is(true));

        // false values (case‑insensitive) should return false regardless of the default
        assertThat(OptionHelper.toBoolean("false", true), is(false));
        assertThat(OptionHelper.toBoolean("FALSE", true), is(false));
        assertThat(OptionHelper.toBoolean("FaLsE", false), is(false));

        // any other string should yield the supplied default
        assertThat(OptionHelper.toBoolean("yes", true), is(true));
        assertThat(OptionHelper.toBoolean("no", false), is(false));
        assertThat(OptionHelper.toBoolean("random", true), is(true));
        assertThat(OptionHelper.toBoolean("random", false), is(false));

        // null and empty string are also treated as “other” and return the default
        assertThat(OptionHelper.toBoolean(null, true), is(true));
        assertThat(OptionHelper.toBoolean(null, false), is(false));
        assertThat(OptionHelper.toBoolean("", true), is(true));
        assertThat(OptionHelper.toBoolean("", false), is(false));
    }
}
