package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;

// @ExtendWith(MockitoExtension.class)
class NodeToStringTransformer_transform_Test {

    /**
     * Property container used by most tests.
     */
//     private ContextBase propertyContainer0;

    /**
     * Second property container used for tests that need two containers.
     */
//     private ContextBase propertyContainer1;

    /**
     * The type of this node – may be {@code null} for composite nodes in older Logback versions.
     */
//     Type type;

    /**
     * The textual value associated with the node (used for literals and variables).
     */
    String value;

    /**
     * Child nodes – only used for composite nodes.
     */
//     List<Node> children;

    /**
     * Next sibling node in the linked list representation.
     */
    Node next;

//     @BeforeEach
    void setupBeforeEach() {
//         propertyContainer0 = new ContextBase();
//         propertyContainer1 = new ContextBase();
        // common properties used by several test cases
        propertyContainer0.putProperty("k0", "v0");
        propertyContainer0.putProperty("zero", "0");
        propertyContainer0.putProperty("v0.jdbc.url", "http://..");
        propertyContainer0.putProperty("host", "local");
        // NOTE: do NOT re‑create the containers here – we need the properties above.
    }

//     @AfterEach
    void teardownAfterEach() {
        // Re‑initialise containers so that each test starts with a clean slate.
//         propertyContainer0 = new ContextBase();
//         propertyContainer1 = new ContextBase();
    }

    /**
     * Parses the supplied string into a {@link Node} using Logback's
     * {@link Tokenizer} / {@link Parser}.
     *
     * @param input the raw pattern string
     * @return the parsed {@link Node}
     * @throws ScanException if the input cannot be parsed
     */
    private Node makeNode(String input) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(input);
        Parser parser = new Parser(tokenizer.tokenize());
        return parser.parse();
    }

    /**
     * Creates a {@link Node} instance using reflection.  The method works for
     * literal, variable and composite nodes.
     *
     * @param type     the {@link Node.Type} of the node (may be {@code null})
     * @param value    the textual value for literal/variable nodes (ignored for composite)
     * @param children list of child nodes for composite nodes (may be {@code null})
     * @return a fully initialised {@link Node}
     */
//     private Node buildNode(Node.Type type, String value, List<Node> children) throws Exception {
//         // Node has a package‑private constructor:
//         //   Node(Node.Type type, String value, List<Node> children)
//         Constructor<Node> ctor = Node.class.getDeclaredConstructor(Node.Type.class, String.class, List.class);
//         ctor.setAccessible(true);
//         return ctor.newInstance(type, value, children);
//     }

    /**
     * Convenience wrapper that creates a {@link PropertyContainer} backed by a map.
     */
//     private PropertyContainer mapPropertyContainer(Map<String, String> map) {
//         ContextBase pc = new ContextBase();
//         map.forEach(pc::putProperty);
//         return pc;
//     }

//     @Test
//     void literal_isReturnedUnchanged() throws ScanException {
//         String input = "plainText";
//         Node node = makeNode(input);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, propertyContainer0);
//         assertEquals(input, transformer.transform());
//     }

//     @Test
//     void variable_isSubstitutedFromFirstContainer() throws ScanException {
//         String input = "${k0}";
//         Node node = makeNode(input);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, propertyContainer0);
//         assertEquals("v0", transformer.transform());
//     }

//     @Test
//     void variable_fallsBackToSecondContainer_whenNotInFirst() throws ScanException {
//         // ensure first container does NOT contain the key
//         propertyContainer0 = new ContextBase();
//         propertyContainer1.putProperty("fallback", "secondValue");
//         String input = "${fallback}";
//         Node node = makeNode(input);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, propertyContainer0, propertyContainer1);
//         assertEquals("secondValue", transformer.transform());
//     }

//     @Test
//     void defaultValue_isUsedWhenVariableUndefined() throws ScanException {
//         String input = "${undef:-defaultValue}";
//         Node node = makeNode(input);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, propertyContainer0);
//         assertEquals("defaultValue", transformer.transform());
//     }

