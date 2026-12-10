package model;

public class DiscoveryEntry<T> {

    private final T item;
    private final boolean discovered;

    public DiscoveryEntry(
            T item,
            boolean discovered) {

        this.item = item;
        this.discovered = discovered;
    }

    public T getItem() {
        return item;
    }

    public boolean isDiscovered() {
        return discovered;
    }
}