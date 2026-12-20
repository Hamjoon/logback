package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.JoranException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
// <-- added import
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_getModelInterpretationContext_Test {

    private TestConfigurator configurator;

    /**
     * Minimal concrete implementation of the abstract {@link GenericXMLConfigurator}
     * that exposes a way to set the {@code modelInterpretationContext} for testing
     * and also provides a public wrapper around the protected
     * {@code buildModelInterpretationContext()} method.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        /**
         * Allows the test to inject a {@link ModelInterpretationContext}.
         */
        void injectModelInterpretationContext(ModelInterpretationContext mic) {
            this.modelInterpretationContext = mic;
        }

        /**
         * Public wrapper that simply delegates to the protected builder.
         */
        void invokeBuildModelInterpretationContext() {
            // The real implementation of the builder is in the superclass.
            // We just call it so that the internal state is initialised.
            super.buildModelInterpretationContext();
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for the test – we are not interested in rule handling.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references to help GC; not strictly necessary.
        configurator = null;
    }

    @Test
    void getModelInterpretationContext_ShouldReturnNull_WhenNotInitialized() {
        // Given: a freshly created configurator (no modelInterpretationContext set)
        // When
        ModelInterpretationContext result = configurator.getModelInterpretationContext();
        // Then
        assertNull(result, "Expected modelInterpretationContext to be null before any initialization");
    }

    @Test
    void getModelInterpretationContext_ShouldReturnInjectedInstance() {
        // Given
        // ModelInterpretationContext requires a Context instance; use ContextBase as a simple implementation.
        ModelInterpretationContext mockContext = new ModelInterpretationContext(new ContextBase());
        configurator.injectModelInterpretationContext(mockContext);
        // When
        ModelInterpretationContext result = configurator.getModelInterpretationContext();
        // Then
        assertSame(mockContext, result, "getModelInterpretationContext should return the instance that was injected");
    }

    @Test
    void getModelInterpretationContext_ShouldReturnNonNull_AfterBuildModelInterpretationContext() {
        // Given: a configurator with no prior context
        // When: invoke the protected builder via the public wrapper
        configurator.invokeBuildModelInterpretationContext();
        // Then: the getter must return a non‑null instance
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull(mic, "Expected a non‑null ModelInterpretationContext after buildModelInterpretationContext()");
    }

    @Test
    void getModelInterpretationContext_ShouldReturnNonNull_AfterDoConfigure_WithValidFile() throws IOException, JoranException {
        // Given: a temporary file containing the minimal valid Logback XML configuration.
        Path tempFile = Files.createTempFile("logback-test-", ".xml");
        Files.writeString(tempFile, "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + "<configuration>\n" + "  <!-- No explicit configuration – just a valid root element -->\n" + "</configuration>");
        File configFile = tempFile.toFile();
        try {
            // When: configure using the file
            configurator.doConfigure(configFile);
            // Then: the getter must return a populated, non‑null ModelInterpretationContext
            ModelInterpretationContext mic = configurator.getModelInterpretationContext();
            assertNotNull(mic, "Expected a non‑null ModelInterpretationContext after successful doConfigure(File)");
        } finally {
            // Clean up the temporary file irrespective of test outcome.
            Files.deleteIfExists(tempFile);
        }
    }
}