//     @Test
//     void defaultValueCanContainAnotherVariable() throws ScanException {
//         String input = "prefix${undef:-${k0}}suffix";
//         Node node = makeNode(input);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, propertyContainer0);
//         assertEquals("prefixv0suffix", transformer.transform());
//     }

//     @Test
//     void emptyPropertyProducesEmptyString() throws ScanException {
//         propertyContainer0.putProperty("empty", "");
//         String input = "a=${empty}";
//         Node node = makeNode(input);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, propertyContainer0);
//         assertEquals("a=", transformer.transform());
//     }

//     @Test
//     void emptyDefaultValueIsHonoured() throws ScanException {
//         propertyContainer0.putProperty("empty", "");
//         String input = "a=${undef:-${empty}}";
//         Node node = makeNode(input);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, propertyContainer0);
//         assertEquals("a=", transformer.transform());
//     }

//     @Test
//     void circularReference_isDetectedAndThrowsScanException() throws ScanException {
//         // create a circular reference: a -> b -> a
//         propertyContainer0.putProperty("a", "${b}");
//         propertyContainer0.putProperty("b", "${a}");
//         String input = "${a}";
//         Node node = makeNode(input);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, propertyContainer0);
//         ScanException ex = assertThrows(ScanException.class, transformer::transform);
//         assertTrue(ex.getMessage().contains(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED));
//     }

//     @Test
//     void static_substituteVariable_usesBothContainers() throws ScanException {
//         propertyContainer0.putProperty("first", "value0");
//         propertyContainer1.putProperty("second", "value1");
//         // ${first}-${second}
//         String input = "${first}-${second}";
//         String result = NodeToStringTransformer.substituteVariable(input, propertyContainer0, propertyContainer1);
//         assertEquals("value0-value1", result);
//     }

//     @Test
//     void static_substituteVariable_withoutSecondContainerFallsBackToNull() throws ScanException {
//         propertyContainer0.putProperty("only", "present");
//         String input = "${only}";
//         String result = NodeToStringTransformer.substituteVariable(input, propertyContainer0, null);
//         assertEquals("present", result);
//     }

//     @Test
//     void transform_literal_only() throws Exception {
//         // A single literal node should be emitted unchanged. No property containers are needed.
//         Node node = buildNode(Node.Type.LITERAL, "Hello World", null);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, (PropertyContainer) null);
//         assertEquals("Hello World", transformer.transform(), "Literal node must be returned verbatim");
//     }

//     @Test
//     void transform_simple_variable_substitution() throws Exception {
//         // A single variable node should be replaced by the value found in the first property container.
//         Node node = buildNode(Node.Type.VARIABLE, "USER", null);
//         PropertyContainer pc0 = mapPropertyContainer(Collections.singletonMap("USER", "alice"));
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, pc0);
//         assertEquals("alice", transformer.transform(), "Variable should be resolved from the first container");
//     }

//     @Test
//     void transform_variable_fallback_to_second_container() throws Exception {
//         // When the variable is not present in the first container, the transformer should look it up in the second container.
//         Node node = buildNode(Node.Type.VARIABLE, "HOST", null);
//         PropertyContainer pc0 = mapPropertyContainer(Collections.emptyMap());
//         PropertyContainer pc1 = mapPropertyContainer(Collections.singletonMap("HOST", "localhost"));
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, pc0, pc1);
//         assertEquals("localhost", transformer.transform(), "Variable should fall back to the second container");
//     }

//     @Test
//     void transform_missing_variable_results_in_empty_string() throws Exception {
//         // If a variable cannot be resolved in either container, it should be replaced by an empty string.
//         Node node = buildNode(Node.Type.VARIABLE, "MISSING", null);
//         PropertyContainer pc0 = mapPropertyContainer(Collections.emptyMap());
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, pc0);
//         assertEquals("", transformer.transform(), "Unresolved variable must yield an empty string");
//     }

