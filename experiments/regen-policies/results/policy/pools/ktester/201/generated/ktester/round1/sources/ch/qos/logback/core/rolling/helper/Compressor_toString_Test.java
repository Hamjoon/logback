import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class Compressor_toString_Test {

//     private Compressor compressorWithMockMode;

//     private Compressor compressorWithNullMode;

    @Mock
//     CompressionMode // provided by MockitoExtension
    mockMode;

//     class LocalCompressor extends Compressor {

        LocalCompressor() {
            super(null);
        }
    }

    /**
     * Simple local subclass used by some tests.
     */
//     class LocalCompressor extends Compressor {

        LocalCompressor() {
            super(null);
        }
    }

    /**
     * A concrete subclass that does **not** override {@code toString()}.
     * The expectation is that {@code toString()} returns the subclass'
     * fully‑qualified name.
     */
//     static class CustomCompressor extends Compressor {

        CustomCompressor() {
            super(null);
        }
    }

    /**
     * Subclass that overrides {@code toString()} to return a constant.
     * This verifies normal overriding semantics.
     */
//     static class OverriddenToStringCompressor extends Compressor {

        OverriddenToStringCompressor() {
            super(null);
        }

//         @Override
//         public String toString() {
//             return "CustomCompressorOverride";
//         }
    }

//     class LocalCompressor extends Compressor {

        LocalCompressor() {
            super(null);
        }
    }

    /**
     * Non‑static inner subclass – used by some tests.
     */
    @BeforeEach
//     void setupBeforeEach(@Mock CompressionMode mockMode) {
        // Initialise a Compressor with a mocked CompressionMode.
//         compressorWithMockMode = new Compressor(mockMode);
        // Initialise a Compressor with a null CompressionMode (allowed by the constructor).
//         compressorWithNullMode = new Compressor(null);
    }

//     @Test
//     void toStringShouldReturnFullyQualifiedClassName_whenCompressionModeIsMocked() {
//         // when
//         String result = compressorWithMockMode.toString();
//         // then
//         assertEquals(Compressor.class.getName(), result, "toString() must return the fully qualified class name");
//     }

//     @Test
//     void toStringShouldReturnFullyQualifiedClassName_whenCompressionModeIsNull() {
//         // when
//         String result = compressorWithNullMode.toString();
//         // then
//         assertEquals(Compressor.class.getName(), result, "toString() must return the fully qualified class name even when the compression mode is null");
//     }

//     @Test
//     void toStringReturnsSubclassName_forConcreteSubclass() {
//         // given
//         Compressor subclassInstance = new CustomCompressor();
//         // when
//         String result = subclassInstance.toString();
//         // then
//         assertEquals(Compressor_toString_Test.CustomCompressor.class.getName(), result, "Subclass should inherit the implementation and report its own class name");
//     }

//     @Test
//     void toStringReturnsAnonymousSubclassName() {
//         // given – create an anonymous subclass of Compressor
//         Compressor anonymous = new Compressor(null) {
//         };
//         // when
//         String result = anonymous.toString();
//         // then – the name must match the runtime class of the anonymous instance
//         assertEquals(anonymous.getClass().getName(), result, "Anonymous subclass should report its generated class name");
//     }

//     @Test
//     void toStringReturnsLocalSubclassName() {
//         // given – a local (method‑scoped) subclass
//         class LocalCompressor extends Compressor {
// 
//             LocalCompressor() {
//                 super(null);
//             }
//         }
//         Compressor localInstance = new LocalCompressor();
//         // when
//         String result = localInstance.toString();
//         // then – the name must be the fully‑qualified name of the local class
//         assertEquals(LocalCompressor.class.getName(), result, "Local subclass should report its own class name");
//     }

//     @Test
//     void overriddenToStringIsHonoured() {
//         // given
//         Compressor overridden = new OverriddenToStringCompressor();
//         // when
//         String result = overridden.toString();
//         // then
//         assertEquals("CustomCompressorOverride", result, "Overridden toString() should return the custom constant");
//     }
}