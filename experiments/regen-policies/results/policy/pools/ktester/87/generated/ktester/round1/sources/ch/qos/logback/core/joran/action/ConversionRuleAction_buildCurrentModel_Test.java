package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.JoranConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.xml.sax.helpers.AttributesImpl;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConversionRuleAction_buildCurrentModel_Test {

    private ConversionRuleAction conversionRuleAction;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        conversionRuleAction = new ConversionRuleAction();
    }

    private static Stream<Arguments> conversionWordHandlingProvider() {
        return Stream.of(// Only conversionWord present
        Arguments.of("Only CONVERSION_WORD_ATTRIBUTE is present", "%msg", null, null, "%msg", null));
    }

    private static Stream<Arguments> converterClassHandlingProvider() {
        return Stream.of(Arguments.of("converterClass non‑empty", "%msg", "ch.qos.logback.classic.pattern.MessageConverter", null, "%msg", "ch.qos.logback.classic.pattern.MessageConverter"), Arguments.of("converterClass empty string", "%msg", "", null, "%msg", null), Arguments.of("converterClass null (missing)", "%msg", null, null, "%msg", null));
    }

    private static Stream<Arguments> classAttributeHandlingProvider() {
        return Stream.of(Arguments.of("class attribute non‑empty", "%msg", null, "ch.qos.logback.classic.pattern.MessageConverter", "%msg", "ch.qos.logback.classic.pattern.MessageConverter"), Arguments.of("class attribute empty string", "%msg", null, "", "%msg", null), Arguments.of("class attribute null (missing)", "%msg", null, null, "%msg", null));
    }

    private static Stream<Arguments> bothAttributesHandlingProvider() {
        return Stream.of(Arguments.of("Both attributes non‑empty, class overrides", "%msg", "com.example.FirstConverter", "com.example.SecondConverter", "%msg", "com.example.SecondConverter"), Arguments.of("class empty, converterClass used", "%msg", "com.example.FirstConverter", "", "%msg", "com.example.FirstConverter"), Arguments.of("converterClass empty, class used", "%msg", "", "com.example.SecondConverter", "%msg", "com.example.SecondConverter"));
    }

    private static Stream<Arguments> missingConversionWordProvider() {
        return Stream.of(Arguments.of("converterClass present, conversionWord missing", null, "ch.qos.logback.classic.pattern.MessageConverter", null, null, "ch.qos.logback.classic.pattern.MessageConverter"), Arguments.of("class present, conversionWord missing", null, null, "ch.qos.logback.classic.pattern.MessageConverter", null, "ch.qos.logback.classic.pattern.MessageConverter"), Arguments.of("both present, conversionWord missing, class overrides", null, "com.example.FirstConverter", "com.example.SecondConverter", null, "com.example.SecondConverter"));
    }

    private static Stream<Arguments> nameVariationsProvider() {
        return Stream.of(Arguments.of("name is null", null, "%msg", null, null, "%msg", null), Arguments.of("name is empty string", "", "%msg", null, null, "%msg", null));
    }

    /* --------------------------------------------------------------------- */
    private static AttributesImpl buildAttributes(String conversionWord, String converterClass, String classAttr) {
        AttributesImpl attrs = new AttributesImpl();
        if (conversionWord != null) {
            attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", conversionWord);
        }
        if (converterClass != null) {
            attrs.addAttribute("", "", ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "CDATA", converterClass);
        }
        if (classAttr != null) {
            attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", classAttr);
        }
        return attrs;
    }

    @Test
    void shouldSetConversionWordAndConverterClassWhenOnlyConverterClassProvided() {
        // given
        when(mockAttributes.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("myWord");
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("com.example.MyConverter");
        // CLASS_ATTRIBUTE not set
        when(mockAttributes.getValue("class")).thenReturn(null);
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "dummy", mockAttributes);
        // then
        assertTrue(model instanceof ConversionRuleModel, "Returned model should be a ConversionRuleModel");
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals("myWord", crModel.getConversionWord(), "Conversion word should be set");
        assertEquals("com.example.MyConverter", crModel.getClassName(), "Converter class should be set");
    }

    @Test
    void shouldOverrideConverterClassWithClassAttributeWhenBothProvided() {
        // given
        when(mockAttributes.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("overrideWord");
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("com.example.FirstConverter");
        // CLASS_ATTRIBUTE overrides
        when(mockAttributes.getValue("class")).thenReturn("com.example.SecondConverter");
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "dummy", mockAttributes);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals("overrideWord", crModel.getConversionWord());
        assertEquals("com.example.SecondConverter", crModel.getClassName(), "Class attribute should override converterClass attribute");
    }

    @Test
    void shouldSetOnlyConversionWordWhenNoClassAttributesProvided() {
        // given
        when(mockAttributes.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("onlyWord");
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(null);
        when(mockAttributes.getValue("class")).thenReturn(null);
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "dummy", mockAttributes);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals("onlyWord", crModel.getConversionWord());
        assertNull(crModel.getClassName(), "Class name should be null when no class attributes are supplied");
    }

    @Test
    void shouldHandleNullOrEmptyAttributesGracefully() {
        // given
        when(mockAttributes.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(null);
        when(mockAttributes.getValue(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("");
        // whitespace only
        when(mockAttributes.getValue("class")).thenReturn("   ");
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "dummy", mockAttributes);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertNull(crModel.getConversionWord(), "Conversion word should be null when attribute is missing");
        assertNull(crModel.getClassName(), "Class name should be null when attributes are empty or whitespace");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("conversionWordHandlingProvider")
    void conversionWordHandling(String description, String conversionWord, String converterClass, String classAttr, String expectedConversionWord, String expectedClassName) {
        // given
        AttributesImpl attrs = buildAttributes(conversionWord, converterClass, classAttr);
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "conversionRule", attrs);
        // then
        assertTrue(model instanceof ConversionRuleModel, "Model should be a ConversionRuleModel");
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals(expectedConversionWord, crModel.getConversionWord(), "Conversion word does not match expectation");
        assertEquals(expectedClassName, crModel.getClassName(), "Class name does not match expectation");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("converterClassHandlingProvider")
    void converterClassHandling(String description, String conversionWord, String converterClass, String classAttr, String expectedConversionWord, String expectedClassName) {
        // given
        AttributesImpl attrs = buildAttributes(conversionWord, converterClass, classAttr);
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "conversionRule", attrs);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals(expectedConversionWord, crModel.getConversionWord());
        assertEquals(expectedClassName, crModel.getClassName());
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("classAttributeHandlingProvider")
    void classAttributeHandling(String description, String conversionWord, String converterClass, String classAttr, String expectedConversionWord, String expectedClassName) {
        // given
        AttributesImpl attrs = buildAttributes(conversionWord, converterClass, classAttr);
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "conversionRule", attrs);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals(expectedConversionWord, crModel.getConversionWord());
        assertEquals(expectedClassName, crModel.getClassName());
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bothAttributesHandlingProvider")
    void bothAttributesHandling(String description, String conversionWord, String converterClass, String classAttr, String expectedConversionWord, String expectedClassName) {
        // given
        AttributesImpl attrs = buildAttributes(conversionWord, converterClass, classAttr);
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "conversionRule", attrs);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals(expectedConversionWord, crModel.getConversionWord());
        assertEquals(expectedClassName, crModel.getClassName());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void noAttributesAtAll() {
        // given
        // empty
        AttributesImpl attrs = new AttributesImpl();
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "conversionRule", attrs);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertNull(crModel.getConversionWord(), "Conversion word should be null");
        assertNull(crModel.getClassName(), "Class name should be null");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("missingConversionWordProvider")
    void missingConversionWordHandling(String description, String conversionWord, String converterClass, String classAttr, String expectedConversionWord, String expectedClassName) {
        // given
        AttributesImpl attrs = buildAttributes(conversionWord, converterClass, classAttr);
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "conversionRule", attrs);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals(expectedConversionWord, crModel.getConversionWord());
        assertEquals(expectedClassName, crModel.getClassName());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void whitespaceConversionWordIsPreserved() {
        // given
        AttributesImpl attrs = buildAttributes("   ", null, null);
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "conversionRule", attrs);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals("   ", crModel.getConversionWord(), "Whitespace should be preserved");
        assertNull(crModel.getClassName());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullInterpretationContextIsIgnored() {
        // given
        AttributesImpl attrs = buildAttributes("%msg", null, "ch.qos.logback.classic.pattern.MessageConverter");
        // when
        Model model = conversionRuleAction.buildCurrentModel(null, "conversionRule", attrs);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals("%msg", crModel.getConversionWord());
        assertEquals("ch.qos.logback.classic.pattern.MessageConverter", crModel.getClassName());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullAttributesArgumentThrowsNPE() {
        // when / then
        assertThrows(NullPointerException.class, () -> conversionRuleAction.buildCurrentModel(mockInterpretationContext, "conversionRule", null), "Passing null Attributes should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void irrelevantAttributesAreIgnored() {
        // given
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "%msg");
        // unrelated attribute
        attrs.addAttribute("", "", "foo", "CDATA", "bar");
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, "conversionRule", attrs);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals("%msg", crModel.getConversionWord());
        assertNull(crModel.getClassName(), "Only known attributes should affect the model");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] name = {1}")
    @MethodSource("nameVariationsProvider")
    void nameParameterVariations(String description, String nameParam, String conversionWord, String converterClass, String classAttr, String expectedConversionWord, String expectedClassName) {
        // given
        AttributesImpl attrs = buildAttributes(conversionWord, converterClass, classAttr);
        // when
        Model model = conversionRuleAction.buildCurrentModel(mockInterpretationContext, nameParam, attrs);
        // then
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;
        assertEquals(expectedConversionWord, crModel.getConversionWord());
        assertEquals(expectedClassName, crModel.getClassName());
    }
}
