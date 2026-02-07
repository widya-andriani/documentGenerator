package com.example.documentgenerator.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Factory object is an object to create an object.
 * Should be initialized once at application initialization
 *
 * please note that factory always return a fresh(new) or singleton object
 */
public abstract class PertaminaFactory {
    private static PertaminaFactory instance;
    private Map<String, Creator> creators;
    private List<Runnable> onDone = new LinkedList<>();

    /**
     * get singleton instance of factory
     *
     * @return -- factory object
     */
    public static PertaminaFactory getInstance() {
        return instance;
    }

    public static void setInstance(PertaminaFactory i) throws Exception {
        if (instance != null)
            throw new Exception("Double instantiation of factory");
        instance = i;
    }

    /**
     * Constructor
     */
    public PertaminaFactory() {
        HashMap<String, Creator> creators = new HashMap<>();
        setCreators(creators);
    }

    protected List<Runnable> getOnDone() {
        return onDone;
    }

    public PertaminaFactory setOnDone(Runnable onDone) {
        this.onDone.add(onDone);
        return this;
    }

    protected void invokeOnDone() {
        for(Runnable onDone : getOnDone()) {
            if (onDone != null) {
                (new Handler(Looper.getMainLooper())).post(onDone);
            }
        }
        getOnDone().clear();
    }

    public abstract PertaminaFactory start() throws Exception;

    public interface Creator {
        Object create() throws Exception;
    }

    public void set(String name, Creator doCreate) {
        getCreators().put(name, doCreate);
    }

    public Object get(String name) throws Exception {
        Creator creator = getCreators().get(name);
        if (creator == null) {
            String err = String.format(Locale.US, "No creator for object with name \"%s\"", name);
            throw new Exception(err);
        }
        return creator.create();
    }

    protected Map<String, Creator> getCreators() {
        return creators;
    }

    protected void setCreators(HashMap<String, Creator> creators) {
        this.creators = creators;
    }


}