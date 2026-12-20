package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class ImportAction_buildCurrentModel_Test {

    /**
     * Instance of the class under test.
     */
    private ImportAction importAction;

    /**
     * Mocked SAX attributes supplied to the method under test.
     */
    @Mock
    private Attributes attributes;

    /**
     * Mocked interpretation context – not used by the method but required by the signature.
     */
    @Mock
    private SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // No stubbing here – each test case configures the mock as required.
        importAction = new ImportAction();
    }

    /**
     * Provides arguments for {@link #buildCurrentModel_successful(...)}.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ol>
     *   <li>interpretationContext (may be {@code null})</li>
     *   <li>localName (may be {@code null} or empty)</li>
     *   <li>value that {@code Attributes#getValue("class")} should return (may be {@code null})</li>
     *   <li>expected className stored inside the {@link ImportModel}</li>
     *   <li>human‑readable description (used as test name)</li>
     *   <li>boolean flag indicating whether we should also verify distinct instances</li>
     * </ol>
     */
//     private static Stream<Arguments> successfulCases() {
//         // 1024‑character class name
//         String longString = "A".repeat(1024);
//         return Stream.of(// Standard case
//         Arguments.of(null, "import", "com.example.MyClass", "com.example.MyClass", "Standard case – normal class attribute", false), // Attribute missing (null)
//         Arguments.of(mock(SaxEventInterpretationContext.class), "import", null, null, "Missing attribute – getValue returns null", false), // Empty attribute value
//         Arguments.of(mock(SaxEventInterpretationContext.class), "import", "", "", "Empty attribute value", false), // Whitespace handling
//         Arguments.of(mock(SaxEventInterpretationContext.class), "import", "   com.example.SpaceClass   ", "   com.example.SpaceClass   ", "Whitespace preserved", false), // Special characters
//         Arguments.of(mock(SaxEventInterpretationContext.class), "import", "com.example.Special$Char", "com.example.Special$Char", "Special characters ($) preserved", false), // Null interpretationContext
//         Arguments.of(null, "import", "com.example.NullContext", "com.example.NullContext", "Null interpretationContext", false), // Null localName
//         Arguments.of(mock(SaxEventInterpretationContext.class), null, "com.example.NullLocal", "com.example.NullLocal", "Null localName", false), // Empty localName
//         Arguments.of(mock(SaxEventInterpretContext.class), "", "com.example.EmptyLocal", "com.example.EmptyLocal", "Empty localName", false), // Unicode characters
//         Arguments.of(mock(SaxEventInterpretationContext.class), "import", "com.example.µñß", "com.example.µñß", "Unicode characters in class name", false), // Very long class name
//         Arguments.of(mock(SaxEventInterpretationContext.class), "import", longString, longString, "Very long (1024‑char) class name", false), // Newline character preserved
//         Arguments.of(mock(SaxEventInterpretationContext.class), "import", "com.example.\nNewLineClass", "com.example.\nNewLineClass", "Newline character preserved", false), // Tab characters preserved
//         Arguments.of(mock(SaxEventInterpretationContext.class), "import", "\tcom.example.TabClass\t", "\tcom.example.TabClass\t", "Tab characters preserved", false), // Instance uniqueness – two calls produce distinct ImportModel objects
//         Arguments.of(mock(SaxEventInterpretationContext.class), "import", "com.example.DuplicateTest", "com.example.DuplicateTest", "Instance uniqueness – two calls produce distinct ImportModel objects", true));
//     }

    /**
     * Supplies arguments for {@link #buildCurrentModel_exceptions(...)}.
     *
     * <p>Each entry provides a mock {@link Attributes} whose {@code getValue}
     * method throws the specified runtime exception.
     */
