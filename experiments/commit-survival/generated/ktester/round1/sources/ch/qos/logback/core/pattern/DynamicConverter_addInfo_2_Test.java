package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.InOrder;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addInfo_2_Test {

    private TestDynamicConverter converter;

    @Mock
    private ContextAwareBase // mock that will replace the internal ContextAwareBase
    mockCab;

    /**
     * Concrete subclass of the abstract {@link DynamicConverter} used for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {

        @Override
        public String convert(String event) {
            // No conversion needed for this test suite
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a fresh instance for each test
        converter = new TestDynamicConverter();
        // replace the default ContextAwareBase (field name: cab) with the Mockito mock
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – helps GC and ensures no leakage between tests
        converter = null;
    }

    private static Stream<Arguments> normalInfoProvider() {
        return Stream.of(// simple info message with a non‑null exception
        Arguments.of("simple info message", new IllegalArgumentException("bad argument")), // info without exception (null throwable)
        Arguments.of("info without exception", null));
    }

    private static Stream<Arguments> nullOrEmptyMessageProvider() {
        return Stream.of(// null message with a non‑null throwable
        Arguments.of(null, new NullPointerException()), // empty string message with a non‑null throwable
        Arguments.of("", new RuntimeException("empty")));
    }

    @Test
    void addInfo_delegatesToContextAwareBase() {
        // given
        String message = "sample info message";
        Throwable throwable = new IllegalStateException("sample exception");
        // when
        converter.addInfo(message, throwable);
        // then
        verify(mockCab, times(1)).addInfo(message, throwable);
        verifyNoMoreInteractions(mockCab);
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for normal non‑null parameters
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg=''{0}'' ex={1}")
    @MethodSource("normalInfoProvider")
    @DisplayName("addInfo with normal non‑null parameters")
    void addInfo_normalParameters(String msg, Throwable ex) {
        // when
        converter.addInfo(msg, ex);
        // then – verify exact delegation
        verify(mockCab, times(1)).addInfo(msg, ex);
        verifyNoMoreInteractions(mockCab);
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for null or empty message values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg={0} ex={1}")
    @MethodSource("nullOrEmptyMessageProvider")
    @DisplayName("addInfo with null or empty message")
    void addInfo_nullOrEmptyMessage(String msg, Throwable ex) {
        // when
        converter.addInfo(msg, ex);
        // then – ensure the exact parameters are forwarded
        verify(mockCab, times(1)).addInfo(msg, ex);
        verifyNoMoreInteractions(mockCab);
    }

    /* -------------------------------------------------------------
     *  Very long message (stress test)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("addInfo with very long message")
    void addInfo_veryLongMessage() {
        // given – 5,000 'a' characters
        StringBuilder sb = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) sb.append('a');
        String longMsg = sb.toString();
        // when
        converter.addInfo(longMsg, null);
        // then
        verify(mockCab, times(1)).addInfo(longMsg, null);
        verifyNoMoreInteractions(mockCab);
    }

    /* -------------------------------------------------------------
     *  Exception containing a cause chain
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("addInfo with exception containing a cause chain")
    void addInfo_exceptionWithCauseChain() {
        // given
        IllegalStateException ex = new IllegalStateException("top", new java.io.IOException("root cause"));
        String msg = "exception chain test";
        // when
        converter.addInfo(msg, ex);
        // then – the exact throwable (including its cause) must be passed through
        verify(mockCab, times(1)).addInfo(msg, ex);
        verifyNoMoreInteractions(mockCab);
    }

    /* -------------------------------------------------------------
     *  Multiple invocations – ensure each call is recorded
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("addInfo called multiple times preserves all statuses")
    void addInfo_multipleCalls() {
        // first invocation
        String firstMsg = "first call";
        RuntimeException firstEx = new RuntimeException("first");
        converter.addInfo(firstMsg, firstEx);
        // second invocation
        String secondMsg = "second call";
        converter.addInfo(secondMsg, null);
        // verify order and parameters of both calls
        InOrder inOrder = inOrder(mockCab);
        inOrder.verify(mockCab).addInfo(firstMsg, firstEx);
        inOrder.verify(mockCab).addInfo(secondMsg, null);
        verifyNoMoreInteractions(mockCab);
    }
}
