package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import java.util.stream.Stream;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_5_Test {

    /**
     * The instance under test – a Mockito spy so we can verify internal calls.
     */
    private TestConfigurator spyConfigurator;

    /**
     * Mocked Context – required because {@link ContextAwareBase} expects a context.
     */
    @Mock
    private Context mockContext;

    /**
     * Minimal concrete implementation of the abstract class under test.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for the test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(mockContext);
        // Spy allows us to stub/verify the final doConfigure(File) method.
        spyConfigurator = Mockito.spy(configurator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference.
        Mockito.reset(spyConfigurator);
    }

    /**
     * Provides test data for the normal‑flow scenarios where the method should
     * simply delegate to {@code doConfigure(File)} without throwing.
     *
     * Each entry consists of:
     *   - the raw filename string passed to {@code doConfigure(String)}
     *   - a description used for the test name
     *   - a lambda that asserts properties of the {@link File} received by the
     *     {@code doConfigure(File)} overload.
     */
    private static Stream<Arguments> normalFlowProvider() {
        return Stream.of(// empty filename
        Arguments.of("", "empty filename", (java.util.function.Consumer<File>) file -> assertEquals("", file.getPath(), "File path should be exactly the empty string")), // whitespace‑only filename
        Arguments.of("   ", "whitespace‑only filename", (java.util.function.Consumer<File>) file -> assertEquals("   ", file.getPath(), "File path should preserve whitespace")), // directory path
        Arguments.of("src/test/resources", "directory path", (java.util.function.Consumer<File>) file -> {
            assertTrue(file.isDirectory() || !file.exists(), "Path should represent a directory (or at least not be a regular file)");
            assertEquals("src/test/resources", file.getPath());
        }), // filename with special Unicode characters
        Arguments.of("src/test/resources/çø∂é‑config.xml", "Unicode characters", (java.util.function.Consumer<File>) file -> assertTrue(file.getPath().contains("çø∂é‑config.xml"), "File path should contain the Unicode characters")), // relative path with parent‑directory navigation
        Arguments.of("../common/config.xml", "relative path with ..", (java.util.function.Consumer<File>) file -> assertEquals("../common/config.xml", file.getPath())), // extremely long filename (5000 'a' characters)
        Arguments.of("src/test/resources/" + "a".repeat(5000) + ".xml", "extremely long filename", (java.util.function.Consumer<File>) file -> assertTrue(file.getPath().length() > 5000, "File path length should exceed 5000 characters")));
    }

    @Test
    void doConfigure_String_DelegatesToFileVersion() throws JoranException, IOException {
        // GIVEN – a temporary, empty XML file (contents irrelevant for delegation)
        File tempFile = Files.createTempFile("logback-test-", ".xml").toFile();
        tempFile.deleteOnExit();
        // Stub the final method to avoid real file processing.
        doNothing().when(spyConfigurator).doConfigure(any(File.class));
        // WHEN – the String overload is invoked
        spyConfigurator.doConfigure(tempFile.getAbsolutePath());
        // THEN – verify that the File overload was called exactly once with the same File instance
        verify(spyConfigurator, times(1)).doConfigure(eq(tempFile));
    }

    @Test
    void doConfigure_String_NullArgument_ThrowsNullPointerException()throws Exception {
        // GIVEN – a null filename
        String nullFileName = null;
        // WHEN / THEN – NPE is thrown because new File(null) throws NPE
        assertThrows(NullPointerException.class, () -> spyConfigurator.doConfigure(nullFileName));
        // Ensure the File overload was never invoked.
        verify(spyConfigurator, never()).doConfigure(any(File.class));
    }

    @Test
    void doConfigure_String_NonExistentFile_PropagatesJoranException()throws Exception {
        // GIVEN – a path that does not point to an existing file
        File nonExistent = new File("this-file-should-not-exist-12345.xml");
        assertFalse(nonExistent.exists(), "Pre‑condition: file must not exist");
        // Stub the final overload to throw a JoranException (as the real implementation would)
        doThrow(new JoranException("simulated", new IOException("file not found"))).when(spyConfigurator).doConfigure(any(File.class));
        // WHEN / THEN – the call propagates the JoranException
        JoranException thrown = assertThrows(JoranException.class, () -> spyConfigurator.doConfigure(nonExistent.getAbsolutePath()));
        assertTrue(thrown.getCause() instanceof IOException, "Expected cause of JoranException to be an IOException");
    }

    @ParameterizedTest(name = "doConfigure(String) – {1}")
    @MethodSource("normalFlowProvider")
    void doConfigure_String_NormalFlows(String filename, String description, java.util.function.Consumer<File> fileAssertions) throws JoranException {
        // Stub the final overload to capture the argument without performing real I/O.
        doNothing().when(spyConfigurator).doConfigure(any(File.class));
        // WHEN – invoke the String overload
        spyConfigurator.doConfigure(filename);
        // THEN – verify delegation and inspect the File argument
        ArgumentCaptor<File> captor = ArgumentCaptor.forClass(File.class);
        verify(spyConfigurator, times(1)).doConfigure(captor.capture());
        File captured = captor.getValue();
        // Apply the scenario‑specific assertions.
        fileAssertions.accept(captured);
    }

    /**
     * Test case for a valid, existing XML file (the “normal flow” described in the JSON).
     * The test uses a temporary file to avoid any external resource dependency.
     */
    @Test
    void doConfigure_String_ValidExistingFile_DelegatesCorrectly() throws Exception {
        // GIVEN – create a temporary XML file with minimal content
        File tempFile = Files.createTempFile("sample-config", ".xml").toFile();
        Files.writeString(tempFile.toPath(), "<configuration></configuration>");
        tempFile.deleteOnExit();
        // Stub the final overload to simply capture the argument.
        doNothing().when(spyConfigurator).doConfigure(any(File.class));
        // WHEN – call the String overload
        spyConfigurator.doConfigure(tempFile.getAbsolutePath());
        // THEN – verify delegation and that the captured File ends with the expected name
        ArgumentCaptor<File> captor = ArgumentCaptor.forClass(File.class);
        verify(spyConfigurator, times(1)).doConfigure(captor.capture());
        File captured = captor.getValue();
        assertTrue(captured.getAbsolutePath().endsWith("sample-config.xml"), "Captured File's absolute path should end with 'sample-config.xml'");
    }

    /**
     * Test case where the {@code doConfigure(File)} overload is forced to throw a
     * {@link JoranException}. This validates that the exception propagates unchanged
     * through the {@code String} overload.
     */
    @Test
    void doConfigure_String_FileOverloadThrows_JoranExceptionPropagates() throws Exception {
        // GIVEN – any filename (existence is irrelevant)
        String anyName = "src/test/resources/does-not-exist.xml";
        // Stub the final overload to throw a JoranException.
        doThrow(new JoranException("forced for test")).when(spyConfigurator).doConfigure(any(File.class));
        // WHEN / THEN – the String overload should propagate the same exception.
        JoranException ex = assertThrows(JoranException.class, () -> spyConfigurator.doConfigure(anyName));
        assertEquals("forced for test", ex.getMessage());
    }
}