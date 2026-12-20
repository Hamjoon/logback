import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
// import ch.qos.logback.core.joran.JoranException;
// import ch.qos.logback.core.spi.Context;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_4_Test {

    @Mock
//     Context mockContext;

    TestConfigurator configurator;

    /**
     * Concrete implementation of the abstract class under test.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rules needed for these tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rules needed for these tests.
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // No model handlers needed for these tests.
        }
    }

    /**
     * Simple InputStream that records whether {@code close()} was called.
     */
    class CloseTrackingInputStream extends InputStream {

        private boolean closed = false;

        @Override
        public int read() {
            // end‑of‑stream
            return -1;
        }

        @Override
        public void close() {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
    }

    /**
     * Verifies that {@code doConfigure(InputStream)} delegates to the
     * {@code populateSaxEventRecorder(InputSource)} method with an {@link InputSource}
     * that wraps the supplied {@link InputStream}.  The test uses a spy so that the
     * call can be verified without altering the actual implementation.
     */
    @Test
    void doConfigure_delegatesToPopulateSaxEventRecorder() throws Exception {
        // GIVEN – a simple XML configuration and a spy of the configurator
        String minimalXml = "<configuration></configuration>";
        InputStream xmlStream = new ByteArrayInputStream(minimalXml.getBytes(StandardCharsets.UTF_8));
        TestConfigurator spyConfigurator = spy(configurator);
        // WHEN – the method under test is invoked
        spyConfigurator.doConfigure(xmlStream);
        // THEN – verify that populateSaxEventRecorder was called exactly once
        // with an InputSource whose byte stream is the same instance we passed.
        ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
        verify(spyConfigurator, times(1)).populateSaxEventRecorder(captor.capture());
        InputSource capturedSource = captor.getValue();
        assertNotNull(capturedSource, "InputSource passed to populateSaxEventRecorder must not be null");
        assertSame(xmlStream, capturedSource.getByteStream(), "The InputSource should wrap the original InputStream");
        assertNull(capturedSource.getSystemId(), "The InputSource should not have a systemId when created from an InputStream");
    }

    /**
     * Ensures that a well‑formed XML configuration does not cause an exception
     * during processing.  This is a smoke‑test that the whole configuration
     * pipeline can run with the minimal concrete implementation.
     */
    @Test
    void doConfigure_processesValidXmlWithoutException() throws Exception {
        // GIVEN – a minimal but well‑formed configuration
        String xml = "<configuration></configuration>";
        InputStream stream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        // WHEN / THEN – no exception should be thrown
        assertDoesNotThrow(() -> configurator.doConfigure(stream));
    }

    /**
     * Passing {@code null} as the InputStream should result in a
     * {@link NullPointerException} because the underlying {@link InputSource}
     * constructor receives a null byte stream and the parser later dereferences it.
     */
    @Test
    void doConfigure_nullInputStream_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> configurator.doConfigure((InputStream) null));
    }

    /**
     * An empty InputStream (zero bytes) cannot be parsed into a valid configuration.
     * The implementation is expected to raise a {@link JoranException}.
     */
//     @Test
//     void doConfigure_emptyInputStream_throwsJoranException() {
//         InputStream empty = new ByteArrayInputStream(new byte[0]);
//         assertThrows(JoranException.class, () -> configurator.doConfigure(empty));
//     }

    /**
     * Verify that {@code doConfigure(InputStream)} does **not** close the supplied
     * stream. The custom {@link InputStream} records whether {@code close()} was
     * invoked.
     */
    @Test
    void doConfigure_doesNotCloseSuppliedStream() throws Exception {
        CloseTrackingInputStream tracking = new CloseTrackingInputStream();
        // The XML is empty but still well‑formed enough to trigger parsing.
        InputStream xml = new ByteArrayInputStream("<configuration></configuration>".getBytes(StandardCharsets.UTF_8));
        // Wrap the tracking stream in a delegating stream that forwards reads to the XML data.
        InputStream delegating = new InputStream() {

            @Override
            public int read() throws IOException {
                return xml.read();
            }

            @Override
            public void close() throws IOException {
                // delegate close tracking
                tracking.close();
            }
        };
        // Execute – no exception expected.
        assertDoesNotThrow(() -> configurator.doConfigure(delegating));
        // Verify that close() was never called.
        assertFalse(tracking.isClosed(), "doConfigure must not close the supplied InputStream");
    }

    /**
     * When the XML is malformed, parsing should fail and a {@link JoranException}
     * (caused by a {@link org.xml.sax.SAXParseException}) must be propagated.
     */
