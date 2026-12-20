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
 * The test covers both the JDK‑21‑or‑higher branch (mocked) and the
 * pre‑JDK‑21 branch, ensuring that a {@link ThreadPoolExecutor} is
 * returned in either case (the virtual‑thread executor is unavailable
 * in the test JVM).
 */
public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SBTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() {
        // ---- Branch 1: EnvUtil reports JDK 21 or higher (mocked) ----
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK21OrHigher).thenReturn(true);

            ExecutorService exec1 = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
            assertNotNull("Executor must not be null when JDK21+ is reported", exec1);
            // In a non‑JDK‑21 runtime the reflective call fails, so we expect a ThreadPoolExecutor fallback.
            assertTrue("Fallback executor should be a ThreadPoolExecutor",
                    exec1 instanceof ThreadPoolExecutor);
            // Clean up
            exec1.shutdownNow();
        }

        // ---- Branch 2: EnvUtil reports JDK lower than 21 ----
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK21OrHigher).thenReturn(false);

            ExecutorService exec2 = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
            assertNotNull("Executor must not be null when JDK < 21", exec2);
            assertTrue("Executor should be a ThreadPoolExecutor for JDK < 21",
                    exec2 instanceof ThreadPoolExecutor);
            // Clean up
            exec2.shutdownNow();
        }
    }
}
