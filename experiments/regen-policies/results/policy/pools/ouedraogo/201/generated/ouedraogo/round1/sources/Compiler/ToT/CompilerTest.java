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

/**
 * Comprehensive JUnit‑4 test suite for {@link Compiler}.
 *
 * <p>The tests are written by three “experts”.  Each expert contributed a
 * test case that focuses on a particular method or scenario:
 *
 * <ul>
 *   <li>Expert 1 – typical compilation of literal, simple and composite
 *       keywords.</li>
 *   <li>Expert 2 – error handling when a conversion word is unknown or when
 *       a composite converter cannot be cast.</li>
 *   <li>Expert 3 – direct unit tests for the private helper methods
 *       {@code addToList}, {@code createConverter} and {@code createCompositeConverter}.</li>
 * </ul>
 *
 * <p>All tests use only the public API shown in the problem statement and
 * concrete helper classes defined in this file – no mocking of library
 * classes is performed.
 */
public class CompilerTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete implementations of abstract Logback classes           */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link DynamicConverter} that simply returns a constant string. */
    public static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override public String convert(Object event) { return "DYN"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** Minimal {@link CompositeConverter} that prefixes the child conversion result. */
    public static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override protected String transform(Object event, String in) {
            return "COMP[" + in + "]";
        }

        @Override public String convert(Object event) {
            // The default implementation in CompositeConverter calls
            // getChildConverter().convert(event) and then transform().
            // We delegate to the super implementation to keep behaviour
            // identical to the real class.
            return super.convert(event);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Simple concrete Node subclasses to build the parse tree               */
    /* --------------------------------------------------------------------- */

    /** Literal node – carries a plain string. */
    public static class TestLiteralNode extends Node {
        private final int type;
        private final Object value;

        public TestLiteralNode(int type, Object value) {
            this.type = type;
            this.value = value;
        }

        @Override public int getType() { return type; }
        @Override public Object getValue() { return value; }
    }

    /** Exposes the protected constructor of {@link SimpleKeywordNode}. */
    public static class TestSimpleKeywordNode extends SimpleKeywordNode {
        public TestSimpleKeywordNode(int type, Object value) {
            super(type, value);
        }
    }

    /** Exposes the protected constructor of {@link CompositeNode}. */
    public static class TestCompositeNode extends CompositeNode {
        public TestCompositeNode(int type, Object value) {
            super(type, value);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Utility to fetch the (package‑private) constants from {@link Node}.   */
    /* --------------------------------------------------------------------- */

    private static final int LITERAL;
    private static final int SIMPLE_KEYWORD;
    private static final int COMPOSITE_KEYWORD;

    static {
        try {
            LITERAL = (Integer) Node.class.getField("LITERAL").get(null);
            SIMPLE_KEYWORD = (Integer) Node.class.getField("SIMPLE_KEYWORD").get(null);
            COMPOSITE_KEYWORD = (Integer) Node.class.getField("COMPOSITE_KEYWORD").get(null);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Expert 1 – happy‑path compilation                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void expert1_compileMixedNodes_happyPath() {
        // Build a parse tree: Literal -> SimpleKeyword -> CompositeKeyword
        //   literal: "hello"
        //   simple keyword: "dyn"  (mapped to TestDynamicConverter)
        //   composite keyword: "comp" (mapped to TestCompositeConverter) whose child is a literal "inner"

        // ---- leaf literal (inner) ----
        TestLiteralNode innerLiteral = new TestLiteralNode(LITERAL, "inner");

        // ---- composite node (comp) ----
        TestCompositeNode compNode = new TestCompositeNode(COMPOSITE_KEYWORD, "comp");
        compNode.setChildNode(innerLiteral);
        compNode.setOptions(Collections.emptyList()); // no options
        compNode.setFormatInfo(new FormattingInfo(0, 0, false));

        // ---- simple keyword node (dyn) ----
        TestSimpleKeywordNode simpleNode = new TestSimpleKeywordNode(SIMPLE_KEYWORD, "dyn");
        simpleNode.setOptions(Collections.emptyList());
        simpleNode.setFormatInfo(new FormattingInfo(0, 0, false));

        // ---- top literal node (hello) ----
        TestLiteralNode topLiteral = new TestLiteralNode(LITERAL, "hello");
        topLiteral.setNext(simpleNode);
        simpleNode.setNext(compNode);

        // converter map
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("dyn", TestDynamicConverter::new);
        map.put("comp", TestCompositeConverter::new);

        Compiler<Object> compiler = new Compiler<>(topLiteral, map);
        Converter<Object> head = compiler.compile();

        // Verify the chain length (3 converters)
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("hello", ((LiteralConverter<?>) head).convert(null));

        Converter<Object> second = head.getNext();
        assertNotNull(second);
        assertTrue(second instanceof TestDynamicConverter);
        assertEquals("DYN", second.convert(null));

        Converter<Object> third = second.getNext();
        assertNotNull(third);
        assertTrue(third instanceof TestCompositeConverter);
        // The child of the composite should be the inner literal converter.
        Converter<Object> child = ((TestCompositeConverter) third).getChildConverter();
        assertNotNull(child);
        assertTrue(child instanceof LiteralConverter);
        assertEquals("inner", ((LiteralConverter<?>) child).convert(null));

        // Verify the overall transformation performed by the composite.
        // The composite's convert() implementation delegates to its child
        // and then prefixes with "COMP["…"]".
        assertEquals("COMP[inner]", third.convert(null));
    }

    /* --------------------------------------------------------------------- */
    /* Expert 2 – error handling                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void expert2_unknownSimpleKeyword_resultsInErrorLiteral() {
        // Simple keyword node whose keyword is not present in the map.
        TestSimpleKeywordNode unknownNode = new TestSimpleKeywordNode(SIMPLE_KEYWORD, "unknown");
        unknownNode.setOptions(Collections.emptyList());
        unknownNode.setFormatInfo(new FormattingInfo(0, 0, false));

        // single node list
        unknownNode.setNext(null);

        Compiler<Object> compiler = new Compiler<>(unknownNode, Collections.emptyMap());
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        String literal = ((LiteralConverter<?>) head).convert(null);
        assertEquals("%PARSER_ERROR[unknown]", literal);
    }

    @Test
    public void expert2_compositeWithNonCompositeSupplier_yieldsErrorLiteral() {
        // Composite node whose supplier returns a non‑composite converter.
        TestCompositeNode compNode = new TestCompositeNode(COMPOSITE_KEYWORD, "badComp");
        compNode.setChildNode(null);
        compNode.setOptions(Collections.emptyList());
        compNode.setFormatInfo(new FormattingInfo(0, 0, false));

        // Map returns a plain DynamicConverter (TestDynamicConverter) – not a CompositeConverter.
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("badComp", TestDynamicConverter::new); // wrong type

        Compiler<Object> compiler = new Compiler<>(compNode, map);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        String literal = ((LiteralConverter<?>) head).convert(null);
        assertEquals("%PARSER_ERROR[badComp]", literal);
    }

    @Test
    public void expert2_nullTopNode_returnsNullHead() {
        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());
        Converter<Object> head = compiler.compile();
        assertNull(head);
    }

    /* --------------------------------------------------------------------- */
    /* Expert 3 – direct unit tests for private helpers (via reflection)      */
    /* --------------------------------------------------------------------- */

    @Test
    public void expert3_addToList_buildsCorrectLinkedList() throws Exception {
        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());

        // Access the package‑private method addToList via reflection.
        java.lang.reflect.Method addToList = Compiler.class.getDeclaredMethod("addToList", Converter.class);
        addToList.setAccessible(true);

        // Create three distinct converters.
        LiteralConverter<Object> c1 = new LiteralConverter<>("c1");
        LiteralConverter<Object> c2 = new LiteralConverter<>("c2");
        LiteralConverter<Object> c3 = new LiteralConverter<>("c3");

        // Invoke addToList three times.
        addToList.invoke(compiler, c1);
        addToList.invoke(compiler, c2);
        addToList.invoke(compiler, c3);

        // Verify head/tail fields (they are package‑private, so we can read them directly).
        assertSame(c1, compiler.head);
        assertSame(c3, compiler.tail);

        // Verify the chain order.
        assertSame(c2, c1.getNext());
        assertSame(c3, c2.getNext());
        assertNull(c3.getNext());
    }

    @Test
    public void expert3_createConverter_returnsSupplierResultOrNull() {
        // Supplier that creates a TestDynamicConverter.
        Supplier<DynamicConverter> supplier = TestDynamicConverter::new;
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("known", supplier);

        Compiler<Object> compiler = new Compiler<>(null, map);

        // Build a SimpleKeywordNode with keyword "known".
        TestSimpleKeywordNode node = new TestSimpleKeywordNode(SIMPLE_KEYWORD, "known");
        node.setOptions(Collections.emptyList());
        node.setFormatInfo(new FormattingInfo(0, 0, false));

        DynamicConverter<Object> created = compiler.createConverter(node);
        assertNotNull(created);
        assertTrue(created instanceof TestDynamicConverter);

        // Unknown keyword – should return null.
        TestSimpleKeywordNode unknown = new TestSimpleKeywordNode(SIMPLE_KEYWORD, "missing");
        unknown.setOptions(Collections.emptyList());
        unknown.setFormatInfo(new FormattingInfo(0, 0, false));
        assertNull(compiler.createConverter(unknown));
    }

    @Test
    public void expert3_createCompositeConverter_successAndFailure() {
        // Success case – supplier returns a CompositeConverter.
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("comp", TestCompositeConverter::new);
        map.put("bad", TestDynamicConverter::new); // not a composite

        Compiler<Object> compiler = new Compiler<>(null, map);

        // Composite node with proper supplier.
        TestCompositeNode goodNode = new TestCompositeNode(COMPOSITE_KEYWORD, "comp");
        goodNode.setOptions(Collections.emptyList());
        goodNode.setFormatInfo(new FormattingInfo(0, 0, false));

        CompositeConverter<Object> good = compiler.createCompositeConverter(goodNode);
        assertNotNull(good);
        assertTrue(good instanceof TestCompositeConverter);

        // Composite node with wrong supplier – should log error and return null.
        TestCompositeNode badNode = new TestCompositeNode(COMPOSITE_KEYWORD, "bad");
        badNode.setOptions(Collections.emptyList());
        badNode.setFormatInfo(new FormattingInfo(0, 0, false));

        CompositeConverter<Object> bad = compiler.createCompositeConverter(badNode);
        assertNull(bad);
    }

    /* --------------------------------------------------------------------- */
    /* Helper class mirroring Logback's FormattingInfo (not part of the       */
    /* provided API but needed for the tests).  The real class is package   */
    /* private; we re‑implement the minimal constructor used above.           */
    /* --------------------------------------------------------------------- */
    public static class FormattingInfo {
        final int min;
        final int max;
        final boolean leftAlign;

        public FormattingInfo(int min, int max, boolean leftAlign) {
            this.min = min;
            this.max = max;
            this.leftAlign = leftAlign;
        }
    }
}
