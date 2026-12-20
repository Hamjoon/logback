package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderAction_validPreconditions_1_STest {

    /**
     * Tests the {@code validPreconditions} method of {@link AppenderAction}.
     *
     * <p>The method is protected, therefore we create a small concrete subclass that
     * exposes it as a public method. The test verifies two important behaviours:
     *
     * <ul>
     *   <li>When the {@code name} argument is {@code null} the method must return {@code false}.</li>
     *   <li>When a non‑null name is supplied the method must return {@code true}
     *       (the interpretation context does not impose any additional
     *       pre‑conditions – we mock it without stubbing any behaviour).</li>
     * </ul>
     *
     * The {@link InterpretationContext} and {@link Attributes} instances are
     * mocked with Mockito because the implementation under test only inspects the
     * {@code name} argument.
     */
    @Test
    public void testValidPreconditions() throws Exception {
        // --------------------------------------------------------------------
        // Helper subclass that makes the protected method accessible for testing
        // --------------------------------------------------------------------
        class TestableAppenderAction extends AppenderAction {
            boolean callValidPreconditions(InterpretationContext ic,
                                            String name,
                                            Attributes attributes) {
                return super.validPreconditions(ic, name, attributes);
            }
        }

        TestableAppenderAction action = new TestableAppenderAction();

        // --------------------------------------------------------------
        // Mocked interpretation context – no specific behaviour required
        // --------------------------------------------------------------
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);

        // Mocked Attributes – the method under test does not query it,
        // but we still provide a mock to satisfy the signature.
        Attributes attrs = Mockito.mock(Attributes.class);

        // --------------------------------------------------------------
        // 1. Null name → pre‑condition fails, method must return false
        // --------------------------------------------------------------
        boolean resultWhenNameIsNull = action.callValidPreconditions(ic, null, attrs);
        assertFalse("validPreconditions should return false when the appender name is null",
                resultWhenNameIsNull);

        // --------------------------------------------------------------
        // 2. Valid (non‑null) name → pre‑condition passes, method must return true
        // --------------------------------------------------------------
        boolean resultWhenNameIsValid = action.callValidPreconditions(ic, "myAppender", attrs);
        assertTrue("validPreconditions should return true for a non‑null appender name",
                resultWhenNameIsValid);
    }
}
