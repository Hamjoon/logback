package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class Action_body_1_SBTest {

    /**
     * A minimal concrete {@link Action} implementation so that we can instantiate it.
     * The {@code begin} and {@code end} methods are no‑ops because the test only
     * exercises the {@code body} method, which itself is a no‑op in the base class.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // no‑op
        }

        // The current version of {@link Action} declares an abstract
        // {@code end} method that takes a {@link SaxEventInterpretationContext}
        // and a {@code String}.  We provide a no‑op implementation to satisfy
        // the compiler.
        @Override
        public void end(SaxEventInterpretationContext ic, String body) throws ActionException {
            // no‑op
        }

        // Some older versions also have a single‑argument {@code end} method.
        // Keeping this override does not hurt and ensures compatibility.
        @Override
        public void end(SaxEventInterpretationContext ic) throws ActionException {
            // no‑op
        }
    }

    @Test
    public void testBody() throws Exception {
        // Arrange: create a mock interpretation context and a concrete Action instance.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Action action = new TestAction();

        // Act: invoke the body method with a sample string.
        String sampleBody = "sample body text";
        action.body(mockContext, sampleBody);

        // Assert: the method should complete without throwing and must not interact with the context.
        Mockito.verifyNoInteractions(mockContext);
    }
}
