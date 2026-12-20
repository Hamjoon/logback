package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ParamAction_validPreconditions_1_SBTest {

    /**
     * A thin concrete subclass that captures the warnings emitted by {@link ActionBase#addWarn(String)}.
     */
    private static class TestParamAction extends ParamAction {
        final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {   // changed visibility to public
            warnings.add(msg);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Scenario 1 – both required attributes are present → validation succeeds
        // --------------------------------------------------------------------
        Attributes bothAttrs = Mockito.mock(Attributes.class);
        Mockito.when(bothAttrs.getValue("name")).thenReturn("myName");
        Mockito.when(bothAttrs.getValue("value")).thenReturn("myValue");

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        // The validator may call addError; we simply ignore it.
        Mockito.doNothing().when(ctx).addError(Mockito.anyString(), Mockito.any());

        TestParamAction action = new TestParamAction();

        boolean ok = action.validPreconditions(ctx, "param", bothAttrs);
        assertTrue("Preconditions should be satisfied when both attributes are present", ok);
        assertEquals("Two deprecation warnings must be added", 2, action.warnings.size());
        assertThat(action.warnings.get(0), org.hamcrest.Matchers.containsString("deprecated"));
        assertThat(action.warnings.get(1), org.hamcrest.Matchers.containsString(CoreConstants.CODES_URL + "#param"));

        // Reset warnings for the next scenario
        action.warnings.clear();

        // --------------------------------------------------------------------
        // Scenario 2 – missing the mandatory 'name' attribute → validation fails
        // --------------------------------------------------------------------
        Attributes missingNameAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingNameAttrs.getValue("name")).thenReturn(null);
        Mockito.when(missingNameAttrs.getValue("value")).thenReturn("myValue");

        boolean notOk = action.validPreconditions(ctx, "param", missingNameAttrs);
        assertFalse("Preconditions should fail when the 'name' attribute is missing", notOk);
        assertEquals("Even on failure the deprecation warnings must be emitted", 2, action.warnings.size());
        assertThat(action.warnings.get(0), org.hamcrest.Matchers.containsString("deprecated"));
        assertThat(action.warnings.get(1), org.hamcrest.Matchers.containsString(CoreConstants.CODES_URL + "#param"));
    }
}
