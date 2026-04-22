package io.github.ldev22.input;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import io.github.ldev22.component.Controller;


public class GameControllerState implements ControllerState{
    private final ImmutableArray<Entity> controllerEntities;

    public GameControllerState(Engine engine) {
        this.controllerEntities = engine.getEntitiesFor(Family.all(Controller.class).get());
    }

    @Override
    public void keyDown(Command command){
        for(Entity entity : controllerEntities){
            Controller controller = Controller.MAPPER.get(entity);
            controller.getPressedCommands().add(command);
            if (!controller.getHeldCommands().contains(command)) {
                controller.getHeldCommands().add(command);
            }
        }
    }

    @Override
    public void keyUp(Command command) {
        for(Entity entity : controllerEntities){
            Controller controller = Controller.MAPPER.get(entity);
            controller.getReleasedCommands().add(command);
            controller.getHeldCommands().remove(command);
        }
    }
}
