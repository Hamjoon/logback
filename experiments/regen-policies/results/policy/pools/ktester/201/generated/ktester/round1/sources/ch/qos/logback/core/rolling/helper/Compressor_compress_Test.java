package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class Compressor_compress_Test {

    // Mocks and test fixtures
    @Mock
    Context mockContext;

    @Mock
    CompressionStrategy mockStrategy;

    // the package‑private makeCompressionStrategy method.
    Compressor compressorSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Use a concrete CompressionMode (any non‑null value works for the test).
        compressorSpy = spy(new Compressor(CompressionMode.GZ));
        // Attach a mock Context so that we can verify setContext is delegated.
        compressorSpy.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mocks to avoid cross‑test interference.
        reset(mockContext, mockStrategy, compressorSpy);
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> normalExecutionProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("app.log", "app.log.gz", "app.log"), org.junit.jupiter.params.provider.Arguments.of("empty.txt", "empty.txt.gz", "empty.txt"));
    }

    @Test
    void compress_whenStrategyIsNull_addsWarnAndReturns() {
        // GIVEN: makeCompressionStrategy returns null
        doReturn(null).when(compressorSpy).makeCompressionStrategy(any());
        // WHEN: compress is invoked
        compressorSpy.compress("orig.log", "orig.log.gz", "inner");
        // THEN: a warning is logged with the expected message
        // ContextAwareBase stores the last warning; we can verify via a spy on the
        // compressor's addWarn method.
        verify(compressorSpy, times(1)).addWarn(Compressor.COULD_NOT_OBTAIN_COMPRESSION_STRATEGY_MESSAGE);
        // Ensure that no interaction with a strategy occurs
        verifyNoInteractions(mockStrategy);
    }

    @Test
    void compress_whenStrategyIsPresent_delegatesCorrectly() {
        // GIVEN: makeCompressionStrategy returns a mock strategy
        doReturn(mockStrategy).when(compressorSpy).makeCompressionStrategy(any());
        // WHEN: compress is called with sample arguments
        String original = "app.log";
        String compressed = "app.log.gz";
        String inner = "entry";
        compressorSpy.compress(original, compressed, inner);
        // THEN: the strategy receives the same context and arguments
        InOrder inOrder = inOrder(mockStrategy);
        inOrder.verify(mockStrategy).setContext(mockContext);
        inOrder.verify(mockStrategy).compress(original, compressed, inner);
        // No warning should have been added
        verify(compressorSpy, never()).addWarn(anyString());
    }

    /**
     * Parameterized test covering normal execution with different file name sets.
     * Verifies that the strategy is correctly configured and invoked, and that
     * no warning is emitted.
     */
    @ParameterizedTest
    @MethodSource("normalExecutionProvider")
    void compress_normalExecution_delegates(String original, String compressed, String inner) {
        // GIVEN
        doReturn(mockStrategy).when(compressorSpy).makeCompressionStrategy(any());
        // WHEN
        compressorSpy.compress(original, compressed, inner);
        // THEN
        InOrder inOrder = inOrder(mockStrategy);
        inOrder.verify(mockStrategy).setContext(mockContext);
        inOrder.verify(mockStrategy).compress(original, compressed, inner);
        verify(compressorSpy, never()).addWarn(anyString());
    }

    /**
     * When any of the parameters passed to {@code compress} is {@code null},
     * the underlying {@link CompressionStrategy} receives the null argument and
     * throws a {@link NullPointerException}. The compressor must not catch it.
     */
    @Test
    void compress_nullOriginalFileName_propagatesNullPointerException() {
        // GIVEN
        doReturn(mockStrategy).when(compressorSpy).makeCompressionStrategy(any());
        doThrow(new NullPointerException()).when(mockStrategy).compress(isNull(), anyString(), anyString());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> compressorSpy.compress(null, "log.txt.gz", "log.txt"));
        verify(mockStrategy).setContext(mockContext);
    }

    @Test
    void compress_nullCompressedFileName_propagatesNullPointerException() {
        // GIVEN
        doReturn(mockStrategy).when(compressorSpy).makeCompressionStrategy(any());
        doThrow(new NullPointerException()).when(mockStrategy).compress(anyString(), isNull(), anyString());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> compressorSpy.compress("log.txt", null, "log.txt"));
        verify(mockStrategy).setContext(mockContext);
    }

    @Test
    void compress_nullInnerEntryName_propagatesNullPointerException() {
        // GIVEN
        doReturn(mockStrategy).when(compressorSpy).makeCompressionStrategy(any());
        doThrow(new NullPointerException()).when(mockStrategy).compress(anyString(), anyString(), isNull());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> compressorSpy.compress("log.txt", "log.txt.gz", null));
        verify(mockStrategy).setContext(mockContext);
    }

    /**
     * If the underlying strategy throws a runtime exception, {@code compress}
     * must let it bubble up unchanged.
     */
    @Test
    void compress_strategyThrowsRuntimeException_propagatesIt() {
        // GIVEN
        RuntimeException simulated = new RuntimeException("simulated compression failure");
        doReturn(mockStrategy).when(compressorSpy).makeCompressionStrategy(any());
        doThrow(simulated).when(mockStrategy).compress(anyString(), anyString(), anyString());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> compressorSpy.compress("log.txt", "log.txt.gz", "log.txt"));
        assertSame(simulated, thrown);
        verify(mockStrategy).setContext(mockContext);
    }

    /**
     * When the {@link Compressor} is constructed with a {@code null}
     * {@link CompressionMode}, the call to {@code makeCompressionStrategy}
     * typically results in a {@link NullPointerException}. The compressor should
     * not swallow this exception.
     */
    @Test
    void compress_nullCompressionMode_propagatesNullPointerException() throws Exception {
        // Construct a Compressor with a null CompressionMode via reflection
        Constructor<Compressor> ctor = Compressor.class.getDeclaredConstructor(CompressionMode.class);
        ctor.setAccessible(true);
        Compressor compressorWithNullMode = spy(ctor.newInstance((Object) null));
        compressorWithNullMode.setContext(mockContext);
        // Stub makeCompressionStrategy to throw NPE when passed a null mode
        doThrow(new NullPointerException()).when(compressorWithNullMode).makeCompressionStrategy(isNull());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> compressorWithNullMode.compress("log.txt", "log.txt.gz", "log.txt"));
    }
}
