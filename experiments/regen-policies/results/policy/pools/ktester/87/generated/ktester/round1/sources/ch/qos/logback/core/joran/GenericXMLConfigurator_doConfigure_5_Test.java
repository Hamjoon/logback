package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GenericXMLConfigurator_doConfigure_5_Test {

    /**
     * Concrete implementation used only for testing – the abstract methods are no‑ops.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for test
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            // no‑op for test
        }

        @Override
        public void processModel(Model model) {
            // no‑op for test
        }

        @Override
        public Model buildModelFromSaxEventList(java.util.List<SaxEvent> saxEvents) throws JoranException {
            // not used in this test
            return null;
        }

        @Override
        public Model recallSafeConfiguration() {
            // not used in this test
            return null;
        }

        @Override
        public void registerSafeConfiguration(Model top) {
            // no‑op for test
        }

        @Override
        public void sanityCheck(Model topModel) {
            // no‑op for test
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op for test
        }
    }

    /**
     * Simple DTO used by the parameterised tests.
     */
    private static class TestCase {

        final String filename;

//         final ExpectedResult expectedResult;

        // only relevant for SUCCESS cases
        final String expectedPathSuffix;

        final String description;

//         TestCase(String filename, ExpectedResult expectedResult, String expectedPathSuffix, String description) {
            this.filename = filename;
            this.expectedResult = expectedResult;
            this.expectedPathSuffix = expectedPathSuffix;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " [" + filename + "]";
        }
    }

    /**
     * Test cases that expect successful delegation (no exception).
     */
//     private Stream<TestCase> successCases() {
//         return Stream.of(new TestCase("src/test/resources/valid-config.xml", ExpectedResult.SUCCESS, "valid-config.xml", "Normal relative path to an existing file"), new TestCase("/absolute/path/to/src/test/resources/valid-config.xml", ExpectedResult.SUCCESS, "valid-config.xml", "Absolute path to an existing file"), new TestCase("./src/test/resources/valid-config.xml", ExpectedResult.SUCCESS, "valid-config.xml", "Relative path with leading ./"), new TestCase("src/test/resources/配置.xml", ExpectedResult.SUCCESS, "配置.xml", "Unicode characters in filename"), new TestCase("src/test/resources/file, with, commas.xml", ExpectedResult.SUCCESS, "file, with, commas.xml", "Filename containing commas and spaces"), new TestCase("src/test/resources/../src/test/resources/valid-config.xml", ExpectedResult.SUCCESS, "valid-config.xml", "Path with parent‑directory navigation"));
//     }

    /**
     * Test cases that expect an exception from the delegated {@code doConfigure(File)}.
     */
