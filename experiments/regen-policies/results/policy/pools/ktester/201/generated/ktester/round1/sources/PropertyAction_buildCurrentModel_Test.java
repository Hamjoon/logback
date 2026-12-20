package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.PropertyModel;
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
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyAction_buildCurrentModel_Test {

    private TestablePropertyAction propertyAction;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    /**
     * Concrete subclass that makes the protected method public for testing.
     */
    private static class TestablePropertyAction extends PropertyAction {

        PropertyModel invokeBuildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            // The method returns a {@link Model}, but we know the concrete type is PropertyModel.
            return (PropertyModel) super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        propertyAction = new TestablePropertyAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks and the action instance.
        propertyAction = null;
        clearInvocations(mockAttributes);
    }

    private static Stream<Arguments> exceptionPropagationProvider() {
        return Stream.of(Arguments.of("name", new RuntimeException("boom-name")), Arguments.of("value", new RuntimeException("boom-value")), Arguments.of("file", new RuntimeException("boom-file")), Arguments.of("resource", new RuntimeException("boom-resource")), Arguments.of("scope", new RuntimeException("boom-scope")), Arguments.of("name", new IllegalArgumentException("illegal-name")), Arguments.of("value", new IllegalArgumentException("illegal-value")), Arguments.of("file", new NullPointerException("np-file")));
    }

    @Test
    void buildCurrentModel_allAttributesProvided() {
        // Arrange – define the attribute values expected by the action.
        when(mockAttributes.getValue("name")).thenReturn("myProp");
        when(mockAttributes.getValue("value")).thenReturn("myValue");
        when(mockAttributes.getValue("file")).thenReturn("myFile.properties");
        when(mockAttributes.getValue("resource")).thenReturn("my/resource/path.properties");
        when(mockAttributes.getValue("scope")).thenReturn("context");
        // Act – invoke the method under test.
        PropertyModel model = propertyAction.invokeBuildCurrentModel(mockInterpretationContext, "property", mockAttributes);
        // Assert – verify that every field has been transferred correctly.
        assertNotNull(model, "The returned model must not be null");
        assertEquals("myProp", model.getName(), "Name attribute should be set");
        assertEquals("myValue", model.getValue(), "Value attribute should be set");
        assertEquals("myFile.properties", model.getFile(), "File attribute should be set");
        assertEquals("my/resource/path.properties", model.getResource(), "Resource attribute should be set");
        assertEquals("context", model.getScopeStr(), "Scope attribute should be set");
    }

    @Test
    void buildCurrentModel_missingOptionalAttributes() {
        // Arrange – only the mandatory 'name' attribute is supplied; others return null.
        when(mockAttributes.getValue("name")).thenReturn("onlyName");
        when(mockAttributes.getValue("value")).thenReturn(null);
        when(mockAttributes.getValue("file")).thenReturn(null);
        when(mockAttributes.getValue("resource")).thenReturn(null);
        when(mockAttributes.getValue("scope")).thenReturn(null);
        // Act
        PropertyModel model = propertyAction.invokeBuildCurrentModel(mockInterpretationContext, "property", mockAttributes);
        // Assert – the provided attribute is set, the rest remain null.
        assertNotNull(model, "The returned model must not be null");
        assertEquals("onlyName", model.getName(), "Name attribute should be set");
        assertNull(model.getValue(), "Value attribute should be null when not supplied");
        assertNull(model.getFile(), "File attribute should be null when not supplied");
        assertNull(model.getResource(), "Resource attribute should be null when not supplied");
        assertNull(model.getScopeStr(), "Scope attribute should be null when not supplied");
    }

    @Test
    void buildCurrentModel_nullAttributes() {
        // Arrange – the Attributes argument itself is null.
        // The implementation does not guard against a null reference, so we expect a NPE.
        // This test documents the current behaviour.
        Assertions.assertThrows(NullPointerException.class, () -> {
            propertyAction.invokeBuildCurrentModel(mockInterpretationContext, "property", null);
        });
    }

    @Test
    void buildCurrentModel_allAttributesEmptyStrings() {
        // Arrange – each attribute returns an empty string.
        when(mockAttributes.getValue("name")).thenReturn("");
        when(mockAttributes.getValue("value")).thenReturn("");
        when(mockAttributes.getValue("file")).thenReturn("");
        when(mockAttributes.getValue("resource")).thenReturn("");
        when(mockAttributes.getValue("scope")).thenReturn("");
        // Act
        PropertyModel model = propertyAction.invokeBuildCurrentModel(mockInterpretationContext, "property", mockAttributes);
        // Assert – empty strings are preserved.
        assertNotNull(model);
        assertEquals("", model.getName());
        assertEquals("", model.getValue());
        assertEquals("", model.getFile());
        assertEquals("", model.getResource());
        assertEquals("", model.getScopeStr());
    }

    @Test
    void buildCurrentModel_mixedNullAttributes() {
        // Arrange – a mixture of defined and undefined attributes.
        when(mockAttributes.getValue("name")).thenReturn("path");
        when(mockAttributes.getValue("value")).thenReturn(null);
        when(mockAttributes.getValue("file")).thenReturn("/tmp/config.xml");
        when(mockAttributes.getValue("resource")).thenReturn(null);
        when(mockAttributes.getValue("scope")).thenReturn("system");
        // Act
        PropertyModel model = propertyAction.invokeBuildCurrentModel(mockInterpretationContext, "property", mockAttributes);
        // Assert – values are copied verbatim, nulls stay null.
        assertNotNull(model);
        assertEquals("path", model.getName());
        assertNull(model.getValue());
        assertEquals("/tmp/config.xml", model.getFile());
        assertNull(model.getResource());
        assertEquals("system", model.getScopeStr());
    }

    @Test
    void buildCurrentModel_whitespaceAndControlCharacters() {
        // Arrange – attributes contain whitespace and control characters.
        when(mockAttributes.getValue("name")).thenReturn("   ");
        when(mockAttributes.getValue("value")).thenReturn("\t\n");
        when(mockAttributes.getValue("file")).thenReturn("  /tmp/file  ");
        when(mockAttributes.getValue("resource")).thenReturn("classpath:   app.properties   ");
        when(mockAttributes.getValue("scope")).thenReturn("  ");
        // Act
        PropertyModel model = propertyAction.invokeBuildCurrentModel(mockInterpretationContext, "property", mockAttributes);
        // Assert – strings are preserved exactly.
        assertNotNull(model);
        assertEquals("   ", model.getName());
        assertEquals("\t\n", model.getValue());
        assertEquals("  /tmp/file  ", model.getFile());
        assertEquals("classpath:   app.properties   ", model.getResource());
        assertEquals("  ", model.getScopeStr());
    }

    @Test
    void buildCurrentModel_unicodeCharacters() {
        // Arrange – attributes contain non‑ASCII Unicode characters.
        when(mockAttributes.getValue("name")).thenReturn("αβγδ");
        when(mockAttributes.getValue("value")).thenReturn("漢字");
        when(mockAttributes.getValue("file")).thenReturn("file://C:/路径/文件.xml");
        when(mockAttributes.getValue("resource")).thenReturn("classpath:/资源/文件.properties");
        when(mockAttributes.getValue("scope")).thenReturn("システム");
        // Act
        PropertyModel model = propertyAction.invokeBuildCurrentModel(mockInterpretationContext, "property", mockAttributes);
        // Assert – Unicode strings are copied unchanged.
        assertNotNull(model);
        assertEquals("αβγδ", model.getName());
        assertEquals("漢字", model.getValue());
        assertEquals("file://C:/路径/文件.xml", model.getFile());
        assertEquals("classpath:/资源/文件.properties", model.getResource());
        assertEquals("システム", model.getScopeStr());
    }

    @Test
    void buildCurrentModel_largeAttributeValuesAndExtraIgnored() {
        // Arrange – generate 10 000‑character strings for each supported attribute.
        String large = "x".repeat(10_000);
        when(mockAttributes.getValue("name")).thenReturn(large);
        when(mockAttributes.getValue("value")).thenReturn(large);
        when(mockAttributes.getValue("file")).thenReturn(large);
        when(mockAttributes.getValue("resource")).thenReturn(large);
        when(mockAttributes.getValue("scope")).thenReturn(large);
        // No stubbing for the unknown "extra" attribute – we only verify that it is never queried.
        // Act
        PropertyModel model = propertyAction.invokeBuildCurrentModel(mockInterpretationContext, "property", mockAttributes);
        // Assert – each getter returns a string of length 10 000 and extra attribute is ignored.
        assertNotNull(model);
        assertEquals(10_000, model.getName().length());
        assertEquals(10_000, model.getValue().length());
        assertEquals(10_000, model.getFile().length());
        assertEquals(10_000, model.getResource().length());
        assertEquals(10_000, model.getScopeStr().length());
        // Verify that the action never queried the unknown attribute.
        verify(mockAttributes, never()).getValue("extra");
    }

    @Test
    void buildCurrentModel_nullInterpretationContext() {
        // Arrange – all attributes are present; interpretationContext is null.
        when(mockAttributes.getValue("name")).thenReturn("app.name");
        when(mockAttributes.getValue("value")).thenReturn("MyApp");
        when(mockAttributes.getValue("file")).thenReturn("/etc/app.properties");
        when(mockAttributes.getValue("resource")).thenReturn("classpath:app.properties");
        when(mockAttributes.getValue("scope")).thenReturn("context");
        // Act – pass null as the interpretation context.
        PropertyModel model = propertyAction.invokeBuildCurrentModel(null, "property", mockAttributes);
        // Assert – method does not depend on the context.
        assertNotNull(model);
        assertEquals("app.name", model.getName());
        assertEquals("MyApp", model.getValue());
        assertEquals("/etc/app.properties", model.getFile());
        assertEquals("classpath:app.properties", model.getResource());
        assertEquals("context", model.getScopeStr());
    }

    @Test
    void buildCurrentModel_nullLocalName() {
        // Arrange – attributes are fully defined; local name argument is null.
        when(mockAttributes.getValue("name")).thenReturn("app.name");
        when(mockAttributes.getValue("value")).thenReturn("MyApp");
        when(mockAttributes.getValue("file")).thenReturn("/etc/app.properties");
        when(mockAttributes.getValue("resource")).thenReturn("classpath:app.properties");
        when(mockAttributes.getValue("scope")).thenReturn("context");
        // Act – pass null for the element name.
        PropertyModel model = propertyAction.invokeBuildCurrentModel(mockInterpretationContext, null, mockAttributes);
        // Assert – name argument is ignored, attributes are still copied.
        assertNotNull(model);
        assertEquals("app.name", model.getName());
        assertEquals("MyApp", model.getValue());
        assertEquals("/etc/app.properties", model.getFile());
        assertEquals("classpath:app.properties", model.getResource());
        assertEquals("context", model.getScopeStr());
    }

    @ParameterizedTest(name = "Exception from getValue(\"{0}\") should propagate")
    @MethodSource("exceptionPropagationProvider")
    void buildCurrentModel_attributeGetterThrowsException(String attribute, RuntimeException exception) {
        // Arrange – set up normal returns for all attributes (lenient, because they may not be reached).
        Map<String, String> normal = Map.of("name", "n", "value", "v", "file", "f", "resource", "r", "scope", "s");
        normal.forEach((k, v) -> lenient().when(mockAttributes.getValue(k)).thenReturn(v));
        // The attribute under test throws.
        when(mockAttributes.getValue(attribute)).thenThrow(exception);
        // Act & Assert – the same exception must bubble up.
        RuntimeException thrown = assertThrows(exception.getClass(), () -> propertyAction.invokeBuildCurrentModel(mockInterpretationContext, "property", mockAttributes));
        assertSame(exception, thrown);
    }
}
