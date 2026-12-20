package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyAction_validPreconditions_Test {

    private Context context;

    private TestablePropertyAction propertyAction;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    /**
     * Simple subclass that makes the protected {@code validPreconditions} method public for testing.
     */
    private static class TestablePropertyAction extends PropertyAction {

        @Override
        public boolean validPreconditions(SaxEventInterpretationContext interpretationContext, String localName, Attributes attributes) {
            return super.validPreconditions(interpretationContext, localName, attributes);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context so that StatusManager can collect warnings.
        context = new ContextBase();
        propertyAction = new TestablePropertyAction();
        propertyAction.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test contamination.
        propertyAction = null;
        context = null;
    }

    private static Stream<Arguments> provideAllReturnTrueCases() {
        return Stream.of(// normal element name
        Arguments.of(null, "anyName", null, "normal element, all parameters non‑null"), // deprecated element – still must return true (warning is verified elsewhere)
        Arguments.of(null, "substitutionProperty", null, "deprecated element – return value only"), // all arguments null – method must handle gracefully
        Arguments.of(null, null, null, "all arguments null"));
    }

    private static Stream<Arguments> provideNoWarningCases() {
        return Stream.of(Arguments.of(null, "property", null, "regular element name"), Arguments.of(null, "", null, "empty string as element name"), Arguments.of(null, null, null, "null element name"));
    }

    @Test
    void validPreconditions_deprecatedElement_logsWarning() {
        // GIVEN
        String deprecatedElement = "substitutionProperty";
        // WHEN
        boolean result = propertyAction.validPreconditions(mockInterpretationContext, deprecatedElement, mockAttributes);
        // THEN
        assertTrue(result, "validPreconditions should always return true");
        // The warning should have been added to the context's StatusManager.
        assertEquals(1, context.getStatusManager().getCount(), "Exactly one status entry (the warning) is expected");
        String expectedMessagePart = "[substitutionProperty] element has been deprecated";
        String actualMessage = context.getStatusManager().getCopyOfStatusList().get(0).getMessage();
        assertTrue(actualMessage.contains(expectedMessagePart), "Warning message should contain the deprecation notice");
    }

    @Test
    void validPreconditions_regularElement_noWarning() {
        // GIVEN
        String regularElement = "property";
        // WHEN
        boolean result = propertyAction.validPreconditions(mockInterpretationContext, regularElement, mockAttributes);
        // THEN
        assertTrue(result, "validPreconditions should always return true");
        // No warning should have been logged.
        assertEquals(0, context.getStatusManager().getCount(), "No status entries should be present for a non‑deprecated element");
    }

    @ParameterizedTest(name = "[{index}] returns true for localName=''{1}''")
    @MethodSource("provideAllReturnTrueCases")
    void validPreconditions_alwaysReturnsTrue(SaxEventInterpretationContext ctx, String localName, Attributes attrs, String description) {
        // WHEN
        boolean result = propertyAction.validPreconditions(ctx, localName, attrs);
        // THEN
        assertTrue(result, "validPreconditions should always return true – " + description);
        // No warning is expected for these cases (they are covered in separate groups).
        assertEquals(0, context.getStatusManager().getCount(), "No status entries should be present for this scenario – " + description);
    }

    @Test
    void validPreconditions_warnsOnDeprecatedElement() {
        // GIVEN
        String deprecatedElement = "substitutionProperty";
        // WHEN
        boolean result = propertyAction.validPreconditions(mockInterpretationContext, deprecatedElement, mockAttributes);
        // THEN
        assertTrue(result, "validPreconditions should always return true");
        // Exactly one warning should have been added.
        assertEquals(1, context.getStatusManager().getCount(), "Exactly one status entry (the warning) is expected");
        String expectedMessage = "[substitutionProperty] element has been deprecated. Please use the [variable] element instead.";
        String actualMessage = context.getStatusManager().getCopyOfStatusList().get(0).getMessage();
        assertEquals(expectedMessage, actualMessage, "The deprecation warning message must match the expected text");
    }

    @ParameterizedTest(name = "[{index}] no warning for localName=''{1}''")
    @MethodSource("provideNoWarningCases")
    void validPreconditions_noWarnOnOtherElements(SaxEventInterpretationContext ctx, String localName, Attributes attrs, String description) {
        // WHEN
        boolean result = propertyAction.validPreconditions(ctx, localName, attrs);
        // THEN
        assertTrue(result, "validPreconditions should always return true – " + description);
        assertEquals(0, context.getStatusManager().getCount(), "No warning should be logged for localName='" + localName + "' – " + description);
    }
}