//     private Stream<TestCase> exceptionCases() {
//         return Stream.of(new TestCase("", ExpectedResult.JORAN_EXCEPTION, null, "Empty string – resolves to current directory, should cause JoranException"), new TestCase("nonexistent-folder/missing-config.xml", ExpectedResult.JORAN_EXCEPTION, null, "Non‑existent file – JoranException expected"), new TestCase("   spaced name.xml   ", ExpectedResult.JORAN_EXCEPTION, null, "Filename with leading/trailing spaces – file not found → JoranException"), new TestCase(".", ExpectedResult.JORAN_EXCEPTION, null, "Single dot – current directory, should cause JoranException"), new TestCase("src/test/resources", ExpectedResult.JORAN_EXCEPTION, null, "Existing directory instead of file – JoranException expected"), new TestCase("src/test/resources/no-read-permission.xml", ExpectedResult.JORAN_EXCEPTION, null, "File exists but lacks read permission – JoranException expected"), new TestCase("src/test/resources/malformed-config.xml", ExpectedResult.JORAN_EXCEPTION, null, "File with malformed XML – JoranException expected"), new TestCase("src/test/resources/empty-config.xml", ExpectedResult.JORAN_EXCEPTION, null, "Empty configuration file – JoranException expected"), new TestCase("src/test/resources/valid-config.xml", ExpectedResult.SECURITY_EXCEPTION, null, "SecurityManager denies read access – SecurityException expected"));
//     }

    @Test
    void doConfigureString_delegatesToDoConfigureFile() throws Exception {
        // GIVEN – a spy of the concrete test configurator.
        TestConfigurator realConfigurator = new TestConfigurator();
        TestConfigurator configurator = spy(realConfigurator);
        // Stub the final method doConfigure(File) so that it does nothing
        // (Mockito‑inline can mock final methods).
        doNothing().when(configurator).doConfigure(any(File.class));
        String filename = "some-config.xml";
        // WHEN – the String overload is invoked.
        configurator.doConfigure(filename);
        // THEN – verify that doConfigure(File) was called exactly once with a File
        // whose path matches the supplied filename.
        ArgumentCaptor<File> fileCaptor = ArgumentCaptor.forClass(File.class);
        verify(configurator, times(1)).doConfigure(fileCaptor.capture());
        File capturedFile = fileCaptor.getValue();
        assertNotNull(capturedFile, "The File argument must not be null");
        assertEquals(filename, capturedFile.getPath(), "The File passed to doConfigure(File) should represent the original filename");
    }

    @Test
    void doConfigureString_nullFilename_throwsNullPointerException() {
        TestConfigurator configurator = new TestConfigurator();
        assertThrows(NullPointerException.class, () -> configurator.doConfigure((String) null), "Passing null should result in NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successCases")
    void doConfigureString_successfulDelegation(TestCase tc) throws Exception {
        // GIVEN – a spy that does nothing when doConfigure(File) is called
        TestConfigurator real = new TestConfigurator();
        TestConfigurator spy = spy(real);
        doNothing().when(spy).doConfigure(any(File.class));
        // WHEN – invoke the String overload
        spy.doConfigure(tc.filename);
        // THEN – verify delegation and inspect the File argument
        ArgumentCaptor<File> captor = ArgumentCaptor.forClass(File.class);
        verify(spy, times(1)).doConfigure(captor.capture());
        File passed = captor.getValue();
        assertNotNull(passed, "The File argument must not be null");
        // The path may be relative; we compare the end of the absolute path.
        String absolutePath = passed.getAbsolutePath();
        assertTrue(absolutePath.endsWith(tc.expectedPathSuffix), () -> "Expected the File's absolute path to end with '" + tc.expectedPathSuffix + "' but was '" + absolutePath + "'");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("exceptionCases")
//     void doConfigureString_delegatedException(TestCase tc) throws Exception {
//         // GIVEN – a spy that throws the appropriate exception when doConfigure(File) is called
//         TestConfigurator real = new TestConfigurator();
//         TestConfigurator spy = spy(real);
//         switch(tc.expectedResult) {
//             case JORAN_EXCEPTION ->
//                 doThrow(new JoranException("simulated")).when(spy).doConfigure(any(File.class));
//             case SECURITY_EXCEPTION ->
//                 doThrow(new SecurityException("simulated")).when(spy).doConfigure(any(File.class));
//             default ->
//                 fail("Test data error: unexpected ExpectedResult " + tc.expectedResult);
//         }
//         // WHEN / THEN – the exception should propagate unchanged
//         Exception thrown = assertThrows(Exception.class, () -> spy.doConfigure(tc.filename), "Expected an exception for filename: " + tc.filename);
//         // Verify the exact type matches the expectation
//         if (tc.expectedResult == ExpectedResult.JORAN_EXCEPTION) {
//             assertTrue(thrown instanceof JoranException, "Expected JoranException but got " + thrown.getClass().getSimpleName());
//         } else if (tc.expectedResult == ExpectedResult.SECURITY_EXCEPTION) {
//             assertTrue(thrown instanceof SecurityException, "Expected SecurityException but got " + thrown.getClass().getSimpleName());
//         }
//         // Verify that the delegated method was indeed invoked once
//         verify(spy, times(1)).doConfigure(any(File.class));
//     }

    @Test
    void doConfigureString_checkedExceptionIsPropagated() throws Exception {
        TestConfigurator real = new TestConfigurator();
        TestConfigurator spy = spy(real);
        doThrow(new JoranException("checked")).when(spy).doConfigure(any(File.class));
        JoranException ex = assertThrows(JoranException.class, () -> spy.doConfigure("any-file.xml"), "Checked JoranException must be propagated");
        assertEquals("checked", ex.getMessage());
    }
}