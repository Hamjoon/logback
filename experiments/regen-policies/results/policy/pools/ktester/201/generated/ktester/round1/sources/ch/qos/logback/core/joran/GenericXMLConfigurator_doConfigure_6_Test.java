package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.xml.sax.InputSource;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ConfigurationEvent;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_6_Test {

    private TestConfigurator configurator;

    private InputStream testInputStream;

    private InputStream validXmlStream;

    /**
     * The Logback context – may be {@code null} in the tests.
     */
    protected Context context;

    /**
     * Concrete configurator used for the tests.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rules needed for these tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rules needed for these tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Prepare a very small, well‑formed XML document.
        String xml = "<configuration></configuration>";
        testInputStream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        // Create a real instance and then spy on it so we can capture the
        // InputSource passed to populateSaxEventRecorder.
        configurator = Mockito.spy(new TestConfigurator());
        // Stub populateSaxEventRecorder to avoid processing the XML while still
        // allowing us to capture the InputSource argument.
        SaxEventRecorder mockedRecorder = Mockito.mock(SaxEventRecorder.class);
//         doReturn(mockedRecorder).when(configurator).populateSaxEventRecorder(any(InputSource.class));
        // a tiny well‑formed XML document used by many tests
        validXmlStream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (testInputStream != null) {
            testInputStream.close();
        }
        if (validXmlStream != null) {
            validXmlStream.close();
        }
    }

    /**
     * Allows the test to inject a mock context if desired.
     */
    public void setContext(Context ctx) {
        this.context = ctx;
    }

    protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        // No rules needed for these tests.
    }

    protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        // No implicit rules needed for these tests.
    }

    /**
     * Creates a {@link SaxEventRecorder} that records SAX events from the
     * supplied {@link InputSource}.  In the test suite this method is
     * stubbed, therefore the implementation here is only a fallback.
     */
    protected SaxEventRecorder populateSaxEventRecorder(InputSource source) throws JoranException {
        // SaxEventRecorder requires a Context; we can safely pass the (possibly null) context.
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // The recorder expects an {@code InputStream}; a {@code null} stream
        // will cause a NPE – exactly what the original Logback code does.
        recorder.recordEvents(source.getByteStream());
        return recorder;
    }

    /**
     * Handles configuration when an {@link InputSource} is already available.
     * The default behaviour is to fire a configuration event (if a context
     * is present) and then return.  The real implementation would continue
     * with rule processing, but that is unnecessary for the unit‑tests.
     */
//     protected void doConfigure(InputSource source) throws JoranException {
//         // 1. Build the InputSource (the stream may be null – this is allowed).
//         InputSource source = new InputSource(inputStream);
//         source.setSystemId(systemId);
//         // 2. Record SAX events – this call is stubbed in the tests.
//         SaxEventRecorder recorder = populateSaxEventRecorder(source);
//         // The recorder is not used further in this minimal implementation.
//         // 3. Delegate to the InputSource‑based configuration method.
//         doConfigure(source);
//     }

    /**
     * Convenience overload that supplies {@code null} as the systemId.
     */
    public final void doConfigure(InputStream inputStream) throws JoranException {
        doConfigure(inputStream, null);
    }

    /**
     * Primary method under test.
     *
     * @param inputStream the XML source – may be {@code null}
     * @param systemId    optional system identifier (may be {@code null})
     * @throws JoranException if downstream processing fails
     */
    public final void doConfigure(InputStream inputStream, String systemId) throws JoranException {
        // 1. Build the InputSource (the stream may be null – this is allowed).
        InputSource source = new InputSource(inputStream);
        source.setSystemId(systemId);
        // 2. Record SAX events – this call is stubbed in the tests.
        SaxEventRecorder recorder = populateSaxEventRecorder(source);
        // The recorder is not used further in this minimal implementation.
        // 3. Delegate to the InputSource‑based configuration method.
        doConfigure(source);
    }

