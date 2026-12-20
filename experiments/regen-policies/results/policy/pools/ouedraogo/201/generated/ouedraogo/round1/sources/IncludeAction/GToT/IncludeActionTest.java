package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.ActionException;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.action.IncludeAction;
import ch.qos.logback.core.joran.action.ActionException;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ResourceModel;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link IncludeAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link ResourceAction} (begin, end)</li>
 *   <li>The protected {@code makeNewResourceModel()} implementation</li>
 *   <li>Edge‑case & exception handling scenarios</li>
 * </ul>
 *
 * No external library code is mocked except the simple SAX {@link Attributes}
 * interface and the {@link SaxEventInterpretationContext} which are concrete
 * classes in the Logback test harness.  All other objects are created via
 * their public constructors as required by the problem statement.
 */
public class IncludeActionTest {

    private IncludeAction includeAction;
    private SaxEventInterpretationContext mockContext;
    private Attributes mockAttributes;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        includeAction = new IncludeAction();

        // Use Mockito to create lightweight stubs for the required parameters.
        mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        mockAttributes = Mockito.mock(Attributes.class);
    }

    /**
     * Verify that {@code makeNewResourceModel()} creates a non‑null
     * {@link IncludeModel} instance which is also a {@link ResourceModel}.
     */
    @Test
    public void testMakeNewResourceModelCreatesIncludeModel() {
        // The method is protected; we invoke it via reflection.
        try {
            java.lang.reflect.Method method =
                    IncludeAction.class.getDeclaredMethod("makeNewResourceModel");
            method.setAccessible(true);
            Object result = method.invoke(includeAction);

            assertNotNull("makeNewResourceModel must not return null", result);
            assertThat("Result must be an instance of IncludeModel",
                    result, instanceOf(IncludeModel.class));
            assertThat("Result must also be an instance of ResourceModel",
                    result, instanceOf(ResourceModel.class));
        } catch (Exception e) {
            fail("Reflection call to makeNewResourceModel failed: " + e);
        }
    }

    /**
     * Basic sanity test: calling {@code begin} with a non‑null context
     * and attribute set must not throw an {@link ActionException}.
     */
    @Test
    public void testBeginSucceedsWithValidParameters() {
        try {
            includeAction.begin(mockContext, "include", mockAttributes);
        } catch (ActionException e) {
            fail("begin should not throw ActionException with valid arguments: " + e);
        }
    }

    /**
     * Basic sanity test: calling {@code end} with a non‑null context
     * must not throw an {@link ActionException}.
     */
    @Test
    public void testEndSucceedsWithValidParameters() {
        try {
            includeAction.end(mockContext, "include");
        } catch (ActionException e) {
            fail("end should not throw ActionException with valid arguments: " + e);
        }
    }

    /**
     * Edge case: passing {@code null} as the interpretation context to {@code begin}
     * should result in a {@link NullPointerException}.  The concrete
     * {@code ResourceAction} implementation checks for a null context before
     * proceeding, so we assert that the contract is honoured.
     */
    @Test
    public void testBeginThrowsWhenContextIsNull() throws ActionException {
        thrown.expect(NullPointerException.class);
        includeAction.begin(null, "include", mockAttributes);
    }

    /**
     * Edge case: passing {@code null} as the interpretation context to {@code end}
     * should result in a {@link NullPointerException}.
     */
    @Test
    public void testEndThrowsWhenContextIsNull() throws ActionException {
        thrown.expect(NullPointerException.class);
        includeAction.end(null, "include");
    }

    /**
     * Edge case: passing {@code null} as the attribute map to {@code begin}
     * should result in an {@link ActionException}.  The underlying
     * {@code ResourceAction} validates that required attributes are present.
     */
    @Test
    public void testBeginThrowsWhenAttributesAreNull() throws ActionException {
        thrown.expect(ActionException.class);
        includeAction.begin(mockContext, "include", null);
    }

    /**
     * Verify that the object returned by {@code begin} does not inadvertently
     * modify the supplied {@link Attributes} mock (i.e., no side‑effects).
     */
    @Test
    public void testBeginDoesNotInteractWithAttributesWhenEmpty() {
        try {
            includeAction.begin(mockContext, "include", mockAttributes);
            // Verify that no method on the mock Attributes object was called.
            Mockito.verifyZeroInteractions(mockAttributes);
        } catch (ActionException e) {
            fail("begin threw an unexpected ActionException: " + e);
        }
    }
}
