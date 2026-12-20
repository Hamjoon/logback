package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.util.Iterator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyAction_validPreconditions_Test {

    /**
     * The Logback context used by the action.
     */
    private ContextBase context;

    /**
     * Interpretation context required by the action.
     */
    private SaxEventInterpretationContext interpretationContext;

    /**
     * Instance of the testable subclass that exposes {@code validPreconditions}.
     */
    private TestablePropertyAction propertyAction;

    /**
     * Mocked {@link Attributes} – its content is irrelevant for the current tests.
     */
    @Mock
    private Attributes attributes;

    /**
     * Mocked {@link Attributes}. Its content is irrelevant for the current tests.
     */
    @Mock
    private Attributes mockAttributes;

    /**
     * Simple subclass that makes the protected method public for testing.
     */
    private static class TestablePropertyAction extends PropertyAction {

        public boolean callValidPreconditions(SaxEventInterpretationContext ctx, String localName, Attributes attrs) {
            return super.validPreconditions(ctx, localName, attrs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Logback context and the interpretation context before each test.
        context = new ContextBase();
        interpretationContext = new SaxEventInterpretationContext(context, null);
        propertyAction = new TestablePropertyAction();
        propertyAction.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Print any statuses that might have been recorded – useful when a test fails.
        // (In a real test suite you might omit this to keep output clean.)
        context.getStatusManager().clear();
        context = null;
        interpretationContext = null;
        propertyAction = null;
    }

    /**
     * Supplies the arguments for {@link #validPreconditions_variousInputs}.
     *
     * Each {@link Arguments} element corresponds to one test case from the JSON description.
     */
    private static Stream<Arguments> provideValidPreconditionsCases() {
        // A non‑null interpretation context used for the majority of cases.
        SaxEventInterpretationContext nonNullCtx = new SaxEventInterpretationContext(new ContextBase(), null);
        // The mock Attributes instance will be injected by Mockito at runtime.
        // In the static method we cannot reference the mock directly, so we pass a placeholder
        // (null) and let the test method use the field `mockAttributes` when needed.
        // To keep the source simple, we will use `null` for attrs when the test expects a real mock,
        // and replace it inside the test method.
        return Stream.of(// 1. deprecated element – warning expected
        Arguments.of(nonNullCtx, "substitutionProperty", null, true), // 2. non‑deprecated element – no warning
        Arguments.of(nonNullCtx, "variable", null, false), // 3. null localName – no warning
        Arguments.of(nonNullCtx, null, null, false), // 4. empty string – no warning
        Arguments.of(nonNullCtx, "", null, false), // 5. leading whitespace – no warning
        Arguments.of(nonNullCtx, " substitutionProperty", null, false), // 6. different case – no warning
        Arguments.of(nonNullCtx, "substitutionproperty", null, false), // 7. null Attributes but deprecated name – warning expected
        Arguments.of(nonNullCtx, "substitutionProperty", null, true), // 8. null interpretation context – warning expected (method should handle it gracefully)
        Arguments.of(null, "substitutionProperty", null, true));
    }

    @Test
    void validPreconditions_deprecatedSubstitutionProperty_addsWarning() {
        // GIVEN
        String localName = "substitutionProperty";
        // WHEN
        boolean result = propertyAction.callValidPreconditions(interpretationContext, localName, mockAttributes);
        // THEN
        assertTrue(result, "validPreconditions should always return true");
        StatusManager sm = context.getStatusManager();
        assertEquals(1, sm.getCount(), "Exactly one status should have been added");
        Iterator<Status> it = sm.getCopyOfStatusList().iterator();
        assertTrue(it.hasNext(), "Status list should contain an entry");
        Status status = it.next();
        String expectedMessage = "[substitutionProperty] element has been deprecated. Please use the [variable] element instead.";
        assertEquals(expectedMessage, status.getMessage(), "The warning message should indicate the deprecation of substitutionProperty");
    }

    @Test
    void validPreconditions_otherElement_noWarning() {
        // GIVEN
        String localName = "property";
        // WHEN
        boolean result = propertyAction.callValidPreconditions(interpretationContext, localName, mockAttributes);
        // THEN
        assertTrue(result, "validPreconditions should always return true");
        StatusManager sm = context.getStatusManager();
        assertEquals(0, sm.getCount(), "No status should have been added for a non‑deprecated element");
    }

    /**
     * Parameterized test that covers all scenarios described in the JSON test case list.
     *
     * @param ctx          the {@link SaxEventInterpretationContext} passed to the method (may be {@code null})
     * @param localName    the element name supplied to {@code validPreconditions}
     * @param attrs        the {@link Attributes} argument (may be {@code null})
     * @param expectWarn   {@code true} if a deprecation warning is expected, {@code false} otherwise
     */
    @ParameterizedTest(name = "[{index}] localName=''{1}'', attrs={2}, ctx={0} → expectWarn={3}")
    @MethodSource("provideValidPreconditionsCases")
    void validPreconditions_variousInputs(SaxEventInterpretationContext ctx, String localName, Attributes attrs, boolean expectWarn) {
        // WHEN
        boolean result = propertyAction.callValidPreconditions(ctx, localName, attrs);
        // THEN
        assertTrue(result, "validPreconditions should always return true");
        StatusManager sm = context.getStatusManager();
        int statusCount = sm.getCount();
        if (expectWarn) {
            assertEquals(1, statusCount, "A deprecation warning should have been added for localName='substitutionProperty'");
            Iterator<Status> it = sm.getCopyOfStatusList().iterator();
            assertTrue(it.hasNext(), "Status list should contain an entry");
            Status status = it.next();
            String expectedMessage = "[substitutionProperty] element has been deprecated. Please use the [variable] element instead.";
            assertEquals(expectedMessage, status.getMessage(), "The warning message should indicate the deprecation of substitutionProperty");
        } else {
            assertEquals(0, statusCount, "No warning should be added when localName does not equal 'substitutionProperty'");
        }
    }
}
