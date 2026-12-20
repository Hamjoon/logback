package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_getParentsRawFileProperty_Test {

    // ------------------------------------------------------------------------
    private RollingPolicyBase rollingPolicy;

    @Mock
    private FileAppender<?> mockAppender;

    // ------------------------------------------------------------------------
    private static class ConcreteRollingPolicy extends RollingPolicyBase {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getFileNamePattern() {
            return null;
        }

        @Override
        public boolean isParentPrudent() {
            return false;
        }

        @Override
        protected void determineCompressionMode() {
            // no‑op for test
        }

        @Override
        public CompressionMode getCompressionMode() {
            return compressionMode;
        }

        // The abstract method required by RollingPolicyBase.
        @Override
        public String getActiveFileName() {
            // Not needed for the current tests; returning null is sufficient.
            return null;
        }

        // The missing abstract method from RollingPolicy.
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked parent
        rollingPolicy = new ConcreteRollingPolicy();
        rollingPolicy.setParent(mockAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps GC and avoids accidental reuse
        rollingPolicy = null;
    }

    // ------------------------------------------------------------------------
    @Test
    void getParentsRawFileProperty_returnsValueProvidedByParent() {
        // GIVEN
        String expected = "logFile.txt";
        when(mockAppender.rawFileProperty()).thenReturn(expected);
        // WHEN
        String actual = rollingPolicy.getParentsRawFileProperty();
        // THEN
        assertEquals(expected, actual, "The method should return the exact string supplied by the parent");
        verify(mockAppender, times(1)).rawFileProperty();
    }

    @Test
    void getParentsRawFileProperty_whenParentIsNull_throwsNullPointerException() {
        // GIVEN
        // parent not set
        RollingPolicyBase policyWithoutParent = new ConcreteRollingPolicy();
        // WHEN / THEN
        assertThrows(NullPointerException.class, policyWithoutParent::getParentsRawFileProperty, "Calling the method without a parent should result in NPE");
    }

    /**
     * The parent returns {@code null}. The method must propagate the null value
     * without throwing any exception.
     */
    @Test
    void getParentsRawFileProperty_parentReturnsNull_propagatesNull() {
        // GIVEN
        when(mockAppender.rawFileProperty()).thenReturn(null);
        // WHEN
        String actual = rollingPolicy.getParentsRawFileProperty();
        // THEN
        assertNull(actual, "When the parent returns null, the method should also return null");
        verify(mockAppender, times(1)).rawFileProperty();
    }

    /**
     * The parent throws an unchecked {@link RuntimeException}. The exception should
     * propagate unchanged to the caller.
     */
    @Test
    void getParentsRawFileProperty_parentThrowsRuntimeException_propagatesException() {
        // GIVEN
        RuntimeException runtimeEx = new RuntimeException("boom");
        when(mockAppender.rawFileProperty()).thenThrow(runtimeEx);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, rollingPolicy::getParentsRawFileProperty, "The unchecked exception from the parent must propagate");
        assertSame(runtimeEx, thrown, "The same RuntimeException instance should be propagated");
        verify(mockAppender, times(1)).rawFileProperty();
    }
}
