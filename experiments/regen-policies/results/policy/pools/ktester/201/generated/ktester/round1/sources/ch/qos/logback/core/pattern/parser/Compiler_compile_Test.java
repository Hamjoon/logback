import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
// import ch.qos.logback.core.status.StatusChecker;

@ExtendWith(MockitoExtension.class)
class Compiler_compile_Test {

    /**
     * map used by the compiler to resolve simple conversion words
     */
    private Map<String, Supplier<DynamicConverter>> converterMap;

    /**
     * logback context – required because the compiler extends ContextAwareBase
     */
    private Context context;

//     class TestCompositeConverter extends CompositeConverter<Object> {

//         @Override
//         public void write(StringBuilder sbuf, Object event) {
//             if (getChildConverter() != null) {
//                 getChildConverter().write(sbuf, event);
//             }
//         }
    }

//     class TestCompositeConverter extends CompositeConverter<Object> {

        @Override
        public void write(StringBuilder sbuf, Object event) {
            // nothing to write – child is null
        }
    }

//     class BadFormattingComposite extends CompositeConverter<Object> {

//         @Override
//         public void setFormattingInfo(FormattingInfo formattingInfo) {
//             throw new NullPointerException("forced NPE in setFormattingInfo");
//         }

//         @Override
//         public void write(StringBuilder sbuf, Object event) {
//             // no‑op
//         }
    }

//     class TestCompositeConverter extends CompositeConverter<Object> {

        @Override
        public void write(StringBuilder sbuf, Object event) {
            if (getChildConverter() != null) {
                getChildConverter().write(sbuf, event);
            }
        }
    }

//     class BadFormattingComposite extends CompositeConverter<Object> {

        @Override
        public void setFormattingInfo(FormattingInfo formattingInfo) {
            throw new NullPointerException("forced NPE in setFormattingInfo");
        }

        @Override
        public void write(StringBuilder sbuf, Object event) {
            // no‑op
        }
    }

    /**
     * Simple {@link DynamicConverter} implementations used in the tests.
     */
//     public static class Converter123 extends DynamicConverter<Object> {

//         @Override
//         public void write(StringBuilder sbuf, Object event) {
//             sbuf.append("123");
//         }
    }

//     public static class ConverterHello extends DynamicConverter<Object> {

//         @Override
//         public void write(StringBuilder sbuf, Object event) {
//             sbuf.append("Hello");
//         }
    }

    /**
     * Simple {@link DynamicConverter} that records the formattingInfo and optionList it receives.
     */
//     public static class RecordingDynamicConverter extends DynamicConverter<Object> {

//         FormattingInfo capturedFormattingInfo;

        List<String> capturedOptions;

//         @Override
//         public void setFormattingInfo(FormattingInfo formattingInfo) {
//             this.capturedFormattingInfo = formattingInfo;
//         }

        @Override
        public void setOptionList(List<String> optionList) {
            this.capturedOptions = optionList;
        }

//         @Override
//         public void write(StringBuilder sbuf, Object event) {
//             sbuf.append("msg");
//         }
    }

//     class TestCompositeConverter extends CompositeConverter<Object> {

        @Override
        public void write(StringBuilder sbuf, Object event) {
            if (getChildConverter() != null) {
                getChildConverter().write(sbuf, event);
            }
        }
    }

//     class TestCompositeConverter extends CompositeConverter<Object> {

        @Override
        public void write(StringBuilder sbuf, Object event) {
            // nothing to write – child is null
        }
    }

