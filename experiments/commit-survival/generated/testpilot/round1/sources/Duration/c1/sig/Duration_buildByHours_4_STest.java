package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Duration_buildByHours_4_STest {

    @Test
    public void testBuildByHours() {
        // whole hour
        Duration dWhole = Duration.buildByHours(1);
        assertNotNull(dWhole);
        assertThat(dWhole.getMilliseconds(), Matchers.is(3_600_000L));

        // fractional hour
        Duration dFraction = Duration.buildByHours(1.5);
        assertNotNull(dFraction);
        assertThat(dFraction.getMilliseconds(), Matchers.is(5_400_000L));

        // zero hour
        Duration dZero = Duration.buildByHours(0);
        assertNotNull(dZero);
        assertThat(dZero.getMilliseconds(), Matchers.is(0L));

        // negative hour
        Duration dNegative = Duration.buildByHours(-2);
        assertNotNull(dNegative);
        assertThat(dNegative.getMilliseconds(), Matchers.is(-7_200_000L));
    }
}
