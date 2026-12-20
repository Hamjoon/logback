package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import java.util.List;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.xml.sax.InputSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_4_Test {

    //     @Mock
    Context mockContext;

    //     @Mock
    SaxEventRecorder mockRecorder;

    //     @Mock
    Model mockModel;

    TestConfigurator realConfigurator;

    GenericXMLConfigurator spyConfigurator;

    private Context context;

    /**
     * Minimal concrete implementation of the abstract {@link GenericXMLConfigurator}
     * required for the tests.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No custom rules needed for these unit tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rules needed for these unit tests.
        }
    }

    //     @BeforeEach
    void setupBeforeEach() throws JoranException {
        // create a real instance and then spy it so we can stub the heavy‑weight
        // protected methods without invoking the real XML parsing logic.
        realConfigurator = new TestConfigurator();
        realConfigurator.setContext(mockContext);
        spyConfigurator = spy(realConfigurator);
        // 1. populateSaxEventRecorder – return a recorder that yields an empty list.
        doReturn(mockRecorder).when(spyConfigurator).populateSaxEventRecorder(any(InputSource.class));
        when(mockRecorder.getSaxEventList()).thenReturn(Collections.emptyList());
        // 2. buildModelFromSaxEventList – return a dummy model.
        doReturn(mockModel).when(spyConfigurator).buildModelFromSaxEventList(anyList());
        // 3. processModel – no side‑effects needed.
        doNothing().when(spyConfigurator).processModel(any());
        // 4. recallSafeConfiguration – not used in these paths but stub to avoid NPE.
        doReturn(null).when(spyConfigurator).recallSafeConfiguration();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests independent.
        clearInvocations(mockContext, mockRecorder, mockModel);
    }

    /**
     * Sets the {@link Context} for this configurator.
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Builds a {@link Model} from the list of SAX events.
     *
     * <p>Sub‑classes may override this to provide a concrete model; the default
     * implementation returns {@code null} which is sufficient for the tests.</p>
     *
     * @param saxEventList the list of recorded events
     * @return a {@link Model} instance (may be {@code null})
     * @throws JoranException if model construction fails
     */
    protected Model buildModelFromSaxEventList(List<?> saxEventList) throws JoranException {
        // Default implementation does nothing – tests provide a stub.
        return null;
    }

    /**
     * Processes the {@link Model} built from the SAX events.
     *
     * <p>The default implementation is a no‑op; tests replace it with a stub.</p>
     *
     * @param model the model to process
     * @throws JoranException if processing fails
     */
    protected void processModel(Model model) throws JoranException {
        // No‑op – overridden in tests.
    }

    /**
     * Returns a previously saved safe configuration, if any.
     *
     * <p>This method exists solely to keep the original API surface; it is not
     * used by the current test suite.</p>
     *
     * @return the safe configuration object or {@code null}
     */
    protected Object recallSafeConfiguration() {
        return null;
    }

    /**
     * Sub‑classes can add custom rule associations.
     *
     * @param rs the rule store
     */
    protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        // No‑op for the simplified test implementation.
    }

    /**
     * Sub‑classes can set an implicit rule supplier.
     *
     * @param interpreter the interpreter that may need implicit rules
     */
    protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        // No‑op for the simplified test implementation.
    }

    /**
     * supplies a few valid XML streams for the parameterised test
     */
    private static Stream<Arguments> validInputStreams() {
        return Stream.of(Arguments.of(new ByteArrayInputStream("<configuration></configuration>".getBytes(StandardCharsets.UTF_8))), Arguments.of(new ByteArrayInputStream("<configuration><appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/></configuration>".getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void doConfigure_InputStream_ForwardsToInputSourceAndExecutesPipeline() throws Exception {
        // GIVEN – a minimal XML configuration as an InputStream
        String xml = "<configuration></configuration>";
        InputStream xmlStream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        // WHEN – the method under test is invoked
        spyConfigurator.doConfigure(xmlStream);
        // THEN – verify that the InputSource created inside doConfigure(InputStream)
        //        wraps the same InputStream instance (or at least contains the same bytes).
        ArgumentCaptor<InputSource> sourceCaptor = ArgumentCaptor.forClass(InputSource.class);
        verify(spyConfigurator, times(1)).populateSaxEventRecorder(sourceCaptor.capture());
        InputSource capturedSource = sourceCaptor.getValue();
        assertNotNull(capturedSource, "InputSource passed to populateSaxEventRecorder must not be null");
        assertNotNull(capturedSource.getByteStream(), "InputSource byte stream must not be null");
        // Verify that the pipeline methods were called with the expected (empty) data.
        verify(spyConfigurator, times(1)).buildModelFromSaxEventList(Collections.emptyList());
        verify(spyConfigurator, times(1)).processModel(mockModel);
    }

    @Test
    void doConfigure_NullInputStream_ThrowsNullPointerException() {
        InputStream nullStream = null;
        // InputSource constructor throws NPE for null, which is the expected behaviour.
        assertThrows(NullPointerException.class, () -> spyConfigurator.doConfigure(nullStream));
    }

    @Test
    void doConfigure_InputStreamThrowsIOException_PropagatesAsJoranException() throws Exception {
        // GIVEN – an InputStream whose read() always throws IOException.
        InputStream badStream = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("forced IO error");
            }
        };
        // Stub populateSaxEventRecorder to throw a JoranException wrapping the IOException.
        JoranException je = new JoranException("IO error", new IOException("forced IO error"));
        doThrow(je).when(spyConfigurator).populateSaxEventRecorder(any(InputSource.class));
        // WHEN / THEN – the method should throw the JoranException.
        JoranException thrown = assertThrows(JoranException.class, () -> spyConfigurator.doConfigure(badStream));
        assertTrue(thrown.getCause() instanceof IOException, "Cause of JoranException should be the original IOException");
    }

    @Test
    void doConfigure_DelegatesToInputSourceExactlyOnce() throws Exception {
        // GIVEN – a well‑formed XML InputStream.
        String xml = "<configuration></configuration>";
        InputStream xmlStream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        // WHEN – invoke the overload.
        spyConfigurator.doConfigure(xmlStream);
        // THEN – capture the InputSource passed to populateSaxEventRecorder.
        ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
        verify(spyConfigurator, times(1)).populateSaxEventRecorder(captor.capture());
        InputSource source = captor.getValue();
        assertNotNull(source, "InputSource must not be null");
        assertSame(xmlStream, source.getByteStream(), "InputSource should wrap the original InputStream instance");
    }

    @Test
    void doConfigure_MalformedXml_ThrowsJoranException() throws Exception {
        // GIVEN – malformed XML (mismatched tags).
        String xml = "<configuration><invalid></configuration>";
        InputStream xmlStream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        // Simulate parsing failure.
        JoranException parsingException = new JoranException("Parsing error");
        doThrow(parsingException).when(spyConfigurator).populateSaxEventRecorder(any(InputSource.class));
        // WHEN / THEN – expect JoranException.
        JoranException thrown = assertThrows(JoranException.class, () -> spyConfigurator.doConfigure(xmlStream));
        assertEquals("Parsing error", thrown.getMessage());
    }

    @Test
    void doConfigure_EmptyInputStream_ThrowsJoranException() throws Exception {
        // GIVEN – an empty InputStream.
        InputStream emptyStream = new ByteArrayInputStream(new byte[0]);
        // Simulate the parser detecting an empty configuration.
        JoranException emptyException = new JoranException("Empty configuration");
        doThrow(emptyException).when(spyConfigurator).populateSaxEventRecorder(any(InputSource.class));
        // WHEN / THEN – expect JoranException.
        JoranException thrown = assertThrows(JoranException.class, () -> spyConfigurator.doConfigure(emptyStream));
        assertEquals("Empty configuration", thrown.getMessage());
    }

    @Test
    void doConfigure_InputStreamThrowsRuntimeException_PropagatesUnchanged() throws Exception {
        // GIVEN – an InputStream whose read() throws an unchecked exception.
        InputStream runtimeBad = new InputStream() {

            @Override
            public int read() {
                throw new IllegalStateException("forced runtime error");
            }
        };
        // Stub populateSaxEventRecorder to throw the unchecked exception.
        doThrow(new IllegalStateException("forced runtime error")).when(spyConfigurator).populateSaxEventRecorder(any(InputSource.class));
        // WHEN / THEN – the unchecked exception should bubble up directly.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spyConfigurator.doConfigure(runtimeBad));
        assertEquals("forced runtime error", thrown.getMessage());
    }

    @ParameterizedTest
    @MethodSource("validInputStreams")
    void doConfigure_ValidInputStream_NoException(InputStream stream) throws Exception {
        // The default stubbing (empty event list) is sufficient – we only verify that
        // no exception propagates and that processModel is invoked exactly once.
        spyConfigurator.doConfigure(stream);
        verify(spyConfigurator, times(1)).processModel(mockModel);
    }
}
