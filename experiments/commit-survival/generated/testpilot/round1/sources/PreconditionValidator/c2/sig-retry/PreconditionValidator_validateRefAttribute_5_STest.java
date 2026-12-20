package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link PreconditionValidator#validateRefAttribute()}.
 *
 * The original test used an outdated API.  This version creates the
 * {@link PreconditionValidator} with the constructor that is actually
 * present in the current Logback code base and supplies the required
 * {@link Attributes} instance.  It also builds a {@link SaxEventInterpretationContext}
 * with a real {@link Context} (via {@link ContextBase}) and uses the public
 * {@code getObjectMap()} method to register objects for the “valid” case.
 */
public class PreconditionValidator_validateRefAttribute_5_STest {

    /** Simple {@link ContextAwareBase} implementation used to create a {@link SaxEventInterpretationContext}. */
    private static class DummyContextAware extends ContextAwareBase {
        // No extra behaviour required.
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} with a fresh
     * {@link ContextBase}.  The second constructor argument (the
     * {@code SaxEventInterpreter}) can be {@code null} – Logback tolerates it
     * for the purpose of these unit tests.
     */
    private static SaxEventInterpretationContext newInterpretationContext() {
        Context ctx = new ContextBase();
        return new SaxEventInterpretationContext(ctx, null);
    }

    @Test
    public void testValidateRefAttribute() {
        // -------------------------------------------------
        // 1. Missing (null) ref attribute – should produce an error.
        // -------------------------------------------------
        SaxEventInterpretationContext icMissing = newInterpretationContext();
        Attributes missingAttrs = new AttributesImpl(); // no "ref" attribute
        PreconditionValidator validatorMissing =
                new PreconditionValidator(new DummyContextAware(), icMissing, "element", missingAttrs);
        validatorMissing.validateRefAttribute();

        assertThat("An error must be reported for a missing ref attribute",
                icMissing.getStatusManager().getCopyOfStatusList(),
                hasSize(1));
        Status missingStatus = icMissing.getStatusManager().getCopyOfStatusList().get(0);
        assertThat(missingStatus.getMessage(), containsString("ref"));

        // -------------------------------------------------
        // 2. Ref attribute points to a non‑existent object – should produce an error.
        // -------------------------------------------------
        SaxEventInterpretationContext icUnknown = newInterpretationContext();
        Attributes unknownAttrs = new AttributesImpl();
        ((AttributesImpl) unknownAttrs).addAttribute("", "ref", "ref", "CDATA", "unknownObject");
        PreconditionValidator validatorUnknown =
                new PreconditionValidator(new DummyContextAware(), icUnknown, "element", unknownAttrs);
        validatorUnknown.validateRefAttribute();

        assertThat("An error must be reported when the referenced object cannot be found",
                icUnknown.getStatusManager().getCopyOfStatusList(),
                hasSize(1));
        Status unknownStatus = icUnknown.getStatusManager().getCopyOfStatusList().get(0);
        assertThat(unknownStatus.getMessage(), containsString("unknownObject"));

        // -------------------------------------------------
        // 3. Ref attribute points to an existing object – no error must be reported.
        // -------------------------------------------------
        SaxEventInterpretationContext icValid = newInterpretationContext();
        Object expected = new Object();
        icValid.getObjectMap().put("validRef", expected); // register the object

        Attributes validAttrs = new AttributesImpl();
        ((AttributesImpl) validAttrs).addAttribute("", "ref", "ref", "CDATA", "validRef");
        PreconditionValidator validatorValid =
                new PreconditionValidator(new DummyContextAware(), icValid, "element", validAttrs);
        validatorValid.validateRefAttribute();

        assertThat("No error should be reported when the referenced object exists",
                icValid.getStatusManager().getCopyOfStatusList(),
                empty());
    }
}
