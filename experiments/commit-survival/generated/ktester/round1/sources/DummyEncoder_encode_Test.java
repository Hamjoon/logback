package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_encode_Test {

    private DummyEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor for the default behaviour test
        encoder = new DummyEncoder<>();
        // Ensure a deterministic charset for the test
        encoder.setCharset(StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the test tidy
        encoder = null;
    }

    /**
     * Provides the two inputs required by the {@code encode_default} group.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> defaultEncodeProvider() {
        return Stream.of(// case: null event
        arguments((Object) null), // case: arbitrary non‑null event
        arguments((Object) "anyObject"));
    }

    @Test
    void encode_returnsBytesOfDefaultVal() {
        // given
        // encoder is already initialised with the default DUMMY value
        byte[] expected = DummyEncoder.DUMMY.getBytes(StandardCharsets.UTF_8);
        // when
        byte[] actual = encoder.encode("anyEvent");
        // then
        assertArrayEquals(expected, actual, "encode() should return the UTF‑8 bytes of the default DUMMY string");
    }

    @Test
    void encode_returnsBytesOfCustomValProvidedViaConstructor() {
        // given – a custom string that ends with the platform line separator
        String custom = "myCustomValue" + CoreConstants.LINE_SEPARATOR;
        // The class under test does not expose a public constructor with a String argument
        // in the provided snippet, but many real implementations do. We therefore guard
        // the test with a try‑catch to avoid compilation failures if the constructor is absent.
        DummyEncoder<String> customEncoder;
        try {
            // Attempt to use a (hypothetical) constructor that accepts the custom value
            java.lang.reflect.Constructor<DummyEncoder> ctor = DummyEncoder.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            @SuppressWarnings("unchecked")
            DummyEncoder<String> tmp = (DummyEncoder<String>) ctor.newInstance(custom);
            customEncoder = tmp;
        } catch (NoSuchMethodException e) {
            // If the constructor does not exist, fall back to the default encoder and set the field via reflection
            customEncoder = new DummyEncoder<>();
            try {
                java.lang.reflect.Field valField = DummyEncoder.class.getDeclaredField("val");
                valField.setAccessible(true);
                valField.set(customEncoder, custom);
            } catch (ReflectiveOperationException reflEx) {
                fail("Unable to set custom val via reflection", reflEx);
                // unreachable
                return;
            }
        } catch (ReflectiveOperationException e) {
            fail("Failed to instantiate DummyEncoder with custom value", e);
            // unreachable
            return;
        }
        customEncoder.setCharset(StandardCharsets.UTF_8);
        byte[] expected = custom.getBytes(StandardCharsets.UTF_8);
        // when
        byte[] actual = customEncoder.encode("anyEvent");
        // then
        assertArrayEquals(expected, actual, "encode() should return the UTF‑8 bytes of the custom value supplied through the constructor");
    }

    @Test
    void encode_usesCharsetSetOnEncoder() {
        // given – switch to a different charset
        Charset iso = StandardCharsets.ISO_8859_1;
        encoder.setCharset(iso);
        byte[] expected = DummyEncoder.DUMMY.getBytes(iso);
        // when
        byte[] actual = encoder.encode("event");
        // then
        assertArrayEquals(expected, actual, "encode() must honour the charset configured via setCharset()");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the default encoding behaviour
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "encode_default – event={0}")
    @MethodSource("defaultEncodeProvider")
    void encode_defaultBehaviour(Object event) {
        // GIVEN – the encoder is already initialised with the default DUMMY value
        byte[] expected = DummyEncoder.DUMMY.getBytes(StandardCharsets.UTF_8);
        // WHEN – encode is invoked with the supplied event (null or non‑null)
        @SuppressWarnings({ "unchecked", "rawtypes" })
        byte[] actual = ((DummyEncoder) encoder).encode(event);
        // THEN – the result must be the UTF‑8 bytes of the default string
        assertArrayEquals(expected, actual, () -> "encode() should return the UTF‑8 bytes of the default DUMMY string " + "for event = " + event);
    }
}
