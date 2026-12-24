package com.blebcraft.blebrftw.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class UpdateableData<T> {

    private T current;

    private final List<Consumer<T>> listeners = new ArrayList<>();

    public void update(T snapshot) {
        current = snapshot;
        for (var listener : List.copyOf(listeners)) {
            listener.accept(snapshot);
        }
    }

    public void addListener(Consumer<T> listener) {
        listeners.add(listener);
        listener.accept(current);
    }

    public void removeListener(Consumer<T> listener) {
        listeners.remove(listener);
    }

}
