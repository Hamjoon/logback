package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ObjectWriterFactory_newAutoFlushingObjectWriter_Test {

    private ObjectWriterFactory objectWriterFactory;

    @BeforeEach
    void setupBeforeEach() {
        objectWriterFactory = new ObjectWriterFactory();
    }

    /**
     * Supplies the two valid {@link OutputStream} configurations required by the
     * {@code validOutputStream} test.
     *
     * @return a stream of arguments: description, the stream passed to the factory,
     *         and the underlying {@link ByteArrayOutputStream} that we later inspect.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> validOutputStreamProvider() {
        // 1️⃣ plain ByteArrayOutputStream
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        // direct
        OutputStream os1 = baos1;
        // 2️⃣ BufferedOutputStream wrapping a ByteArrayOutputStream
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        OutputStream os2 = new BufferedOutputStream(baos2);
        return Stream.of(arguments("plain ByteArrayOutputStream", os1, baos1), arguments("BufferedOutputStream wrapping ByteArrayOutputStream", os2, baos2));
    }

    /**
     * Verify that {@link ObjectWriterFactory#newAutoFlushingObjectWriter(OutputStream)}
     * returns a non‑null {@link AutoFlushingObjectWriter} and that the writer can
     * successfully serialize and deserialize a simple object.
     */
//     @Test
//     void createsWriterThatCanWriteAndReadObject() throws Exception {
//         // GIVEN – a real output stream that we can later inspect
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         // WHEN – the factory creates the writer
//         AutoFlushingObjectWriter writer = objectWriterFactory.newAutoFlushingObjectWriter(baos);
//         // THEN – the writer must not be null
//         assertNotNull(writer, "Factory should return a non‑null writer");
//         // AND – we can write a serialisable object through the writer
//         String payload = "test-string";
//         writer.writeObject(payload);
//         // ensure data is pushed to the underlying stream
//         writer.flush();
//         // AND – the data can be read back correctly
//         try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
//             Object read = ois.readObject();
//             assertEquals(payload, read, "The object read back must equal the object written");
//         }
//     }

    /**
     * Verify that an {@link IOException} thrown by the supplied {@link OutputStream}
     * propagates out of {@code newAutoFlushingObjectWriter}.
     */
    @Test
    void throwsIOExceptionWhenUnderlyingStreamFails(@Mock OutputStream failingStream) throws Exception {
        // GIVEN – the mock stream throws IOException on any write attempt (ObjectOutputStream writes a header on construction)
        doThrow(new IOException("simulated write failure")).when(failingStream).write(any(byte[].class), anyInt(), anyInt());
        // WHEN / THEN – the factory method must propagate the exception
        IOException ex = assertThrows(IOException.class, () -> objectWriterFactory.newAutoFlushingObjectWriter(failingStream));
        assertTrue(ex.getMessage().contains("simulated write failure"));
    }

    /**
     * Verify that the factory creates a non‑null {@link AutoFlushingObjectWriter}
     * for a plain {@link ByteArrayOutputStream} and for a {@link BufferedOutputStream}
     * that wraps a {@link ByteArrayOutputStream}. The writer must be able to
     * serialise and deserialise an object, and the internal reset frequency must
     * match {@link CoreConstants#OOS_RESET_FREQUENCY}.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("validOutputStreamProvider")
//     void newAutoFlushingObjectWriter_validOutputStream(String description, OutputStream suppliedStream, ByteArrayOutputStream underlyingBaos) throws Exception {
//         // WHEN – create the writer
//         AutoFlushingObjectWriter writer = objectWriterFactory.newAutoFlushingObjectWriter(suppliedStream);
//         // THEN – writer is not null
//         assertNotNull(writer, "Factory must return a non‑null writer");
//         // AND – the writer uses the CoreConstants reset frequency (checked via reflection)
//         Field resetFreqField = AutoFlushingObjectWriter.class.getDeclaredField("resetFrequency");
//         resetFreqField.setAccessible(true);
//         int actualResetFreq = (int) resetFreqField.get(writer);
//         assertEquals(CoreConstants.OOS_RESET_FREQUENCY, actualResetFreq, "Writer should be configured with CoreConstants.OOS_RESET_FREQUENCY");
//         // AND – we can write an object and read it back from the underlying ByteArrayOutputStream
//         String payload = "test-payload";
//         writer.writeObject(payload);
//         // ensure data reaches the underlying stream
//         writer.flush();
//         try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(underlyingBaos.toByteArray()))) {
//             Object read = ois.readObject();
//             assertEquals(payload, read, "Deserialized object must equal the one written");
//         }
//     }

    @Test
    void newAutoFlushingObjectWriter_nullOutputStream() {
        // GIVEN a null OutputStream
        OutputStream nullStream = null;
        // WHEN / THEN – a NullPointerException is thrown (ObjectOutputStream ctor checks null)
        assertThrows(NullPointerException.class, () -> objectWriterFactory.newAutoFlushingObjectWriter(nullStream));
    }

    @Test
    void newAutoFlushingObjectWriter_ioExceptionDuringHeader() {
        // GIVEN – an OutputStream that throws IOException on any write (header write)
        OutputStream failingStream = new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced");
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                throw new IOException("forced");
            }
        };
        // WHEN / THEN – the factory propagates the IOException with the expected message
        IOException ex = assertThrows(IOException.class, () -> objectWriterFactory.newAutoFlushingObjectWriter(failingStream));
        assertTrue(ex.getMessage().contains("forced"), "Exception message should contain the simulated cause");
    }

//     @Test
//     void newAutoFlushingObjectWriter_outputStreamThrowsOnClose() throws Exception {
//         // GIVEN – a stream that works for write/flush but throws on close()
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         OutputStream trickyStream = new OutputStream() {
// 
//             @Override
//             public void write(int b) {
//                 baos.write(b);
//             }
// 
//             @Override
//             public void write(byte[] b, int off, int len) {
//                 baos.write(b, off, len);
//             }
// 
//             @Override
//             public void close() throws IOException {
//                 throw new IOException("close error");
//             }
// 
//             @Override
//             public void flush() {
//                 // no‑op – flushing is harmless
//             }
//         };
//         // WHEN – the factory creates the writer (close() must not be invoked)
//         AutoFlushingObjectWriter writer = objectWriterFactory.newAutoFlushingObjectWriter(trickyStream);
//         // THEN – writer is created successfully
//         assertNotNull(writer, "Writer should be created even if close() fails later");
//         // AND – we can write and read back an object without triggering close()
//         String payload = "close‑test";
//         writer.writeObject(payload);
//         writer.flush();
//         try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
//             Object read = ois.readObject();
//             assertEquals(payload, read, "Object written must be readable despite close() failure");
//         }
//     }
}