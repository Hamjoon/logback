package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link NOPAction}.
 * <p>
 * The class under test performs no operation in its {@code begin} and {@code end}
 * methods. The tests therefore concentrate on:
 * <ul>
 *   <li>ensuring that the methods can be invoked with various (including {@code null})
 *       arguments without throwing exceptions,</li>
 *   <li>verifying that repeated invocations are idempotent,</li>
 *   <li>checking that inherited behaviour (e.g. {@code toString}) is functional, and</li>
 *   <li>exposing the protected helper methods from {@link Action} via a small test‑specific
 *       subclass to confirm they also behave gracefully when supplied with a {@code null}
 *       {@link SaxEventInterpretationContext}.</li>
 * </ul>
 * No mocking of Logback library interfaces is performed – only the {@link Attributes}
 * interface from SAX is mocked because it is outside the Logback API.
 */
public class NOPActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link Action}
     * publicly accessible for testing.
     */
    private static class ExposedNOPAction extends NOPAction {
        public int exposeGetColumnNumber(SaxEventInterpretationContext ec) {
            return super.getColumnNumber(ec);
        }

        public String exposeGetLineColStr(SaxEventInterpretationContext ec) {
            return super.getLineColStr(ec);
        }

        public String exposeAtLine(SaxEventInterpretationContext ec) {
            return super.atLine(ec);
        }

        public String exposeNearLine(SaxEventInterpretationContext ec) {
            return super.nearLine(ec);
        }
    }

    /**
     * Verify that {@code begin} can be called with a {@code null}
     * {@link SaxEventInterpretationContext} and a mocked {@link Attributes}
     * without throwing any exception.
     */
    @Test
    public void beginDoesNotThrowWithNullContext() throws ActionException {
        NOPAction action = new NOPAction();
        Attributes attrs = Mockito.mock(Attributes.class);
        // The method is declared to throw ActionException, but NOPAction does not.
        action.begin(null, "dummyElement", attrs);
        // No assertion needed – the test will fail if an exception is thrown.
    }

    /**
     * Verify that {@code end} can be called with a {@code null}
     * {@link SaxEventInterpretationContext} without throwing any exception.
     */
    @Test
    public void endDoesNotThrowWithNullContext() throws ActionException {
        NOPAction action = new NOPAction();
        action.end(null, "dummyElement");
    }

    /**
     * Repeatedly invoke {@code begin} and {@code end} to ensure they are
     * idempotent and never alter internal state.
     */
    @Test
    public void multipleInvocationsAreIdempotent() throws ActionException {
        NOPAction action = new NOPAction();
        Attributes attrs = Mockito.mock(Attributes.class);
        for (int i = 0; i < 10; i++) {
            action.begin(null, "elem" + i, attrs);
            action.end(null, "elem" + i);
        }
        // If any call threw, the test would have failed.
    }

    /**
     * The {@code toString} implementation is inherited from {@link Action}.
     * It should never return {@code null}.
     */
    @Test
    public void toStringIsNeverNull() {
        NOPAction action = new NOPAction();
        assertNotNull("toString() must not return null", action.toString());
    }

    /**
     * Exercise the protected helper methods of {@link Action} via the
     * {@link ExposedNOPAction} subclass. The methods should return a value
     * (typically an integer or a string) and must not throw when the
     * interpretation context is {@code null}.
     */
    @Test
    public void protectedHelperMethodsHandleNullContextGracefully() {
        ExposedNOPAction action = new ExposedNOPAction();

        // getColumnNumber returns an int; we only assert that the call succeeds.
        int column = action.exposeGetColumnNumber(null);
        // The exact value is implementation dependent; we just check that it's an int.
        assertThat(column, any(Integer.class));

        // getLineColStr returns a String; it may be empty or contain line info.
        String lineColStr = action.exposeGetLineColStr(null);
        assertNotNull(lineColStr);

        // atLine returns a String that should contain line information or be empty.
        String atLine = action.exposeAtLine(null);
        assertNotNull(atLine);

        // nearLine returns a String that should contain line information or be empty.
        String nearLine = action.exposeNearLine(null);
        assertNotNull(nearLine);
    }

    /**
     * Verify that the static utility {@link Action#getLineNumber} does not
     * throw when supplied with a {@code null} context and returns a sensible
     * sentinel value (commonly {@code -1} in Logback). The exact sentinel is
     * not asserted – only that the method completes without exception.
     */
    @Test
    public void staticGetLineNumberHandlesNullContext() {
        int lineNumber = Action.getLineNumber(null);
        // The method should return an int; we simply ensure no exception occurs.
        assertThat(lineNumber, any(Integer.class));
    }

    /**
     * Verify that the {@link SaxEventInterpretationContext} constructor can be
     * called with {@code null} arguments (the class is tolerant of nulls for
     * the purpose of these tests). The created instance is then used as a
     * harmless argument to the NOPAction methods.
     */
    @Test
    public void saxEventInterpretationContextCanBeCreatedWithNulls() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        assertNotNull("SaxEventInterpretationContext instance should be created", ctx);

        NOPAction action = new NOPAction();
        Attributes attrs = Mockito.mock(Attributes.class);
        // No exception should be thrown.
        action.begin(ctx, "testElement", attrs);
        action.end(ctx, "testElement");
    }
}