//     private static Stream<Arguments> exceptionCases() {
//         Attributes illegalStateAttrs = org.mockito.Mockito.mock(Attributes.class);
//         org.mockito.Mockito.when(illegalStateAttrs.getValue(org.mockito.ArgumentMatchers.eq("class"))).thenThrow(new IllegalStateException("simulated"));
//         Attributes nullPointerAttrs = org.mockito.Mockito.mock(Attributes.class);
//         org.mockito.Mockito.when(nullPointerAttrs.getValue(org.mockito.ArgumentMatchers.eq("class"))).thenThrow(new NullPointerException("simulated"));
//         Attributes illegalArgAttrs = org.mockito.Mockito.mock(Attributes.class);
//         org.mockito.Mockito.when(illegalArgAttrs.getValue(org.mockito.ArgumentMatchers.eq("class"))).thenThrow(new IllegalArgumentException("simulated"));
//         return Stream.of(Arguments.of(mock(SaxEventInterpretationContext.class), "import", illegalStateAttrs, IllegalStateException.class, "Attributes#getValue throws IllegalStateException – should propagate"), Arguments.of(mock(SaxEventInterpretationContext.class), "import", nullPointerAttrs, NullPointerException.class, "Attributes#getValue throws NullPointerException – should propagate"), Arguments.of(mock(SaxEventInterpretationContext.class), "import", illegalArgAttrs, IllegalArgumentException.class, "Attributes#getValue throws IllegalArgumentException – should propagate"));
//     }

    @Test
    void buildCurrentModelCreatesImportModelWithClassName() {
        // GIVEN – stub the attribute to return the expected class name
        when(attributes.getValue(eq("class"))).thenReturn("com.example.MyClass");
        // WHEN
        Model model = importAction.buildCurrentModel(interpretationContext, "import", attributes);
        // THEN
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof ImportModel, "The model should be an instance of ImportModel");
        ImportModel importModel = (ImportModel) model;
        assertEquals("com.example.MyClass", importModel.getClassName(), "ImportModel.className must be populated from the XML attribute");
    }

    /* -------------------------------------------------------------
     *  Successful execution test cases (no exception expected)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("successfulCases")
    void buildCurrentModel_successful(SaxEventInterpretationContext ctx, String localName, String attributeReturnValue, String expectedClassName, String description, boolean distinctInstancesCheck) {
        // Arrange – configure the mock according to the test case
        when(attributes.getValue(eq("class"))).thenReturn(attributeReturnValue);
        // Act
        Model model = importAction.buildCurrentModel(ctx, localName, attributes);
        // Assert
        assertNotNull(model, "Returned model must not be null");
        assertTrue(model instanceof ImportModel, "Returned model must be an instance of ImportModel");
        ImportModel importModel = (ImportModel) model;
        assertEquals(expectedClassName, importModel.getClassName(), "ImportModel.className does not match expected value");
        // Verify distinct instances when requested
        if (distinctInstancesCheck) {
            Model second = importAction.buildCurrentModel(ctx, localName, attributes);
            assertNotSame(model, second, "Two successive calls must return distinct ImportModel instances");
            assertEquals(expectedClassName, ((ImportModel) second).getClassName(), "Second ImportModel must carry the same className");
        }
    }

    /* -------------------------------------------------------------
     *  Exception propagation test cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionCases")
    void buildCurrentModel_exceptions(SaxEventInterpretationContext ctx, String localName, Attributes attrs, Class<? extends Throwable> expectedException, String description) {
        // Act & Assert – the method should propagate the supplied exception
        assertThrows(expectedException, () -> importAction.buildCurrentModel(ctx, localName, attrs), "Expected exception was not thrown");
    }

    /* -------------------------------------------------------------
     *  Null Attributes argument – NPE expected
     * ------------------------------------------------------------- */
    @Test
    void buildCurrentModel_nullAttributes_throwsNPE() {
        // GIVEN a null Attributes reference
        Attributes nullAttrs = null;
        // WHEN & THEN
        assertThrows(NullPointerException.class, () -> importAction.buildCurrentModel(interpretationContext, "import", nullAttrs), "Method should throw NullPointerException when Attributes is null");
    }
}