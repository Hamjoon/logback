package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import java.nio.charset.StandardCharsets;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_encode_Test {

    private DummyEncoder<String> encoderWithCustomVal;

    private DummyEncoder<String> encoderDefault;

    /**
     * Default value used when no custom value is supplied.
     */
    public static final String DUMMY = "DUMMY";

    /**
     * The value that will be encoded regardless of the supplied event.
     * It is intentionally package‑private so the test class can access it
     * through reflection.
     */
    String val = DUMMY;

    @BeforeEach
    void setupBeforeEach() {
        // Encoder that will later receive a custom value via reflection.
        encoderWithCustomVal = new DummyEncoder<>();
        encoderWithCustomVal.setCharset(StandardCharsets.UTF_8);
        // Encoder that uses the default value (DummyEncoder.DUMMY)
        encoderDefault = new DummyEncoder<>();
        encoderDefault.setCharset(StandardCharsets.UTF_8);
    }

    @AfterEach
    void teardownAfterEach() {
        encoderWithCustomVal = null;
        encoderDefault = null;
    }

    /**
     * Sets the {@code val} field of the provided {@link DummyEncoder} instance.
     *
     * @param encoder the encoder whose field will be modified
     * @param newVal  the new value to assign (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setEncoderVal(DummyEncoder<?> encoder, String newVal) throws Exception {
        Field valField = DummyEncoder.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(encoder, newVal);
    }

    @Test
    void encode_returnsBytesForCustomValue() {
        // GIVEN – set a custom value via reflection
        String custom = "customValue";
        setEncoderVal(encoderWithCustomVal, custom);
        byte[] expectedBytes = custom.getBytes(StandardCharsets.UTF_8);
        // WHEN
        byte[] actual = encoderWithCustomVal.encode(null);
        // THEN
        assertArrayEquals(expectedBytes, actual, "encode() should return the UTF‑8 bytes of the value supplied via reflection");
    }

    @Test
    void encode_returnsBytesForDefaultDummyValue() {
        // GIVEN
        String expectedString = DummyEncoder.DUMMY;
        byte[] expectedBytes = expectedString.getBytes(StandardCharsets.UTF_8);
        // WHEN
        byte[] actual = encoderDefault.encode(null);
        // THEN
        assertArrayEquals(expectedBytes, actual, "encode() should return the UTF‑8 bytes of the default DUMMY constant");
    }

    /**
     * Verify that {@code encode(event)} always returns the UTF‑8 byte representation
     * of the current {@code val} field, regardless of the supplied {@code event}
     * argument.
     *
     * @param eventDescription a textual description of the event (used only for
     *                         readability of the test name)
     * @param eventValue       the actual event instance passed to {@code encode}
     */
    @ParameterizedTest(name = "[{index}] encode({0}) should return DUMMY bytes")
    @CsvSource({ "'null', null", "'anyObject', \"anyObject\"" })
    void encode_returnsDummyBytesRegardlessOfEvent(String eventDescription, String eventValue) {
        // GIVEN – encoder is in its default state (val == DUMMY)
        String expected = DummyEncoder.DUMMY;
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        // WHEN
        byte[] actual = encoderDefault.encode(eventValue);
        // THEN
        assertArrayEquals(expectedBytes, actual, "encode() must return the UTF‑8 bytes of the default DUMMY constant irrespective of the event");
    }

    @Test
    void encode_reflectionChangesVal_customValueReturned() throws Exception {
        // GIVEN – change the package‑private field `val` to a custom string
        String custom = "custom" + CoreConstants.LINE_SEPARATOR;
        setEncoderVal(encoderDefault, custom);
        byte[] expectedBytes = custom.getBytes(StandardCharsets.UTF_8);
        // WHEN
        byte[] actual = encoderDefault.encode(null);
        // THEN
        assertArrayEquals(expectedBytes, actual, "After reflecting a new value into `val`, encode() should return its UTF‑8 bytes");
    }

    @Test
    void encode_whenValIsNull_throwsNullPointerException() throws Exception {
        // GIVEN – set the internal `val` field to null via reflection
        setEncoderVal(encoderDefault, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoderDefault.encode("anyObject"), "If `val` is null, encode() should propagate a NullPointerException");
    }

    /**
     * Returns the UTF‑8 bytes of the current {@code val} field.
     *
     * @param event the event to encode (ignored)
     * @return the byte representation of {@code val}
     * @throws NullPointerException if {@code val} is {@code null}
     */
//     @Override
//     public byte[] encode(E event) {
//         // The actual value is taken from the {@code val} field.
//         // If {@code val} is {@code null} we deliberately let {@code encodeString}
//         // throw a NullPointerException – this matches the expectations of the
//         // test {@code encode_whenValIsNull_throwsNullPointerException}.
//         if (val == null) {
//             return encodeString(null);
//         }
//         return encodeString(val);
//     }

    /**
     * No header for this dummy encoder.
     */
//     @Override
//     public byte[] headerBytes() {
//         return new byte[0];
//     }

    /**
     * No footer for this dummy encoder.
     */
//     @Override
//     public byte[] footerBytes() {
//         return new byte[0];
//     }

    /**
     * Convenience method for the tests – ensures UTF‑8 is the default charset.
     */
//     @Override
//     public void start() {
//         if (getCharset() == null) {
//             setCharset(StandardCharsets.UTF_8);
//         }
//         super.start();
//     }
}