package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PreconditionValidator#validateRefAttribute(SaxEventInterpretationContext, String)}.
 */
public class PreconditionValidator_validateRefAttribute_5_STest {

    /** Simple {@link ContextAwareBase} implementation used to create a {@link SaxEventInterpretationContext}. */
    private static class DummyContextAware extends ContextAwareBase {
        // No extra behaviour required.
    }

    @Test
    public void testValidateRefAttribute() {
        PreconditionValidator validator = new PreconditionValidator();

        // -------------------------------------------------
        // 1. Missing (null) ref attribute – should produce an error.
        // -------------------------------------------------
        SaxEventInterpretationContext icMissing = new SaxEventInterpretationContext(new DummyContextAware());
        validator.validateRefAttribute(icMissing, null);
        assertThat("An error must be reported for a missing ref attribute",
                icMissing.getStatusManager().getCopyOfStatusList(),
                Matchers.hasSize(1));
        Status missingStatus = icMissing.getStatusManager().getCopyOfStatusList().get(0);
        assertThat(missingStatus.getMessage(), Matchers.containsString("ref"));

        // -------------------------------------------------
        // 2. Ref attribute points to a non‑existent object – should produce an error.
        // -------------------------------------------------
        SaxEventInterpretationContext icUnknown = new SaxEventInterpretationContext(new DummyContextAware());
        validator.validateRefAttribute(icUnknown, "unknownObject");
        assertThat("An error must be reported when the referenced object cannot be found",
                icUnknown.getStatusManager().getCopyOfStatusList(),
                Matchers.hasSize(1));
        Status unknownStatus = icUnknown.getStatusManager().getCopyOfStatusList().get(0);
        assertThat(unknownStatus.getMessage(), Matchers.containsString("unknownObject"));

        // -------------------------------------------------
        // 3. Ref attribute points to an existing object – no error must be reported.
        // -------------------------------------------------
        SaxEventInterpretationContext icValid = new SaxEventInterpretationContext(new DummyContextAware());
        Object expected = new Object();
        icValid.getObjectMap().put("validRef", expected);
        validator.validateRefAttribute(icValid, "validRef");
        assertThat("No error should be reported when the referenced object exists",
                icValid.getStatusManager().getCopyOfStatusList(),
                Matchers.empty());
    }
}
