package dev.junghyeon.everytime.interfaces;

public interface IResult<T extends Enum<?>> {
    T getResult();

    void setResult(T t);
}
