package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import java.lang.reflect.Field;
import java.util.*;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
// import ch.qos.logback.core.pattern.FormattingInfo;

class Compiler_compile_Test {

    /**
     * map used by the compiler to resolve conversion words
     */
    private Map<String, String> converterMap;

    /**
     * context required by the compiler (for status handling, etc.)
     */
    private Context context;

    /**
     * Subclass of {@link Compiler} that allows us to inject stub converters.
     */
    private static class TestableCompiler<E> extends Compiler<E> {

        private final Map<String, Converter<E>> compositeStubs;

        private final Map<String, DynamicConverter<E>> simpleStubs;

        private final RuntimeException compositeException;

        private final RuntimeException simpleException;

        TestableCompiler(Node top, Map<String, String> map) {
            super(top, map);
            this.compositeStubs = new HashMap<>();
            this.simpleStubs = new HashMap<>();
            this.compositeException = null;
            this.simpleException = null;
        }

        TestableCompiler(Node top, Map<String, String> map, Map<String, Converter<E>> compositeStubs, Map<String, DynamicConverter<E>> simpleStubs, RuntimeException compositeException, RuntimeException simpleException) {
            super(top, map);
            this.compositeStubs = compositeStubs != null ? compositeStubs : Collections.emptyMap();
            this.simpleStubs = simpleStubs != null ? simpleStubs : Collections.emptyMap();
            this.compositeException = compositeException;
            this.simpleException = simpleException;
        }

        @SuppressWarnings("unchecked")
        @Override
        CompositeConverter<E> createCompositeConverter(CompositeNode cn) {
            if (compositeException != null) {
                throw compositeException;
            }
            String key = (String) cn.getValue();
            Converter<E> stub = compositeStubs.get(key);
            if (stub instanceof CompositeConverter) {
                return (CompositeConverter<E>) stub;
            }
            return super.createCompositeConverter(cn);
        }

        @SuppressWarnings("unchecked")
        @Override
        DynamicConverter<E> createConverter(SimpleKeywordNode kn) {
            if (simpleException != null) {
                throw simpleException;
            }
            String key = (String) kn.getValue();
            DynamicConverter<E> stub = simpleStubs.get(key);
            if (stub != null) {
                return stub;
            }
            return super.createConverter(kn);
        }
    }

    public static class HelloConverter extends DynamicConverter<Object> {

//         @Override
//         protected String convert(Object event) {
//             return "Hello";
//         }
    }

    public static class DummyConverter extends DynamicConverter<Object> {

//         @Override
//         protected String convert(Object event) {
//             return "";
//         }
    }

    /**
     * Simple stub that records the child converter passed to it.
     */
    private static class StubCompositeConverter extends CompositeConverter<Object> {

        Converter<Object> child;

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void setChildConverter(Converter<Object> child) {
            this.child = child;
        }

        public Converter<Object> getChild() {
            return child;
        }

        @Override
        protected String transform(Object event, String in) {
            // simply return the input unchanged
            return in;
        }
    }

    /**
     * Simple stub that records formatting info and options.
     */
    private static class RecordingDynamicConverter extends DynamicConverter<Object> {

//         FormattingInfo fmt;

        List<String> opts;

//         @Override
//         public void start() {
//             // capture the formatting info and options after they have been set
//             this.fmt = this.formattingInfo;
//             this.opts = this.optionList;
//         }

//         @Override
//         protected String convert(Object event) {
//             return "";
//         }
    }

    /**
     * Simple stub for composite that records formatting info and options.
     */
    private static class RecordingCompositeConverter extends CompositeConverter<Object> {

//         FormattingInfo fmt;

        List<String> opts;

//         @Override
//         public void start() {
//             // capture the formatting info and options after they have been set
//             this.fmt = this.formattingInfo;
//             this.opts = this.optionList;
//         }

