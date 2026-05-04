package io.github.ldev22.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import io.github.ldev22.asset.SoundAsset;
import io.github.ldev22.audio.AudioService;
import io.github.ldev22.component.Attack;
import io.github.ldev22.component.Controller;
import io.github.ldev22.component.Move;
import io.github.ldev22.input.Command;

import static io.github.ldev22.input.Command.UP;

public class ControllerSystem extends IteratingSystem {

    public ControllerSystem() {
        super(Family.all(Controller.class).get());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        Controller controller = Controller.MAPPER.get(entity);
        Move move = Move.MAPPER.get(entity);
        if(move == null) return;

        // Reset direction each frame
        move.getDirection().set(0f, 0f);

        // Use held commands for continuous movement
        for (Command heldCommand : controller.getHeldCommands()){
            switch (heldCommand){
                case UP:
                    move.getDirection().y += 1f;
                    break;
                case DOWN:
                    move.getDirection().y -= 1f;
                    break;
                case LEFT:
                    move.getDirection().x -= 1f;
                    break;
                case RIGHT:
                    move.getDirection().x += 1f;
                    break;
                case ATTACK:
                    startEntityAttack(entity);
                    break;
            }
        }

        // Clear event commands (they're one-time events)
        controller.getPressedCommands().clear();
        controller.getReleasedCommands().clear();
    }

    private void startEntityAttack(Entity entity) {
        Attack attack = Attack.MAPPER.get(entity);
        if(attack != null && attack.canAttack()){
            attack.startAttack();
        }

    }
}
