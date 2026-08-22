# Implementation contract

Open this after the structure check. The tests import these types from the `lab.factorymethod` package.

## Types

| Canonical name | Kind | Notes |
| --- | --- | --- |
| `Button` | interface | Product |
| `WindowsButton` | class | Desktop product |
| `HtmlButton` | class | Web product |
| `Dialog` | abstract class | Creator |
| `WindowsDialog` | class | Desktop creator |
| `WebDialog` | class | Web creator |

## Operations

```java
public interface Button {
    String render();
    void onClick();
}

public abstract class Dialog {
    public abstract Button createButton();

    public String render() {
        Button button = createButton();
        button.onClick();
        return button.render();
    }
}
```

- `WindowsButton` and `HtmlButton` implement `Button`.
- `WindowsDialog.createButton()` returns a `WindowsButton`.
- `WebDialog.createButton()` returns an `HtmlButton`.
- `Dialog.render()` must use `createButton()`. Do not construct a button directly in `render()`.
- `Button.render()` returns a distinct description for each concrete button so tests can tell them apart.

Put the sources under `src/main/java/lab/factorymethod/`.
