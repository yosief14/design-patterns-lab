package lab.factorymethod;

public abstract class Dialog {
    public abstract Button createButton();

    public String render() {
        Button button = createButton();
        button.onClick();
        return button.render();
    }
}
