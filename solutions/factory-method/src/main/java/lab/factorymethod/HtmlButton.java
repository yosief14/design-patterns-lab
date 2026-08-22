package lab.factorymethod;

public class HtmlButton implements Button {
    @Override
    public String render() {
        return "HTML button";
    }

    @Override
    public void onClick() {
        // Browser click handling.
    }
}