        @Override
        protected String transform(Object event, String in) {
            return in;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        converterMap = new HashMap<>();
        converterMap.put("hello", HelloConverter.class.getName());
        converterMap.put("OTT", DummyConverter.class.getName());
        converterMap.putAll(Parser.DEFAULT_COMPOSITE_CONVERTER_MAP);
        context = new ContextBase();
    }

    /**
     * Helper that walks the linked list of converters and builds the resulting string.
     */
    private String write(final Converter<Object> head, Object event) {
        StringBuilder buf = new StringBuilder();
        Converter<Object> c = head;
        while (c != null) {
            c.write(buf, event);
            c = c.getNext();
        }
        return buf.toString();
    }

    /**
     * Reflectively obtain the private {@code head} field of a Compiler instance.
     */
    private Converter<Object> getHead(Compiler<Object> compiler) throws Exception {
        Field f = Compiler.class.getDeclaredField("head");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Converter<Object> head = (Converter<Object>) f.get(compiler);
        return head;
    }

    /**
     * Reflectively obtain the private {@code tail} field of a Compiler instance.
     */
    private Converter<Object> getTail(Compiler<Object> compiler) throws Exception {
        Field f = Compiler.class.getDeclaredField("tail");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Converter<Object> tail = (Converter<Object>) f.get(compiler);
        return tail;
    }

    /**
     * Set the {@code next} field of a {@link Node} via reflection.
     */
    private static void setNext(Node current, Node next) throws Exception {
        Field f = Node.class.getDeclaredField("next");
        f.setAccessible(true);
        f.set(current, next);
    }

    /**
     * Assert that the {@link StatusManager} contains a status whose message
     * matches the supplied regular expression.
     */
    private static void assertStatusContains(StatusManager sm, String regex) {
        boolean found = sm.getCopyOfStatusList().stream().anyMatch(s -> s.getMessage() != null && s.getMessage().matches(regex));
        assertTrue(found, "Expected a status matching regex: " + regex);
    }

    /**
     * Retrieve the literal string stored inside a {@link LiteralConverter}.
     */
    private static String getLiteral(Converter<?> c) throws Exception {
        if (!(c instanceof LiteralConverter)) {
            throw new IllegalArgumentException("Converter is not a LiteralConverter");
        }
        Field f = LiteralConverter.class.getDeclaredField("literal");
        f.setAccessible(true);
        return (String) f.get(c);
    }

    /**
     * Verify that a literal node is turned into a LiteralConverter that simply writes the text.
     */
    @Test
    void literalNode_isConvertedToLiteralConverter() {
        Node literal = new Node(Node.LITERAL, "ABC");
        Compiler<Object> compiler = new Compiler<>(literal, converterMap);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertEquals("ABC", write(head, new Object()));
    }

    /**
     * Verify that a simple keyword node is resolved via the converter map.
     */
    @Test
    void simpleKeyword_isResolvedToDynamicConverter() {
        Parser<Object> parser = new Parser<>("%hello");
        parser.setContext(context);
        Node tree = parser.parse();
        Compiler<Object> compiler = new Compiler<>(tree, converterMap);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertEquals("Hello", write(head, new Object()));
    }

    /**
     * Verify that an unknown conversion word produces a parser‑error literal and logs a status.
     */
    @Test
    void unknownKeyword_producesErrorLiteralAndStatus() {
        Parser<Object> parser = new Parser<>("%unknown");
        parser.setContext(context);
        Node tree = parser.parse();
        Compiler<Object> compiler = new Compiler<>(tree, converterMap);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        assertEquals("%PARSER_ERROR[unknown]", write(head, new Object()));
        assertStatusContains(context.getStatusManager(), "\\[unknown] is not a valid conversion word");
    }

    /**
     * Verify that a composite keyword (e.g. %30.30(...)) is correctly built and formatted.
     */
    @Test
    void compositeKeyword_isCompiledWithFormatting() {
        String pattern = "xyz %30.30(ABC %20hello)";
        Parser<Object> parser = new Parser<>(pattern);
        parser.setContext(context);
        Node tree = parser.parse();
        Compiler<Object> compiler = new Compiler<>(tree, converterMap);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        String expected = "xyz       ABC                Hello";
        assertEquals(expected, write(head, new Object()));
    }