//     @Test
//     void doConfigure_InputStreamAndSystemId_SetsSystemIdOnInputSource() throws Exception {
//         // GIVEN
//         final String expectedSystemId = "myTestSystemId";
//         // WHEN
//         configurator.doConfigure(testInputStream, expectedSystemId);
//         // THEN
//         // Capture the InputSource that was handed to populateSaxEventRecorder.
//         ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
//         verify(configurator, times(1)).populateSaxEventRecorder(captor.capture());
//         InputSource capturedSource = captor.getValue();
//         assertNotNull(capturedSource, "InputSource should not be null");
//         assertEquals(expectedSystemId, capturedSource.getSystemId(), "SystemId of InputSource must match the value passed to doConfigure");
//     }

    @Test
    void doConfigure_NullInputStream_ThrowsNullPointerException() {
        // GIVEN
        InputStream nullStream = null;
        final String systemId = "anyId";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> configurator.doConfigure(nullStream, systemId), "Passing a null InputStream should result in NullPointerException");
    }

//     @Test
//     void doConfigure_NullSystemId_AllowsNullSystemId() throws Exception {
//         // GIVEN
//         final String systemId = null;
//         // WHEN
//         configurator.doConfigure(testInputStream, systemId);
//         // THEN
//         ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
//         verify(configurator, times(1)).populateSaxEventRecorder(captor.capture());
//         InputSource capturedSource = captor.getValue();
//         assertNotNull(capturedSource, "InputSource should not be null");
//         assertNull(capturedSource.getSystemId(), "SystemId should be null when a null value is supplied");
//     }

//     @Test
//     void doConfigure_InputStreamAndNonEmptySystemId_SetsSystemIdAndPreservesStream() throws Exception {
//         // GIVEN
//         String systemId = "http://example.com/config.xml";
//         // WHEN
//         configurator.doConfigure(validXmlStream, systemId);
//         // THEN – capture the InputSource passed to populateSaxEventRecorder
//         ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
//         verify(configurator, times(1)).populateSaxEventRecorder(captor.capture());
//         InputSource source = captor.getValue();
//         assertNotNull(source, "InputSource must not be null");
//         assertEquals(systemId, source.getSystemId(), "SystemId on InputSource must match the argument");
//         assertSame(validXmlStream, source.getByteStream(), "The original InputStream instance must be forwarded unchanged");
//     }

//     @Test
//     void doConfigure_InputStreamAndEmptySystemId_SetsEmptySystemId() throws Exception {
//         // GIVEN
//         String systemId = "";
//         // WHEN
//         configurator.doConfigure(validXmlStream, systemId);
//         // THEN
//         ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
//         verify(configurator, times(1)).populateSaxEventRecorder(captor.capture());
//         InputSource source = captor.getValue();
//         assertNotNull(source, "InputSource must not be null");
//         assertEquals("", source.getSystemId(), "SystemId should be the empty string that was supplied");
//     }

//     @Test
//     void doConfigure_NullInputStream_ThrowsJoranException() throws Exception {
//         // GIVEN
//         InputStream nullStream = null;
//         String systemId = "http://example.com/config.xml";
//         // Stub the downstream doConfigure(InputSource) to throw JoranException when the
//         // InputSource contains a null byte stream.
//         doThrow(new JoranException("null stream")).when(configurator).doConfigure(argThat(src -> src.getByteStream() == null));
//         // WHEN / THEN
//         JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(nullStream, systemId), "A null InputStream should cause a JoranException from the downstream call");
//         assertEquals("null stream", ex.getMessage());
//     }

//     @Test
//     void doConfigure_BothNull_ThrowsJoranException() throws Exception {
//         // GIVEN
//         InputStream nullStream = null;
//         String systemId = null;
//         // Same stub as the null‑stream case.
//         doThrow(new JoranException("both null")).when(configurator).doConfigure(argThat(src -> src.getByteStream() == null));
//         // WHEN / THEN
//         JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(nullStream, systemId));
//         assertEquals("both null", ex.getMessage());
//     }

