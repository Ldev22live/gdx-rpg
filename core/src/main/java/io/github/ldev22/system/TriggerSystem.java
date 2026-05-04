package io.github.ldev22.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.Timer;

import io.github.ldev22.asset.SoundAsset;
import io.github.ldev22.audio.AudioService;
import io.github.ldev22.component.Animation2D;
import io.github.ldev22.component.Tiled;
import io.github.ldev22.component.Trigger;

public class TriggerSystem extends IteratingSystem {
    private final AudioService audioService;
    public TriggerSystem(AudioService audioService){
        super(Family.all(Trigger.class).get());
        this.audioService = audioService;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        Trigger trigger = Trigger.MAPPER.get(entity);
        if(trigger.getTriggeringEntity() == null) return;

        fireTrigger(trigger.getName(), trigger.getTriggeringEntity());
        trigger.setTriggeringEntity(null);
    }

    private void fireTrigger(String triggerName, Entity triggeringEntity){
        switch (triggerName){
            case "trap_trigger": executeTrapScript(triggeringEntity);

            default:
                throw new GdxRuntimeException("Unsupported Trigger");
        }
    }

    private void executeTrapScript(Entity triggeringEntity) {
        Entity trapEntity = entityByTiledId(27);
        if(trapEntity == null) return;
        Animation2D animation2D = Animation2D.MAPPER.get(trapEntity);
        animation2D.setSpeed(1f);
        animation2D.setPlayMode(Animation.PlayMode.NORMAL);

        audioService.playSound(SoundAsset.SWING);

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                animation2D.setSpeed(0f);
                animation2D.setType(Animation2D.AnimationType.IDLE);
            }
        }, 2.5f);
    }

    private Entity entityByTiledId(int tiledId) {
        ImmutableArray<Entity> entities = getEngine().getEntitiesFor(Family.all(Tiled.class).get());
        for(Entity entity : entities){
            Tiled tiled = Tiled.MAPPER.get(entity);
            if(tiled.getId() == tiledId){
                return entity;
            }
        }

        return null;
    }
}
