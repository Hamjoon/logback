package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_getCheckIncrement_5_STest {

    @Test
    public void testGetCheckIncrement() {
        // -----------------------------------------------------------------
        // 1. Verify a daily rolling pattern yields a 1‑day check increment.
        // -----------------------------------------------------------------
        ContextBase ctx1 = new ContextBase();

        RollingFileAppender<Object> dailyAppender = new RollingFileAppender<>();
        dailyAppender.setContext(ctx1);
        dailyAppender.setFile("target/daily.log");

        TimeBasedRollingPolicy<Object> dailyPolicy = new TimeBasedRollingPolicy<>();
        dailyPolicy.setContext(ctx1);
        dailyPolicy.setParent(dailyAppender);
        // %d{yyyy-MM-dd} → daily period
        dailyPolicy.setFileNamePattern("target/daily-%d{yyyy-MM-dd}.log");

        SizeAndTimeBasedFNATP<Object> dailyFnatp = new SizeAndTimeBasedFNATP<>();
        dailyFnatp.setContext(ctx1);
        dailyFnatp.setTimeBasedRollingPolicy(dailyPolicy);

        // Start the components in the order required by Logback:
        // 1) start the rolling policy,
        // 2) start the triggering policy (FNATP),
        // 3) attach the policy to the appender and start the appender.
        dailyPolicy.start();
        dailyFnatp.start();

        dailyAppender.setRollingPolicy(dailyPolicy);
        dailyAppender.start();

        Duration dailyInc = dailyFnatp.getCheckIncrement();
        // Expected: 1 day = 24 h = 86 400 000 ms
        assertEquals(24L * 60 * 60 * 1000, dailyInc.getMilliseconds());

        // -----------------------------------------------------------------
        // 2. Verify an hourly rolling pattern yields a 1‑hour check increment.
        // -----------------------------------------------------------------
        ContextBase ctx2 = new ContextBase();

        RollingFileAppender<Object> hourlyAppender = new RollingFileAppender<>();
        hourlyAppender.setContext(ctx2);
        hourlyAppender.setFile("target/hourly.log");

        TimeBasedRollingPolicy<Object> hourlyPolicy = new TimeBasedRollingPolicy<>();
        hourlyPolicy.setContext(ctx2);
        hourlyPolicy.setParent(hourlyAppender);
        // %d{yyyy-MM-dd_HH} → hourly period
        hourlyPolicy.setFileNamePattern("target/hourly-%d{yyyy-MM-dd_HH}.log");

        SizeAndTimeBasedFNATP<Object> hourlyFnatp = new SizeAndTimeBasedFNATP<>();
        hourlyFnatp.setContext(ctx2);
        hourlyFnatp.setTimeBasedRollingPolicy(hourlyPolicy);

        // Start in the same order as above
        hourlyPolicy.start();
        hourlyFnatp.start();

        hourlyAppender.setRollingPolicy(hourlyPolicy);
        hourlyAppender.start();

        Duration hourlyInc = hourlyFnatp.getCheckIncrement();
        // Expected: 1 hour = 3 600 000 ms
        assertEquals(60L * 60 * 1000, hourlyInc.getMilliseconds());
    }
}
