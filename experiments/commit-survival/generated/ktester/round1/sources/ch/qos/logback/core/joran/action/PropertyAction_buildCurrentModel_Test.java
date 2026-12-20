package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.xml.sax.Attributes;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertyAction_buildCurrentModel_Test {

    /**
     * Minimal context required by {@link SaxEventInterpretationContext}.
     */
    private static Context context;

    /**
     * Interpretation context – not used by the method itself but required by the signature.
     */
    private static SaxEventInterpretationContext interpretationContext;

    /**
     * A concrete subclass exposing the protected {@code buildCurrentModel} method.
     */
    private PropertyAction testableAction;

    /**
     * Helper implementation of {@code Attributes} used throughout the tests.
     */
    private DummyAttributes atts;

    /**
     * Simple mutable {@link Attributes} implementation that supports {@code setValue}.
     */
    private static class DummyAttributes implements Attributes {

        private final Map<String, String> map = new HashMap<>();

        void setValue(String name, String value) {
            map.put(name, value);
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }

        // Unused methods – provide default implementations
        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return null;
        }

        @Override
        public String getLocalName(int index) {
            return null;
        }

        @Override
        public String getQName(int index) {
            return null;
        }

        @Override
        public String getType(int index) {
            return null;
        }

        @Override
        public String getType(String qName) {
            return null;
        }

        @Override
        public String getValue(int index) {
            return null;
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            return -1;
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        // Missing method from the Attributes interface
        @Override
        public String getType(String uri, String localName) {
            return null;
        }
    }

    /**
     * Simple immutable {@link Attributes} implementation used for the
     * {@link ParameterizedTest}.  It only needs to provide {@code getValue(String)}.
     */
    private static class SimpleAttributes implements Attributes {

        private final Map<String, String> map;

        SimpleAttributes(Map<String, String> map) {
            this.map = map;
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }

        // The remaining methods are not used by the code under test.
        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return null;
        }

        @Override
        public String getLocalName(int index) {
            return null;
        }

        @Override
        public String getQName(int index) {
            return null;
        }

        @Override
        public String getType(int index) {
            return null;
        }

        @Override
        public String getType(String qName) {
            return null;
        }

        @Override
        public String getValue(int index) {
            return null;
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            return -1;
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        // Missing method from the Attributes interface
        @Override
        public String getType(String uri, String localName) {
            return null;
        }
    }

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method public for testing.
     */
    private static class TestablePropertyAction extends PropertyAction {

        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attributes) {
            return super.buildCurrentModel(ctx, name, attributes);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        interpretationContext = new SaxEventInterpretationContext(context, null);
        atts = new DummyAttributes();
        testableAction = new TestablePropertyAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean references – helps GC in large test suites.
        context = null;
        interpretationContext = null;
        atts = null;
        testableAction = null;
    }

    /**
     * Supplies all normal test cases (no exceptions expected).  Each argument consists of:
     * <ul>
     *   <li>a description (used for the test name),</li>
     *   <li>a map of attribute name → value that the mock {@link Attributes} will return,</li>
     *   <li>a map of expected PropertyModel field values (null if a field is expected to be null).</li>
     * </ul>
     */
    private static Stream<Arguments> provideAttributeScenarios() {
        return Stream.of(// All attributes present
        Arguments.of("All attributes present", mapOf("name", "app.name", "value", "MyApp", "scope", "context", "file", "config.properties", "resource", "classpath:app.properties"), mapOf("name", "app.name", "value", "MyApp", "scopeStr", "context", "file", "config.properties", "resource", "classpath:app.properties")), // Missing name attribute
        Arguments.of("Missing name attribute", mapOf("value", "MyApp"), mapOf("name", null, "value", "MyApp", "scopeStr", null, "file", null, "resource", null)), // Missing value attribute
        Arguments.of("Missing value attribute", mapOf("name", "app.name"), mapOf("name", "app.name", "value", null, "scopeStr", null, "file", null, "resource", null)), // Only scope attribute
        Arguments.of("Only scope attribute", mapOf("scope", "context"), mapOf("name", null, "value", null, "scopeStr", "context", "file", null, "resource", null)), // Only file attribute
        Arguments.of("Only file attribute", mapOf("file", "config.properties"), mapOf("name", null, "value", null, "scopeStr", null, "file", "config.properties", "resource", null)), // Only resource attribute
        Arguments.of("Only resource attribute", mapOf("resource", "classpath:app.properties"), mapOf("name", null, "value", null, "scopeStr", null, "file", null, "resource", "classpath:app.properties")), // No attributes
        Arguments.of("No attributes", mapOf(), mapOf("name", null, "value", null, "scopeStr", null, "file", null, "resource", null)), // Empty attribute values
        Arguments.of("Empty attribute values", mapOf("name", "", "value", "", "scope", "", "file", "", "resource", ""), mapOf("name", "", "value", "", "scopeStr", "", "file", "", "resource", "")), // Whitespace attribute values (method does not trim)
        Arguments.of("Whitespace attribute values", mapOf("name", "  app.name  ", "value", "  MyApp  ", "scope", "  context  ", "file", "  config.properties  ", "resource", "  classpath:app.properties  "), mapOf("name", "  app.name  ", "value", "  MyApp  ", "scopeStr", "  context  ", "file", "  config.properties  ", "resource", "  classpath:app.properties  ")), // Long attribute values (5 000 characters inside ${…})
        Arguments.of("Long attribute values", mapOf("name", "${" + "a".repeat(5000) + "}", "value", "${" + "b".repeat(5000) + "}", "scope", "${" + "c".repeat(5000) + "}", "file", "${" + "d".repeat(5000) + "}", "resource", "${" + "e".repeat(5000) + "}"), mapOf("name", "${" + "a".repeat(5000) + "}", "value", "${" + "b".repeat(5000) + "}", "scopeStr", "${" + "c".repeat(5000) + "}", "file", "${" + "d".repeat(5000) + "}", "resource", "${" + "e".repeat(5000) + "}")), // Unicode attribute values
        Arguments.of("Unicode attribute values", mapOf("name", "应用名称", "value", "我的应用", "scope", "上下文", "file", "配置.properties", "resource", "classpath:应用.properties"), mapOf("name", "应用名称", "value", "我的应用", "scopeStr", "上下文", "file", "配置.properties", "resource", "classpath:应用.properties")), // Upper‑case attribute names – should be ignored (method uses lower‑case constants)
        Arguments.of("Case‑sensitivity of attribute names", mapOf("NAME", "app.name", "VALUE", "MyApp", "SCOPE", "context", "FILE", "config.properties", "RESOURCE", "classpath:app.properties"), mapOf("name", null, "value", null, "scopeStr", null, "file", null, "resource", null)));
    }

    /**
     * Convenience method for creating a mutable map literal.
     */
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
    void buildsModelWithOnlyNameAndValue() {
        // GIVEN
        ((DummyAttributes) atts).setValue("name", "myProp");
        ((DummyAttributes) atts).setValue("value", "myValue");
        // WHEN
        Model model = ((TestablePropertyAction) testableAction).invokeBuildCurrentModel(interpretationContext, "property", atts);
        // THEN
        Assertions.assertTrue(model instanceof PropertyModel, "Returned model should be a PropertyModel");
        PropertyModel pm = (PropertyModel) model;
        Assertions.assertEquals("myProp", pm.getName());
        Assertions.assertEquals("myValue", pm.getValue());
        Assertions.assertNull(pm.getScopeStr(), "Scope should be null when not supplied");
        Assertions.assertNull(pm.getFile(), "File should be null when not supplied");
        Assertions.assertNull(pm.getResource(), "Resource should be null when not supplied");
    }

    @Test
    void buildsModelWithAllSupportedAttributes() {
        // GIVEN
        ((DummyAttributes) atts).setValue("name", "fullProp");
        ((DummyAttributes) atts).setValue("value", "fullValue");
        ((DummyAttributes) atts).setValue("scope", "context");
        ((DummyAttributes) atts).setValue("file", "/tmp/some.properties");
        ((DummyAttributes) atts).setValue("resource", "classpath:my.properties");
        // WHEN
        Model model = ((TestablePropertyAction) testableAction).invokeBuildCurrentModel(interpretationContext, "property", atts);
        // THEN
        Assertions.assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;
        Assertions.assertEquals("fullProp", pm.getName());
        Assertions.assertEquals("fullValue", pm.getValue());
        Assertions.assertEquals("context", pm.getScopeStr());
        Assertions.assertEquals("/tmp/some.properties", pm.getFile());
        Assertions.assertEquals("classpath:my.properties", pm.getResource());
    }

    @Test
    void buildsModelWhenNameIsMissing() {
        // GIVEN – only value is supplied
        ((DummyAttributes) atts).setValue("value", "orphanValue");
        // WHEN
        Model model = ((TestablePropertyAction) testableAction).invokeBuildCurrentModel(interpretationContext, "property", atts);
        // THEN
        Assertions.assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;
        Assertions.assertNull(pm.getName(), "Name should be null when attribute is absent");
        Assertions.assertEquals("orphanValue", pm.getValue());
    }

    @Test
    void buildsModelWhenAllAttributesAreNullOrEmpty() {
        // GIVEN – explicitly set empty strings
        ((DummyAttributes) atts).setValue("name", "");
        ((DummyAttributes) atts).setValue("value", "");
        ((DummyAttributes) atts).setValue("scope", "");
        ((DummyAttributes) atts).setValue("file", "");
        ((DummyAttributes) atts).setValue("resource", "");
        // WHEN
        Model model = ((TestablePropertyAction) testableAction).invokeBuildCurrentModel(interpretationContext, "property", atts);
        // THEN
        Assertions.assertTrue(model instanceof PropertyModel);
        PropertyModel pm = (PropertyModel) model;
        Assertions.assertEquals("", pm.getName());
        Assertions.assertEquals("", pm.getValue());
        Assertions.assertEquals("", pm.getScopeStr());
        Assertions.assertEquals("", pm.getFile());
        Assertions.assertEquals("", pm.getResource());
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideAttributeScenarios")
//     void buildCurrentModel_variousScenarios(String description, Map<String, String> attributeMap, Map<String, String> expectedValues) {
//         // GIVEN
//         atts = new SimpleAttributes(attributeMap);
//         // WHEN
//         Model model = ((TestablePropertyAction) testableAction).invokeBuildCurrentModel(interpretationContext, "property", atts);
//         // THEN
//         assertTrue(model instanceof PropertyModel, "Returned model should be a PropertyModel");
//         PropertyModel pm = (PropertyModel) model;
//         assertEquals(expectedValues.get("name"), pm.getName(), "Name mismatch for scenario: " + description);
//         assertEquals(expectedValues.get("value"), pm.getValue(), "Value mismatch for scenario: " + description);
//         assertEquals(expectedValues.get("scopeStr"), pm.getScopeStr(), "Scope mismatch for scenario: " + description);
//         assertEquals(expectedValues.get("file"), pm.getFile(), "File mismatch for scenario: " + description);
//         assertEquals(expectedValues.get("resource"), pm.getResource(), "Resource mismatch for scenario: " + description);
//     }

    @Test
    void buildCurrentModel_nullAttributes_throwsNPE() {
        // GIVEN
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ((TestablePropertyAction) testableAction).invokeBuildCurrentModel(interpretationContext, "property", nullAttributes));
    }

    @Test
    void buildCurrentModel_attributesGetValueThrowsRuntimeException() {
        // GIVEN – a mock that throws on any getValue call
        Attributes faultyAttributes = mock(Attributes.class);
        when(faultyAttributes.getValue(anyString())).thenThrow(new RuntimeException("boom"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ((TestablePropertyAction) testableAction).invokeBuildCurrentModel(interpretationContext, "property", faultyAttributes));
        assertEquals("boom", ex.getMessage());
    }
}