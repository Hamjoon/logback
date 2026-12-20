package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ParamAction_validPreconditions_1_SBTest {

    /**
     * A thin wrapper around {@link ParamAction} that exposes the protected
     * {@code validPreconditions} method as public so it can be invoked from the test.
     */
    private static class TestableParamAction extends ParamAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                               String name,
                                               Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }
    }

    @Test
    public void testValidPreconditions() {
        // ----- Mocks ---------------------------------------------------------
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);

        Attributes attrsValid = mock(Attributes.class);
        when(attrsValid.getValue("name")).thenReturn("myName");
        when(attrsValid.getValue("value")).thenReturn("myValue");

        Attributes attrsInvalid = mock(Attributes.class);
        when(attrsInvalid.getValue("name")).thenReturn(null); // missing name
        when(attrsInvalid.getValue("value")).thenReturn("myValue");

        // ----- Spy -----------------------------------------------------------
        TestableParamAction action = spy(new TestableParamAction());

        // ----- First call – valid attributes ----------------------------------
        boolean ok = action.callValidPreconditions(ic, "param", attrsValid);
        assertTrue("validPreconditions should return true when both name and value are present", ok);

        // ----- Second call – invalid attributes --------------------------------
        boolean notOk = action.callValidPreconditions(ic, "param", attrsInvalid);
        assertFalse("validPreconditions should return false when name attribute is missing", notOk);

        // ----- Verify that the deprecation warnings were emitted twice (once per call) -----
        ArgumentCaptor<String> warnCaptor = ArgumentCaptor.forClass(String.class);
        // each invocation adds two warnings, therefore total 4 warnings
        verify(action, times(4)).addWarn(warnCaptor.capture());

        // ----- Assertions on warning contents ---------------------------------
        assertThat("At least one warning should mention deprecation",
                warnCaptor.getAllValues(),
                hasItem(containsString("deprecated")));

        assertThat("At least one warning should contain the documentation URL",
                warnCaptor.getAllValues(),
                hasItem(containsString(CoreConstants.CODES_URL)));
    }
}
