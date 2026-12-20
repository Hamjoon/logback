package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class CompilerTest {

    /** -----------------------------------------------------------------------
     * Helper methods and test‑specific concrete converter implementations
     * ----------------------------------------------------------------------- */

    /**
     * Creates a {@link Node} instance with the given type, value and next pointer.
     * The {@code Node} class does not expose a public constructor for these fields,
     * therefore we use reflection to set the private fields.
     */
    private static Node createNode(final int type, final Object value, final Node next) {
        try {
            Node node = new Node();                      // default constructor
            java.lang.reflect.Field typeField = Node.class.getDeclaredField("type");
            java.lang.reflect.Field valueField = Node.class.getDeclaredField("value");
            java.lang.reflect.Field nextField = Node.class.getDeclaredField("next");
            typeField.setAccessible(true);
            valueField.setAccessible(true);
            nextField.setAccessible(true);
            typeField.setInt(node, type);
            valueField.set(node, value);
            nextField.set(node, next);
            return node;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test node", e);
        }
    }

    /**
     * Minimal concrete {@link DynamicConverter} used for successful
     * {@link Compiler#createConverter(SimpleKeywordNode)} tests.
     */
    private static class DummyDynamicConverter<E> extends DynamicConverter<E> {
        @Override
        public String convert(E event) {
            return "DUMMY";
        }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() { return true; }
    }

    /**
     * Minimal concrete {@link CompositeConverter} used for successful
     * {@link Compiler#createCompositeConverter(CompositeNode)} tests.
     */
    private static class DummyCompositeConverter<E> extends CompositeConverter<E> {
        @Override
        protected String transform(E event, String in) {
            // simply return the input unchanged – the test is interested only in wiring.
            return in;
        }

        @Override
        public String convert(E event) {
            // delegate to child converter if present, otherwise return empty string.
            Converter<E> child = getChildConverter();
            return (child != null) ? child.convert(event) : "";
        }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() { return true; }
    }

    /** -----------------------------------------------------------------------
     *  Tests for literal handling
     * ----------------------------------------------------------------------- */

    @Test
    public void compile_shouldCreateLiteralConverter_forLiteralNode() {
        // Arrange: a single literal node containing the text "hello"
        Node literalNode = createNode(Node.LITERAL, "hello", null);
        Compiler<Object> compiler = new Compiler<>(literalNode, Collections.emptyMap());

        // Act
        Converter<Object> head = compiler.compile();

        // Assert
        assertNotNull("Head converter must not be null", head);
        assertTrue("Head must be a LiteralConverter", head instanceof LiteralConverter);
        assertEquals("LiteralConverter must contain the original literal",
                "hello", head.convert(null));
    }

    /** -----------------------------------------------------------------------
     *  Tests for simple‑keyword handling (missing converter)
     * ----------------------------------------------------------------------- */

    @Test
    public void compile_shouldReplaceUnknownSimpleKeyword_withParserErrorLiteral() {
        // Arrange: a simple keyword node with a keyword that is not present in the map
        SimpleKeywordNode unknownKeywordNode = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "unknown");
        unknownKeywordNode.setOptions(Collections.emptyList());
        Node node = createNode(Node.SIMPLE_KEYWORD, "unknown", null);
        // The real Compiler reads the value from the node, so we need to make sure the
        // node's value matches the keyword node's value.
        // (The test node created via reflection already holds the same string.)

        Compiler<Object> compiler = new Compiler<>(node, Collections.emptyMap());

        // Act
        Converter<Object> head = compiler.compile();

        // Assert
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[unknown]", head.convert(null));
    }

    /** -----------------------------------------------------------------------
     *  Tests for simple‑keyword handling (known converter)
     * ----------------------------------------------------------------------- */

    @Test
    public void createConverter_shouldReturnSupplierInstance_whenKeywordIsRegistered() {
        // Arrange
        SimpleKeywordNode kwNode = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "dummy");
        Supplier<DynamicConverter> supplier = DummyDynamicConverter::new;
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("dummy", supplier);

        Compiler<Object> compiler = new Compiler<>(null, map);

        // Act
        DynamicConverter<Object> converter = compiler.createConverter(kwNode);

        // Assert
        assertNotNull("Converter should be created", converter);
        assertTrue(converter instanceof DummyDynamicConverter);
        assertEquals("DUMMY", converter.convert(null));
    }

    @Test
    public void createConverter_shouldReturnNull_andAddError_whenKeywordIsMissing() {
        // Arrange
        SimpleKeywordNode kwNode = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "missing");
        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());

        // Act
        DynamicConverter<Object> converter = compiler.createConverter(kwNode);

        // Assert
        assertNull("Converter should be null for missing keyword", converter);
        // The error message is stored inside the ContextAwareBase; we verify that the
        // internal error list contains the expected text via reflection.
        List<ErrorStatus> errors = extractErrorStatuses(compiler);
        assertFalse(errors.isEmpty());
        assertTrue(errors.get(0).getMessage().contains("There is no conversion supplier registered"));
    }

    /** -----------------------------------------------------------------------
     *  Tests for composite‑keyword handling (missing converter)
     * ----------------------------------------------------------------------- */

    @Test
    public void compile_shouldReplaceUnknownCompositeKeyword_withParserErrorLiteral() {
        // Arrange: a composite node with a keyword that is not in the map
        CompositeNode unknownComposite = new CompositeNode(Node.COMPOSITE_KEYWORD, "compMissing");
        unknownComposite.setOptions(Collections.emptyList());
        unknownComposite.setChildNode(null); // no children needed for error case

        Node node = createNode(Node.COMPOSITE_KEYWORD, "compMissing", null);
        Compiler<Object> compiler = new Compiler<>(node, Collections.emptyMap());

        // Act
        Converter<Object> head = compiler.compile();

        // Assert
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[compMissing]", head.convert(null));
    }

    /** -----------------------------------------------------------------------
     *  Tests for composite‑keyword handling (successful creation)
     * ----------------------------------------------------------------------- */

    @Test
    public void compile_shouldCreateCompositeConverter_whenSupplierProvidesComposite() {
        // Arrange: a child literal node that will become the child of the composite
        Node childLiteral = createNode(Node.LITERAL, "childText", null);
        // Composite node whose keyword is "comp" and whose child is the literal above
        CompositeNode compositeNode = new CompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        compositeNode.setOptions(Collections.emptyList());
        compositeNode.setChildNode(childLiteral);

        // Build the node chain (single composite node)
        Node top = createNode(Node.COMPOSITE_KEYWORD, "comp", null);

        // Supplier that returns a concrete DummyCompositeConverter
        Supplier<DynamicConverter> compSupplier = DummyCompositeConverter::new;
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("comp", compSupplier);

        Compiler<Object> compiler = new Compiler<>(top, map);

        // Act
        Converter<Object> head = compiler.compile();

        // Assert
        assertNotNull("Head must not be null", head);
        assertTrue("Head must be a CompositeConverter", head instanceof CompositeConverter);
        CompositeConverter<Object> compConv = (CompositeConverter<Object>) head;
        assertNotNull("CompositeConverter must have a child converter", compConv.getChildConverter());
        assertTrue("Child converter must be a LiteralConverter",
                compConv.getChildConverter() instanceof LiteralConverter);
        // Verify that the child literal is wired correctly
        assertEquals("childText", compConv.getChildConverter().convert(null));
    }

    /** -----------------------------------------------------------------------
     *  Tests for composite‑converter creation when the supplied instance cannot be
     *  cast to {@link CompositeConverter}
     * ----------------------------------------------------------------------- */

    @Test
    public void createCompositeConverter_shouldReturnNull_andAddError_whenCastFails() {
        // Arrange: supplier returns a DynamicConverter that is NOT a CompositeConverter
        Supplier<DynamicConverter> badSupplier = DummyDynamicConverter::new;
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("badComp", badSupplier);
        CompositeNode node = new CompositeNode(Node.COMPOSITE_KEYWORD, "badComp");

        Compiler<Object> compiler = new Compiler<>(null, map);

        // Act
        CompositeConverter<Object> result = compiler.createCompositeConverter(node);

        // Assert
        assertNull("Result should be null because of ClassCastException", result);
        List<ErrorStatus> errors = extractErrorStatuses(compiler);
        assertFalse(errors.isEmpty());
        assertTrue(errors.get(0).getMessage().contains("Failed to cast as CompositeConverter"));
    }

    /** -----------------------------------------------------------------------
     *  Utility to fetch ErrorStatus objects that were recorded by the
     *  {@link ContextAwareBase} implementation.
     * ----------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static List<ErrorStatus> extractErrorStatuses(Compiler<?> compiler) {
        try {
            java.lang.reflect.Field statusListField = ContextAwareBase.class.getDeclaredField("statusManager");
            statusListField.setAccessible(true);
            Object statusManager = statusListField.get(compiler);
            if (statusManager == null) {
                return Collections.emptyList();
            }
            java.lang.reflect.Method getCopyMethod = statusManager.getClass()
                    .getMethod("getCopyOfStatusList");
            List<Status> statusList = (List<Status>) getCopyMethod.invoke(statusManager);
            List<ErrorStatus> errors = new ArrayList<>();
            for (Status s : statusList) {
                if (s instanceof ErrorStatus) {
                    errors.add((ErrorStatus) s);
                }
            }
            return errors;
        } catch (Exception e) {
            // In the test environment the status manager may be null; simply return empty.
            return Collections.emptyList();
        }
    }
}
