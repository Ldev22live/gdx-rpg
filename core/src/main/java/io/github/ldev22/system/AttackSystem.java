package io.github.ldev22.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.Shape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.GdxRuntimeException;

import io.github.ldev22.audio.AudioService;
import io.github.ldev22.component.Attack;
import io.github.ldev22.component.Facing;
import io.github.ldev22.component.Move;
import io.github.ldev22.component.Physic;
import io.github.ldev22.ui.model.GameViewModel;

public class AttackSystem extends IteratingSystem {
    private static final Rectangle attackAABB = new Rectangle();
    private final AudioService audioService;
    private final World world;

    private final Vector2 tmpVertex;
    private Body attackerBody;
    private GameViewModel gameViewModel;
    public AttackSystem(AudioService audioService, World world, GameViewModel viewModel) {
        super(Family.all(Attack.class, Facing.class, Physic.class).get());
        this.audioService = audioService;
        this.world = world;
        this.tmpVertex = new Vector2();
        this.attackerBody = null;
        this.gameViewModel = viewModel;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        Attack attack = Attack.MAPPER.get(entity);
        if (attack.canAttack()) return;

        if (attack.hasAttackStarted() && attack.getSoundAsset() != null) {
            audioService.playSound(attack.getSoundAsset());
            Move move = Move.MAPPER.get(entity);
            if (move != null) {
                move.setRooted(true);
            }
        }

        attack.decAttackTimer(deltaTime);

        if (attack.canAttack()) {
            Move move = Move.MAPPER.get(entity);
            if (move != null) {
                move.setRooted(false);
            }
            Facing.FacingDirection facingDirection = Facing.MAPPER.get(entity).getDirection();
            attackerBody = Physic.MAPPER.get(entity).getBody();
            PolygonShape attackShape = getAttackFixture(attackerBody, facingDirection);

            updateAttackAABB(attackerBody.getPosition(), attackShape);
            world.QueryAABB(this::attackCallback, attackAABB.x, attackAABB.y, attackAABB.width, attackAABB.height);
        }
    }

    private void updateAttackAABB(Vector2 bodyPosition, PolygonShape attackShape) {
        attackShape.getVertex(0, tmpVertex);
        tmpVertex.add(bodyPosition);
        attackAABB.setPosition(tmpVertex.x, tmpVertex.y);

        attackShape.getVertex(2, tmpVertex);
        tmpVertex.add(bodyPosition);
        attackAABB.setSize(tmpVertex.x, tmpVertex.y);
    }

    private boolean attackCallback(Fixture fixture){
        Body body = fixture.getBody();
        if(body.equals(attackerBody)) return true;
        if(!(body.getUserData() instanceof Entity)) return true;
        gameViewModel.playerDamage(10, body.getPosition().x, body.getPosition().y);
        return false;
    }

    private PolygonShape getAttackFixture(Body body, Facing.FacingDirection facingDirection) {
        Array<Fixture> fixtureList = body.getFixtureList();
        String fixtureName = "attack_sensor_" + facingDirection.getAtlasKey();
        for(Fixture fixture : fixtureList){
            if(fixtureName.equals(fixture.getUserData()) && Shape.Type.Polygon.equals(fixture.getShape().getType())){
                return (PolygonShape) fixture.getShape();
            }
        }

        throw new GdxRuntimeException("Entity has no attack sensor");
    }
}
