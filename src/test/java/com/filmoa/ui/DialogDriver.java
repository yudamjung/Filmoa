package com.filmoa.ui;

import javax.swing.AbstractButton;
import javax.swing.JDialog;
import javax.swing.Timer;
import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** 테스트용: 버튼을 눌러 모달 창이 뜨면 그 창을 조작한다. EDT에서 호출한다. */
public final class DialogDriver {

    private DialogDriver() {
    }

    /**
     * action을 실행하는 동안 steps의 창이 차례로 뜨기를 기다려 조작한다. 모두 조작했으면 true.
     * 2초 안에 못 찾으면 열려 있는 창을 닫아 테스트가 멈추지 않게 한다.
     */
    public static boolean drive(Runnable action, List<Step> steps) {
        List<Step> remaining = new ArrayList<>(steps);
        long deadline = System.currentTimeMillis() + 2000 + steps.size() * 500L;
        Timer timer = new Timer(50, null);
        timer.addActionListener(e -> {
            if (!remaining.isEmpty()) {
                for (Window window : Window.getWindows()) {
                    if (window instanceof JDialog dialog && dialog.isShowing() && remaining.getFirst().matches.test(dialog)) {
                        remaining.removeFirst().operate.accept(dialog);
                        return;
                    }
                }
            }
            if (System.currentTimeMillis() > deadline) {
                for (Window window : Window.getWindows()) {
                    if (window.isShowing()) {
                        window.dispose();
                    }
                }
            }
        });
        timer.start();
        try {
            action.run();
        } finally {
            timer.stop();
        }
        return remaining.isEmpty();
    }

    public record Step(Predicate<JDialog> matches, Consumer<JDialog> operate) {
    }

    public static AbstractButton button(Container root, String text) {
        return all(root, AbstractButton.class).stream()
                .filter(b -> text.equals(b.getText()))
                .findFirst()
                .orElse(null);
    }

    public static <T extends Component> List<T> all(Container root, Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                result.add(type.cast(child));
            }
            if (child instanceof Container container) {
                result.addAll(all(container, type));
            }
        }
        return result;
    }
}