    /**
     * Verify that a nested composite keyword works (composite inside composite).
     */
    @Test
    void nestedComposite_isHandledCorrectly() {
        String pattern = "xyz %.-2(ABC %hello)";
        Parser<Object> parser = new Parser<>(pattern);
        parser.setContext(context);
        Node tree = parser.parse();
        Compiler<Object> compiler = new Compiler<>(tree, converterMap);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        assertEquals("xyz AB", write(head, new Object()));
    }

    /**
     * Verify that a composite keyword that cannot be instantiated falls back to a parser‑error literal.
     */
    @Test
    void compositeWithMissingConverter_fallsBackToErrorLiteral() {
        String pattern = "%missing(ABC)";
        Parser<Object> parser = new Parser<>(pattern);
        parser.setContext(context);
        Node tree = parser.parse();
        Compiler<Object> compiler = new Compiler<>(tree, converterMap);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        assertEquals("%PARSER_ERROR[missing]", write(head, new Object()));
        assertStatusContains(context.getStatusManager(), "Failed to create converter for \\[missing\\] keyword");
    }

    /* --------------------------------------------------------------
     *  2. Multiple consecutive literal nodes
     * -------------------------------------------------------------- */
    @Test
    void multipleConsecutiveLiteralNodes_areLinkedInOrder() throws Exception {
        Node third = new Node(Node.LITERAL, "third");
        Node second = new Node(Node.LITERAL, "second");
        Node first = new Node(Node.LITERAL, "first");
        setNext(first, second);
        setNext(second, third);
        Compiler<Object> compiler = new Compiler<>(first, converterMap);
        compiler.setContext(context);
        compiler.compile();
        Converter<Object> head = getHead(compiler);
        Converter<Object> tail = getTail(compiler);
        assertNotNull(head);
        assertNotNull(tail);
        assertEquals("first", getLiteral(head));
        assertEquals("third", getLiteral(tail));
        List<String> literals = new ArrayList<>();
        for (Converter<Object> c = head; c != null; c = c.getNext()) {
            literals.add(getLiteral(c));
        }
        assertEquals(Arrays.asList("first", "second", "third"), literals);
    }

    /* --------------------------------------------------------------
     *  8. Null top node
     * -------------------------------------------------------------- */
    @Test
    void nullTopNode_returnsNullWithoutStatus() throws Exception {
        Compiler<Object> compiler = new Compiler<>(null, converterMap);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        assertNull(head);
        assertNull(getHead(compiler));
        assertNull(getTail(compiler));
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No status messages expected for null top node");
    }

    /* --------------------------------------------------------------
     *  9. Composite node with multiple child nodes
     * -------------------------------------------------------------- */
    @Test
    void compositeNodeWithMultipleChildren_compilesChildChain() throws Exception {
        // inner literal "inner1" followed by simple keyword %msg
        Node innerMsg = new SimpleKeywordNode("%msg");
        Node innerLiteral = new Node(Node.LITERAL, "inner1");
        setNext(innerLiteral, innerMsg);
        CompositeNode composite = new CompositeNode("%replace");
        // set child via reflection (field name is "child")
        Field childField = CompositeNode.class.getDeclaredField("child");
        childField.setAccessible(true);
        childField.set(composite, innerLiteral);
        StubCompositeConverter stubComposite = new StubCompositeConverter();
        RecordingDynamicConverter stubDyn = new RecordingDynamicConverter();
        Map<String, Converter<Object>> compStubs = new HashMap<>();
        compStubs.put("%replace", stubComposite);
        Map<String, DynamicConverter<Object>> simpleStubs = new HashMap<>();
        simpleStubs.put("%msg", stubDyn);
        TestableCompiler<Object> compiler = new TestableCompiler<>(composite, converterMap, compStubs, simpleStubs, null, null);
        compiler.setContext(context);
        compiler.compile();
        // verify that the composite received the correct child chain
        Converter<Object> childHead = stubComposite.getChild();
        assertNotNull(childHead);
        assertTrue(childHead instanceof LiteralConverter);
        assertEquals("inner1", getLiteral(childHead));
        assertEquals(stubDyn, childHead.getNext());
    }

