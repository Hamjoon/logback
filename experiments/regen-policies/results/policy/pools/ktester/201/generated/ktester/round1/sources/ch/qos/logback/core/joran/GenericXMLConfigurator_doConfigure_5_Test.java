package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import java.io.File;
import java.nio.file.Path;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_5_Test {

    private TestConfigurator configurator;

    /**
     * Minimal concrete implementation of the abstract {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        TestConfigurator() {
            // Provide a non‑null Context to avoid NPEs in the base class.
            setContext(new ContextBase());
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for testing
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for testing
        }
        // The remaining protected methods have default (empty) implementations in the
        // abstract class or are not abstract, so they need not be overridden here.
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
    }

    @Test
    @DisplayName("doConfigure(String) throws NullPointerException when filename is null")
    void doConfigureString_NullFilename_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> configurator.doConfigure((String) null));
    }

    @Test
    @DisplayName("doConfigure(String) with a non‑null filename does not throw unexpected exceptions")
    void doConfigureString_NonNullFilename_DoesNotThrow() {
        // Using a dummy filename; the underlying doConfigure(File) may attempt to read the file,
        // which could result in a JoranException. The test asserts that no other runtime
        // exception (e.g., NPE) is thrown before that point.
        try {
            configurator.doConfigure("dummy-config.xml");
        } catch (JoranException e) {
            // Expected in real execution because the file does not exist.
            // The purpose of this test is only to ensure that the overload itself
            // correctly creates a File instance and forwards the call.
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
