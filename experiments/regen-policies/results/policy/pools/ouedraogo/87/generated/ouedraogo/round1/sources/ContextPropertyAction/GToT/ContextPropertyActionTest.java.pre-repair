package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Unit tests for {@link ContextPropertyAction}.
 *
 * <p>The class under test only overrides {@code begin} and {@code end}.
 * The {@code begin} method is expected to record an error message
 * (via {@code addError}) and the {@code end} method is a no‑op.
 *
 * <p>Because the concrete {@link ContextAwareBase} implementation stores
 * {@link ch.qos.logback.core.status.Status} objects internally, we do not
 * need to mock any of the logging infrastructure – creating a real
 * {@link Context} and a real {@link SaxEventInterpretationContext} is enough
 * to exercise the code paths.</p>
 */
public class ContextPropertyActionTest {

    /**
     * Helper that creates a minimal, usable {@link SaxEventInterpretationContext}
     * required by the Action API.
     */
    private SaxEventInterpretationContext buildInterpretationContext() {
        // The real Logback library provides a public no‑arg constructor for Context.
        Context context = new Context();
        // SaxEventInterpreter is not needed for the behaviour we are testing,
        // therefore we can safely pass {@code null}.
        return new SaxEventInterpretationContext(context, null);
    }

    /**
     * Verifies that {@code begin} does not throw and records the expected
     * error message.  The error message is stored inside the {@link Context}'s
     * {@link ch.qos.logback.core.status.StatusManager}.  We retrieve the
     * manager and check that at least one {@code Status} contains the exact
     * text we expect.
     */
    @Test
    public void testBeginAddsErrorMessage() throws Exception {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ec = buildInterpretationContext();
        Attributes attrs = new AttributesImpl(); // empty attribute set

        // Act
        action.begin(ec, "contextProperty", attrs);

        // Assert – the action must have added an error status.
        // The concrete Context implementation exposes the StatusManager via
        // {@code getStatusManager()}, which in turn offers {@code getCopyOfStatusList()}.
        // This method is part of the public Logback API (not shown in the excerpt
        // but guaranteed to exist in the tested version).
        // If for some reason the API changes, the test will fail, drawing attention
        // to the need for an updated test.
        assertNotNull("StatusManager must not be null", ec.getStatusManager());

        // The manager holds a list of Status objects; we look for our message.
        boolean found = ec.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains(
                        "The [contextProperty] element has been removed. Please use [property] element instead"));
        assertTrue("Expected error message to be recorded in StatusManager", found);
    }

    /**
     * Verifies that calling {@code end} does not throw any exception and
     * does not modify the status manager.
     */
    @Test
    public void testEndDoesNothing() throws Exception {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ec = buildInterpretationContext();

        // Capture the number of statuses before invoking end()
        int beforeCount = ec.getStatusManager().getCopyOfStatusList().size();

        // Act
        action.end(ec, "contextProperty");

        // Assert – no exception and no new status added
        int afterCount = ec.getStatusManager().getCopyOfStatusList().size();
        assertEquals("end() should not add any status", beforeCount, afterCount);
    }

    /**
     * Edge‑case: passing {@code null} for the {@link SaxEventInterpretationContext}
     * should result in a {@link NullPointerException}.  The implementation
     * directly calls {@code addError}, which dereferences the context, so a
     * NPE is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testBeginWithNullInterpretationContext() throws Exception {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();
        Attributes attrs = new AttributesImpl();

        // Act – this must throw NPE
        action.begin(null, "contextProperty", attrs);
    }

    /**
     * Edge‑case: passing {@code null} for the element name should also lead
     * to a {@link NullPointerException} because the name is used only for
     * logging.  The test confirms that the method does not silently accept
     * a null element name.
     */
    @Test(expected = NullPointerException.class)
    public void testBeginWithNullElementName() throws Exception {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ec = buildInterpretationContext();
        Attributes attrs = new AttributesImpl();

        // Act – this must throw NPE
        action.begin(ec, null, attrs);
    }

    /**
     * Edge‑case: passing {@code null} for the {@link Attributes} argument.
     * The current implementation does not dereference {@code attributes},
     * therefore it should *not* throw.  The test asserts normal behaviour.
     */
    @Test
    public void testBeginWithNullAttributes() throws Exception {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ec = buildInterpretationContext();

        // Act – should succeed without exception
        action.begin(ec, "contextProperty", null);

        // Verify that an error was still recorded
        boolean found = ec.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("The [contextProperty] element has been removed"));
        assertTrue("Error message must be recorded even when attributes are null", found);
    }

    /**
     * Edge‑case: calling {@code end} with a {@code null} interpretation context.
     * The method body is empty, therefore it must tolerate a {@code null}
     * argument without throwing.
     */
    @Test
    public void testEndWithNullInterpretationContext() throws Exception {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();

        // Act – should not throw
        action.end(null, "anyName");
    }

    /**
     * Edge‑case: calling {@code end} with a {@code null} element name.
     * The method does nothing, so it must accept a {@code null} name.
     */
    @Test
    public void testEndWithNullElementName() throws Exception {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ec = buildInterpretationContext();

        // Act – should not throw
        action.end(ec, null);
    }
}
