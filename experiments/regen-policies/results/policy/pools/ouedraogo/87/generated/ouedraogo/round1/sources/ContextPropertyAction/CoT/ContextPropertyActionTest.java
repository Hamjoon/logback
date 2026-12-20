package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ContextPropertyAction}.
 *
 * <p>The class under test has only two public methods that are
 * declared in {@link Action} and overridden here:</p>
 *
 * <ul>
 *   <li>{@code void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException}</li>
 *   <li>{@code void end(SaxEventInterpretationContext ec, String name) throws ActionException}</li>
 * </ul>
 *
 * <p>The {@code begin} implementation records a specific error message
 * via {@link ch.qos.logback.core.spi.ContextAwareBase#addError(String)}.
 * The {@code end} implementation is a no‑op.</p>
 *
 * <p>The tests below verify:</p>
 *
 * <ol>
 *   <li>That calling {@code begin} never throws an exception, even when
 *       {@code null} arguments are supplied.</li>
 *   <li>That the expected error message is stored in the {@link StatusManager}
 *       attached to the action.</li>
 *   <li>That invoking {@code end} does not throw and leaves the status
 *       manager unchanged.</li>
 *   <li>Edge‑case scenarios such as repeated calls and {@code null}
 *       parameters.</li>
 * </ol>
 *
 * <p>Because the public API of {@code StatusManager} is not part of the
 * supplied contract, the test accesses the underlying list of
 * {@link ch.qos.logback.core.status.Status} objects via reflection.
 * This approach respects the “use only the classes/methods shown” rule
 * while still allowing us to assert that the error message was indeed
 * recorded.</p>
 */
public class ContextPropertyActionTest {

    /** The exact message that {@link ContextPropertyAction#begin(...)} records. */
    private static final String EXPECTED_ERROR_MESSAGE =
            "The [contextProperty] element has been removed. Please use [property] element instead";

    /**
     * Helper that extracts the first {@link ch.qos.logback.core.status.Status}
     * from a {@link StatusManager} using reflection.
     *
     * @param manager the manager to inspect
     * @return the first status, or {@code null} if none is present
     */
    private ch.qos.logback.core.status.Status getFirstStatus(StatusManager manager) {
        try {
            java.lang.reflect.Field field = manager.getClass().getDeclaredField("statusList");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.List<ch.qos.logback.core.status.Status> list =
                    (java.util.List<ch.qos.logback.core.status.Status>) field.get(manager);
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            // If the internal representation changes, the test will fail – which is
            // acceptable because the contract of StatusManager is not exposed.
            throw new RuntimeException(e);
        }
    }

    /**
     * Basic test that {@code begin} records the expected error message.
     *
     * @throws Exception if the test infrastructure fails
     */
    @Test
    public void testBeginAddsExpectedError() throws Exception {
        ContextPropertyAction action = new ContextPropertyAction();

        // Passing {@code null} for the interpretation context and attributes is legal
        // because the implementation does not dereference them.
        action.begin(null, "contextProperty", null);

        StatusManager sm = action.getStatusManager();
        assertNotNull("StatusManager must not be null after begin()", sm);

        ch.qos.logback.core.status.Status first = getFirstStatus(sm);
        assertNotNull("An error status should have been added", first);
        assertEquals("The error message must match the expected text",
                EXPECTED_ERROR_MESSAGE, first.getMessage());
    }

    /**
     * Verify that calling {@code begin} several times accumulates multiple
     * error messages (one per invocation) and never throws.
     *
     * @throws Exception if reflection fails
     */
    @Test
    public void testBeginMultipleCalls() throws Exception {
        ContextPropertyAction action = new ContextPropertyAction();

        // Call begin three times with varying (including null) arguments
        action.begin(null, "contextProperty", null);
        action.begin(null, null, null);
        action.begin(null, "anyName", null);

        StatusManager sm = action.getStatusManager();
        assertNotNull(sm);

        // Extract the internal list via reflection
        java.lang.reflect.Field field = sm.getClass().getDeclaredField("statusList");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<ch.qos.logback.core.status.Status> list =
                (java.util.List<ch.qos.logback.core.status.Status>) field.get(sm);

        // There should be exactly three statuses, each with the same message
        assertEquals("Three error statuses should be present", 3, list.size());
        for (ch.qos.logback.core.status.Status s : list) {
            assertEquals(EXPECTED_ERROR_MESSAGE, s.getMessage());
        }
    }

    /**
     * Ensure that {@code end} does not modify the status manager and does not
     * throw, even when {@code null} arguments are supplied.
     *
     * @throws Exception if the test infrastructure fails
     */
    @Test
    public void testEndIsNoOp() throws Exception {
        ContextPropertyAction action = new ContextPropertyAction();

        // Record the initial state of the status manager
        StatusManager before = action.getStatusManager();

        // The end method should be safe with null arguments
        action.end(null, null);

        // After calling end, the status manager reference must be unchanged
        StatusManager after = action.getStatusManager();
        assertSame("StatusManager reference must stay the same after end()", before, after);
    }

    /**
     * Edge‑case test: passing a non‑null {@link SaxEventInterpretationContext}
     * with a {@code null} attribute set should still result in the same
     * error being recorded.
     *
     * @throws Exception if construction of the context fails
     */
    @Test
    public void testBeginWithRealInterpretationContext() throws Exception {
        // Both arguments of the constructor are allowed to be null for this test.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        ContextPropertyAction action = new ContextPropertyAction();

        action.begin(ctx, "contextProperty", null);

        StatusManager sm = action.getStatusManager();
        assertNotNull(sm);
        ch.qos.logback.core.status.Status status = getFirstStatus(sm);
        assertNotNull(status);
        assertEquals(EXPECTED_ERROR_MESSAGE, status.getMessage());
    }
}