    /* --------------------------------------------------------------
     * 10. Formatting info propagation for simple keyword
     * -------------------------------------------------------------- */
//     @Test
//     void formattingInfo_isPropagatedToSimpleKeywordConverter() throws Exception {
//         SimpleKeywordNode kn = new SimpleKeywordNode("%msg");
//         // set formattingInfo and options via reflection
//         Field fmtField = SimpleKeywordNode.class.getDeclaredField("formatInfo");
//         fmtField.setAccessible(true);
//         fmtField.set(kn, new FormattingInfo(true, 5, 2));
//         Field optField = SimpleKeywordNode.class.getDeclaredField("options");
//         optField.setAccessible(true);
//         optField.set(kn, Arrays.asList("opt1", "opt2"));
//         RecordingDynamicConverter stubDyn = new RecordingDynamicConverter();
//         Map<String, DynamicConverter<Object>> simpleStubs = new HashMap<>();
//         simpleStubs.put("%msg", stubDyn);
//         TestableCompiler<Object> compiler = new TestableCompiler<>(kn, converterMap, null, simpleStubs, null, null);
//         compiler.setContext(context);
//         compiler.compile();
//         assertNotNull(stubDyn.fmt);
//         assertTrue(stubDyn.fmt.leftAlign);
//         assertEquals(5, stubDyn.fmt.min);
//         assertEquals(2, stubDyn.fmt.max);
//         assertEquals(Arrays.asList("opt1", "opt2"), stubDyn.opts);
//     }

    /* --------------------------------------------------------------
     * 11. Formatting info propagation for composite keyword
     * -------------------------------------------------------------- */
//     @Test
//     void formattingInfo_isPropagatedToCompositeConverter() throws Exception {
//         Node child = new Node(Node.LITERAL, "inner");
//         CompositeNode cn = new CompositeNode("%replace");
//         // set child via reflection
//         Field childField = CompositeNode.class.getDeclaredField("child");
//         childField.setAccessible(true);
//         childField.set(cn, child);
//         // set formattingInfo and options via reflection
//         Field fmtField = CompositeNode.class.getDeclaredField("formatInfo");
//         fmtField.setAccessible(true);
//         fmtField.set(cn, new FormattingInfo(false, 20, Integer.MAX_VALUE));
//         Field optField = CompositeNode.class.getDeclaredField("options");
//         optField.setAccessible(true);
//         optField.set(cn, Arrays.asList("regex", "subst"));
//         RecordingCompositeConverter stubComp = new RecordingCompositeConverter();
//         Map<String, Converter<Object>> compStubs = new HashMap<>();
//         compStubs.put("%replace", stubComp);
//         TestableCompiler<Object> compiler = new TestableCompiler<>(cn, converterMap, compStubs, null, null, null);
//         compiler.setContext(context);
//         compiler.compile();
//         assertNotNull(stubComp.fmt);
//         assertFalse(stubComp.fmt.leftAlign);
//         assertEquals(20, stubComp.fmt.min);
//         assertEquals(Integer.MAX_VALUE, stubComp.fmt.max);
//         assertEquals(Arrays.asList("regex", "subst"), stubComp.opts);
//     }

