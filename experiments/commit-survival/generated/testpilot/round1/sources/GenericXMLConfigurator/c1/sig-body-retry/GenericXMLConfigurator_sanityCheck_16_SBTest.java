package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_16_SBTest {

    /**
     * A thin wrapper that makes the protected {@code sanityCheck(Model)} method
     * accessible for testing and provides a no‑op implementation of the abstract
     * {@code setImplicitRuleSupplier} method.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter supplier) {
            // No implicit rule supplier needed for this test.
        }

        void callSanityCheck(Model model) {
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // ------------------------------------------------------------
        // 1. Verify that an invalid root element produces an error status
        // ------------------------------------------------------------
        Context ctxInvalid = new ContextBase();
        TestableGenericXMLConfigurator configuratorInvalid = new TestableGenericXMLConfigurator();
        configuratorInvalid.setContext(ctxInvalid);

        Model badRootModel = new Model();
        badRootModel.setName("notConfiguration"); // an invalid root element name

        configuratorInvalid.callSanityCheck(badRootModel);

        List<Status> invalidStatuses = ctxInvalid.getStatusManager().getCopyOfStatusList();
        assertFalse("Expected at least one status entry for an invalid root element", invalidStatuses.isEmpty());

        boolean foundRootError = invalidStatuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR
                        && s.getMessage() != null
                        && s.getMessage().toLowerCase().contains("root element"));
        assertTrue("Expected an ERROR status mentioning the root element", foundRootError);

        // ------------------------------------------------------------
        // 2. Verify that a correct root element does NOT produce an error
        // ------------------------------------------------------------
        Context ctxValid = new ContextBase();
        TestableGenericXMLConfigurator configuratorValid = new TestableGenericXMLConfigurator();
        configuratorValid.setContext(ctxValid);

        Model goodRootModel = new Model();
        // Use the constant if available; otherwise fall back to the literal.
        goodRootModel.setName(CoreConstants.CONFIGURATION_TAG != null
                ? CoreConstants.CONFIGURATION_TAG
                : "configuration");

        configuratorValid.callSanityCheck(goodRootModel);

        List<Status> validStatuses = ctxValid.getStatusManager().getCopyOfStatusList();
        // No error should have been added; the list may be empty or contain only INFO/DEBUG entries.
        boolean anyError = validStatuses.stream().anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("No ERROR status should be recorded for a correct root element", anyError);
    }
}
