package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Before;
import org.junit.Test;
import org.junit.After;
import org.mockito.MockedStatic;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RollingPolicyBaseTest {

    /** Simple concrete implementation of the abstract RollingPolicyBase for testing. */
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    private TestRollingPolicy policy;

    @Before
    public void setUp() {
        policy = new TestRollingPolicy();
        // give the policy a dummy Context so that addInfo / addWarn do not NPE
        policy.setContext(Mockito.mock(Context.class));
    }

    @After
    public void tearDown() {
        policy = null;
    }

    /** Helper to invoke protected methods via reflection. */
    private void invokeProtectedMethod(String methodName) throws Exception {
        Method m = RollingPolicyBase.class.getDeclaredMethod(methodName);
        m.setAccessible(true);
        m.invoke(policy);
    }

    @Test
    public void testSetAndGetFileNamePattern() {
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
        assertEquals(pattern, policy.getFileNamePattern());
    }

    @Test
    public void testDetermineCompressionMode_GZ() throws Exception {
        policy.setFileNamePattern("logfile-%d{yyyy}.log.gz");
        invokeProtectedMethod("determineCompressionMode");
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_ZIP() throws Exception {
        policy.setFileNamePattern("logfile-%d{yyyy}.log.zip");
        invokeProtectedMethod("determineCompressionMode");
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_XZ() throws Exception {
        policy.setFileNamePattern("logfile-%d{yyyy}.log.xz");
        invokeProtectedMethod("determineCompressionMode");
        assertEquals(CompressionMode.XZ, policy.getCompressionMode());
    }

    @Test
    public void testDetermineCompressionMode_None() throws Exception {
        policy.setFileNamePattern("logfile-%d{yyyy}.log");
        invokeProtectedMethod("determineCompressionMode");
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    @Test
    public void testAdjustCompressionMode_XZLibraryMissing() throws Exception {
        // prepare a pattern that ends with .xz and force XZ mode
        policy.setFileNamePattern("archive-%d{yyyy}.log.xz");
        invokeProtectedMethod("determineCompressionMode");
        assertEquals(CompressionMode.XZ, policy.getCompressionMode());

        // mock Loader.isClassLoadable to return false (library missing)
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.isClassLoadable(
                    eq("org.tukaani.xz.XZOutputStream"),
                    any(Context.class)))
                    .thenReturn(false);

            invokeProtectedMethod("adjustCompressionModeAndFileNamePatternStrIfNecessary");
        }

        // after adjustment we expect GZ mode and the suffix changed to .gz
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());
        assertTrue(policy.getFileNamePattern().endsWith(CompressionMode.GZ_SUFFIX));
        assertFalse(policy.getFileNamePattern().endsWith(CompressionMode.XZ_SUFFIX));
    }

    @Test
    public void testAdjustCompressionMode_XZLibraryPresent() throws Exception {
        policy.setFileNamePattern("archive-%d{yyyy}.log.xz");
        invokeProtectedMethod("determineCompressionMode");
        assertEquals(CompressionMode.XZ, policy.getCompressionMode());

        // mock Loader.isClassLoadable to return true (library present)
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.isClassLoadable(
                    eq("org.tukaani.xz.XZOutputStream"),
                    any(Context.class)))
                    .thenReturn(true);

            invokeProtectedMethod("adjustCompressionModeAndFileNamePatternStrIfNecessary");
        }

        // mode should stay XZ and pattern unchanged
        assertEquals(CompressionMode.XZ, policy.getCompressionMode());
        assertTrue(policy.getFileNamePattern().endsWith(CompressionMode.XZ_SUFFIX));
    }

    @Test
    public void testLifecycleStartStop() {
        assertFalse(policy.isStarted());
        policy.start();
        assertTrue(policy.isStarted());
        policy.stop();
        assertFalse(policy.isStarted());
    }

    @Test
    public void testParentInteraction_PrudentFlag() {
        FileAppender<Object> appender = new FileAppender<>();
        // a minimal context – we can use a mock because FileAppender only stores it
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);
        appender.setPrudent(true);
        policy.setParent(appender);
        assertTrue(policy.isParentPrudent());

        appender.setPrudent(false);
        assertFalse(policy.isParentPrudent());
    }

    @Test
    public void testParentInteraction_RawFileProperty() {
        FileAppender<Object> appender = new FileAppender<>();
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);
        appender.setFile("test.log");
        policy.setParent(appender);
        String raw = policy.getParentsRawFileProperty();
        assertNotNull(raw);
        assertEquals(appender.rawFileProperty(), raw);
    }

    // Utility matchers for Mockito static stubbing
    private static <T> T any(Class<T> clazz) {
        return Mockito.any(clazz);
    }

    private static String eq(String value) {
        return Mockito.eq(value);
    }
}
