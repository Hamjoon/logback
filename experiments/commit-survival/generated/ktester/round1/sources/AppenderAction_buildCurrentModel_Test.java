package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderAction_buildCurrentModel_Test {

    private AppenderAction appenderAction;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test
        appenderAction = new AppenderAction();
    }

    /**
     * Supplies the arguments for {@link #buildCurrentModel_variousAttributeCombinations}.
     *
     * Each {@link Arguments} entry corresponds to one test case from the provided JSON.
     */
    private static Stream<Arguments> attributeScenarios() {
        return Stream.of(// Valid attribute values
        Arguments.of("ch.qos.logback.core.ConsoleAppender", "CONSOLE", "ch.qos.logback.core.ConsoleAppender", "CONSOLE", "Valid attribute values"), // Missing CLASS_ATTRIBUTE (null)
        Arguments.of(null, "CONSOLE", null, "CONSOLE", "Missing CLASS_ATTRIBUTE"), // Missing NAME_ATTRIBUTE (null)
        Arguments.of("ch.qos.logback.core.FileAppender", null, "ch.qos.logback.core.FileAppender", null, "Missing NAME_ATTRIBUTE"), // Both attributes missing (null)
        Arguments.of(null, null, null, null, "Both attributes missing"), // Empty attribute values
        Arguments.of("", "", "", "", "Empty attribute values"), // Attributes with extra irrelevant attribute – we only stub the two we care about
        Arguments.of("ch.qos.logback.core.AsyncAppender", "ASYNC", "ch.qos.logback.core.AsyncAppender", "ASYNC", "Attributes with extra irrelevant attribute"), // Whitespace attribute values (preserved verbatim)
        Arguments.of("  ch.qos.logback.core.RollingFileAppender  ", "  ROLLING  ", "  ch.qos.logback.core.RollingFileAppender  ", "  ROLLING  ", "Whitespace attribute values"));
    }

    @Test
    void buildCurrentModel_populatesClassNameAndName() {
        // given
        String expectedClassName = "com.example.MyAppender";
        String expectedName = "myAppender";
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        when(mockAttributes.getValue("name")).thenReturn(expectedName);
        // when
        Model model = appenderAction.buildCurrentModel(mockInterpretationContext, "unused", mockAttributes);
        // then
        assertNotNull(model, "The returned model should not be null");
        assertTrue(model instanceof AppenderModel, "The model should be an instance of AppenderModel");
        AppenderModel appenderModel = (AppenderModel) model;
        assertEquals(expectedClassName, appenderModel.getClassName(), "AppenderModel should contain the class name from the attributes");
        assertEquals(expectedName, appenderModel.getName(), "AppenderModel should contain the name from the attributes");
    }

    @Test
    void buildCurrentModel_handlesMissingAttributesGracefully() {
        // given
        when(mockAttributes.getValue("class")).thenReturn(null);
        when(mockAttributes.getValue("name")).thenReturn(null);
        // when
        Model model = appenderAction.buildCurrentModel(mockInterpretationContext, "unused", mockAttributes);
        // then
        assertNotNull(model, "The returned model should not be null even when attributes are missing");
        assertTrue(model instanceof AppenderModel, "The model should still be an AppenderModel");
        AppenderModel appenderModel = (AppenderModel) model;
        assertNull(appenderModel.getClassName(), "Class name should be null when the corresponding attribute is missing");
        assertNull(appenderModel.getName(), "Name should be null when the corresponding attribute is missing");
    }

    /**
     * Executes the method under test with a variety of attribute configurations.
     *
     * @param classAttr   the value that {@code attributes.getValue("class")} should return
     * @param nameAttr    the value that {@code attributes.getValue("name")} should return
     * @param expectedCls the expected {@code className} stored in the resulting {@link AppenderModel}
     * @param expectedNm  the expected {@code name} stored in the resulting {@link AppenderModel}
     * @param scenario    a short description used only for readability of the test report
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("attributeScenarios")
    void buildCurrentModel_variousAttributeCombinations(String classAttr, String nameAttr, String expectedCls, String expectedNm, String scenario) {
        // -----------------------------------------------------------------
        // Arrange – configure the mock Attributes according to the inputs
        // -----------------------------------------------------------------
        when(mockAttributes.getValue("class")).thenReturn(classAttr);
        when(mockAttributes.getValue("name")).thenReturn(nameAttr);
        // -----------------------------------------------------------------
        // Act – invoke the focal method
        // -----------------------------------------------------------------
        Model model = appenderAction.buildCurrentModel(mockInterpretationContext, "appenderElement", mockAttributes);
        // -----------------------------------------------------------------
        // Assert – verify the model type and the populated fields
        // -----------------------------------------------------------------
        assertNotNull(model, "The returned model must never be null");
        assertTrue(model instanceof AppenderModel, "The returned model should be an instance of AppenderModel");
        AppenderModel appenderModel = (AppenderModel) model;
        assertEquals(expectedCls, appenderModel.getClassName(), "AppenderModel.className does not match the expected value");
        assertEquals(expectedNm, appenderModel.getName(), "AppenderModel.name does not match the expected value");
    }

    @Test
    @DisplayName("Null Attributes object should cause NullPointerException")
    void buildCurrentModel_nullAttributes_throwsNPE() {
        // Act & Assert – passing a null Attributes should raise NPE from within the method
        assertThrows(NullPointerException.class, () -> appenderAction.buildCurrentModel(mockInterpretationContext, "appenderElement", null), "When Attributes is null the method is expected to throw NullPointerException");
    }
}
