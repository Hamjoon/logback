package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamAction_validPreconditions_1_SBTest {

    /**
     * Tests {@link ParamAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
     *
     * <p>The test covers two situations in a single method:
     * <ul>
     *   <li>Both {@code name} and {@code value} attributes are present → the method must return {@code true}
     *       and emit the two deprecation warnings.</li>
     *   <li>One of the required attributes is missing → the method must return {@code false}
     *       while still emitting the same deprecation warnings.</li>
     * </ul>
     */
    @Test
    public void testValidPreconditions() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set‑up common mocks
        // -----------------------------------------------------------------
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 2. Helper subclass that makes the protected method public
        // -----------------------------------------------------------------
        class TestableParamAction extends ParamAction {
            boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes atts) {
                return super.validPreconditions(ic, name, atts);
            }
        }

        // -----------------------------------------------------------------
        // 3. Spy on the action so we can verify calls to the protected addWarn()
        // -----------------------------------------------------------------
        TestableParamAction action = Mockito.spy(new TestableParamAction());

        // -----------------------------------------------------------------
        // 4. Scenario A – both attributes present (valid case)
        // -----------------------------------------------------------------
        Mockito.when(mockAttributes.getValue("name")).thenReturn("myName");
        Mockito.when(mockAttributes.getValue("value")).thenReturn("myValue");

        boolean resultValid = action.callValidPreconditions(mockContext, "param", mockAttributes);
        assertTrue("validPreconditions should return true when both attributes are present", resultValid);

        // Verify the two deprecation warnings were added
        Mockito.verify(action, Mockito.times(2)).addWarn(Mockito.argThat(arg ->
                arg.contains("<param> element is deprecated") ||
                arg.contains(CoreConstants.CODES_URL + "#param")
        ));

        // Reset interactions before the next scenario
        Mockito.reset(action);

        // -----------------------------------------------------------------
        // 5. Scenario B – missing 'name' attribute (invalid case)
        // -----------------------------------------------------------------
        Mockito.when(mockAttributes.getValue("name")).thenReturn(null); // missing name
        Mockito.when(mockAttributes.getValue("value")).thenReturn("myValue");

        boolean resultInvalid = action.callValidPreconditions(mockContext, "param", mockAttributes);
        assertFalse("validPreconditions should return false when the name attribute is missing", resultInvalid);

        // The same two deprecation warnings must still be emitted
        Mockito.verify(action, Mockito.times(2)).addWarn(Mockito.argThat(arg ->
                arg.contains("<param> element is deprecated") ||
                arg.contains(CoreConstants.CODES_URL + "#param")
        ));
    }
}
