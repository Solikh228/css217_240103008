interface TextComponent {
    String render();
}

class PlainText implements TextComponent {
    private String text;

    public PlainText(String text) {
        this.text = text;
    }

    public String render() {
        return text;
    }
}

abstract class TextDecorator implements TextComponent {
    protected TextComponent inner;

    public TextDecorator(TextComponent inner) {
        this.inner = inner;
    }
}

class BoldDecorator extends TextDecorator {
    public BoldDecorator(TextComponent inner) { super(inner); }
    public String render() { return "<b>" + inner.render() + "</b>"; }
}

class ItalicDecorator extends TextDecorator {
    public ItalicDecorator(TextComponent inner) { super(inner); }
    public String render() { return "<i>" + inner.render() + "</i>"; }
}

class UpperCaseDecorator extends TextDecorator {
    public UpperCaseDecorator(TextComponent inner) { super(inner); }
    public String render() { return inner.render().toUpperCase(); }
}

public class Task02 {
    public static void main(String[] args) {
        TextComponent t1 = new BoldDecorator(new ItalicDecorator(new UpperCaseDecorator(new PlainText("hello world"))));
        TextComponent t2 = new UpperCaseDecorator(new BoldDecorator(new PlainText("hello world")));

        System.out.println(t1.render()); 
        System.out.println(t2.render()); 
    }
}