//     @Test
//     void transform_concatenated_literal_and_variable() throws Exception {
//         // A composite node containing a literal followed by a variable should produce the concatenated result.
//         Node literal = buildNode(Node.Type.LITERAL, "User: ", null);
//         Node variable = buildNode(Node.Type.VARIABLE, "USER", null);
//         // Composite nodes in older Logback versions are represented by a null type with children.
//         Node composite = buildNode(null, null, Arrays.asList(literal, variable));
//         PropertyContainer pc0 = mapPropertyContainer(Collections.singletonMap("USER", "bob"));
//         NodeToStringTransformer transformer = new NodeToStringTransformer(composite, pc0);
//         assertEquals("User: bob", transformer.transform(), "Composite node should concatenate its children");
//     }

//     @Test
//     void transform_nested_variable_substitution() throws Exception {
//         // Variable values may themselves contain other variables; the transformer must resolve them recursively.
//         Node node = buildNode(Node.Type.VARIABLE, "GREETING", null);
//         Map<String, String> map = new HashMap<>();
//         map.put("GREETING", "Hello ${NAME}");
//         map.put("NAME", "Charlie");
//         PropertyContainer pc0 = mapPropertyContainer(map);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, pc0);
//         assertEquals("Hello Charlie", transformer.transform(), "Nested variable substitution must be resolved recursively");
//     }

//     @Test
//     void transform_circular_variable_reference_detection() throws Exception {
//         // When variables reference each other forming a cycle, the transformer must throw a ScanException indicating a circular reference.
//         Node node = buildNode(Node.Type.VARIABLE, "A", null);
//         Map<String, String> map = new HashMap<>();
//         map.put("A", "${B}");
//         map.put("B", "${A}");
//         PropertyContainer pc0 = mapPropertyContainer(map);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, pc0);
//         ScanException ex = assertThrows(ScanException.class, transformer::transform, "Circular reference should cause ScanException");
//         assertTrue(ex.getMessage().startsWith(NodeToStringTransformer.CIRCULAR_VARIABLE_REFERENCE_DETECTED), "Exception message must start with the circular‑reference constant");
//     }

//     @Test
//     void transform_null_root_node() {
//         // Passing a null root node should result in a ScanException because there is nothing to compile.
//         NodeToStringTransformer transformer = new NodeToStringTransformer(null, (PropertyContainer) null);
//         ScanException ex = assertThrows(ScanException.class, transformer::transform, "Null root node must cause ScanException");
//         assertTrue(ex.getMessage().contains("Root node is null"), "Exception message should mention that the root node is null");
//     }

//     @Test
//     void transform_empty_composite_node() throws Exception {
//         // An empty composite node should produce an empty string rather than throwing an exception.
//         Node emptyComposite = buildNode(null, null, Collections.emptyList());
//         NodeToStringTransformer transformer = new NodeToStringTransformer(emptyComposite, (PropertyContainer) null);
//         assertEquals("", transformer.transform(), "Empty composite node must yield an empty string");
//     }

//     @Test
//     void transform_null_node_type() throws Exception {
//         // A node whose type field is null should cause a ScanException because the transformer cannot determine how to handle the node.
//         Node node = buildNode(null, "someValue", null);
//         NodeToStringTransformer transformer = new NodeToStringTransformer(node, (PropertyContainer) null);
//         ScanException ex = assertThrows(ScanException.class, transformer::transform, "Node with null type must cause ScanException");
//         assertTrue(ex.getMessage().contains("Node type is null"), "Exception message should mention that the node type is null");
//     }

    @Override
    public String toString() {
        // Simple debugging representation.
        StringBuilder sb = new StringBuilder();
        sb.append("Node[");
        sb.append(type);
        sb.append(", value=").append(value);
        sb.append(", children=").append(children);
        sb.append(']');
        return sb.toString();
    }
}