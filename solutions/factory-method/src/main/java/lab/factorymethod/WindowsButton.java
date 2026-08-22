package lab.factorymethod;

public class WindowsButton implements Button {
    @Override
    public String render() {
        return "Windows button";
    }

    @Override
    public void onClick() {
        // Desktop click handling.
    }
}
