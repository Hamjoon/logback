package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public class ExecutorServiceUtil_shutdown_4_STest {

    @Test
    public void testShutdown() throws Exception {
        // -------------------------------------------------
        // Scenario 1: awaitTermination returns true -> shutdownNow should NOT be called
        // -------------------------------------------------
        ExecutorService execTrue = Mockito.mock(ExecutorService.class);
        // shutdown() does nothing
        Mockito.doNothing().when(execTrue).shutdown();
        // awaitTermination returns true
        Mockito.when(execTrue.awaitTermination(
                CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN,
                TimeUnit.SECONDS)).thenReturn(true);

        // invoke the method under test
        ExecutorServiceUtil.shutdown(execTrue);

        // verify interactions
        Mockito.verify(execTrue).shutdown();
        Mockito.verify(execTrue).awaitTermination(
                CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN,
                TimeUnit.SECONDS);
        Mockito.verify(execTrue, Mockito.never()).shutdownNow();

        // -------------------------------------------------
        // Scenario 2: awaitTermination returns false -> shutdownNow SHOULD be called
        // -------------------------------------------------
        ExecutorService execFalse = Mockito.mock(ExecutorService.class);
        Mockito.doNothing().when(execFalse).shutdown();
        Mockito.when(execFalse.awaitTermination(
                CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN,
                TimeUnit.SECONDS)).thenReturn(false);

        ExecutorServiceUtil.shutdown(execFalse);

        Mockito.verify(execFalse).shutdown();
        Mockito.verify(execFalse).awaitTermination(
                CoreConstants.SECONDS_TO_WAIT_FOR_SHUTDOWN,
                TimeUnit.SECONDS);
        Mockito.verify(execFalse).shutdownNow();
    }
}