    /* --------------------------------------------------------------
     * 12. Tail reference verification after mixed chain
     * -------------------------------------------------------------- */
    @Test
    void tailReference_isCorrectAfterMixedChain() throws Exception {
        // Build chain: LITERAL('A') -> SIMPLE_KEYWORD('%msg') -> LITERAL('B')
        // -> COMPOSITE('%replace' child LITERAL('C')) -> LITERAL('D')
        Node d = new Node(Node.LITERAL, "D");
        Node cLiteral = new Node(Node.LITERAL, "C");
        CompositeNode comp = new CompositeNode("%replace");
        // set child of composite
        Field compChild = CompositeNode.class.getDeclaredField("child");
        compChild.setAccessible(true);
        compChild.set(comp, cLiteral);
        Node b = new Node(Node.LITERAL, "B");
        setNext(b, comp);
        SimpleKeywordNode msg = new SimpleKeywordNode("%msg");
        setNext(msg, b);
        Node a = new Node(Node.LITERAL, "A");
        setNext(a, msg);
        StubCompositeConverter stubComp = new StubCompositeConverter();
        RecordingDynamicConverter stubDyn = new RecordingDynamicConverter();
        Map<String, Converter<Object>> compStubs = new HashMap<>();
        compStubs.put("%replace", stubComp);
        Map<String, DynamicConverter<Object>> simpleStubs = new HashMap<>();
        simpleStubs.put("%msg", stubDyn);
        TestableCompiler<Object> compiler = new TestableCompiler<>(a, converterMap, compStubs, simpleStubs, null, null);
        compiler.setContext(context);
        compiler.compile();
        Converter<Object> tail = getTail(compiler);
        assertNotNull(tail);
        assertTrue(tail instanceof LiteralConverter);
        assertEquals("D", getLiteral(tail));
    }

    /* --------------------------------------------------------------
     * 13. Multiple error statuses are accumulated
     * -------------------------------------------------------------- */
    @Test
    void multipleErrorStatuses_areAccumulated() {
        String pattern = "%bad1 %unknownComposite %bad2";
        Parser<Object> parser = new Parser<>(pattern);
        parser.setContext(context);
        Node tree = parser.parse();
        Compiler<Object> compiler = new Compiler<>(tree, converterMap);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        String expected = "%PARSER_ERROR[bad1]%PARSER_ERROR[unknownComposite]%PARSER_ERROR[bad2]";
        assertEquals(expected, write(head, new Object()));
        List<ErrorStatus> errors = new ArrayList<>();
        for (Status s : context.getStatusManager().getCopyOfStatusList()) {
            if (s instanceof ErrorStatus) {
                errors.add((ErrorStatus) s);
            }
        }
        assertEquals(3, errors.size(), "Exactly three ErrorStatus objects should be recorded");
    }

    /* --------------------------------------------------------------
     * 14. ConverterMap influences composite creation (stubbed)
     * -------------------------------------------------------------- */
    @Test
    void converterMap_isUsedToCreateCompositeConverter_viaSubclass() throws Exception {
        // custom map entry – the class does not really exist, we only need the key
        converterMap.put("%custom", "com.example.CustomCompositeConverter");
        Node child = new Node(Node.LITERAL, "inner");
        CompositeNode cn = new CompositeNode("%custom");
        Field childField = CompositeNode.class.getDeclaredField("child");
        childField.setAccessible(true);
        childField.set(cn, child);
        RecordingCompositeConverter stubCustom = new RecordingCompositeConverter();
        Map<String, Converter<Object>> compStubs = new HashMap<>();
        compStubs.put("%custom", stubCustom);
        TestableCompiler<Object> compiler = new TestableCompiler<>(cn, converterMap, compStubs, null, null, null);
        compiler.setContext(context);
        compiler.compile();
        assertNotNull(stubCustom.fmt);
        assertNotNull(stubCustom.opts);
    }

    /* --------------------------------------------------------------
     * 15. Composite converter creation throws exception
     * -------------------------------------------------------------- */
    @Test
    void compositeConverterCreation_throwsException_propagates() {
        Node child = new Node(Node.LITERAL, "inner");
        CompositeNode cn = new CompositeNode("%replace");
        // set child via reflection
        try {
            Field childField = CompositeNode.class.getDeclaredField("child");
            childField.setAccessible(true);
            childField.set(cn, child);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        RuntimeException ex = new IllegalStateException("boom");
        TestableCompiler<Object> compiler = new TestableCompiler<>(cn, converterMap, null, null, ex, null);
        compiler.setContext(context);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, compiler::compile);
        assertEquals("boom", thrown.getMessage());
    }

