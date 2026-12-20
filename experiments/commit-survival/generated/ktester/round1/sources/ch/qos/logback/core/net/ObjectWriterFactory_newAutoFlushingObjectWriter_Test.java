package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObjectWriterFactory_newAutoFlushingObjectWriter_Test {

    /**
     * Instance of the class under test.
     */
    private ObjectWriterFactory factory;

    /**
     * A byte‑backed stream used as the destination for the writer.
     */
    private ByteArrayOutputStream byteArrayOutputStream;

    @BeforeEach
    void setupBeforeEach() {
        factory = new ObjectWriterFactory();
        byteArrayOutputStream = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the stream to release any native resources.
        byteArrayOutputStream.close();
    }

    /**
     * Supplies a stream of different {@link OutputStream} instances that are
     * expected to work with the factory.
     */
    static Stream<OutputStream> successfulOutputStreamProvider() {
        return Stream.of(new ByteArrayOutputStream(), new BufferedOutputStream(new ByteArrayOutputStream()), new DataOutputStream(new ByteArrayOutputStream()));
    }

//     @Test
//     void newAutoFlushingObjectWriter_returnsWriterThatCanWriteObject() throws Exception {
//         // ----- given -------------------------------------------------
//         OutputStream os = byteArrayOutputStream;
//         // ----- when --------------------------------------------------
//         // Use the concrete AutoFlushingObjectWriter which provides writeObject and flush.
//         AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(os);
//         // ----- then --------------------------------------------------
//         assertNotNull(writer, "Factory should return a non‑null writer");
//         // Write a simple object and flush the writer.
//         String expected = "testString";
//         writer.writeObject(expected);
//         writer.flush();
//         // Verify that the object can be read back from the underlying stream.
//         try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(byteArrayOutputStream.toByteArray()))) {
//             Object actual = ois.readObject();
//             assertEquals(expected, actual, "The object read back must match the object written");
//         }
//     }

    /**
     * Parameterized test that the factory successfully creates a writer for
     * several {@link OutputStream} implementations.
     *
     * @param os the {@link OutputStream} supplied to the factory
     */
//     @ParameterizedTest(name = "[{index}] OutputStream = {0}")
//     @MethodSource("successfulOutputStreamProvider")
//     void newAutoFlushingObjectWriter_successfulCreation(OutputStream os) throws Exception {
//         // When
//         AutoFlushingObjectWriter writer = factory.newAutoFlushingObjectWriter(os);
//         // Then
//         assertNotNull(writer, "Factory should return a non‑null writer for any valid OutputStream");
//         // Basic sanity check: writer must be able to write something.
//         writer.writeObject(42);
//         writer.flush();
//     }

    /**
     * Ensures that an {@link IOException} thrown while constructing the
     * {@link ObjectOutputStream} (i.e., while writing the stream header) is
     * propagated to the caller.
     *
     * @param failingStream a mocked {@link OutputStream} that throws IOException
     *                      on any write operation
     */
    @Test
    void newAutoFlushingObjectWriter_propagatesIOException(@Mock OutputStream failingStream) throws Exception {
        // Simulate a failure when ObjectOutputStream tries to write the header.
        doThrow(new IOException("simulated write failure")).when(failingStream).write(any(byte[].class), anyInt(), anyInt());
        // The factory should re‑throw the IOException.
        IOException thrown = assertThrows(IOException.class, () -> factory.newAutoFlushingObjectWriter(failingStream), "Factory must propagate IOException from the underlying stream");
        assertTrue(thrown.getMessage().contains("simulated write failure"));
    }

    /**
     * Verifies that passing {@code null} as the output stream results in a
     * {@link NullPointerException}. The JDK's {@link ObjectOutputStream}
     * constructor throws NPE for a null underlying stream, which we forward.
     */
    @Test
    void newAutoFlushingObjectWriter_nullOutputStream_throwsNPE() {
        assertThrows(NullPointerException.class, () -> factory.newAutoFlushingObjectWriter(null), "Factory should throw NullPointerException when given a null OutputStream");
    }
}