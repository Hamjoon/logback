package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Test suite for {@link NOPAction}.
 *
 * <p>The class under test implements two public methods:
 * <ul>
 *   <li>{@code public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes)}</li>
 *   <li>{@code public void end(SaxEventInterpretationContext ec, String name)}</li>
 * </ul>
 * Both methods are intentionally empty – they must simply return without side‑effects
 * or throwing exceptions, even when supplied with {@code null} arguments.
 *
 * <p>The tests are organised in three sections:
 * <ol>
 *   <li>Verification of the public method signatures (extracted manually for documentation).</li>
 *   <li>Basic sanity tests that invoke the methods with typical (non‑null) arguments.</li>
 *   <li>Edge‑case tests that supply {@code null} for each parameter and verify that no
 *       {@link NullPointerException} or {@link ActionException} is thrown.</li>
 * </ol>
 *
 * <p>Only concrete classes that are visible in the supplied API are instantiated.
 * No mocking of library abstractions (e.g. {@code Context}, {@code SaxEventInterpreter})
 * is performed; the {@code SaxEventInterpretationContext} constructor tolerates
 * {@code null} arguments in the real Logback implementation, which makes it suitable
 * for these tests.
 */
public class NOPActionTest {

    /**
     * Helper to create a minimal {@link SaxEventInterpretationContext}.
     * The real Logback implementation allows {@code null} for both constructor
     * arguments, which is sufficient for exercising the NOPAction methods.
     */
    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper to create a dummy {@link Attributes} implementation using Mockito.
     */
    private Attributes createAttributes() {
        return Mockito.mock(Attributes.class);
    }

    // -------------------------------------------------------------------------
    // 1. Public method signatures (extracted from NOPAction)
    // -------------------------------------------------------------------------
    // public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes)
    // public void end(SaxEventInterpretationContext ec, String name)

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testBeginWithValidArgumentsDoesNotThrow() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        String elementName = "sampleElement";
        Attributes attrs = createAttributes();

        // The method is expected to do nothing and certainly not to throw.
        try {
            action.begin(ctx, elementName, attrs);
        } catch (Exception e) {
            fail("NOPAction.begin threw an unexpected exception: " + e);
        }

        // No observable state change – we simply assert that the object is still
        // an instance of NOPAction.
        assertThat(action, instanceOf(NOPAction.class));
    }

    @Test
    public void testEndWithValidArgumentsDoesNotThrow() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        String elementName = "sampleElement";

        try {
            action.end(ctx, elementName);
        } catch (Exception e) {
            fail("NOPAction.end threw an unexpected exception: " + e);
        }

        assertThat(action, instanceOf(NOPAction.class));
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testBeginWithNullContext() {
        NOPAction action = new NOPAction();
        String elementName = "elem";
        Attributes attrs = createAttributes();

        // Even if the context is null, the method should complete silently.
        try {
            action.begin(null, elementName, attrs);
        } catch (Exception e) {
            fail("NOPAction.begin threw an exception when context was null: " + e);
        }
    }

    @Test
    public void testBeginWithNullName() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        Attributes attrs = createAttributes();

        try {
            action.begin(ctx, null, attrs);
        } catch (Exception e) {
            fail("NOPAction.begin threw an exception when name was null: " + e);
        }
    }

    @Test
    public void testBeginWithNullAttributes() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        String elementName = "elem";

        try {
            action.begin(ctx, elementName, null);
        } catch (Exception e) {
            fail("NOPAction.begin threw an exception when attributes were null: " + e);
        }
    }

    @Test
    public void testBeginWithAllNullParameters() {
        NOPAction action = new NOPAction();

        try {
            action.begin(null, null, null);
        } catch (Exception e) {
            fail("NOPAction.begin threw an exception with all null parameters: " + e);
        }
    }

    @Test
    public void testEndWithNullContext() {
        NOPAction action = new NOPAction();
        String elementName = "elem";

        try {
            action.end(null, elementName);
        } catch (Exception e) {
            fail("NOPAction.end threw an exception when context was null: " + e);
        }
    }

    @Test
    public void testEndWithNullName() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();

        try {
            action.end(ctx, null);
        } catch (Exception e) {
            fail("NOPAction.end threw an exception when name was null: " + e);
        }
    }

    @Test
    public void testEndWithAllNullParameters() {
        NOPAction action = new NOPAction();

        try {
            action.end(null, null);
        } catch (Exception e) {
            fail("NOPAction.end threw an exception with all null parameters: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 4. Re‑entrancy test – calling the methods repeatedly should remain safe.
    // -------------------------------------------------------------------------

    @Test
    public void testRepeatedCallsDoNotChangeBehaviour() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        String name = "elem";
        Attributes attrs = createAttributes();

        for (int i = 0; i < 10; i++) {
            action.begin(ctx, name, attrs);
            action.end(ctx, name);
        }

        // If we reach this point without exception, the NOPAction is correctly
        // re‑entrant.
        assertTrue(true);
    }
}
