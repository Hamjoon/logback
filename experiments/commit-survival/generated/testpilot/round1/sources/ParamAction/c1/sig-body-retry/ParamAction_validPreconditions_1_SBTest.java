package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ParamAction_validPreconditions_1_SBTest {

    /**
     * Tests {@link ParamAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
     * <p>
     * The test covers two situations in a single method:
     * <ul>
     *   <li>Both {@code name} and {@code value} attributes are present – the method must return {@code true}
     *       and emit the two deprecation warnings.</li>
     *   <li>One of the required attributes is missing – the method must return {@code false}
     *       while still emitting the same two deprecation warnings.</li>
     * </ul>
     * </p>
     */
    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // 1. Set‑up common mocks
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        // No need to stub any specific method on the context – the default
        // behaviour (returning 0 / null) is sufficient for the code under test.

        // -----------------------------------------------------------------
        // 2. Helper subclass that makes the protected method public
        // -----------------------------------------------------------------
        class TestableParamAction extends ParamAction {
            boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                            String name,
                                            Attributes attr) {
                return super.validPreconditions(ic, name, attr);
            }
        }

        // -----------------------------------------------------------------
        // 3. Positive case – both attributes present
        // -----------------------------------------------------------------
        Attributes okAttr = mock(Attributes.class);
        when(okAttr.getValue("name")).thenReturn("myName");
        when(okAttr.getValue("value")).thenReturn("myValue");

        TestableParamAction actionOk = spy(new TestableParamAction());

        boolean okResult = actionOk.callValidPreconditions(ctx, "param", okAttr);
        assertTrue("validPreconditions should succeed when both attributes are present", okResult);

        // Verify that the two deprecation warnings were emitted
        ArgumentCaptor<String> warnCaptor = ArgumentCaptor.forClass(String.class);
        verify(actionOk, times(2)).addWarn(warnCaptor.capture());
        assertThat(warnCaptor.getAllValues().get(0),
                containsString("<param> element is deprecated in favor of a more direct syntax."));
        assertThat(warnCaptor.getAllValues().get(1),
                containsString(CoreConstants.CODES_URL + "#param"));

        // -----------------------------------------------------------------
        // 4. Negative case – missing 'name' attribute
        // -----------------------------------------------------------------
        Attributes badAttr = mock(Attributes.class);
        when(badAttr.getValue("name")).thenReturn(null);          // missing name
        when(badAttr.getValue("value")).thenReturn("someValue");

        TestableParamAction actionBad = spy(new TestableParamAction());

        boolean badResult = actionBad.callValidPreconditions(ctx, "param", badAttr);
        assertFalse("validPreconditions should fail when the 'name' attribute is missing", badResult);

        // The same two warnings must still be emitted
        verify(actionBad, times(2)).addWarn(warnCaptor.capture());
        // The captured warnings for the second call are the last two entries
        assertThat(warnCaptor.getAllValues().get(2),
                containsString("<param> element is deprecated in favor of a more direct syntax."));
        assertThat(warnCaptor.getAllValues().get(3),
                containsString(CoreConstants.CODES_URL + "#param"));
    }
}
