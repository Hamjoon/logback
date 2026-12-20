package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SizeAndTimeBasedFNATP_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a real instance (type parameter is irrelevant for this test)
        SizeAndTimeBasedFNATP<Object> realInstance = new SizeAndTimeBasedFNATP<>();

        // The policy needs a context and a file name pattern before it can be started
        realInstance.setContext(new ContextBase());
        realInstance.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");

        // Spy on the instance so we can verify protected method calls
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> spyInstance = Mockito.spy(realInstance);

        // Invoke the method under test
        spyInstance.start();

        // Verify that the deprecation warning was added exactly once with the expected text
        verify(spyInstance, times(1)).addWarn(
                "SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy."
        );

        // The super.start() should have been executed, which sets the started flag.
        // SizeAndTimeBasedFNATP inherits from LifeCycleBase, so isStarted() should be true.
        assertTrue("Policy should be marked as started after start()", spyInstance.isStarted());
    }
}
