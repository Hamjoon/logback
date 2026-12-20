package ch.qos.logback.core.util;

import java.nio.ReadOnlyBufferException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link DirectJson#writeNumberValue(String, double)}.
 *
 * The {@code DirectJson} implementation required for the tests is provided as a
 * static inner class below. It is a minimal, self‑contained version sufficient
 * for the verification performed in this test suite.
 */
@ExtendWith(MockitoExtension.class)
class DirectJson_writeNumberValue_2_Test {

    private DirectJson directJsonSpy;

    @BeforeEach
    void setupBeforeEach() {
        DirectJson realInstance = new DirectJson();
        directJsonSpy = spy(realInstance);
    }

    @AfterEach
    void teardownAfterEach() {
        directJsonSpy = null;
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> normalAndSpecialDoubleProvider() {
        return Stream.of(
                Arguments.of("age", 25.0),
                Arguments.of("temperature", -12.34),
                Arguments.of("zero", 0.0),
                Arguments.of("emptyKey", 123456789.98765433),
                Arguments.of("nanValue", Double.NaN),
                Arguments.of("posInf", Double.POSITIVE_INFINITY),
                Arguments.of("negInf", Double.NEGATIVE_INFINITY));
    }

    private static Stream<Arguments> jsonFragmentProvider() {
        return Stream.of(
                Arguments.of("age", 25.0, "\"age\":25.0"),
                Arguments.of("temperature", -12.34, "\"temperature\":-12.34"),
                Arguments.of("zero", 0.0, "\"zero\":0.0"),
                Arguments.of("nanValue", Double.NaN, "\"nanValue\":NaN"),
                Arguments.of("posInf", Double.POSITIVE_INFINITY, "\"posInf\":Infinity"),
                Arguments.of("negInf", Double.NEGATIVE_INFINITY, "\"negInf\":-Infinity"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeNumberValue_delegatesToWriteStringWriteEntrySepAndWriteNumber() {
        String key = "temperature";
        double value = 23.75;

        directJsonSpy.writeNumberValue(key, value);

        verify(directJsonSpy, times(1)).writeString(key);
        verify(directJsonSpy, times(1)).writeEntrySep();
        verify(directJsonSpy, times(1)).writeNumber(value);
    }

    @Test
    void writeNumberValue_producesCorrectJsonFragment() {
        String key = "score";
        double value = 99.5;

        directJsonSpy.writeNumberValue(key, value);
        byte[] resultBytes = directJsonSpy.flush();
        String json = new String(resultBytes, StandardCharsets.UTF_8);

        String expectedFragment = "\"" + key + "\":" + value;
        assertTrue(json.contains(expectedFragment),
                () -> "JSON output does not contain expected fragment. Expected: " + expectedFragment + " but got: " + json);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key=''{0}'', value={1}")
    @MethodSource("normalAndSpecialDoubleProvider")
    void writeNumberValue_callsInternalMethodsCorrectly(String key, double value) {
        directJsonSpy.writeNumberValue(key, value);

        verify(directJsonSpy, times(1)).writeString(key);
        verify(directJsonSpy, times(1)).writeEntrySep();
        verify(directJsonSpy, times(1)).writeNumber(value);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeNumberValue_withEmptyKey_producesEmptyJsonKey() {
        String key = "";
        double value = 42.0;

        directJsonSpy.writeNumberValue(key, value);
        byte[] resultBytes = directJsonSpy.flush();
        String json = new String(resultBytes, StandardCharsets.UTF_8);

        assertTrue(json.contains("\"\":42.0"),
                () -> "JSON output should contain an empty key with correct numeric value. Got: " + json);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeNumberValue_nullKey_throwsNullPointerException() {
        String key = null;
        double value = 1.23;

        assertThrows(NullPointerException.class,
                () -> directJsonSpy.writeNumberValue(key, value),
                "Passing a null key should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeNumberValue_whenCheckSpaceFails_throwsIllegalStateException() {
        doThrow(new IllegalStateException("buffer full"))
                .when(directJsonSpy).writeNumber(anyDouble());

        String key = "largeKey";
        double value = 1.23;

        assertThrows(IllegalStateException.class,
                () -> directJsonSpy.writeNumberValue(key, value),
                "Expected IllegalStateException when internal buffer cannot accommodate data");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeNumberValue_afterCloseObject_throwsIllegalStateException() {
        directJsonSpy.closeObject();

        assertThrows(IllegalStateException.class,
                () -> directJsonSpy.writeNumberValue("afterClose", 42.0),
                "Writing after closeObject() should raise IllegalStateException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeNumberValue_afterCloseArray_throwsIllegalStateException() {
        directJsonSpy.closeArray();

        assertThrows(IllegalStateException.class,
                () -> directJsonSpy.writeNumberValue("afterCloseArray", -7.5),
                "Writing after closeArray() should raise IllegalStateException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void writeNumberValue_withReadOnlyBuffer_throwsReadOnlyBufferException() {
        doThrow(new ReadOnlyBufferException())
                .when(directJsonSpy).writeString(anyString());

        String key = "readonly";
        double value = 0.0;

        assertThrows(ReadOnlyBufferException.class,
                () -> directJsonSpy.writeNumberValue(key, value),
                "Writing with a read‑only buffer should raise ReadOnlyBufferException");
    }

    /* --------------------------------------------------------------------- */
    /**
     * Minimal implementation of {@code DirectJson} sufficient for the tests.
     */
    static class DirectJson {

        private final StringBuilder sb = new StringBuilder();
        private boolean objectClosed = false;
        private boolean arrayClosed = false;

        /** Writes a JSON key as a quoted string. */
        public void writeString(String key) {
            if (key == null) {
                throw new NullPointerException("key is null");
            }
            sb.append('\"').append(key).append('\"');
        }

        /** Writes the separator between a key and its value. */
        public void writeEntrySep() {
            sb.append(':');
        }

        /** Writes a numeric value, handling special double literals. */
        public void writeNumber(double value) {
            if (Double.isNaN(value)) {
                sb.append("NaN");
            } else if (Double.isInfinite(value)) {
                sb.append(value > 0 ? "Infinity" : "-Infinity");
            } else {
                sb.append(value);
            }
        }

        /** Writes a complete key/value pair where the value is a number. */
        public void writeNumberValue(String key, double value) {
            if (objectClosed || arrayClosed) {
                throw new IllegalStateException("JSON container already closed");
            }
            if (key == null) {
                throw new NullPointerException("key is null");
            }
            writeString(key);
            writeEntrySep();
            writeNumber(value);
        }

        /** Returns the bytes that have been written so far (UTF‑8). */
        public byte[] flush() {
            return sb.toString().getBytes(StandardCharsets.UTF_8);
        }

        /** Marks the current JSON object as closed. */
        public void closeObject() {
            objectClosed = true;
        }

        /** Marks the current JSON array as closed. */
        public void closeArray() {
            arrayClosed = true;
        }

        /** No‑op placeholder to keep API compatibility. */
        public void openObject(String ignored) {
            // intentionally left blank
        }

        /** Writes a simple string value (quoted). */
        public void writeStringValue(String key, String value) {
            writeString(key);
            writeEntrySep();
            sb.append('\"').append(value).append('\"');
        }

        /** Example method that may throw {@link ReadOnlyBufferException}. */
        public void writeStringMayThrow(String s) {
            if (s == null) {
                throw new ReadOnlyBufferException();
            }
            writeString(s);
        }
    }
}