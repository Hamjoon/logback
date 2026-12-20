package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyAction_buildCurrentModel_Test {

    /**
     * Context required by {@link SaxEventInterpretationContext}.
     */
    private Context context;

    /**
     * Interpretation context passed to the method under test.
     */
    private SaxEventInterpretationContext interpretationContext;

    /**
     * A concrete subclass exposing the protected method for testing.
     */
    private TestablePropertyAction propertyAction;

    /**
     * Mocked SAX {@link Attributes}.
     */
    @Mock
    private Attributes attributes;

    /**
     * Simple subclass that makes the protected method public.
     */
    private static class TestablePropertyAction extends PropertyAction {

        Model callBuildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the minimal Logback context hierarchy.
        context = new ContextBase();
        interpretationContext = new SaxEventInterpretationContext(context, null);
        propertyAction = new TestablePropertyAction();
        propertyAction.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure a clean state for the next test.
        context = null;
        interpretationContext = null;
        propertyAction = null;
    }

    /**
     * Helper that configures the {@code attributes} mock according to the supplied map.
     * A map entry with a {@code null} value results in {@code getValue(...)} returning {@code null}.
     */
    private void configureAttributes(Map<String, String> values) {
        // Generic stub – returns the value from the map or null if the key is absent.
        // It is defined first so that more specific stubbings (added afterwards) take precedence.
        lenient().when(attributes.getValue(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return values.getOrDefault(key, null);
        });
        // Specific stubbings for the keys present in the map.
        // These override the generic stub defined above.
        values.forEach((key, value) -> {
            // Use lenient to avoid UnnecessaryStubbingException for keys that the
            // code under test may never query (e.g., when an attribute is optional).
            lenient().when(attributes.getValue(key)).thenReturn(value);
        });
    }

    /**
     * Parameter source for normal (non‑exceptional) attribute scenarios.
     */
    private static Stream<Arguments> provideNormalScenarios() {
        List<Arguments> args = new ArrayList<>();
        // 1. All attributes present (basic case)
        args.add(Arguments.of("All supported attributes are present – verify each field is copied correctly", mapOf(PropertyAction.NAME_ATTRIBUTE, "app.name", PropertyAction.VALUE_ATTRIBUTE, "MyApp", PropertyAction.FILE_ATTRIBUTE, "/tmp/config.properties", PropertyAction.RESOURCE_ATTRIBUTE, "classpath:app.properties", PropertyAction.SCOPE_ATTRIBUTE, "local"), mapOf("name", "app.name", "value", "MyApp", "file", "/tmp/config.properties", "resource", "classpath:app.properties", "scope", "local")));
        // 2. Optional attributes missing
        args.add(Arguments.of("Optional attributes (file, resource, scope) are missing – they should be null", mapOf(PropertyAction.NAME_ATTRIBUTE, "app.name", PropertyAction.VALUE_ATTRIBUTE, "MyApp"), mapOf("name", "app.name", "value", "MyApp", "file", null, "resource", null, "scope", null)));
        // 3. Empty string values
        args.add(Arguments.of("All attributes are present but contain empty strings – values should be stored unchanged", mapOf(PropertyAction.NAME_ATTRIBUTE, "", PropertyAction.VALUE_ATTRIBUTE, "", PropertyAction.FILE_ATTRIBUTE, "", PropertyAction.RESOURCE_ATTRIBUTE, "", PropertyAction.SCOPE_ATTRIBUTE, ""), mapOf("name", "", "value", "", "file", "", "resource", "", "scope", "")));
        // 4. Whitespace‑only values
        args.add(Arguments.of("Whitespace‑only strings should be stored unchanged", mapOf(PropertyAction.NAME_ATTRIBUTE, "   ", PropertyAction.VALUE_ATTRIBUTE, " ", PropertyAction.FILE_ATTRIBUTE, "  ", PropertyAction.RESOURCE_ATTRIBUTE, " ", PropertyAction.SCOPE_ATTRIBUTE, "   "), mapOf("name", "   ", "value", " ", "file", "  ", "resource", " ", "scope", "   ")));
        // 5. Special characters
        args.add(Arguments.of("Values containing XML‑like characters, newline, backslashes, URL‑encoded spaces, and ampersand", mapOf(PropertyAction.NAME_ATTRIBUTE, "app<name>", PropertyAction.VALUE_ATTRIBUTE, "Line1\nLine2", PropertyAction.FILE_ATTRIBUTE, "C:\\path\\file.properties", PropertyAction.RESOURCE_ATTRIBUTE, "classpath:/app%20space.properties", PropertyAction.SCOPE_ATTRIBUTE, "global&local"), mapOf("name", "app<name>", "value", "Line1\nLine2", "file", "C:\\path\\file.properties", "resource", "classpath:/app%20space.properties", "scope", "global&local")));
        // 6. Partial optional attributes – only FILE
        args.add(Arguments.of("Only FILE attribute is supplied – other optional attributes must be null", mapOf(PropertyAction.NAME_ATTRIBUTE, "app.name", PropertyAction.VALUE_ATTRIBUTE, "MyApp", PropertyAction.FILE_ATTRIBUTE, "/tmp/config.properties"), mapOf("name", "app.name", "value", "MyApp", "file", "/tmp/config.properties", "resource", null, "scope", null)));
        // 7. Partial optional attributes – only RESOURCE
        args.add(Arguments.of("Only RESOURCE attribute is supplied – other optional attributes must be null", mapOf(PropertyAction.NAME_ATTRIBUTE, "app.name", PropertyAction.VALUE_ATTRIBUTE, "MyApp", PropertyAction.RESOURCE_ATTRIBUTE, "classpath:app.properties"), mapOf("name", "app.name", "value", "MyApp", "file", null, "resource", "classpath:app.properties", "scope", null)));
        // 8. Partial optional attributes – only SCOPE
        args.add(Arguments.of("Only SCOPE attribute is supplied – other optional attributes must be null", mapOf(PropertyAction.NAME_ATTRIBUTE, "app.name", PropertyAction.VALUE_ATTRIBUTE, "MyApp", PropertyAction.SCOPE_ATTRIBUTE, "local"), mapOf("name", "app.name", "value", "MyApp", "file", null, "resource", null, "scope", "local")));
        // 9. Missing required NAME attribute
        args.add(Arguments.of("NAME attribute missing – name field should be null while value is present", mapOf(PropertyAction.VALUE_ATTRIBUTE, "MyApp"), mapOf("name", null, "value", "MyApp", "file", null, "resource", null, "scope", null)));
        // 10. Missing required VALUE attribute
        args.add(Arguments.of("VALUE attribute missing – value field should be null while name is present", mapOf(PropertyAction.NAME_ATTRIBUTE, "app.name"), mapOf("name", "app.name", "value", null, "file", null, "resource", null, "scope", null)));
        // 11. Name parameter ignored (different element name)
        args.add(Arguments.of("Local element name is ignored – model depends only on attributes", mapOf(PropertyAction.NAME_ATTRIBUTE, "app.name", PropertyAction.VALUE_ATTRIBUTE, "MyApp"), mapOf("name", "app.name", "value", "MyApp", "file", null, "resource", null, "scope", null)));
        // 12. Null interpretationContext (allowed)
        args.add(Arguments.of("Null interpretationContext does not affect outcome", mapOf(PropertyAction.NAME_ATTRIBUTE, "app.name", PropertyAction.VALUE_ATTRIBUTE, "MyApp", PropertyAction.FILE_ATTRIBUTE, "file.properties"), mapOf("name", "app.name", "value", "MyApp", "file", "file.properties", "resource", null, "scope", null)));
        return args.stream();
    }

    /* --------------------------------------------------------------------- */
    private static Map<String, String> mapOf(Object... keyVals) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            String key = (String) keyVals[i];
            String val = (String) keyVals[i + 1];
            map.put(key, val);
        }
        return map;
    }

    @Test
    void buildsModelWithAllAttributesSet() {
        when(attributes.getValue(PropertyAction.NAME_ATTRIBUTE)).thenReturn("myProp");
        when(attributes.getValue(PropertyAction.VALUE_ATTRIBUTE)).thenReturn("myValue");
        when(attributes.getValue(PropertyAction.FILE_ATTRIBUTE)).thenReturn("myFile.properties");
        when(attributes.getValue(PropertyAction.RESOURCE_ATTRIBUTE)).thenReturn("myResource.properties");
        when(attributes.getValue(PropertyAction.SCOPE_ATTRIBUTE)).thenReturn("context");
        Model model = propertyAction.callBuildCurrentModel(interpretationContext, "property", attributes);
        assertTrue(model instanceof PropertyModel, "Returned model should be a PropertyModel");
        PropertyModel pm = (PropertyModel) model;
        assertEquals("myProp", pm.getName(), "Name attribute not copied correctly");
        assertEquals("myValue", pm.getValue(), "Value attribute not copied correctly");
        assertEquals("myFile.properties", pm.getFile(), "File attribute not copied correctly");
        assertEquals("myResource.properties", pm.getResource(), "Resource attribute not copied correctly");
        assertEquals("context", pm.getScopeStr(), "Scope attribute not copied correctly");
    }

    @Test
    void buildsModelWhenOptionalAttributesAreMissing() {
        when(attributes.getValue(PropertyAction.NAME_ATTRIBUTE)).thenReturn("onlyName");
        when(attributes.getValue(PropertyAction.VALUE_ATTRIBUTE)).thenReturn("onlyValue");
        when(attributes.getValue(PropertyAction.FILE_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(PropertyAction.RESOURCE_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(PropertyAction.SCOPE_ATTRIBUTE)).thenReturn(null);
        Model model = propertyAction.callBuildCurrentModel(interpretationContext, "property", attributes);
        assertTrue(model instanceof PropertyModel, "Returned model should be a PropertyModel");
        PropertyModel pm = (PropertyModel) model;
        assertEquals("onlyName", pm.getName());
        assertEquals("onlyValue", pm.getValue());
        assertNull(pm.getFile(), "File should be null when not provided");
        assertNull(pm.getResource(), "Resource should be null when not provided");
        assertNull(pm.getScopeStr(), "Scope should be null when not provided");
    }

    @Test
    void buildsModelWithOnlyScopeSet() {
        when(attributes.getValue(PropertyAction.NAME_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(PropertyAction.VALUE_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(PropertyAction.FILE_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(PropertyAction.RESOURCE_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(PropertyAction.SCOPE_ATTRIBUTE)).thenReturn("system");
        Model model = propertyAction.callBuildCurrentModel(interpretationContext, "property", attributes);
        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;
        assertNull(pm.getName());
        assertNull(pm.getValue());
        assertNull(pm.getFile());
        assertNull(pm.getResource());
        assertEquals("system", pm.getScopeStr());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalScenarios")
    void buildCurrentModel_normalScenarios(String description, Map<String, String> attributeValues, Map<String, String> expected) {
        configureAttributes(attributeValues);
        String elementName = description.contains("ignored") ? "unexpectedElementName" : "property";
        Model model = propertyAction.callBuildCurrentModel(description.contains("Null interpretationContext") ? null : interpretationContext, elementName, attributes);
        assertTrue(model instanceof PropertyModel, "Result must be a PropertyModel");
        PropertyModel pm = (PropertyModel) model;
        assertEquals(expected.get("name"), pm.getName(), "Name field mismatch");
        assertEquals(expected.get("value"), pm.getValue(), "Value field mismatch");
        assertEquals(expected.get("file"), pm.getFile(), "File field mismatch");
        assertEquals(expected.get("resource"), pm.getResource(), "Resource field mismatch");
        assertEquals(expected.get("scope"), pm.getScopeStr(), "Scope field mismatch");
    }

    @Test
    void buildCurrentModel_interpretationContextThrowsButIsIgnored() {
        SaxEventInterpretationContext throwingContext = mock(SaxEventInterpretationContext.class, invocation -> {
            throw new RuntimeException("Unexpected call");
        });
        when(attributes.getValue(PropertyAction.NAME_ATTRIBUTE)).thenReturn("app.name");
        when(attributes.getValue(PropertyAction.VALUE_ATTRIBUTE)).thenReturn("MyApp");
        when(attributes.getValue(PropertyAction.FILE_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(PropertyAction.RESOURCE_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(PropertyAction.SCOPE_ATTRIBUTE)).thenReturn(null);
        Model model = propertyAction.callBuildCurrentModel(throwingContext, "property", attributes);
        assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;
        assertEquals("app.name", pm.getName());
        assertEquals("MyApp", pm.getValue());
        assertNull(pm.getFile());
        assertNull(pm.getResource());
        assertNull(pm.getScopeStr());
    }

    @Test
    void buildCurrentModel_nullAttributes_throwsNPE() {
        assertThrows(NullPointerException.class, () -> propertyAction.callBuildCurrentModel(interpretationContext, "property", null));
    }

    @Test
    void buildCurrentModel_attributesThrowIllegalStateException_propagates() {
        Attributes badAttrs = mock(Attributes.class);
        when(badAttrs.getValue(anyString())).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> propertyAction.callBuildCurrentModel(interpretationContext, "property", badAttrs));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void buildCurrentModel_attributesThrowNPEOnSecondCall_propagates() {
        Attributes flakyAttrs = mock(Attributes.class);
        when(flakyAttrs.getValue(PropertyAction.NAME_ATTRIBUTE)).thenReturn("app.name");
        when(flakyAttrs.getValue(PropertyAction.VALUE_ATTRIBUTE)).thenThrow(new NullPointerException("value NPE"));
        // Fallback for any other attribute – not reached but required to avoid unnecessary stubbing warnings.
        when(flakyAttrs.getValue(anyString())).thenReturn(null);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> propertyAction.callBuildCurrentModel(interpretationContext, "property", flakyAttrs));
        assertEquals("value NPE", ex.getMessage());
    }

    @Test
    void buildCurrentModel_attributesThrowRuntimeOnFileCall_propagates() {
        Attributes mixedAttrs = mock(Attributes.class);
        when(mixedAttrs.getValue(PropertyAction.NAME_ATTRIBUTE)).thenReturn("app.name");
        when(mixedAttrs.getValue(PropertyAction.VALUE_ATTRIBUTE)).thenReturn("MyApp");
        when(mixedAttrs.getValue(PropertyAction.FILE_ATTRIBUTE)).thenThrow(new RuntimeException("file error"));
        // Fallback for any other attribute.
        when(mixedAttrs.getValue(anyString())).thenReturn(null);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> propertyAction.callBuildCurrentModel(interpretationContext, "property", mixedAttrs));
        assertEquals("file error", ex.getMessage());
    }
}
