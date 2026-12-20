package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RollingFileAppender_setTriggeringPolicy_10_SBTest {

    @Test
    public void testSetTriggeringPolicy() throws Exception {
        // Create the appender under test
        RollingFileAppender<String> appender = new RollingFileAppender<>();

        // -----------------------------------------------------------------
        // 1) Policy that does NOT implement RollingPolicy
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TriggeringPolicy<String> simplePolicy = Mockito.mock(TriggeringPolicy.class);
        appender.setTriggeringPolicy(simplePolicy);

        // Verify that the internal triggeringPolicy field is set
        Field tpField = RollingFileAppender.class.getDeclaredField("triggeringPolicy");
        tpField.setAccessible(true);
        Object tpValue = tpField.get(appender);
        assertSame("triggeringPolicy should be the policy we set", simplePolicy, tpValue);

        // Verify that rollingPolicy remains null because the policy is not a RollingPolicy
        Field rpField = RollingFileAppender.class.getDeclaredField("rollingPolicy");
        rpField.setAccessible(true);
        Object rpValue = rpField.get(appender);
        assertNull("rollingPolicy should be null when policy does not implement RollingPolicy", rpValue);

        // -----------------------------------------------------------------
        // 2) Policy that ALSO implements RollingPolicy
        // -----------------------------------------------------------------
        // Create a mock that implements both interfaces
        Object bothMock = Mockito.mock(TriggeringPolicy.class,
                Mockito.withSettings().extraInterfaces(RollingPolicy.class));
        @SuppressWarnings("unchecked")
        TriggeringPolicy<String> bothPolicy = (TriggeringPolicy<String>) bothMock;

        appender.setTriggeringPolicy(bothPolicy);

        // The triggeringPolicy field must now point to the new policy
        Object tpValue2 = tpField.get(appender);
        assertSame("triggeringPolicy should be updated to the new policy", bothPolicy, tpValue2);

        // Because the policy also implements RollingPolicy, rollingPolicy must be set
        Object rpValue2 = rpField.get(appender);
        assertSame("rollingPolicy should be set to the policy that implements RollingPolicy",
                bothPolicy, rpValue2);
    }
}
