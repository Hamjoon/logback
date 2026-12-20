package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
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
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefinePropertyAction_buildCurrentModel_Test {

    private DefinePropertyAction action;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    /**
     * Minimal {@link Attributes} implementation backed by a {@link Map}.
     * Only {@link #getValue(String)} is required for the production code under test,
     * but all other abstract methods are implemented with simple defaults.
     */
    private static class SimpleAttributes implements Attributes {

        private final Map<String, String> values;

        SimpleAttributes(Map<String, String> values) {
            // Defensive copy to avoid accidental mutation from test code
            this.values = new HashMap<>(values);
        }

        @Override
        public int getLength() {
            return values.size();
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            // Not used in our tests
            return null;
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            // Not used – we rely on getValue(String)
            return null;
        }

        @Override
        public int getIndex(String uri, String localName) {
            // Not needed for the tests
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            // Not needed for the tests
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return "CDATA";
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String uri, String localName) {
            // Not used – we rely on getValue(String)
            return null;
        }

        @Override
        public String getValue(String qName) {
            // Return the value from the map; may be null if not present
            return values.get(qName);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        action = new DefinePropertyAction();
    }

    /**
     * Supplies arguments for {@link #buildCurrentModel_variousScenarios}.
     */
    private static Stream<Arguments> provideBuildCurrentModelArguments() {
        return Stream.of(// All attributes present
        Arguments.of("com.example.Foo", "myProp", "context", "property", "com.example.Foo", "myProp", "context", false, false), // NAME attribute missing (null)
        Arguments.of("com.example.Foo", null, "context", "property", "com.example.Foo", null, "context", false, false), // No attributes at all (all null)
        Arguments.of(null, null, null, "property", null, null, null, false, false), // CLASS missing, NAME and SCOPE provided
        Arguments.of(null, "myProp", "context", "property", null, "myProp", "context", false, false), // SCOPE missing, CLASS and NAME provided
        Arguments.of("com.example.Foo", "myProp", null, "property", "com.example.Foo", "myProp", null, false, false), // Only CLASS provided
        Arguments.of("com.example.Foo", null, null, "property", "com.example.Foo", null, null, false, false), // name argument to the action is null (should not affect outcome)
        Arguments.of("com.example.Foo", "myProp", null, null, "com.example.Foo", "myProp", null, false, false), // All attribute values are empty strings
        Arguments.of("", "", "", "property", "", "", "", false, false), // attributes argument itself is null → NPE expected
        Arguments.of(null, null, null, "property", null, null, null, true, true));
    }

    @Test
    void buildCurrentModel_populatesDefineModelWithAllAttributes() {
        // given
        when(mockAttributes.getValue(DefinePropertyAction.CLASS_ATTRIBUTE)).thenReturn("com.example.MyDefiner");
        when(mockAttributes.getValue(DefinePropertyAction.NAME_ATTRIBUTE)).thenReturn("myProperty");
        when(mockAttributes.getValue(DefinePropertyAction.SCOPE_ATTRIBUTE)).thenReturn("context");
        // when
        DefineModel model = (DefineModel) action.buildCurrentModel(mockInterpretationContext, "define", mockAttributes);
        // then
        assertNotNull(model, "The returned model should not be null");
        assertEquals("com.example.MyDefiner", model.getClassName(), "Class name should be taken from the 'class' attribute");
        assertEquals("myProperty", model.getName(), "Name should be taken from the 'name' attribute");
        assertEquals("context", model.getScopeStr(), "Scope should be taken from the 'scope' attribute");
    }

    @Test
    void buildCurrentModel_handlesMissingAttributesGracefully() {
        // given – all attribute look‑ups return null
        when(mockAttributes.getValue(DefinePropertyAction.CLASS_ATTRIBUTE)).thenReturn(null);
        when(mockAttributes.getValue(DefinePropertyAction.NAME_ATTRIBUTE)).thenReturn(null);
        when(mockAttributes.getValue(DefinePropertyAction.SCOPE_ATTRIBUTE)).thenReturn(null);
        // when
        DefineModel model = (DefineModel) action.buildCurrentModel(mockInterpretationContext, "define", mockAttributes);
        // then
        assertNotNull(model, "Even with missing attributes a DefineModel instance should be created");
        assertNull(model.getClassName(), "Class name should be null when the attribute is missing");
        assertNull(model.getName(), "Name should be null when the attribute is missing");
        assertNull(model.getScopeStr(), "Scope should be null when the attribute is missing");
    }

    /**
     * Parameterized test that covers all JSON‑defined scenarios for
     * {@code buildCurrentModel}.  Each {@link Arguments} entry corresponds to one
     * test case.
     *
     * @param classAttr   value for the CLASS attribute (may be {@code null})
     * @param nameAttr    value for the NAME attribute (may be {@code null})
     * @param scopeAttr   value for the SCOPE attribute (may be {@code null})
     * @param nameParam   the {@code name} argument passed to the method (may be {@code null})
     * @param expectedClass expected className in the resulting {@link DefineModel}
     * @param expectedName  expected name in the resulting {@link DefineModel}
     * @param expectedScope expected scopeStr in the resulting {@link DefineModel}
     * @param attrsNull   whether the {@code attributes} argument itself should be {@code null}
     * @param expectNPE   whether a {@link NullPointerException} is expected
     */
    @ParameterizedTest(name = "[{index}] class={0}, name={1}, scope={2}, nameParam={3}, attrsNull={7}")
    @MethodSource("provideBuildCurrentModelArguments")
    void buildCurrentModel_variousScenarios(String classAttr, String nameAttr, String scopeAttr, String nameParam, String expectedClass, String expectedName, String expectedScope, boolean attrsNull, boolean expectNPE) {
        // --------------------------------------------------------------------
        // Arrange – create Attributes (or null) according to the test case
        // --------------------------------------------------------------------
        Attributes attributes;
        if (attrsNull) {
            attributes = null;
        } else {
            // Use a mutable map that permits null values (HashMap) instead of
            // Map.of, which throws NPE when any key or value is null.
            Map<String, String> map = new HashMap<>();
            map.put(DefinePropertyAction.CLASS_ATTRIBUTE, classAttr);
            map.put(DefinePropertyAction.NAME_ATTRIBUTE, nameAttr);
            map.put(DefinePropertyAction.SCOPE_ATTRIBUTE, scopeAttr);
            attributes = new SimpleAttributes(map);
        }
        // --------------------------------------------------------------------
        // Act & Assert
        // --------------------------------------------------------------------
        if (expectNPE) {
            assertThrows(NullPointerException.class, () -> action.buildCurrentModel(mockInterpretationContext, nameParam, attributes), "Expected NullPointerException when attributes argument is null");
        } else {
            // The method does not use the interpretationContext or the nameParam,
            // but we still pass the values supplied by the test case.
            DefineModel model = (DefineModel) action.buildCurrentModel(mockInterpretationContext, nameParam, attributes);
            assertNotNull(model, "The returned model should never be null");
            assertEquals(expectedClass, model.getClassName(), "Class name should match the CLASS attribute (or null)");
            assertEquals(expectedName, model.getName(), "Name should match the NAME attribute (or null)");
            assertEquals(expectedScope, model.getScopeStr(), "Scope should match the SCOPE attribute (or null)");
        }
    }
}
