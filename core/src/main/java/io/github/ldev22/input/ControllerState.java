package io.github.ldev22.input;

public interface ControllerState {
    void keyDown(Command command);

    default void keyUp(Command command){}
}
