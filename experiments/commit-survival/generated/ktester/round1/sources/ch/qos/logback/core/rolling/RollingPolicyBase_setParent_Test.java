package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.verifyNoInteractions;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_setParent_Test {

    private DummyRollingPolicy rollingPolicy;

    @Mock
    private FileAppender<?> mockAppender;

    /**
     * Minimal concrete subclass used only for exercising {@code setParent}.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {

        @Override
        protected void determineCompressionMode() {
            // no‑op for test
        }

        @Override
        public CompressionMode getCompressionMode() {
            return compressionMode;
        }

        @Override
        public String getFileNamePattern() {
            return fileNamePatternStr;
        }

        @Override
        public String getParentsRawFileProperty() {
            // In the real implementation this would delegate to the parent,
            // but for this dummy we simply return null.
            return null;
        }

        @Override
        public boolean isParentPrudent() {
            // Dummy implementation – always false.
            return false;
        }

        @Override
        public boolean isStarted() {
            // Dummy implementation – always false.
            return false;
        }

        @Override
        public void setFileNamePattern(String fnp) {
            this.fileNamePatternStr = fnp;
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        // -----------------------------------------------------------------
        // Additional abstract methods required by RollingPolicyBase
        // -----------------------------------------------------------------
        @Override
        public String getActiveFileName() {
            // Not needed for the setParent tests – return null.
            return null;
        }

        @Override
        public void rollover() {
            // No‑op for test – the real rolling logic is irrelevant here.
        }
    }

    /**
     * Simple concrete subclass of {@link FileAppender} used for the
     * “custom subclass” test case.
     */
    private static class CustomFileAppender extends FileAppender<Object> {
        // No additional behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        rollingPolicy = new DummyRollingPolicy();
    }

    /**
     * Helper that extracts the private {@code parent} field via reflection.
     */
    private static FileAppender<?> getParentViaReflection(RollingPolicyBase policy) {
        try {
            Field f = RollingPolicyBase.class.getDeclaredField("parent");
            f.setAccessible(true);
            return (FileAppender<?>) f.get(policy);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access private field 'parent' via reflection", e);
        }
    }

    private static Stream<Arguments> provideParentScenarios() {
        @SuppressWarnings("unchecked")
        FileAppender<?> first = Mockito.mock(FileAppender.class);
        @SuppressWarnings("unchecked")
        FileAppender<?> second = Mockito.mock(FileAppender.class);
        return Stream.of(// single non‑null appender
        Arguments.of(new FileAppender<?>[] { first }, first, "single non‑null appender"), // null appender
        Arguments.of(new FileAppender<?>[] { null }, null, "single null appender"), // two different appenders – expect the second to win
        Arguments.of(new FileAppender<?>[] { first, second }, second, "two different appenders"), // same instance twice – expect the same reference
        Arguments.of(new FileAppender<?>[] { first, first }, first, "same instance twice"));
    }

    @Test
    void setParent_acceptsNonNullAppender_withoutException() {
        assertDoesNotThrow(() -> rollingPolicy.setParent(mockAppender), "setParent should not throw when a non‑null appender is supplied");
        // The method should not interact with the mock – it only stores the reference.
        verifyNoInteractions(mockAppender);
    }

    @Test
    void setParent_acceptsNullAppender_withoutException() {
        assertDoesNotThrow(() -> rollingPolicy.setParent(null), "setParent should not throw when null is supplied");
    }

    @Test
    @DisplayName("setParent stores the supplied non‑null appender")
    void setParent_storesNonNullAppender() {
        rollingPolicy.setParent(mockAppender);
        FileAppender<?> stored = getParentViaReflection(rollingPolicy);
        assertSame(mockAppender, stored, "The parent field must reference the supplied appender");
    }

    @Test
    @DisplayName("setParent stores null, clearing any previous reference")
    void setParent_storesNullAppender() {
        // first store a non‑null value, then clear it
        rollingPolicy.setParent(mockAppender);
        rollingPolicy.setParent(null);
        FileAppender<?> stored = getParentViaReflection(rollingPolicy);
        assertNull(stored, "The parent field should be null after calling setParent(null)");
    }

    @Test
    @DisplayName("Multiple setParent calls overwrite the previous value")
    void setParent_multipleCalls_overwrite() {
        FileAppender<?> first = mockAppender;
        @SuppressWarnings("unchecked")
        FileAppender<?> second = Mockito.mock(FileAppender.class);
        rollingPolicy.setParent(first);
        rollingPolicy.setParent(second);
        FileAppender<?> stored = getParentViaReflection(rollingPolicy);
        assertSame(second, stored, "The last call to setParent must determine the stored reference");
    }

    @Test
    @DisplayName("Repeated setParent with the same instance leaves the reference unchanged")
    void setParent_repeatedSameInstance() {
        FileAppender<?> repeated = mockAppender;
        rollingPolicy.setParent(repeated);
        rollingPolicy.setParent(repeated);
        FileAppender<?> stored = getParentViaReflection(rollingPolicy);
        assertSame(repeated, stored, "Repeated calls with the same instance should keep the same reference");
    }

    @Test
    @DisplayName("setParent works after the policy has been started")
    void setParent_afterStart() {
        // no‑op, but mimics real lifecycle
        rollingPolicy.start();
        @SuppressWarnings("unchecked")
        FileAppender<?> app = Mockito.mock(FileAppender.class);
        rollingPolicy.setParent(app);
        FileAppender<?> stored = getParentViaReflection(rollingPolicy);
        assertSame(app, stored, "Parent should be set correctly even after start()");
    }

    @Test
    @DisplayName("setParent works before the policy is started")
    void setParent_beforeStart() {
        @SuppressWarnings("unchecked")
        FileAppender<?> app = Mockito.mock(FileAppender.class);
        rollingPolicy.setParent(app);
        // start after setting – should not affect stored reference
        rollingPolicy.start();
        FileAppender<?> stored = getParentViaReflection(rollingPolicy);
        assertSame(app, stored, "Parent set before start() must remain unchanged after start()");
    }

    @Test
    @DisplayName("setParent works after the policy has been stopped")
    void setParent_afterStop() {
        rollingPolicy.start();
        rollingPolicy.stop();
        @SuppressWarnings("unchecked")
        FileAppender<?> app = Mockito.mock(FileAppender.class);
        rollingPolicy.setParent(app);
        FileAppender<?> stored = getParentViaReflection(rollingPolicy);
        assertSame(app, stored, "Parent should be replaceable after stop()");
    }

    @Test
    @DisplayName("setParent accepts a concrete subclass of FileAppender")
    void setParent_withCustomSubclass() {
        CustomFileAppender customAppender = new CustomFileAppender();
        rollingPolicy.setParent(customAppender);
        FileAppender<?> stored = getParentViaReflection(rollingPolicy);
        assertSame(customAppender, stored, "Custom subclass instance must be stored correctly");
    }

    @ParameterizedTest(name = "setParent sequence [{2}] stores expected reference")
    @MethodSource("provideParentScenarios")
    void setParent_sequence_verification(FileAppender<?>[] sequence, FileAppender<?> expected, String description) {
        for (FileAppender<?> app : sequence) {
            rollingPolicy.setParent(app);
        }
        FileAppender<?> stored = getParentViaReflection(rollingPolicy);
        assertSame(expected, stored, () -> "After sequence [" + description + "] the stored parent should match the expected reference");
    }
}
