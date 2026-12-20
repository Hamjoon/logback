package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.stream.Stream;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.event.SaxEvent;
// <-- added
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_6_Test {

    @Mock
    private SaxEventRecorder // used to stub populateSaxEventRecorder
    mockRecorder;

    private MinimalConfigurator realConfigurator;

    private MinimalConfigurator spyConfigurator;

    /**
     * Concrete configurator used only for testing.
     */
    static class MinimalConfigurator extends GenericXMLConfigurator {

        // Ensure a non‑null Context is available; otherwise GenericXMLConfigurator
        // will throw a NullPointerException when it tries to fire configuration events.
        public MinimalConfigurator() {
            // ContextBase is the standard concrete implementation of Context.
            setContext(new ContextBase());
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            // no‑op
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op
        }

        @Override
        public void processModel(Model model) {
            // no‑op
        }

        @Override
        public Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) throws JoranException {
            // not needed for this test
            return null;
        }

        @Override
        protected void buildModelInterpretationContext() {
            // no‑op
        }

        @Override
        protected void buildSaxEventInterpreter(List<SaxEvent> saxEvents) {
            // no‑op
        }

        @Override
        public Model recallSafeConfiguration() {
            return null;
        }

        @Override
        public void registerSafeConfiguration(Model top) {
            // no‑op
        }

        @Override
        protected void sanityCheck(Model topModel) {
            // no‑op
        }

        @Override
        public void setContext(Context context) {
            // delegate to super for completeness
            super.setContext(context);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a real instance and then spy on it so we can verify interactions.
        realConfigurator = new MinimalConfigurator();
        // Inject a mock recorder via spying on the public method that creates it.
        spyConfigurator = spy(realConfigurator);
        // Stub the method that would otherwise try to parse the XML.
        // Use a lenient stub because some tests replace this stub with a different behavior
        // (e.g., doThrow) and the original stub would otherwise be considered unused.
        lenient().doReturn(mockRecorder).when(spyConfigurator).populateSaxEventRecorder(any(InputSource.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination.
        clearInvocations(mockRecorder);
    }

    /**
     * Verifies that {@code doConfigure(InputStream, String)} creates an {@link InputSource}
     * whose {@code systemId} matches the supplied argument and forwards it to the
     * {@code doConfigure(InputSource)} implementation (indirectly verified by the call to
     * {@code populateSaxEventRecorder}).
     */
    @Test
    void testDoConfigureInputStreamSetsSystemId() throws Exception {
        // GIVEN
        String expectedSystemId = "classpath:/logback-test.xml";
        InputStream dummyStream = new ByteArrayInputStream("<configuration></configuration>".getBytes());
        // WHEN
        spyConfigurator.doConfigure(dummyStream, expectedSystemId);
        // THEN
        // Capture the InputSource that was passed to populateSaxEventRecorder.
        ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
        verify(spyConfigurator, times(1)).populateSaxEventRecorder(captor.capture());
        InputSource captured = captor.getValue();
        assertNotNull(captured, "InputSource should not be null");
        assertEquals(expectedSystemId, captured.getSystemId(), "The systemId of the InputSource must be the one supplied to doConfigure");
        // Also verify that the underlying InputStream is the same instance we passed.
        assertSame(dummyStream, captured.getByteStream(), "The InputSource must wrap the original InputStream");
    }

    @Test
    void testDoConfigureNullSystemId() throws Exception {
        String systemId = null;
        InputStream stream = new ByteArrayInputStream("<configuration></configuration>".getBytes());
        spyConfigurator.doConfigure(stream, systemId);
        ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
        verify(spyConfigurator).populateSaxEventRecorder(captor.capture());
        InputSource captured = captor.getValue();
        assertNotNull(captured);
        assertNull(captured.getSystemId(), "systemId should remain null");
        assertSame(stream, captured.getByteStream());
    }

    @Test
    void testDoConfigureNullInputStream() throws Exception {
        InputStream stream = null;
        String systemId = "http://example.com/config.xml";
        spyConfigurator.doConfigure(stream, systemId);
        ArgumentCaptor<InputSource> captor = ArgumentCaptor.forClass(InputSource.class);
        verify(spyConfigurator).populateSaxEventRecorder(captor.capture());
        InputSource captured = captor.getValue();
        assertNotNull(captured);
        assertEquals(systemId, captured.getSystemId());
        assertNull(captured.getByteStream(), "byteStream should be null when inputStream is null");
    }

    @Test
    void testDoConfigureDoesNotCloseInputStream() throws Exception {
        InputStream stream = new ByteArrayInputStream("<configuration></configuration>".getBytes());
        String systemId = "classpath:/config.xml";
        spyConfigurator.doConfigure(stream, systemId);
        // The stream must stay open – available() should be > 0.
        assertTrue(stream.available() > 0, "InputStream must remain open after configuration");
    }

    @Test
    void testDoConfigureDownstreamJoranExceptionPropagated() throws Exception {
        // malformed
        InputStream badXml = new ByteArrayInputStream("<configuration>".getBytes());
        String systemId = "file:/tmp/bad-config.xml";
        // Force populateSaxEventRecorder to throw JoranException to simulate parsing failure.
        doThrow(new JoranException("parsing error")).when(spyConfigurator).populateSaxEventRecorder(any(InputSource.class));
        JoranException thrown = assertThrows(JoranException.class, () -> spyConfigurator.doConfigure(badXml, systemId), "JoranException must propagate");
        assertEquals("parsing error", thrown.getMessage());
    }

    @Test
    void testDoConfigureDownstreamRuntimeExceptionPropagated() throws Exception {
        InputStream stream = new ByteArrayInputStream("<configuration></configuration>".getBytes());
        String systemId = "trigger-runtime-exception";
        // Simulate unchecked exception downstream.
        doThrow(new IllegalStateException("runtime failure")).when(spyConfigurator).populateSaxEventRecorder(any(InputSource.class));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spyConfigurator.doConfigure(stream, systemId), "RuntimeException must propagate unchanged");
        assertEquals("runtime failure", thrown.getMessage());
    }

    @Test
    void testDoConfigureBothNullTriggersJoranException() throws Exception {
        InputStream stream = null;
        String systemId = null;
        // Simulate that downstream cannot handle a completely empty InputSource.
        doThrow(new JoranException("no source")).when(spyConfigurator).populateSaxEventRecorder(any(InputSource.class));
        JoranException thrown = assertThrows(JoranException.class, () -> spyConfigurator.doConfigure(stream, systemId), "JoranException expected when both arguments are null");
        assertEquals("no source", thrown.getMessage());
    }

    @Test
    void testDoConfigureClosedStreamThrowsJoranException() throws Exception {
        ByteArrayInputStream stream = new ByteArrayInputStream("<configuration></configuration>".getBytes());
        // close before passing
        stream.close();
        String systemId = "file:/tmp/closed-stream.xml";
        // Simulate downstream I/O failure due to closed stream.
        doThrow(new JoranException("stream closed")).when(spyConfigurator).populateSaxEventRecorder(any(InputSource.class));
        JoranException thrown = assertThrows(JoranException.class, () -> spyConfigurator.doConfigure(stream, systemId), "JoranException must be thrown when underlying stream is closed");
        assertEquals("stream closed", thrown.getMessage());
    }
}
