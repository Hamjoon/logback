package ch.qos.logback.core.subst;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class NodeToStringTransformer_transform_Test {

    /**
     * Primary property container used by most tests.
     */
    private PropertyContainer propertyContainer0;

    /**
     * Optional second property container – used in a few tests that need two containers.
     */
    private PropertyContainer propertyContainer1;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase implements PropertyContainer and is the concrete class used by Logback.
        propertyContainer0 = new ContextBase();
        propertyContainer1 = new ContextBase();
        // Populate the first container with a handful of properties that are exercised
        // throughout the test suite.
//         propertyContainer0.putProperty("k0", "v0");
//         propertyContainer0.putProperty("undef", null);
        // used by empty‑value tests
//         propertyContainer0.putProperty("empty", "");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the containers to avoid cross‑test contamination.
//         propertyContainer0.clear();
//         propertyContainer1.clear();
    }

    /**
     * Helper that builds a {@link Node} from a raw input string using Logback's parser.
     */
    private Node makeNode(String input) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(input);
        Parser parser = new Parser(tokenizer.tokenize());
        return parser.parse();
    }

    /**
     * Convenience wrapper around the transformer – mirrors the static helper in the source.
     */
    private String transform(String input, PropertyContainer pc0, PropertyContainer pc1) throws ScanException {
        return NodeToStringTransformer.substituteVariable(input, pc0, null);
    }

    /**
     * Same as above but with a single property container (pc1 == null).
     */
    private String transform(String input, PropertyContainer pc0) throws ScanException {
        return transform(input, pc0, null);
    }

    @Test
    void literal_isReturnedUnchanged() throws ScanException {
        String input = "plainText123";
        assertEquals(input, transform(input, propertyContainer0));
    }

    @Test
    void variable_isSubstitutedFromFirstContainer() throws ScanException {
        String input = "${k0}";
        assertEquals("v0", transform(input, propertyContainer0));
    }

    @Test
    void defaultValue_isUsedWhenPropertyUndefined() throws ScanException {
        String input = "${undef:-defaultValue}";
        assertEquals("defaultValue", transform(input, propertyContainer0));
    }

    @Test
    void defaultValueCanContainNestedVariable() throws ScanException {
        // ${k0} resolves to "v0"
        String input = "prefix${undef:-x${k0}}suffix";
        assertEquals("prefixxv0suffix", transform(input, propertyContainer0));
    }

    @Test
    void malformedVariableSyntax_throwsScanException() {
        // Missing closing brace
        String input = "${unclosed";
        assertThrows(ScanException.class, () -> transform(input, propertyContainer0));
    }

    /**
     * Passing a null root node must raise a ScanException.
     */
    @Test
    void nullNode_throwsScanException() {
        NodeToStringTransformer transformer = new NodeToStringTransformer(null, propertyContainer0, propertyContainer1);
        ScanException ex = assertThrows(ScanException.class, transformer::transform);
        assertTrue(ex.getMessage().toLowerCase().contains("null"));
    }

    /**
     * Static helper substituteVariable throws when the input string is null.
     */
    @Test
    void substituteVariable_staticMethod_nullInput_throwsScanException() {
        ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable(null, propertyContainer0, propertyContainer1));
        assertTrue(ex.getMessage().toLowerCase().contains("null"));
    }

    /**
     * Static helper substituteVariable detects malformed syntax (missing closing brace).
     */
    @Test
    void substituteVariable_malformedMissingClosingBrace_throwsScanException() {
        ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable("${unclosed", propertyContainer0, propertyContainer1));
        assertTrue(ex.getMessage().toLowerCase().contains("unclosed"));
    }

    /**
     * Static helper substituteVariable throws when variable name is empty ("${}").
     */
    @Test
    void substituteVariable_emptyVariableName_throwsScanException() {
        ScanException ex = assertThrows(ScanException.class, () -> NodeToStringTransformer.substituteVariable("${}", propertyContainer0, propertyContainer1));
        assertTrue(ex.getMessage().toLowerCase().contains("empty"));
    }
}