package io.github.ldev22.ui.model;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import io.github.ldev22.Main;

public abstract class ViewModel {
    protected final Main game;
    protected final PropertyChangeSupport propertyChangeSupport;

    public ViewModel(Main game){
        this.game = game;
        this.propertyChangeSupport = new PropertyChangeSupport(this);
    }

    public <T> void onPropertyChange(String propertyName, Class<T> propType, OnPropertyChange<T> consumer){
        this.propertyChangeSupport.addPropertyChangeListener(propertyName, event -> {
            consumer.onChange(propType.cast(event.getNewValue()));
        });
    }

    public void clearPropertyChanges(){
        for (PropertyChangeListener propertyChangeListener : this.propertyChangeSupport.getPropertyChangeListeners()) {
            this.propertyChangeSupport.removePropertyChangeListener(propertyChangeListener);
        }
    }

    @FunctionalInterface
    public interface OnPropertyChange<T>{
        void onChange(T newValue);
    }
}
