package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class DefaultShutdownHook_run_3_STest {

    @Test
    public void testRun() {
        // Arrange: create a mock LoggerContext and a concrete Duration
        LoggerContext mockContext = Mockito.mock(LoggerContext.class);
        Duration timeout = Duration.buildBySeconds(5);

        // The object under test
        DefaultShutdownHook hook = new DefaultShutdownHook(mockContext, timeout);

        // Act: invoke the run method
        hook.run();

        // Assert: verify that the LoggerContext's stop method was called exactly once with the given timeout
        Mockito.verify(mockContext, Mockito.times(1)).stop(timeout);
    }
}
