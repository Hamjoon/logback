package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * JUnit‑4 test suite for {@link TimestampAction}.
 *
 * The tests are written from the perspective of three independent “experts”.
 * Each expert contributes a test case for one public behaviour of the class.
 * The suite therefore covers:
 *
 * 1. Successful validation of required attributes.
 * 2. Detection of missing/empty required attributes (error handling).
 * 3. Correct construction of a {@link TimestampModel} from the supplied attributes.
 *
 * The test class deliberately avoids mocking any abstract class or interface
 * from the Logback library (as required by the task).  Only concrete classes
 * from the library are instantiated; all other collaborators are supplied
 * via Mockito.
 */
public class TimestampActionTest {

    /**
     * A thin concrete subclass that exposes the protected hooks of
     * {@link TimestampAction} for testing purposes.
     */
    private static class TestableTimestampAction extends TimestampAction {
        /** delegate to the protected method */
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                              String name,
                                              AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        /** delegate to the protected method */
        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    private TestableTimestampAction action;
    private SaxEventInterpretationContext interpretationContext;
    private Context mockContext;
    private StatusManager mockStatusManager;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        // create a spy so we can verify that addError(..) is invoked
        action = Mockito.spy(new TestableTimestampAction());

        // mock the Logback infrastructure that the Action base‑class expects
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // the interpreter is not used by the methods under test, so a simple mock suffices
        mockInterpreter = mock(SaxEventInterpreter.class);

        // build a real interpretation context (it only stores the context & interpreter)
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // make the action aware of the (mocked) context – required for addError(..) to work
        action.setContext(mockContext);
    }

    /**
     * Expert 1 – typical successful pre‑condition validation.
     *
     * Both required attributes (key and datePattern) are present and non‑empty.
     * The method must return {@code true} and must not report any errors.
     */
    @Test
    public void validPreconditions_ShouldReturnTrueWhenAllRequiredAttributesPresent() {
        // arrange
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "myKey");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy-MM-dd");

        // act
        boolean result = action.callValidPreconditions(interpretationContext, "timestamp", attrs);

        // assert
        assertTrue("Pre‑conditions should be satisfied when required attributes are present", result);
        // verify that no error was recorded
        verify(action, never()).addError(anyString());
    }

    /**
     * Expert 2 – error handling when a required attribute is missing or empty.
     *
     * The method must return {@code false} and must call {@code addError(..)} with a
     * message that mentions the missing attribute.
     */
    @Test
    public void validPreconditions_ShouldReturnFalseAndLogErrorWhenKeyMissing() {
        // arrange – only datePattern is supplied
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy-MM-dd");

        // act
        boolean result = action.callValidPreconditions(interpretationContext, "timestamp", attrs);

        // assert
        assertFalse("Pre‑conditions should fail when the key attribute is missing", result);

        // capture the error message passed to addError
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(action, atLeastOnce()).addError(captor.capture());

        String loggedMessage = captor.getValue();
        assertThat("Error message should mention the missing key attribute",
                loggedMessage, containsString(Action.KEY_ATTRIBUTE));
    }

    /**
     * Expert 2 – error handling when the datePattern attribute is missing or empty.
     */
    @Test
    public void validPreconditions_ShouldReturnFalseAndLogErrorWhenDatePatternMissing() {
        // arrange – only key is supplied
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "myKey");

        // act
        boolean result = action.callValidPreconditions(interpretationContext, "timestamp", attrs);

        // assert
        assertFalse("Pre‑conditions should fail when the datePattern attribute is missing", result);

        // capture the error message
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(action, atLeastOnce()).addError(captor.capture());

        String loggedMessage = captor.getValue();
        assertThat("Error message should mention the missing datePattern attribute",
                loggedMessage, containsString(TimestampAction.DATE_PATTERN_ATTRIBUTE));
    }

    /**
     * Expert 3 – building a {@link TimestampModel} from a full set of attributes.
     *
     * All four possible attributes (key, datePattern, timeReference, scope) are supplied.
     * The returned model must be a {@link TimestampModel} with matching field values.
     */
    @Test
    public void buildCurrentModel_ShouldCreateTimestampModelWithAllAttributesSet() {
        // arrange
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "myKey");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy-MM-dd HH:mm:ss");
        attrs.addAttribute("", "", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "CDATA", "currentTimeMillis");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        // act
        Model model = action.callBuildCurrentModel(interpretationContext, "timestamp", attrs);

        // assert
        assertNotNull("Model must not be null", model);
        assertTrue("Model must be an instance of TimestampModel", model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("Key should be copied from attributes", "myKey", tsModel.getKey());
        assertEquals("DatePattern should be copied from attributes", "yyyy-MM-dd HH:mm:ss", tsModel.getDatePattern());
        assertEquals("TimeReference should be copied from attributes", "currentTimeMillis", tsModel.getTimeReference());
        assertEquals("ScopeStr should be copied from attributes", "context", tsModel.getScopeStr());
    }

    /**
     * Expert 3 – building a model when optional attributes are absent.
     *
     * Only the mandatory attributes are supplied; optional ones must be {@code null}
     * in the resulting {@link TimestampModel}.
     */
    @Test
    public void buildCurrentModel_ShouldHandleMissingOptionalAttributesGracefully() {
        // arrange
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "onlyKey");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy/MM/dd");

        // act
        Model model = action.callBuildCurrentModel(interpretationContext, "timestamp", attrs);

        // assert
        assertTrue(model instanceof TimestampModel);
        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("onlyKey", tsModel.getKey());
        assertEquals("yyyy/MM/dd", tsModel.getDatePattern());
        assertNull("TimeReference should be null when not supplied", tsModel.getTimeReference());
        assertNull("ScopeStr should be null when not supplied", tsModel.getScopeStr());
    }
}
