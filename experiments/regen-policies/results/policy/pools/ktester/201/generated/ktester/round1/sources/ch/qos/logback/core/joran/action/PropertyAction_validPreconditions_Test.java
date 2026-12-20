package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class PropertyAction_validPreconditions_Test {

    static ContextBase context;

    static SaxEventInterpretationContext interpretationContext;

    static TestablePropertyAction action;

    /**
     * Simple subclass that makes the protected method public for testing.
     */
    static class TestablePropertyAction extends PropertyAction {

        public boolean callValidPreconditions(SaxEventInterpretationContext ctx, String localName, Attributes attrs) {
            return super.validPreconditions(ctx, localName, attrs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        // The interpreter is not needed for the precondition check, so we pass a real instance.
        interpretationContext = new SaxEventInterpretationContext(context, null);
        action = new TestablePropertyAction();
        action.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status manager to avoid cross‑test contamination.
        context.getStatusManager().clear();
        context = null;
        interpretationContext = null;
        action = null;
    }

    /**
     * Provides a matrix of edge‑case inputs for {@code validPreconditions}.
     *
     * @return a stream of arguments:
     *         - test description (for readability only)
     *         - localName to pass (may be {@code null})
     *         - whether the {@code SaxEventInterpretationContext} argument should be {@code null}
     *         - whether a non‑null {@link Attributes} mock should be supplied
     *         - the expected warning message (or {@code null} when no warning is expected)
     */
    static Stream<Arguments> providePreconditionEdgeCases() {
        return Stream.of(// localName is null – no warning expected
        Arguments.of("null localName", null, false, false, null), // empty string – no warning expected
        Arguments.of("empty localName", "", false, false, null), // different case – no warning expected (check is case‑sensitive)
        Arguments.of("different case", "SubstitutionProperty", false, false, null), // leading/trailing whitespace – no warning expected
        Arguments.of("whitespace padded", " substitutionProperty ", false, false, null), // longer name containing the keyword as a prefix – no warning expected
        Arguments.of("longer name", "substitutionPropertyExtra", false, false, null), // non‑null Attributes instance – warning still expected
        Arguments.of("non‑null attributes", "substitutionProperty", false, true, "[substitutionProperty] element has been deprecated. Please use the [variable] element instead."), // null interpretationContext – warning still expected
        Arguments.of("null context with substitutionProperty", "substitutionProperty", true, false, "[substitutionProperty] element has been deprecated. Please use the [variable] element instead."));
    }

    @Test
    void validPreconditions_returnsTrueAndAddsWarningForDeprecatedElement() {
        // GIVEN
        // empty – not used by the method
        Attributes attrs = new AttributesImpl();
        // WHEN
        boolean result = action.callValidPreconditions(interpretationContext, "substitutionProperty", attrs);
        // THEN
        assertTrue(result, "validPreconditions should always return true");
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one status should have been added");
        Status status = statusList.get(0);
        assertTrue(status instanceof WarnStatus, "The status should be a warning");
        assertEquals("[substitutionProperty] element has been deprecated. Please use the [variable] element instead.", status.getMessage(), "Warning message should match the one defined in PropertyAction");
    }

    @Test
    void validPreconditions_returnsTrueAndAddsNoWarningForRegularElement() {
        // GIVEN
        Attributes attrs = new AttributesImpl();
        // WHEN
        boolean result = action.callValidPreconditions(interpretationContext, "property", attrs);
        // THEN
        assertTrue(result, "validPreconditions should always return true");
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertTrue(statusList.isEmpty(), "No status should be added for a non‑deprecated element");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("providePreconditionEdgeCases")
    void validPreconditions_edgeCases(String _description, String localName, boolean useNullContext, boolean mockAttributes, String expectedWarning) {
        // GIVEN
        Attributes attrs = mockAttributes ? mock(Attributes.class) : null;
        SaxEventInterpretationContext ctx = useNullContext ? null : interpretationContext;
        // WHEN
        boolean result = action.callValidPreconditions(ctx, localName, attrs);
        // THEN
        assertTrue(result, "validPreconditions should always return true");
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        if (expectedWarning != null) {
            // Exactly one warning must have been added.
            assertEquals(1, statusList.size(), "A warning should have been logged for localName = '" + localName + "'");
            Status status = statusList.get(0);
            assertTrue(status instanceof WarnStatus, "The logged status must be a WarnStatus");
            assertEquals(expectedWarning, status.getMessage(), "Warning message does not match the expected text");
        } else {
            // No status should be present.
            assertTrue(statusList.isEmpty(), "No warning should be logged for localName = '" + localName + "'");
        }
    }
}