//     @Test
//     void doConfigure_malformedXml_throwsJoranException() {
//         String malformed = "<configuration><unclosedTag></configuration>";
//         InputStream stream = new ByteArrayInputStream(malformed.getBytes(StandardCharsets.UTF_8));
//         JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(stream));
//         assertNotNull(ex.getCause(), "JoranException should have a cause");
//         assertTrue(ex.getCause() instanceof SAXParseException, "Cause should be a SAXParseException for malformed XML");
//     }

    /**
     * Supplying an already‑closed {@link InputStream} should cause an {@link IOException}
     * during reading, which the configurator must wrap in a {@link JoranException}.
     */
//     @Test
//     void doConfigure_closedStream_throwsJoranException() throws IOException {
//         InputStream closed = new ByteArrayInputStream("<configuration></configuration>".getBytes(StandardCharsets.UTF_8));
//         // close it before use
//         closed.close();
//         JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(closed));
//         assertNotNull(ex.getCause(), "JoranException should have a cause");
//         assertTrue(ex.getCause() instanceof IOException, "Cause should be an IOException because the stream is closed");
//     }

    /**
     * A custom {@link InputStream} that throws an {@link IOException} on any read
     * operation. The configurator must wrap this in a {@link JoranException}.
     */
//     @Test
//     void doConfigure_ioExceptionDuringRead_throwsJoranException() {
//         InputStream faulty = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 throw new IOException("forced read error");
//             }
//         };
//         JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(faulty));
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IOException);
//         assertEquals("forced read error", ex.getCause().getMessage());
//     }

    /**
     * A custom {@link InputStream} that throws an unchecked {@link IllegalStateException}
     * during read. The unchecked exception must be wrapped in a {@link JoranException}.
     */
//     @Test
//     void doConfigure_uncheckedExceptionDuringRead_throwsJoranException() {
//         InputStream faulty = new InputStream() {
// 
//             @Override
//             public int read() {
//                 throw new IllegalStateException("forced unchecked");
//             }
//         };
//         JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(faulty));
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IllegalStateException);
//         assertEquals("forced unchecked", ex.getCause().getMessage());
//     }

    /**
     * Stream that returns a valid XML prefix and then throws an {@link IOException}
     * on subsequent reads. Parsing should abort and the IOException must be wrapped.
     */
//     @Test
//     void doConfigure_partialReadThenIOException_throwsJoranException() {
//         InputStream partial = new InputStream() {
// 
//             private final byte[] data = "<configuration>".getBytes(StandardCharsets.UTF_8);
// 
//             private int pos = 0;
// 
//             @Override
//             public int read() throws IOException {
//                 if (pos < data.length) {
//                     return data[pos++] & 0xff;
//                 }
//                 throw new IOException("forced mid‑read error");
//             }
//         };
//         JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(partial));
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IOException);
//         assertEquals("forced mid‑read error", ex.getCause().getMessage());
//     }

    /**
     * Verify that a relatively large but well‑formed XML document can be processed
     * without throwing any exception. This guards against buffer‑size or recursion
     * issues inside the parser.
     */
    @Test
    void doConfigure_largeXml_noException() {
        StringBuilder sb = new StringBuilder();
        sb.append("<configuration>");
        for (int i = 0; i < 10000; i++) {
            sb.append("<element/>");
        }
        sb.append("</configuration>");
        InputStream large = new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8));
        assertDoesNotThrow(() -> configurator.doConfigure(large));
    }
}