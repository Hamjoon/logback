package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_16_SDTest {

    /**
     * Subclass that exposes the protected {@code sanityCheck} method and captures any
     * warning messages issued via {@code addWarn}. It also provides a no‑op implementation
     * of the newly added abstract method {@code setImplicitRuleSupplier}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        private String lastWarnMessage = null;

        @Override
        public void addWarn(String msg) {
            // capture the warning instead of delegating to the real ContextAwareBase implementation
            this.lastWarnMessage = msg;
        }

        public void callSanityCheck(Model model) {
            super.sanityCheck(model);
        }

        public String getLastWarnMessage() {
            return lastWarnMessage;
        }

        public void resetWarnMessage() {
            this.lastWarnMessage = null;
        }

        // -----------------------------------------------------------------
        // New abstract method introduced in recent Logback versions.
        // For the purpose of this test a no‑op implementation is sufficient.
        // -----------------------------------------------------------------
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter implicitRuleSupplier) {
            // no‑op
        }
    }

    @Test
    public void testSanityCheck() {
        // ------------------------------------------------------------
        // 1) When the root element name is NOT "configuration" a warning must be issued.
        // ------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator();

        // mock Model – its getElementPath() now returns a List<String>
        Model badModel = Mockito.mock(Model.class);
        List<String> badPath = Collections.singletonList("foo");
        Mockito.when(badModel.getElementPath()).thenReturn(badPath);

        configurator.callSanityCheck(badModel);

        String warning = configurator.getLastWarnMessage();
        assertNotNull("A warning should be emitted for a non‑configuration root element", warning);
        // the warning text in Logback mentions the expected tag name; we just check that it contains it
        assertTrue("Warning should mention the expected <configuration> tag",
                warning.toLowerCase().contains("configuration"));

        // ------------------------------------------------------------
        // 2) When the root element name IS "configuration" no warning must be emitted.
        // ------------------------------------------------------------
        configurator.resetWarnMessage();

        Model goodModel = Mockito.mock(Model.class);
        List<String> goodPath = Collections.singletonList(CoreConstants.CONFIGURATION_TAG);
        Mockito.when(goodModel.getElementPath()).thenReturn(goodPath);

        configurator.callSanityCheck(goodModel);

        assertNull("No warning should be emitted when the root element is <configuration>",
                configurator.getLastWarnMessage());
    }
}