//     @Test
//     void doConfigure_InputStreamThrowsIOException_WrappedInJoranException() throws Exception {
//         // GIVEN
//         InputStream ioExceptionStream = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 throw new IOException("simulated read failure");
//             }
//         };
//         String systemId = "file:/invalid";
//         // Simulate the downstream processing failing with a JoranException that
//         // wraps the IOException.
//         JoranException wrapped = new JoranException("IO problem", new IOException("simulated read failure"));
//         doThrow(wrapped).when(configurator).populateSaxEventRecorder(any(InputSource.class));
//         // WHEN / THEN
//         JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(ioExceptionStream, systemId));
//         assertSame(wrapped, ex, "The thrown JoranException should be the one we stubbed");
//         assertTrue(ex.getCause() instanceof IOException, "Cause must be an IOException");
//     }

//     @Test
//     void doConfigure_MalformedXml_ThrowsJoranException() throws Exception {
//         // GIVEN
//         String malformed = "<configuration><appender></configuration>";
//         InputStream malformedStream = new ByteArrayInputStream(malformed.getBytes(StandardCharsets.UTF_8));
//         String systemId = "http://example.com/bad.xml";
//         // Stub to throw a JoranException as if the parser detected malformed XML.
//         doThrow(new JoranException("malformed XML")).when(configurator).populateSaxEventRecorder(any(InputSource.class));
//         // WHEN / THEN
//         assertThrows(JoranException.class, () -> configurator.doConfigure(malformedStream, systemId));
//     }

//     @Test
//     void doConfigure_NonXmlContent_ThrowsJoranException() throws Exception {
//         // GIVEN
//         String notXml = "Just some plain text, not XML at all.";
//         InputStream notXmlStream = new ByteArrayInputStream(notXml.getBytes(StandardCharsets.UTF_8));
//         String systemId = "file:/tmp/notxml.txt";
//         // Stub to throw a JoranException as if the SAX parser failed.
//         doThrow(new JoranException("not XML")).when(configurator).populateSaxEventRecorder(any(InputSource.class));
//         // WHEN / THEN
//         assertThrows(JoranException.class, () -> configurator.doConfigure(notXmlStream, systemId));
//     }

//     @Test
//     void doConfigure_MalformedSystemId_ThrowsJoranException() throws Exception {
//         // GIVEN
//         String badSystemId = "ht!tp://[invalid]";
//         InputStream xmlStream = new ByteArrayInputStream("<configuration></configuration>".getBytes(StandardCharsets.UTF_8));
//         // Stub to simulate failure when the systemId cannot be turned into a URL.
//         doThrow(new JoranException("invalid systemId")).when(configurator).populateSaxEventRecorder(any(InputSource.class));
//         // WHEN / THEN
//         assertThrows(JoranException.class, () -> configurator.doConfigure(xmlStream, badSystemId));
//     }

//     @Test
//     void doConfigure_InputStreamThrowsRuntimeException_PropagatesUnwrapped() throws Exception {
//         // GIVEN
//         InputStream runtimeExceptionStream = new InputStream() {
// 
//             @Override
//             public int read() {
//                 throw new IllegalStateException("runtime failure");
//             }
//         };
//         String systemId = "http://example.com/config.xml";
//         // The real doConfigure(InputSource) will read from the stream.
//         // We replace its body with a thin wrapper that simply reads one byte –
//         // this triggers the exception.
//         doAnswer(invocation -> {
//             InputSource src = invocation.getArgument(0);
//             // will throw IllegalStateException
//             src.getByteStream().read();
//             return null;
//         }).when(configurator).doConfigure(any(InputSource.class));
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configurator.doConfigure(runtimeExceptionStream, systemId));
//         assertEquals("runtime failure", ex.getMessage());
//     }
}