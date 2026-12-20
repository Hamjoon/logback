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
 * pre‑JDK‑21 branch, ensuring that a non‑null {@link ExecutorService}
 * is returned in either case.  When the JDK‑21 branch is exercised the
 * returned executor may be a virtual‑thread executor (which is not a
 * {@link ThreadPoolExecutor}); therefore the test only asserts that the
 * executor is non‑null and can be shut down.
 */
public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SBTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() {
        // ---- Branch 1: EnvUtil reports JDK 21 or higher (mocked) ----
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK21OrHigher).thenReturn(true);

            ExecutorService exec1 = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
            assertNotNull("Executor must not be null when JDK21+ is reported", exec1);
            // In a non‑JDK‑21 runtime the reflective call fails and a ThreadPoolExecutor
            // is used as a fallback, but on JDK‑21+ a virtual‑thread executor may be returned.
            // Therefore we only verify that the executor is non‑null and can be shut down.
            exec1.shutdownNow();
        }

        // ---- Branch 2: EnvUtil reports JDK lower than 21 ----
        try (MockedStatic<EnvUtil> envMock = Mockito.mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK21OrHigher).thenReturn(false);

            ExecutorService exec2 = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
            assertNotNull("Executor must not be null when JDK < 21", exec2);
            assertTrue("Executor should be a ThreadPoolExecutor for JDK < 21",
                    exec2 instanceof ThreadPoolExecutor);
            exec2.shutdownNow();
        }
    }
}
