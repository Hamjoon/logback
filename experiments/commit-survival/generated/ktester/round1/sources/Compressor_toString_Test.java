package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Compressor_toString_Test {

    /**
     * The object under test.
     */
    private Compressor compressor;

    /**
     * A mock of the CompressionMode required by the constructor.
     */
    @Mock
    private CompressionMode mockCompressionMode;

    /**
     * A concrete subclass that does not override {@code toString()}.
     * It inherits the implementation from {@link Compressor}.
     */
    static class TestSubclass extends Compressor {

        TestSubclass(CompressionMode mode) {
            super(mode);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only stores the supplied CompressionMode, so a mock is sufficient.
        compressor = new Compressor(mockCompressionMode);
    }

    @Test
    void toString_ShouldReturnFullyQualifiedClassName() {
        // GIVEN – the compressor instance is already created in @BeforeEach
        // WHEN
        String result = compressor.toString();
        // THEN
        assertEquals(Compressor.class.getName(), result, "Compressor.toString() should return its fully‑qualified class name");
    }

    @Test
    void toString_ShouldReturnFullyQualifiedClassName_ForPlainCompressor() {
        // GIVEN – a Compressor instance created in @BeforeEach
        // WHEN
        String result = compressor.toString();
        // THEN
        assertEquals(Compressor.class.getName(), result, "Compressor.toString() should return its fully‑qualified class name");
    }

    @Test
    void toString_ShouldReturnFullyQualifiedClassName_ForSubclass() {
        // GIVEN – a subclass instance (no overridden toString)
        Compressor subclassInstance = new TestSubclass(mockCompressionMode);
        // WHEN
        String result = subclassInstance.toString();
        // THEN
        assertEquals(TestSubclass.class.getName(), result, "A subclass of Compressor should inherit toString() and return its own fully‑qualified class name");
    }
}
