package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_16_SDTest {

    /**
     * Subclass that exposes the protected {@code sanityCheck} method and captures any
     * warning messages issued via {@code addWarn}.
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
    }

    @Test
    public void testSanityCheck() {
        // ------------------------------------------------------------
        // 1) When the root element name is NOT "configuration" a warning must be issued.
        // ------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator();

        // mock Model and its ElementPath hierarchy
        Model badModel = Mockito.mock(Model.class);
        ElementPath badPath = Mockito.mock(ElementPath.class);
        Mockito.when(badModel.getElementPath()).thenReturn(badPath);
        // any name other than the expected one
        Mockito.when(badPath.getElementName()).thenReturn("foo");

        configurator.callSanityCheck(badModel);

        String warning = configurator.getLastWarnMessage();
        assertNotNull("A warning should be emitted for a non‑configuration root element", warning);
        // the warning text in Logback mentions the expected tag name; we just check that it contains it
        assertTrue("Warning should mention the expected <configuration> tag",
                warning.toLowerCase().contains(CoreConstants.CONFIGURATION_TAG));

        // ------------------------------------------------------------
        // 2) When the root element name IS "configuration" no warning must be emitted.
        // ------------------------------------------------------------
        configurator.resetWarnMessage();

        Model goodModel = Mockito.mock(Model.class);
        ElementPath goodPath = Mockito.mock(ElementPath.class);
        Mockito.when(goodModel.getElementPath()).thenReturn(goodPath);
        Mockito.when(goodPath.getElementName()).thenReturn(CoreConstants.CONFIGURATION_TAG);

        configurator.callSanityCheck(goodModel);

        assertNull("No warning should be emitted when the root element is <configuration>",
                configurator.getLastWarnMessage());
    }
}
