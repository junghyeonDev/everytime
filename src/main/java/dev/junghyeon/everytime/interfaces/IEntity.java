package dev.junghyeon.everytime.interfaces;

public interface IEntity<T extends IEntity<?>> {
    void copyValuesOf(T t);

    T clone();
}
