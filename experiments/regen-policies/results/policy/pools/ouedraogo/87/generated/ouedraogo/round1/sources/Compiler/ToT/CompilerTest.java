package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import ch.qos.logback.core.pattern.parser.FormattingNode;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logdown.core.status.StatusBase;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompilerTest {

    /** --------------------------------------------------------------------
     *  Helper classes used only by the tests
     *  ------------------------------------------------------------------- */

    /** Simple concrete subclass of {@link Node} that lets us control type/value/next. */
    private static class TestNode extends Node {
        private final int type;
        private final Object value;
        private Node next;

        TestNode(int type, Object value) {
            this.type = type;
            this.value = value;
        }

        @Override
        public int getType() {
            return type;
        }

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public Node getNext() {
            return next;
        }

        @Override
        public void setNext(Node next) {
            this.next = next;
        }
    }

    /** Minimal {@link DynamicConverter} used for successful simple‑keyword compilation. */
    public static class DummyDynamicConverter extends DynamicConverter<Object> {
        private List<String> options;

        @Override
        public String convert(Object event) {
            return "DUMMY";
        }

        @Override
        public void setOptionList(List<String> optionList) {
            this.options = optionList;
        }

        @Override
        public List<String> getOptionList() {
            return options;
        }

        // LifeCycle methods – no‑op implementations
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** Minimal {@link CompositeConverter} used for successful composite‑keyword compilation. */
    public static class DummyCompositeConverter extends CompositeConverter<Object> {
        private List<String> options;

        @Override
        public String convert(Object event) {
            // The parent class implementation of convert() will call the child
            // converter and then invoke transform().  We rely on that behaviour.
            return super.convert(event);
        }

        @Override
        protected String transform(Object event, String in) {
            // simply wrap the child output
            return "C{" + in + '}';
        }

        @Override
        public void setOptionList(List<String> optionList) {
            this.options = optionList;
        }

        @Override
        public List<String> getOptionList() {
            return options;
        }

        // LifeCycle methods – no‑op implementations
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** --------------------------------------------------------------------
     *  Utility to retrieve the integer constants from {@link Node} via reflection.
     *  ------------------------------------------------------------------- */
    private static int nodeConstant(String name) throws Exception {
        return (int) Node.class.getField(name).get(null);
    }

    /** --------------------------------------------------------------------
     *  Test: compile() with a single literal node.
     *  ------------------------------------------------------------------- */
    @Test
    public void compile_singleLiteral_returnsLiteralConverter() throws Exception {
        int LITERAL = nodeConstant("LITERAL");
        TestNode literalNode = new TestNode(LITERAL, "hello world");

        Compiler<Object> compiler = new Compiler<>(literalNode, Collections.emptyMap());
        Converter<Object> head = compiler.compile();

        assertThat(head, instanceOf(LiteralConverter.class));
        assertEquals("hello world", head.convert(null));
        assertNull(((LiteralConverter<Object>) head).getNext());
    }

    /** --------------------------------------------------------------------
     *  Test: compile() with a simple keyword that resolves to a DynamicConverter.
     *  ------------------------------------------------------------------- */
    @Test
    public void compile_simpleKeyword_successfulConverter() throws Exception {
        int SIMPLE = nodeConstant("SIMPLE_KEYWORD");
        SimpleKeywordNode kn = new SimpleKeywordNode(SIMPLE, "dummy") {
            // SimpleKeywordNode is not abstract; we just need a concrete instance.
        };
        kn.setOptions(Arrays.asList("opt1", "opt2"));

        Map<String, String> map = new HashMap<>();
        map.put("dummy", DummyDynamicConverter.class.getName());

        Compiler<Object> compiler = new Compiler<>(kn, map);
        Converter<Object> head = compiler.compile();

        assertThat(head, instanceOf(DummyDynamicConverter.class));
        DummyDynamicConverter dconv = (DummyDynamicConverter) head;
        assertEquals(Arrays.asList("opt1", "opt2"), dconv.getOptionList());
        assertEquals("DUMMY", dconv.convert(null));
    }

    /** --------------------------------------------------------------------
     *  Test: compile() with a simple keyword that cannot be resolved.
     *  ------------------------------------------------------------------- */
    @Test
    public void compile_simpleKeyword_unknownKeyword_generatesErrorLiteral() throws Exception {
        int SIMPLE = nodeConstant("SIMPLE_KEYWORD");
        SimpleKeywordNode kn = new SimpleKeywordNode(SIMPLE, "unknown") {
        };
        kn.setOptions(Collections.emptyList());

        Compiler<Object> compiler = new Compiler<>(kn, Collections.emptyMap());
        Converter<Object> head = compiler.compile();

        assertThat(head, instanceOf(LiteralConverter.class));
        assertEquals("%PARSER_ERROR[unknown]", head.convert(null));
    }

    /** --------------------------------------------------------------------
     *  Test: compile() with a composite keyword whose child is a literal.
     *  ------------------------------------------------------------------- */
    @Test
    public void compile_compositeKeyword_successfulComposite() throws Exception {
        int COMPOSITE = nodeConstant("COMPOSITE_KEYWORD");
        int LITERAL = nodeConstant("LITERAL");

        // child literal node
        TestNode childLiteral = new TestNode(LITERAL, "child");
        // composite node with child
        CompositeNode compositeNode = new CompositeNode(COMPOSITE, "comp");
        compositeNode.setChildNode(childLiteral);
        compositeNode.setOptions(Collections.emptyList());

        Map<String, String> map = new HashMap<>();
        map.put("comp", DummyCompositeConverter.class.getName());

        Compiler<Object> compiler = new Compiler<>(compositeNode, map);
        Converter<Object> head = compiler.compile();

        assertThat(head, instanceOf(DummyCompositeConverter.class));
        DummyCompositeConverter compConv = (DummyCompositeConverter) head;
        // child should be a LiteralConverter producing "child"
        assertThat(compConv.getChildConverter(), instanceOf(LiteralConverter.class));
        assertEquals("C{child}", compConv.convert(null));
    }

    /** --------------------------------------------------------------------
     *  Test: compile() with an empty node list (top == null) returns null.
     *  ------------------------------------------------------------------- */
    @Test
    public void compile_emptyNodeList_returnsNull() {
        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());
        assertNull(compiler.compile());
    }

    /** --------------------------------------------------------------------
     *  Test: createConverter() returns null and records an error when the class
     *  cannot be instantiated.
     *  ------------------------------------------------------------------- */
    @Test
    public void createConverter_invalidClass_returnsNull() throws Exception {
        int SIMPLE = nodeConstant("SIMPLE_KEYWORD");
        SimpleKeywordNode kn = new SimpleKeywordNode(SIMPLE, "bad") {
        };
        // map points to a non‑existent class
        Map<String, String> map = new HashMap<>();
        map.put("bad", "does.not.Exist");

        Compiler<Object> compiler = new Compiler<>(null, map);
        // invoke package‑private method directly (test class is in same package)
        DynamicConverter<Object> conv = compiler.createConverter(kn);
        assertNull(conv);
    }

    /** --------------------------------------------------------------------
     *  Test: createCompositeConverter() returns null and records an error when
     *  the class is not a CompositeConverter.
     *  ------------------------------------------------------------------- */
    @Test
    public void createCompositeConverter_wrongType_returnsNull() throws Exception {
        int COMPOSITE = nodeConstant("COMPOSITE_KEYWORD");
        CompositeNode cn = new CompositeNode(COMPOSITE, "badComp") {
        };
        // map points to DummyDynamicConverter which does NOT extend CompositeConverter
        Map<String, String> map = new HashMap<>();
        map.put("badComp", DummyDynamicConverter.class.getName());

        Compiler<Object> compiler = new Compiler<>(null, map);
        CompositeConverter<Object> conv = compiler.createCompositeConverter(cn);
        assertNull(conv);
    }

    /** --------------------------------------------------------------------
     *  Test: private addToList() correctly links multiple converters.
     *  ------------------------------------------------------------------- */
    @Test
    public void addToList_multipleConverters_linkedCorrectly() throws Exception {
        // Use reflection to make the private method accessible
        java.lang.reflect.Method addToList = Compiler.class.getDeclaredMethod("addToList", Converter.class);
        addToList.setAccessible(true);

        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());

        LiteralConverter<Object> c1 = new LiteralConverter<>("first");
        LiteralConverter<Object> c2 = new LiteralConverter<>("second");
        LiteralConverter<Object> c3 = new LiteralConverter<>("third");

        addToList.invoke(compiler, c1);
        addToList.invoke(compiler, c2);
        addToList.invoke(compiler, c3);

        // use reflection to read the private fields head and tail
        java.lang.reflect.Field headField = Compiler.class.getDeclaredField("head");
        java.lang.reflect.Field tailField = Compiler.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);

        Converter<Object> head = (Converter<Object>) headField.get(compiler);
        Converter<Object> tail = (Converter<Object>) tailField.get(compiler);

        assertSame(c1, head);
        assertSame(c3, tail);
        assertSame(c2, c1.getNext());
        assertSame(c3, c2.getNext());
        assertNull(c3.getNext());
    }
}
