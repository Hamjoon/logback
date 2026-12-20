package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EnvUtil_isClassAvailable_11_STest {

    @Test
    public void testIsClassAvailable() {
        // A class that is guaranteed to be on the classpath.
        boolean stringAvailable = EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String");
        assertThat(stringAvailable, Matchers.is(true));

        // The test class itself should also be loadable.
        boolean thisClassAvailable = EnvUtil.isClassAvailable(EnvUtil.class, this.getClass().getName());
        assertThat(thisClassAvailable, Matchers.is(true));

        // A class that does not exist should return false.
        boolean bogusAvailable = EnvUtil.isClassAvailable(EnvUtil.class, "com.nonexistent.FooBar");
        assertThat(bogusAvailable, Matchers.is(false));
    }
}
