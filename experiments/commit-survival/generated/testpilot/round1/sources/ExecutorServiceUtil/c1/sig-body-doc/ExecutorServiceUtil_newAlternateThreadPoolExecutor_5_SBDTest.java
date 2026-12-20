package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Tests for {@link ExecutorServiceUtil#newAlternateThreadPoolExecutor()}.
 * This test verifies the fallback behaviour when the runtime is not JDK 21+,
 * i.e. {@code EnvUtil.isJDK21OrHigher()} returns {@code false}.
 */
public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SBDTest {

    @Test
    public void testNewAlternateThreadPoolExecutor_fallbackWhenNotJDK21() {
        // Mock the static EnvUtil method to force the "not JDK 21" branch.
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK21OrHigher).thenReturn(false);

            // Invoke the method under test.
            ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();

            // Basic sanity checks.
            assertNotNull("Executor must not be null", executor);
            // The fallback implementation creates a ThreadPoolExecutor.
            assertThat("Executor should be a ThreadPoolExecutor (fallback)",
                    executor.getClass().getName(),
                    Matchers.containsString("ThreadPoolExecutor"));

            // Clean up the created thread pool to avoid leaking threads in the test run.
            executor.shutdownNow();
        }
    }
}
