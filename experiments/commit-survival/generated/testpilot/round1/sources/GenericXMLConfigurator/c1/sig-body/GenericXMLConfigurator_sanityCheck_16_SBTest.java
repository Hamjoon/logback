package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_16_SBTest {

    /**
     * A thin wrapper that makes the protected {@code sanityCheck(Model)} method
     * accessible for testing.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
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

        Model badRootModel = Mockito.mock(Model.class);
        Mockito.when(badRootModel.getName()).thenReturn("notConfiguration");

        configuratorInvalid.callSanityCheck(badRootModel);

        List<Status> invalidStatuses = ctxInvalid.getStatusManager().getCopyOfStatusList();
        assertFalse("Expected at least one status entry for an invalid root element", invalidStatuses.isEmpty());

        boolean foundRootError = invalidStatuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage() != null
                        && s.getMessage().toLowerCase().contains("root element"));
        assertTrue("Expected an ERROR status mentioning the root element", foundRootError);

        // ------------------------------------------------------------
        // 2. Verify that a correct root element does NOT produce an error
        // ------------------------------------------------------------
        Context ctxValid = new ContextBase();
        TestableGenericXMLConfigurator configuratorValid = new TestableGenericXMLConfigurator();
        configuratorValid.setContext(ctxValid);

        Model goodRootModel = Mockito.mock(Model.class);
        Mockito.when(goodRootModel.getName()).thenReturn(CoreConstants.CONFIGURATION_TAG); // "configuration"

        configuratorValid.callSanityCheck(goodRootModel);

        List<Status> validStatuses = ctxValid.getStatusManager().getCopyOfStatusList();
        // No error should have been added; the list may be empty or contain only INFO/DEBUG entries.
        boolean anyError = validStatuses.stream().anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("No ERROR status should be recorded for a correct root element", anyError);
    }
}
