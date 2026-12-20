package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_getCheckIncrement_5_STest {

    @Test
    public void testGetCheckIncrement() throws Exception {
        // Create the policy instance (type parameter is irrelevant for this test)
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // Prepare a Duration we want the policy to return (2 hours)
        Duration expected = new Duration(2L * 60 * 60 * 1000); // 2 * 60 * 60 * 1000 ms

        // The field `checkPeriod` is declared in the superclass
        Field checkPeriodField = SizeAndTimeBasedFNATP.class
                .getSuperclass()
                .getDeclaredField("checkPeriod");
        checkPeriodField.setAccessible(true);
        checkPeriodField.set(policy, expected);

        // Invoke the method under test
        Duration actual = policy.getCheckIncrement();

        // Verify that the returned Duration is exactly the one we injected
        assertNotNull("getCheckIncrement() should not return null", actual);
        assertEquals("The returned Duration should match the injected checkPeriod",
                expected.getMilliseconds(), actual.getMilliseconds());
    }
}
