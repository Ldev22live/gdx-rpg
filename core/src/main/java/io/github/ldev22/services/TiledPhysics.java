package io.github.ldev22.services;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.EllipseMapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.PolylineMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.GdxRuntimeException;
import io.github.ldev22.Main;

public class TiledPhysics {

    public static FixtureDef fixtureDefOf(MapObject mapObject, Vector2 sclaing, Vector2 relativeTo){
        if(mapObject instanceof RectangleMapObject){
            RectangleMapObject rectangleMapObject = (RectangleMapObject) mapObject;
            return rectangleFixtureDef(rectangleMapObject, sclaing, relativeTo);
        } else if(mapObject instanceof EllipseMapObject){
            EllipseMapObject ellipseMapObject = (EllipseMapObject) mapObject;
            return ellipseFixtureDef(ellipseMapObject, sclaing, relativeTo);
        }else if(mapObject instanceof PolygonMapObject){
            PolygonMapObject polygonMapObject = (PolygonMapObject) mapObject;
            Polygon polygon = polygonMapObject.getPolygon();
            float offsetX = polygon.getX() * Main.UNIT_SCALE;
            float offsetY = polygon.getY() * Main.UNIT_SCALE;
            return polygonFixtureDef(polygonMapObject, polygon.getVertices(), offsetX, offsetY, sclaing, relativeTo);
        }else if(mapObject instanceof PolylineMapObject){
            PolylineMapObject polylineObject = (PolylineMapObject) mapObject;
            Polyline polygon = polylineObject.getPolyline();
            float offsetX = polygon.getX() * Main.UNIT_SCALE;
            float offsetY = polygon.getY() * Main.UNIT_SCALE;
            return polygonFixtureDef(polylineObject, polygon.getVertices(), offsetX, offsetY, sclaing, relativeTo);
        } else{
            throw new GdxRuntimeException("Unsupport MapObject " + mapObject);
        }
    }


    private static FixtureDef polygonFixtureDef(MapObject mapObject,
                                                float[] polyVertices,
                                                float offsetX,
                                                float offsetY,
                                                Vector2 sclaing,
                                                Vector2 relativeTo){
        offsetX = (offsetX * sclaing.x) - relativeTo.x;
        offsetY = (offsetY * sclaing.y) - relativeTo.y;
        float[] vertices = new float[polyVertices.length];
        for(int i = 0; i < polyVertices.length; i += 2){
            vertices[i] = offsetX + polyVertices[i] * Main.UNIT_SCALE * sclaing.x;
            vertices[i + 1] = offsetY + polyVertices[i + 1] * sclaing.y * Main.UNIT_SCALE;
        }

        ChainShape shape = new ChainShape();
        if(mapObject instanceof PolygonMapObject){
            shape.createLoop(vertices);
        }else{
            shape.createChain(vertices);
        }
        return fixtureDefOfMapObjectAndShape(mapObject, shape);
    }

    private static FixtureDef ellipseFixtureDef(EllipseMapObject ellipseMapObject, Vector2 sclaing, Vector2 relativeTo) {
        Ellipse ellipse = ellipseMapObject.getEllipse();

        float x = ellipse.x;
        float y = ellipse.y;
        float w = ellipse.width;
        float h = ellipse.height;

        float ellipseX = x * Main.UNIT_SCALE * sclaing.x - relativeTo.x;
        float ellipseY = y * Main.UNIT_SCALE * sclaing.y - relativeTo.y;
        float ellipseW = w * Main.UNIT_SCALE * sclaing.x * 0.45f;
        float ellipseH = h * Main.UNIT_SCALE * sclaing.y * 0.45f;

        if(MathUtils.isEqual(ellipseW, ellipseH, 0.1f)){
            CircleShape shape = new CircleShape();
            shape.setPosition(new Vector2(ellipseX + ellipseW, ellipseY + ellipseH));
            shape.setRadius(ellipseW);

            return fixtureDefOfMapObjectAndShape(ellipseMapObject, shape);
        }

        final int numVertices = 8;
        float angleStep = MathUtils.PI2 / numVertices;
        Vector2[] vertices = new Vector2[numVertices];
        for(int vertexIdx = 0; vertexIdx < numVertices; vertexIdx++){
            float angle = vertexIdx * angleStep;
            float offsetX = ellipseW * MathUtils.cos(angle);
            float offsetY = ellipseH * MathUtils.sin(angle);
            vertices[vertexIdx] = new Vector2(ellipseX + ellipseW + offsetX, ellipseY + ellipseH + offsetY);
        }

        PolygonShape shape = new PolygonShape();
        shape.set(vertices);
        return fixtureDefOfMapObjectAndShape(ellipseMapObject, shape);
    }

    private static FixtureDef rectangleFixtureDef(RectangleMapObject rectangleMapObject, Vector2 sclaing, Vector2 relativeTo) {
        Rectangle rectangle = rectangleMapObject.getRectangle();

        float x = rectangle.x;
        float y = rectangle.y;
        float w = rectangle.width;
        float h = rectangle.height;

        float boxX = x * Main.UNIT_SCALE * sclaing.x - relativeTo.x;
        float boxY = y * Main.UNIT_SCALE * sclaing.y - relativeTo.y;
        float boxW = w * Main.UNIT_SCALE * sclaing.x * 0.5f;
        float boxH = h * Main.UNIT_SCALE * sclaing.y * 0.5f;

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(boxW, boxH, new Vector2(boxX + boxW, boxY + boxH), 0f);


        return fixtureDefOfMapObjectAndShape(rectangleMapObject, shape);
    }

    private static FixtureDef fixtureDefOfMapObjectAndShape(MapObject rectangleMapObject, Shape shape) {
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.friction = rectangleMapObject.getProperties().get("friction", 0f, Float.class);
        fixtureDef.restitution = rectangleMapObject.getProperties().get("restitution", 0f, Float.class);
        fixtureDef.density = rectangleMapObject.getProperties().get("density", 0f, Float.class);
        fixtureDef.isSensor = rectangleMapObject.getProperties().get("sensor", false, Boolean.class);
        return fixtureDef;
    }
}
