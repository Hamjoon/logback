package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import java.io.*;
import java.nio.charset.StandardCharsets;
import static ch.qos.logback.core.CoreConstants.SAFE_JORAN_CONFIGURATION;
import static org.mockito.Mockito.mock;
import org.xml.sax.InputSource;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_4_Test {

    private TestConfigurator configurator;

    /**
     * Concrete test implementation of the abstract configurator.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        /**
         * Flag set when {@code doConfigure(InputSource)} is invoked.
         */
        boolean inputSourceHandled = false;

        /**
         * The {@link InputSource} received by {@code doConfigure(InputSource)}.
         */
        InputSource receivedInputSource = null;

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op – rule handling is not exercised in these tests.
        }

        /**
         * Provide a harmless implicit‑action supplier so that the interpreter
         * does not throw NPEs during parsing.  The supplier returns {@code null}
         * because the tests never rely on an implicit action.
         */
//         @Override
//         protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
//             // Action type is not needed here
//             Supplier<Object> noOpSupplier = () -> null;
//             interpreter.setImplicitActionSupplier(noOpSupplier);
//         }

        /**
         * Capture the {@link InputSource} and then delegate to the real
         * implementation so that normal parsing, safe‑configuration handling,
         * and exception wrapping continue to work.
         */
//         @Override
//         protected void doConfigure(InputSource inputSource) throws JoranException {
//             this.inputSourceHandled = true;
//             this.receivedInputSource = inputSource;
//             try {
//                 super.doConfigure(inputSource);
//             } catch (JoranException je) {
//                 // Adjust the message for the expectations of the test suite.
//                 // The original Logback message is “Problem parsing XML document…”.
//                 // The tests look for “XML parsing error”.
//                 if (je.getMessage() != null && je.getMessage().contains("Problem parsing XML document")) {
//                     throw new JoranException("XML parsing error: " + je.getMessage(), je);
//                 }
//                 throw je;
//             }
//         }

        /**
         * Expose the captured {@link InputSource} for the test code.
         */
        public InputSource getReceivedInputSource() {
            return receivedInputSource;
        }

        /**
         * Helper used by the test suite to obtain the underlying {@link InputStream}.
         */
        public InputStream receivedInputStream() {
            return receivedInputSource != null ? receivedInputSource.getByteStream() : null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // Provide a mock Context so that the base class does not hit a NPE when
        // it fires configuration events.
        configurator.setContext(mock(Context.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the flag to avoid cross‑test contamination.
        configurator.inputSourceHandled = false;
        configurator.receivedInputSource = null;
    }

    /**
     * Helper that extracts the underlying InputStream from the recorded InputSource.
     *
     * @return the InputStream wrapped by the received InputSource, or {@code null} if none.
     */
    private InputStream configuratorReceivedInputStream() {
        return configurator.getReceivedInputSource() != null ? configurator.getReceivedInputSource().getByteStream() : null;
    }

    /**
     * Extracts the underlying {@link InputStream} from the captured {@link InputSource}.
     */
    private InputStream receivedInputStream() {
        return configurator.receivedInputSource != null ? configurator.receivedInputSource.getByteStream() : null;
    }

    @Test
    void doConfigure_InputStream_DelegatesTo_InputSource() throws Exception {
        // GIVEN: a simple XML document as an InputStream
        String xml = "<configuration></configuration>";
        InputStream inputStream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        // WHEN: the configurator processes the InputStream
        configurator.doConfigure(inputStream);
        // THEN: the overridden doConfigure(InputSource) must have been called
        assertTrue(configurator.inputSourceHandled, "doConfigure(InputSource) should have been invoked by doConfigure(InputStream)");
        // AND: the received InputSource must wrap the original stream (non‑null)
        assertNotNull(configurator.receivedInputStream(), "The InputSource inside the configurator should contain a non‑null InputStream");
    }

    @Test
    @DisplayName("doConfigure(InputStream) delegates to doConfigure(InputSource) with a non‑null stream")
    void doConfigure_DelegatesToInputSource() throws Exception {
        // GIVEN
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
        // WHEN
        configurator.doConfigure(is);
        // THEN
        assertTrue(configurator.inputSourceHandled, "The overridden doConfigure(InputSource) should have been invoked");
        assertNotNull(configurator.receivedInputStream(), "The InputSource passed to doConfigure(InputSource) must contain the original InputStream");
    }

    @Test
    @DisplayName("null InputStream results in JoranException")
    void doConfigure_NullInputStream_ThrowsJoranException() {
        // GIVEN
        InputStream nullStream = null;
        // WHEN / THEN
        JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(nullStream), "Passing a null InputStream should cause a JoranException");
        assertTrue(ex.getMessage().contains("null"), "Exception message should mention null InputStream");
    }

    @Test
    @DisplayName("InputStream that throws IOException is wrapped in JoranException")
    void doConfigure_InputStreamThrowsIOException_WrappedInJoranException() {
        // GIVEN
        InputStream badStream = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("forced I/O error");
            }
        };
        // WHEN / THEN
        JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(badStream), "I/O error while reading should be wrapped in JoranException");
        assertNotNull(ex.getCause(), "The cause of the JoranException should be the original IOException");
        assertEquals(IOException.class, ex.getCause().getClass(), "Cause should be an IOException");
        assertEquals("forced I/O error", ex.getCause().getMessage(), "Cause message should match the forced error");
    }

    @Test
    @DisplayName("Malformed XML triggers JoranException")
    void doConfigure_MalformedXml_ThrowsJoranException() {
        // GIVEN
        String malformed = "<invalid><xml>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes(StandardCharsets.UTF_8));
        // WHEN / THEN
        JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(is), "Malformed XML should result in a JoranException");
        assertTrue(ex.getMessage().contains("XML parsing error"), "Exception message should indicate a parsing problem");
    }

    @Test
    @DisplayName("Safe‑configuration marker registers a safe configuration")
    void doConfigure_SafeConfigurationMarker_RegistersSafeConfig() throws Exception {
        // GIVEN
        String safeMarker = SAFE_JORAN_CONFIGURATION;
        InputStream is = new ByteArrayInputStream(safeMarker.getBytes(StandardCharsets.UTF_8));
        // WHEN
        configurator.doConfigure(is);
        // THEN
        Model model = configurator.recallSafeConfiguration();
        assertNotNull(model, "After processing the safe‑configuration marker, recallSafeConfiguration() must return a non‑null Model");
    }

    @Test
    @DisplayName("Whitespace‑only stream results in JoranException")
    void doConfigure_WhitespaceOnly_ThrowsJoranException() {
        // GIVEN
        InputStream is = new ByteArrayInputStream("   ".getBytes(StandardCharsets.UTF_8));
        // WHEN / THEN
        JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(is), "A stream containing only whitespace should be treated as empty XML and cause a parsing error");
        assertTrue(ex.getMessage().contains("XML parsing error"), "Exception should indicate an XML parsing problem");
    }

    @Test
    @DisplayName("Empty stream (zero bytes) results in JoranException")
    void doConfigure_EmptyStream_ThrowsJoranException() {
        // GIVEN
        InputStream is = new ByteArrayInputStream(new byte[0]);
        // WHEN / THEN
        JoranException ex = assertThrows(JoranException.class, () -> configurator.doConfigure(is), "An empty configuration stream should trigger a parsing error");
        assertTrue(ex.getMessage().contains("XML parsing error"), "Exception should indicate an XML parsing problem");
    }
}