//     class BadFormattingComposite extends CompositeConverter<Object> {

        @Override
        public void setFormattingInfo(FormattingInfo formattingInfo) {
            throw new NullPointerException("forced NPE in setFormattingInfo");
        }

        @Override
        public void write(StringBuilder sbuf, Object event) {
            // no‑op
        }
    }

    // nothing to write – child is null
    @BeforeEach
    void setupBeforeEach() {
        // initialise the map with the converters that are used in the tests
        converterMap = new HashMap<>();
        converterMap.put("OTT", Converter123::new);
        converterMap.put("hello", ConverterHello::new);
        // the parser registers the default composite converters (e.g. %replace, %colored)
//         converterMap.putAll(Parser.DEFAULT_COMPOSITE_CONVERTER_MAP);
        // a simple Context implementation
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – helps the GC when many tests run
        converterMap = null;
        context = null;
    }

    /**
     * Helper that walks the linked list of converters and builds the final string
     */
    private static String write(final Converter<Object> head, Object event) {
        StringBuilder buf = new StringBuilder();
        Converter<Object> c = head;
        while (c != null) {
            c.write(buf, event);
            c = c.getNext();
        }
        return buf.toString();
    }

    /**
     * Helper that walks to the tail of the converter chain.
     */
    private Converter<Object> getTail(Converter<Object> head) {
        Converter<Object> cur = head;
        while (cur.getNext() != null) {
            cur = cur.getNext();
        }
        return cur;
    }

    /**
     * Sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = getFieldRecursive(target.getClass(), fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves a (possibly private) field via reflection.
     */
    private static Field getFieldRecursive(Class<?> cls, String name) throws NoSuchFieldException {
        while (cls != null) {
            try {
                return cls.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    /**
     * Verify that a single literal node results in a LiteralConverter that simply
     * returns the literal text.
     */
//     @Test
//     void literalNode_isCompiledToLiteralConverter() {
//         // build a literal node (type = Node.LITERAL, value = "plain")
//         Node literal = new Node(Node.LITERAL, "plain");
//         Compiler<Object> compiler = new Compiler<>(literal, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertNotNull(head, "head must not be null");
//         assertEquals("plain", write(head, new Object()));
//     }

    /**
     * Verify that a simple keyword that can be resolved via the converterMap
     * is turned into the appropriate DynamicConverter (ConverterHello in this case).
     */
//     @Test
//     void simpleKeyword_isResolvedAndFormatted() {
//         // pattern: "abc %hello"
//         Parser<Object> parser = new Parser<>("abc %hello");
//         parser.setContext(context);
//         Node root = parser.parse();
//         Compiler<Object> compiler = new Compiler<>(root, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertEquals("abc Hello", write(head, new Object()));
//     }

    /**
     * When the conversion word cannot be found the compiler must emit an error
     * status and insert a literal indicating the problem.
     */
//     @Test
//     void unknownKeyword_producesErrorStatusAndParserErrorLiteral() {
//         Parser<Object> parser = new Parser<>("%unknown");
//         parser.setContext(context);
//         Node root = parser.parse();
//         Compiler<Object> compiler = new Compiler<>(root, converterMap);
//         compiler.setContext(context);
//         // compile – we are not interested in the result string, only the status manager
//         compiler.compile();
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("\\[unknown] is not a valid conversion word");
//     }

    /**
     * Composite converters are created when a node of type {@code Node.COMPOSITE_KEYWORD}
     * is encountered. This test exercises a composite with formatting options.
     * The pattern used in the original Logback test suite is:
     *   "xyz %.2(ABC %hello)"
     * which should truncate the result of the composite to two characters.
     */
//     @Test
//     void compositeKeyword_withFormatting_isHandledCorrectly() {
//         // Use the real parser – it knows how to build CompositeNode structures.
//         Parser<Object> parser = new Parser<>("xyz %.2(ABC %hello)");
//         parser.setContext(context);
//         Node root = parser.parse();
//         Compiler<Object> compiler = new Compiler<>(root, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         // Expected: "xyz AB"
//         assertEquals("xyz AB", write(head, new Object()));
//     }

    /**
     * Verify that a pattern containing multiple simple keywords and literals
     * is compiled into a chain of converters that respect the order of appearance.
     */
//     @Test
//     void multipleKeywords_andLiterals_areCompiledInOrder() {
//         Parser<Object> parser = new Parser<>("abc %hello %OTT");
//         parser.setContext(context);
//         Node root = parser.parse();
//         Compiler<Object> compiler = new Compiler<>(root, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         // "abc " + result of ConverterHello ("Hello") + " " + result of Converter123 ("123")
//         assertEquals("abc Hello 123", write(head, new Object()));
//     }

    /**
     * Verify that a LITERAL node with a non‑String value causes a ClassCastException.
     */
//     @Test
//     void literalNode_withNonStringValue_throwsClassCastException() {
//         // Integer instead of String
//         Node literal = new Node(Node.LITERAL, 123);
//         Compiler<Object> compiler = new Compiler<>(literal, converterMap);
//         compiler.setContext(context);
//         assertThrows(ClassCastException.class, compiler::compile, "Compiling a LITERAL node with a non‑String value must throw ClassCastException");
//     }

    /**
     * Verify that passing a {@code null} converterMap results in a NullPointerException
     * when the compiler tries to resolve a SIMPLE_KEYWORD.
     */
//     @Test
//     void nullConverterMap_throwsNullPointerException() {
//         // Build a simple keyword node manually
//         SimpleKeywordNode sk = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "msg");
//         Compiler<Object> compiler = new Compiler<>(sk, null);
//         compiler.setContext(context);
//         assertThrows(NullPointerException.class, compiler::compile, "A null converterMap should cause NPE during createConverter");
//     }

    /**
     * Verify that a SIMPLE_KEYWORD whose supplier throws propagates the exception.
     */
//     @Test
//     void simpleKeyword_supplierThrows_propagatesException() {
//         converterMap.put("faulty", () -> {
//             throw new IllegalStateException("supplier failure");
//         });
//         SimpleKeywordNode sk = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "faulty");
//         Compiler<Object> compiler = new Compiler<>(sk, converterMap);
//         compiler.setContext(context);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, compiler::compile);
//         assertEquals("supplier failure", ex.getMessage());
//     }

    /**
     * Verify that a SIMPLE_KEYWORD whose supplier returns {@code null}
     * is treated as a missing converter (parser‑error literal + status).
     */
//     @Test
//     void simpleKeyword_supplierReturnsNull_isHandledAsMissingConverter() {
//         converterMap.put("nullConv", () -> null);
//         SimpleKeywordNode sk = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "nullConv");
//         Compiler<Object> compiler = new Compiler<>(sk, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertTrue(head instanceof LiteralConverter);
//         String literal = write(head, new Object());
//         assertTrue(literal.startsWith("%PARSER_ERROR[nullConv]"));
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("\\[nullConv] is not a valid conversion word");
//     }

    /**
     * Verify that an empty node chain (top == null) results in a {@code null} head.
     */
//     @Test
//     void emptyNodeChain_returnsNullHead() {
//         Compiler<Object> compiler = new Compiler<>(null, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertNull(head, "When top node is null the compiled head must be null");
//     }

    /**
     * Verify that a chain of consecutive LITERAL nodes is linked correctly.
     */
//     @Test
//     void multipleConsecutiveLiteralNodes_areLinkedInOrder() {
//         // Build LITERAL("first") → LITERAL("second") → LITERAL("third")
//         Node third = new Node(Node.LITERAL, "third");
//         Node second = new Node(Node.LITERAL, "second");
//         Node first = new Node(Node.LITERAL, "first");
//         first.next = second;
//         second.next = third;
//         Compiler<Object> compiler = new Compiler<>(first, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertNotNull(head);
//         assertEquals("firstsecondthird", write(head, new Object()));
//         // Verify the linked‑list structure via reflection (head → … → tail)
//         assertEquals(third, getTail(head), "Tail must be the last literal converter");
//     }

    /**
     * Verify that a COMPOSITE_KEYWORD node whose {@code createCompositeConverter}
     * returns {@code null} results in a parser‑error literal and an error status.
     */
//     @Test
//     void compositeKeyword_creationFails_returnsParserErrorLiteral() {
//         // Build a CompositeNode with child LITERAL("X")
//         CompositeNode compNode = new CompositeNode(Node.COMPOSITE_KEYWORD, "badComp");
//         // child can be anything
//         setField(compNode, "child", new Node(Node.LITERAL, "X"));
//         Compiler<Object> compiler = new Compiler<Object>(compNode, converterMap) {
// 
//             @Override
//             CompositeConverter<Object> createCompositeConverter(CompositeNode cn) {
//                 // force failure path
//                 return null;
//             }
//         };
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertTrue(head instanceof LiteralConverter);
//         String literal = write(head, new Object());
//         assertTrue(literal.startsWith("%PARSER_ERROR[badComp]"));
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("Failed to create converter for \\[%badComp] keyword");
//     }

    /**
     * Verify successful creation of a composite converter and proper wiring of its child.
     */
//     @Test
//     void compositeKeyword_successfulCreation_wiresChildConverter() {
//         // Build CompositeNode with child LITERAL("X")
//         CompositeNode compNode = new CompositeNode(Node.COMPOSITE_KEYWORD, "comp");
//         setField(compNode, "child", new Node(Node.LITERAL, "X"));
//         // Stub CompositeConverter that records the child set
//         class TestCompositeConverter extends CompositeConverter<Object> {
// 
//             @Override
//             public void write(StringBuilder sbuf, Object event) {
//                 if (getChildConverter() != null) {
//                     getChildConverter().write(sbuf, event);
//                 }
//             }
//         }
//         Compiler<Object> compiler = new Compiler<Object>(compNode, converterMap) {
// 
//             @Override
//             CompositeConverter<Object> createCompositeConverter(CompositeNode cn) {
//                 return new TestCompositeConverter();
//             }
//         };
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertTrue(head instanceof TestCompositeConverter);
//         String result = write(head, new Object());
//         assertEquals("X", result);
//     }

    /**
     * Verify that a composite with no child node results in a CompositeConverter
     * whose childConverter is {@code null}.
     */
    @Test
    void compositeKeyword_withNoChild_hasNullChildConverter() {
        CompositeNode compNode = new CompositeNode(Node.COMPOSITE_KEYWORD, "emptyComp");
        // child stays null
        class TestCompositeConverter extends CompositeConverter<Object> {

            @Override
            public void write(StringBuilder sbuf, Object event) {
                // nothing to write – child is null
            }
        }
        Compiler<Object> compiler = new Compiler<Object>(compNode, converterMap) {

            @Override
            CompositeConverter<Object> createCompositeConverter(CompositeNode cn) {
                return new TestCompositeConverter();
            }
        };
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        assertTrue(head instanceof TestCompositeConverter);
        // childConverter should be null – we can verify via reflection
        CompositeConverter<Object> cc = ((CompositeConverter<Object>) (head));
        assertNull(getField(cc, "childConverter"));
    }

    /**
     * Verify that a composite with a complex child chain (literal + simple keyword)
     * is compiled correctly.
     */
    @Test
    void compositeKeyword_withComplexChildChain_isCompiledRecursively() {
        // child chain: LITERAL("X") → SIMPLE_KEYWORD("msg")
        Node childLiteral = new Node(Node.LITERAL, "X");
        SimpleKeywordNode childKeyword = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "msg");
        childLiteral.next = childKeyword;
        CompositeNode compNode = new CompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        setField(compNode, "child", childLiteral);
        // Provide a simple dynamic converter for "msg"
        converterMap.put("msg", RecordingDynamicConverter::new);
        Compiler<Object> compiler = new Compiler<Object>(compNode, converterMap) {

            @Override
            CompositeConverter<Object> createCompositeConverter(CompositeNode cn) {
                return new CompositeConverter<Object>() {

                    @Override
                    public void write(StringBuilder sbuf, Object event) {
                        if (getChildConverter() != null) {
                            getChildConverter().write(sbuf, event);
                        }
                    }
                };
            }
        };
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        // Expected output: "Xmsg"
        assertEquals("Xmsg", write(head, new Object()));
    }

    /**
     * Verify that a SIMPLE_KEYWORD node with formatting info and options
     * propagates those values to the created DynamicConverter.
     */
    @Test
    void simpleKeyword_withFormattingInfoAndOptions_isPropagated() {
        // Build SimpleKeywordNode with formattingInfo (left‑aligned width 10) and options
        SimpleKeywordNode sk = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "msg");
        // set formattingInfo (left‑aligned, min=10, max=Integer.MAX_VALUE)
        FormattingInfo fmt = new FormattingInfo();
        fmt.setLeftAlign(true);
        fmt.setMin(10);
        fmt.setMax(Integer.MAX_VALUE);
        setField(sk, "formattingInfo", fmt);
        // set options list
        setField(sk, "options", Arrays.asList("opt1", "opt2"));
        // RecordingDynamicConverter records the received formattingInfo and options
        converterMap.put("msg", RecordingDynamicConverter::new);
        Compiler<Object> compiler = new Compiler<>(sk, converterMap);
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        assertTrue(head instanceof RecordingDynamicConverter);
        RecordingDynamicConverter conv = ((RecordingDynamicConverter) (head));
        assertEquals(fmt, conv.capturedFormattingInfo);
        assertEquals(Arrays.asList("opt1", "opt2"), conv.capturedOptions);
    }

    /**
     * Verify that multiple errors in a single compilation are all reported and
     * that parser‑error literals are inserted for each problematic node.
     */
    @Test
    void multipleErrors_allReportedAndParserErrorLiteralsInserted() {
        // Build chain: COMPOSITE_KEYWORD (fails) → SIMPLE_KEYWORD unknown1 → SIMPLE_KEYWORD unknown2
        CompositeNode badComp = new CompositeNode(Node.COMPOSITE_KEYWORD, "badComp");
        SimpleKeywordNode unk1 = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "unknown1");
        SimpleKeywordNode unk2 = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "unknown2");
        badComp.next = unk1;
        unk1.next = unk2;
        Compiler<Object> compiler = new Compiler<Object>(badComp, converterMap) {

            @Override
            CompositeConverter<Object> createCompositeConverter(CompositeNode cn) {
                // force failure for the composite
                return null;
            }
        };
        compiler.setContext(context);
        Converter<Object> head = compiler.compile();
        // Verify three literals in order
        List<String> literals = new ArrayList<>();
        Converter<Object> cur = head;
        while (cur != null) {
            literals.add(write(cur, new Object()));
            cur = cur.getNext();
        }
        assertEquals(3, literals.size());
        assertTrue(literals.get(0).startsWith("%PARSER_ERROR[badComp]"));
        assertTrue(literals.get(1).startsWith("%PARSER_ERROR[unknown1]"));
        assertTrue(literals.get(2).startsWith("%PARSER_ERROR[unknown2]"));
        // Verify three error statuses
        StatusChecker checker = new StatusChecker(context.getStatusManager());
        checker.assertContainsMatch("Failed to create converter for \\[%badComp] keyword");
        checker.assertContainsMatch("\\[unknown1] is not a valid conversion word");
        checker.assertContainsMatch("\\[unknown2] is not a valid conversion word");
    }

    /**
     * Verify that an exception thrown from {@code createCompositeConverter}
     * propagates out of {@code compile()}.
     */
    @Test
    void compositeKeyword_createCompositeConverterThrows_exceptionPropagates() {
        CompositeNode compNode = new CompositeNode(Node.COMPOSITE_KEYWORD, "badComp");
        Compiler<Object> compiler = new Compiler<Object>(compNode, converterMap) {

            @Override
            CompositeConverter<Object> createCompositeConverter(CompositeNode cn) {
                throw new IllegalArgumentException("bad composite");
            }
        };
        compiler.setContext(context);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, compiler::compile);
        assertEquals("bad composite", ex.getMessage());
    }

    /**
     * Verify that an exception thrown from {@code setFormattingInfo} on a
     * CompositeConverter propagates out of {@code compile()}.
     */
    @Test
    void compositeKeyword_setFormattingInfoThrows_exceptionPropagates() {
        CompositeNode compNode = new CompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        // child is a simple literal – not relevant for this test
        setField(compNode, "child", new Node(Node.LITERAL, "X"));
        // Subclass CompositeConverter that throws from setFormattingInfo
        class BadFormattingComposite extends CompositeConverter<Object> {

            @Override
            public void setFormattingInfo(FormattingInfo formattingInfo) {
                throw new NullPointerException("forced NPE in setFormattingInfo");
            }

            @Override
            public void write(StringBuilder sbuf, Object event) {
                // no‑op
            }
        }
        Compiler<Object> compiler = new Compiler<Object>(compNode, converterMap) {

            @Override
            CompositeConverter<Object> createCompositeConverter(CompositeNode cn) {
                return new BadFormattingComposite();
            }
        };
        compiler.setContext(context);
        NullPointerException ex = assertThrows(NullPointerException.class, compiler::compile);
        assertEquals("forced NPE in setFormattingInfo", ex.getMessage());
    }

    /**
     * Retrieves a (possibly private) field value via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) {
        try {
            Field f = getFieldRecursive(target.getClass(), fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}