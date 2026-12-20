package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextBase_getExecutorService_19_SBTest {

    @Test
    public void testGetExecutorService() {
        // Arrange: create a mock ThreadPoolExecutor that will be returned by the static factory
        ThreadPoolExecutor mockExecutor = Mockito.mock(ThreadPoolExecutor.class);

        // Mock the static method ExecutorServiceUtil.newThreadPoolExecutor()
        try (MockedStatic<ExecutorServiceUtil> mockedStatic = Mockito.mockStatic(ExecutorServiceUtil.class)) {
            mockedStatic.when(ExecutorServiceUtil::newThreadPoolExecutor).thenReturn(mockExecutor);

            // Act: create a ContextBase and request the executor service twice
            ContextBase context = new ContextBase();

            ExecutorService firstCall = context.getExecutorService();
            ExecutorService secondCall = context.getExecutorService();

            // Assert: the returned executor is the mock we supplied
            assertNotNull("ExecutorService should not be null", firstCall);
            assertSame("ExecutorService should be the mock instance", mockExecutor, firstCall);

            // Assert: subsequent calls return the same instance (lazy‑initialized singleton)
            assertSame("Subsequent calls must return the same ExecutorService instance", firstCall, secondCall);

            // Verify that the static factory method was invoked exactly once
            mockedStatic.verify(ExecutorServiceUtil::newThreadPoolExecutor, Mockito.times(1));
        }
    }
}