    /* --------------------------------------------------------------
     * 16. Simple keyword converter creation throws exception
     * -------------------------------------------------------------- */
    @Test
    void simpleKeywordConverterCreation_throwsException_propagates() {
        SimpleKeywordNode kn = new SimpleKeywordNode("%msg");
        RuntimeException ex = new IllegalArgumentException("bad");
        TestableCompiler<Object> compiler = new TestableCompiler<>(kn, converterMap, null, null, null, ex);
        compiler.setContext(context);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, compiler::compile);
        assertEquals("bad", thrown.getMessage());
    }

    /* --------------------------------------------------------------
     * 17. Literal node with non‑String value causes ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void literalNodeWithNonStringValue_throwsClassCastException() {
        Node literal = new Node(Node.LITERAL, 123);
        Compiler<Object> compiler = new Compiler<>(literal, converterMap);
        compiler.setContext(context);
        assertThrows(ClassCastException.class, compiler::compile);
    }

    /* --------------------------------------------------------------
     * 18. Literal node with null value causes NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void literalNodeWithNullValue_throwsNullPointerException() {
        Node literal = new Node(Node.LITERAL, null);
        Compiler<Object> compiler = new Compiler<>(literal, converterMap);
        compiler.setContext(context);
        assertThrows(NullPointerException.class, compiler::compile);
    }

    /* --------------------------------------------------------------
     * 19. Mixed node chain covering all branches
     * -------------------------------------------------------------- */
    @Test
    void mixedNodeChain_exercisesAllBranches() throws Exception {
        // Build chain: LITERAL('start') -> SIMPLE_KEYWORD('%msg')
        // -> COMPOSITE('%replace' child LITERAL('inner')) -> SIMPLE_KEYWORD('%unknown')
        // -> LITERAL('end')
        Node end = new Node(Node.LITERAL, "end");
        SimpleKeywordNode unknown = new SimpleKeywordNode("%unknown");
        setNext(unknown, end);
        Node inner = new Node(Node.LITERAL, "inner");
        CompositeNode replace = new CompositeNode("%replace");
        Field childField = CompositeNode.class.getDeclaredField("child");
        childField.setAccessible(true);
        childField.set(replace, inner);
        setNext(replace, unknown);
        SimpleKeywordNode msg = new SimpleKeywordNode("%msg");
        setNext(msg, replace);
        Node start = new Node(Node.LITERAL, "start");
        setNext(start, msg);
        // stub converters
        StubCompositeConverter stubComp = new StubCompositeConverter();
        RecordingDynamicConverter stubDyn = new RecordingDynamicConverter();
        Map<String, Converter<Object>> compStubs = new HashMap<>();
        compStubs.put("%replace", stubComp);
        Map<String, DynamicConverter<Object>> simpleStubs = new HashMap<>();
        simpleStubs.put("%msg", stubDyn);
        // unknown keyword will fall back to error literal automatically
        TestableCompiler<Object> compiler = new TestableCompiler<>(start, converterMap, compStubs, simpleStubs, null, null);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        List<String> types = new ArrayList<>();
        for (Converter<Object> c = head; c != null; c = c.getNext()) {
            if (c instanceof LiteralConverter) {
                types.add("Literal:" + getLiteral(c));
            } else if (c instanceof DynamicConverter) {
                types.add("Dynamic");
            } else if (c instanceof CompositeConverter) {
                types.add("Composite");
            }
        }
        List<String> expected = Arrays.asList("Literal:start", "Dynamic", "Composite", "Literal:%PARSER_ERROR[unknown]", "Literal:end");
        assertEquals(expected, types);
        assertStatusContains(context.getStatusManager(), "\\[unknown] is not a valid conversion word");
    }
}